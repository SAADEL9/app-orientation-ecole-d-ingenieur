import hashlib
import json
import math
import re
import time
from types import SimpleNamespace
from typing import Any, AsyncIterator

import httpx
import jwt
import pytest
import pytest_asyncio
from cryptography.hazmat.primitives.asymmetric import rsa
from qdrant_client import AsyncQdrantClient

from app.auth import JwtVerifier
from app.config import Settings
from app.ingestion import DocumentExtractionError
from app.main import create_app
from app.rag import DocumentFields
from app.store import QdrantVectorStore


class HashingEmbedder:
    """Embedder déterministe pour les tests (sac de mots haché, sans Ollama)."""

    dim = 64

    def __init__(self) -> None:
        self.queries: list[str] = []

    def _embed(self, text: str) -> list[float]:
        vector = [0.0] * self.dim
        tokens = re.findall(r"[a-zàâçéèêëîïôûùüÿñ0-9]+", text.casefold())
        for token in tokens:
            digest = hashlib.sha256(token.encode("utf-8")).digest()
            index = digest[0] % self.dim
            sign = 1.0 if digest[1] % 2 else -1.0
            vector[index] += sign
        norm = math.sqrt(sum(value * value for value in vector))
        if norm == 0:
            vector[0] = 1.0
            return vector
        return [value / norm for value in vector]

    async def embed_texts(self, texts: list[str]) -> list[list[float]]:
        return [self._embed(text) for text in texts]

    async def embed_query(self, text: str) -> list[float]:
        self.queries.append(text)
        return self._embed(text)


class FakeLLM:
    def __init__(self, chunks: list[str] | None = None) -> None:
        self.chunks = chunks or [
            "Les frais annuels sont de 45 000 dirhams. ",
            "Vérifiez auprès de l'établissement.",
        ]
        self.calls: list[list[Any]] = []

    async def astream(self, messages: list[Any]) -> AsyncIterator[str]:
        self.calls.append(messages)
        for chunk in self.chunks:
            yield chunk


def make_pdf(text: str) -> bytes:
    safe = text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
    stream = f"BT /F1 12 Tf 72 720 Td ({safe}) Tj ET".encode("latin-1")
    objects = [
        b"<< /Type /Catalog /Pages 2 0 R >>",
        b"<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
        b"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
        b"/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
        b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
        b"<< /Length "
        + str(len(stream)).encode()
        + b" >>\nstream\n"
        + stream
        + b"\nendstream",
    ]
    out = bytearray(b"%PDF-1.4\n")
    offsets = [0]
    for index, obj in enumerate(objects, 1):
        offsets.append(len(out))
        out += f"{index} 0 obj\n".encode() + obj + b"\nendobj\n"
    xref_offset = len(out)
    out += f"xref\n0 {len(objects) + 1}\n".encode()
    out += b"0000000000 65535 f \n"
    for offset in offsets[1:]:
        out += f"{offset:010d} 00000 n \n".encode()
    out += (
        f"trailer\n<< /Size {len(objects) + 1} /Root 1 0 R >>\n"
        f"startxref\n{xref_offset}\n%%EOF\n"
    ).encode()
    return bytes(out)


def parse_sse(text: str) -> list[tuple[str, dict[str, Any]]]:
    events: list[tuple[str, dict[str, Any]]] = []
    for block in text.strip().split("\n\n"):
        event_name = "message"
        data: dict[str, Any] = {}
        for line in block.splitlines():
            if line.startswith("event: "):
                event_name = line[len("event: ") :]
            elif line.startswith("data: "):
                data = json.loads(line[len("data: ") :])
        events.append((event_name, data))
    return events


def stream_text(events: list[tuple[str, dict[str, Any]]]) -> str:
    return "".join(data.get("text", "") for event, data in events if event == "token")


def sse_sources(events: list[tuple[str, dict[str, Any]]]) -> list[dict[str, Any]]:
    for event, data in events:
        if event == "sources":
            return data["sources"]
    return []


def make_settings(**overrides: Any) -> Settings:
    defaults: dict[str, Any] = {
        "ollama_base_url": "http://localhost:11434",
        "ollama_llm_model": "fake-model",
        "ollama_embed_model": "bge-m3",
        "qdrant_url": "http://localhost:6333",
        "qdrant_collection": "test_passages",
        "qdrant_documents_collection": "test_documents",
        "auth_issuer": "orientation-auth",
        "auth_jwks_uri": "http://auth.invalid/.well-known/jwks.json",
        "rag_min_score": 0.12,
        "rag_top_k": 5,
        "rag_chunk_size": 400,
        "rag_chunk_overlap": 50,
        "followup_user_turns": 2,
        "max_history_messages": 4,
        "max_history_chars": 500,
        "max_question_chars": 500,
        "max_upload_bytes": 50_000,
    }
    defaults.update(overrides)
    return Settings(**defaults)


