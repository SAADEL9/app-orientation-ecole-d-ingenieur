import json
import logging
from contextlib import asynccontextmanager
from typing import Annotated, Any

from fastapi import Depends, FastAPI, File, Form, HTTPException, Request, UploadFile, status
from fastapi.responses import StreamingResponse
from fastapi.security import HTTPAuthorizationCredentials
from prometheus_fastapi_instrumentator import Instrumentator

from .auth import (
    JwtVerifier,
    Principal,
    bearer_scheme,
    get_current_principal,
    require_admin,
)
from .config import Settings, get_settings
from .embeddings import Embedder, OllamaEmbedder
from .ingestion import (
    DocumentExtractionError,
    UnsupportedDocumentType,
)
from .llm import ChatLLM, build_chat_llm
from .rag import (
    ChatLimitError,
    CoachService,
    DocumentFields,
    DocumentNotFoundError,
)
from .recommendations import RecommendationProvider
from .schemas import (
    ChatRequest,
    ImportResponse,
    ReindexResponse,
)
from .store import QdrantVectorStore

logger = logging.getLogger("coach_ia")
logging.basicConfig(level=logging.INFO)

MAX_TITLE_CHARS = 300
MAX_SOURCE_CHARS = 500
MAX_VERSION_CHARS = 100
MAX_FILTER_CHARS = 200


def encode_sse(event: str, data: dict[str, Any]) -> str:
    payload = json.dumps(data, ensure_ascii=False, separators=(",", ":"))
    return f"event: {event}\ndata: {payload}\n\n"


async def _read_upload(file: UploadFile, max_bytes: int) -> bytes:
    data = await file.read(max_bytes + 1)
    await file.close()
    if len(data) > max_bytes:
        raise HTTPException(
            status_code=413,
            detail="Le fichier dépasse la taille maximale autorisée.",
        )
    return data


def _raise_document_error(exc: DocumentExtractionError) -> None:
    if isinstance(exc, UnsupportedDocumentType):
        raise HTTPException(
            status_code=status.HTTP_415_UNSUPPORTED_MEDIA_TYPE, detail=str(exc)
        ) from exc
    raise HTTPException(status_code=422, detail=str(exc)) from exc