@pytest.fixture(scope="session")
def rsa_keys():
    private_key = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    return private_key, private_key.public_key()


@pytest.fixture
def make_token(rsa_keys):
    private_key, _ = rsa_keys

    def _make(
        *,
        subject: str = "user-1",
        roles: tuple[str, ...] = ("STUDENT",),
        issuer: str = "orientation-auth",
        expires_in: int = 300,
        private_key_override=None,
        algorithm: str = "RS256",
    ) -> str:
        now = int(time.time())
        payload = {
            "sub": subject,
            "iss": issuer,
            "iat": now - 5,
            "exp": now + expires_in,
            "roles": list(roles),
            "email": "etudiant@example.invalid",
        }
        signer = private_key_override or private_key
        return jwt.encode(payload, signer, algorithm=algorithm)

    return _make


@pytest_asyncio.fixture
async def ctx(make_token, rsa_keys):
    _, public_key = rsa_keys
    settings = make_settings()
    embedder = HashingEmbedder()
    llm = FakeLLM()
    qdrant = AsyncQdrantClient(":memory:")
    store = QdrantVectorStore(
        url="http://unused",
        api_key=None,
        passages_collection=settings.qdrant_collection,
        documents_collection=settings.qdrant_documents_collection,
        client=qdrant,
    )
    verifier = JwtVerifier(
        jwks_uri=settings.auth_jwks_uri,
        issuer=settings.auth_issuer,
        key_loader=lambda token: public_key,
    )
    app = create_app(
        settings,
        store=store,
        embedder=embedder,
        llm=llm,
        verifier=verifier,
    )
    transport = httpx.ASGITransport(app=app)
    async with httpx.AsyncClient(
        transport=transport, base_url="http://coach.test"
    ) as client:
        yield SimpleNamespace(
            app=app,
            client=client,
            settings=settings,
            embedder=embedder,
            llm=llm,
            store=store,
            qdrant=qdrant,
            verifier=verifier,
            student_token=make_token(roles=("STUDENT",)),
            admin_token=make_token(roles=("ADMIN",)),
            make_token=make_token,
        )


async def import_document(
    ctx,
    *,
    token: str | None = None,
    content: bytes | str = "Contenu fictif de test.",
    filename: str = "document.md",
    title: str = "Document fictif",
    source: str = "https://ecole.example.invalid/source",
    version: str = "1.0",
    school: str | None = None,
    program: str | None = None,
    level: str | None = None,
):
    if token is None:
        token = ctx.admin_token
    if isinstance(content, str):
        content = content.encode("utf-8")
    data: dict[str, str] = {
        "title": title,
        "source": source,
        "version": version,
    }
    if school is not None:
        data["school"] = school
    if program is not None:
        data["program"] = program
    if level is not None:
        data["level"] = level
    headers = {"Authorization": f"Bearer {token}"} if token else {}
    return await ctx.client.post(
        "/admin/documents/import",
        headers=headers,
        data=data,
        files={"file": (filename, content, "application/octet-stream")},
    )


async def reindex_document(
    ctx,
    doc_id: str,
    *,
    token: str | None = None,
    content: bytes | str = "Contenu fictif mis à jour.",
    filename: str = "document.md",
    title: str = "Document fictif",
    source: str = "https://ecole.example.invalid/source",
    version: str = "2.0",
    school: str | None = None,
    program: str | None = None,
    level: str | None = None,
):
    if token is None:
        token = ctx.admin_token
    if isinstance(content, str):
        content = content.encode("utf-8")
    data: dict[str, str] = {
        "doc_id": doc_id,
        "title": title,
        "source": source,
        "version": version,
    }
    if school is not None:
        data["school"] = school
    if program is not None:
        data["program"] = program
    if level is not None:
        data["level"] = level
    headers = {"Authorization": f"Bearer {token}"} if token else {}
    return await ctx.client.post(
        "/admin/documents/reindex",
        headers=headers,
        data=data,
        files={"file": (filename, content, "application/octet-stream")},
    )


async def chat(
    ctx,
    question: str,
    *,
    token: str | None = None,
    filters: dict[str, str] | None = None,
    history: list[dict[str, str]] | None = None,
):
    if token is None:
        token = ctx.student_token
    payload: dict[str, Any] = {"question": question}
    if filters is not None:
        payload["filters"] = filters
    if history is not None:
        payload["history"] = history
    return await ctx.client.post(
        "/chat",
        headers={"Authorization": f"Bearer {token}"},
        json=payload,
    )