def create_app(
    settings: Settings | None = None,
    *,
    store: QdrantVectorStore | None = None,
    embedder: Embedder | None = None,
    llm: ChatLLM | None = None,
    verifier: JwtVerifier | None = None,
    recommendations: RecommendationProvider | None = None,
    instrument_metrics: bool = False,
) -> FastAPI:
    settings = settings or get_settings()
    store = store or QdrantVectorStore(
        url=settings.qdrant_url,
        api_key=settings.qdrant_api_key,
        passages_collection=settings.qdrant_collection,
        documents_collection=settings.qdrant_documents_collection,
    )
    embedder = embedder or OllamaEmbedder(
        base_url=settings.ollama_base_url,
        model=settings.ollama_embed_model,
        request_timeout=settings.ollama_request_timeout,
    )
    llm = llm or build_chat_llm(settings)
    verifier = verifier or JwtVerifier(
        jwks_uri=settings.auth_jwks_uri,
        issuer=settings.auth_issuer,
        roles_claim=settings.auth_roles_claim,
    )
    coach = CoachService(
        settings=settings,
        store=store,
        embedder=embedder,
        llm=llm,
        recommendations=recommendations,
    )

    @asynccontextmanager
    async def lifespan(app: FastAPI):
        yield
        await store.close()

    app = FastAPI(
        title="Coach IA Masari — Service RAG",
        description=(
            "Service d'ingestion documentaire, de recherche vectorielle et de "
            "chat avec sources pour le coach d'orientation en français."
        ),
        version="0.1.0",
        lifespan=lifespan,
    )
    app.state.settings = settings
    app.state.store = store
    app.state.verifier = verifier
    app.state.coach = coach

    def get_coach(request: Request) -> CoachService:
        return request.app.state.coach

    @app.get("/health", tags=["système"])
    async def health() -> dict[str, str]:
        return {"status": "ok", "service": "coach-ia"}

    @app.post(
        "/admin/documents/import",
        response_model=ImportResponse,
        status_code=status.HTTP_201_CREATED,
        tags=["administration"],
        summary="Importer un document dans la base de connaissances",
    )
    async def import_document(
        request: Request,
        file: Annotated[UploadFile, File(description="PDF, Markdown ou TXT")],
        title: Annotated[str, Form(min_length=1, max_length=MAX_TITLE_CHARS)],
        source: Annotated[str, Form(min_length=1, max_length=MAX_SOURCE_CHARS)],
        version: Annotated[str, Form(min_length=1, max_length=MAX_VERSION_CHARS)],
        school: Annotated[str | None, Form(max_length=MAX_FILTER_CHARS)] = None,
        program: Annotated[str | None, Form(max_length=MAX_FILTER_CHARS)] = None,
        level: Annotated[str | None, Form(max_length=MAX_FILTER_CHARS)] = None,
        _: Principal = Depends(require_admin),
    ) -> ImportResponse:
        settings_: Settings = request.app.state.settings
        data = await _read_upload(file, settings_.max_upload_bytes)
        fields = DocumentFields(
            title=title,
            source=source,
            version=version,
            school=school,
            program=program,
            level=level,
        )
        try:
            return await get_coach(request).import_document(
                filename=file.filename or "document", data=data, fields=fields
            )
        except DocumentExtractionError as exc:
            _raise_document_error(exc)
        except ValueError as exc:
            raise HTTPException(status_code=422, detail=str(exc)) from exc
        raise RuntimeError("Unreachable")

    @app.post(
        "/admin/documents/reindex",
        response_model=ReindexResponse,
        tags=["administration"],
        summary="Réindexer un document existant (remplace ses anciens passages)",
    )
    async def reindex_document(
        request: Request,
        doc_id: Annotated[str, Form(min_length=1, max_length=64)],
        file: Annotated[UploadFile, File(description="PDF, Markdown ou TXT")],
        title: Annotated[str, Form(min_length=1, max_length=MAX_TITLE_CHARS)],
        source: Annotated[str, Form(min_length=1, max_length=MAX_SOURCE_CHARS)],
        version: Annotated[str, Form(min_length=1, max_length=MAX_VERSION_CHARS)],
        school: Annotated[str | None, Form(max_length=MAX_FILTER_CHARS)] = None,
        program: Annotated[str | None, Form(max_length=MAX_FILTER_CHARS)] = None,
        level: Annotated[str | None, Form(max_length=MAX_FILTER_CHARS)] = None,
        _: Principal = Depends(require_admin),
    ) -> ReindexResponse:
        settings_: Settings = request.app.state.settings
        data = await _read_upload(file, settings_.max_upload_bytes)
        fields = DocumentFields(
            title=title,
            source=source,
            version=version,
            school=school,
            program=program,
            level=level,
        )
        try:
            return await get_coach(request).reindex_document(
                doc_id=doc_id.strip(),
                filename=file.filename or "document",
                data=data,
                fields=fields,
            )
        except DocumentNotFoundError as exc:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND, detail=str(exc)
            ) from exc
        except DocumentExtractionError as exc:
            _raise_document_error(exc)
        except ValueError as exc:
            raise HTTPException(status_code=422, detail=str(exc)) from exc
        raise RuntimeError("Unreachable")

    @app.post(
        "/chat",
        tags=["chat"],
        summary="Poser une question au coach (réponse en streaming SSE avec sources)",
        responses={
            200: {
                "content": {"text/event-stream": {}},
                "description": (
                    "Événements SSE : meta (avertissement), token (texte), "
                    "sources (documents utilisés), done ; error en cas d'échec."
                ),
            }
        },
    )
    async def chat(
        payload: ChatRequest,
        request: Request,
        _: Principal = Depends(get_current_principal),
        credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
    ) -> StreamingResponse:
        coach_: CoachService = get_coach(request)
        access_token = credentials.credentials if credentials else None
        try:
            plan = await coach_.prepare_chat(payload, access_token=access_token)
        except ChatLimitError as exc:
            raise HTTPException(status_code=422, detail=str(exc)) from exc
        except Exception as exc:
            logger.exception("Échec de la recherche RAG")
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail="Le service RAG est temporairement indisponible.",
            ) from exc

        async def event_stream():
            async for event, data in coach_.stream_answer(plan):
                yield encode_sse(event, data)

        return StreamingResponse(
            event_stream(),
            media_type="text/event-stream",
            headers={
                "Cache-Control": "no-cache",
                "X-Accel-Buffering": "no",
            },
        )

    if instrument_metrics:
        Instrumentator(
            excluded_handlers=["/health", "/metrics"]
        ).instrument(app).expose(
            app, endpoint="/metrics", include_in_schema=False
        )
    return app


app = create_app(instrument_metrics=True)
