import json
import re
import sys
import unicodedata
from pathlib import Path
from typing import Any

from qdrant_client import AsyncQdrantClient

ROOT = Path(__file__).resolve().parent.parent
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from app.config import Settings  # noqa: E402
from app.embeddings import OllamaEmbedder  # noqa: E402
from app.llm import OllamaChatLLM  # noqa: E402
from app.rag import CoachService, DocumentFields  # noqa: E402
from app.schemas import ChatFilters, ChatHistoryMessage, ChatRequest  # noqa: E402
from app.store import QdrantVectorStore  # noqa: E402

EVAL_DIR = ROOT / "eval"
FIXTURES_DIR = EVAL_DIR / "fixtures"


def load_dataset() -> list[dict[str, Any]]:
    items: list[dict[str, Any]] = []
    with (EVAL_DIR / "dataset.jsonl").open(encoding="utf-8") as handle:
        for line in handle:
            if line.strip():
                items.append(json.loads(line))
    return items


def load_fixture_documents() -> list[dict[str, Any]]:
    with (FIXTURES_DIR / "documents.json").open(encoding="utf-8") as handle:
        return json.load(handle)


def build_service(settings: Settings) -> tuple[CoachService, AsyncQdrantClient]:
    client = AsyncQdrantClient(":memory:")
    store = QdrantVectorStore(
        url="http://unused",
        api_key=None,
        passages_collection=settings.qdrant_collection,
        documents_collection=settings.qdrant_documents_collection,
        client=client,
    )
    embedder = OllamaEmbedder(
        base_url=settings.ollama_base_url,
        model=settings.ollama_embed_model,
        request_timeout=settings.ollama_request_timeout,
    )
    llm = OllamaChatLLM(
        base_url=settings.ollama_base_url,
        model=settings.ollama_llm_model,
        request_timeout=settings.ollama_request_timeout,
        num_ctx=settings.ollama_num_ctx,
    )
    return CoachService(settings=settings, store=store, embedder=embedder, llm=llm), client


async def ingest_fixtures(coach: CoachService) -> dict[str, str]:
    doc_ids: dict[str, str] = {}
    for document in load_fixture_documents():
        content = (FIXTURES_DIR / document["file"]).read_bytes()
        response = await coach.import_document(
            filename=document["file"],
            data=content,
            fields=DocumentFields(
                title=document["title"],
                source=document["source"],
                version=document["version"],
                school=document.get("school"),
                program=document.get("program"),
                level=document.get("level"),
            ),
        )
        doc_ids[document["source"]] = response.doc_id
    return doc_ids


def to_chat_request(item: dict[str, Any]) -> ChatRequest:
    filters = ChatFilters(**item["filters"]) if item.get("filters") else None
    history = [ChatHistoryMessage(**message) for message in item.get("history", [])]
    return ChatRequest(question=item["question"], filters=filters, history=history)


def normalize_for_match(text: str) -> str:
    decomposed = unicodedata.normalize("NFKD", text)
    without_accents = "".join(
        character for character in decomposed if not unicodedata.combining(character)
    )
    return re.sub(r"[^a-z0-9]+", "", without_accents.casefold())


def keywords_match(answer: str, expected_keywords: list[str]) -> bool:
    normalized_answer = normalize_for_match(answer)
    for group in expected_keywords:
        alternatives = [normalize_for_match(alternative) for alternative in group.split("|")]
        if not any(alternative and alternative in normalized_answer for alternative in alternatives):
            return False
    return True


REFUSAL_MARKERS = [
    "je ne dispose pas",
    "ne dispose pas",
    "je ne sais pas",
    "ne sais pas",
    "pas d'information",
    "aucune information",
    "ne mentionne",
    "mentionnent pas",
    "ne contient pas",
    "ne figurent pas",
    "hors sujet",
    "ne peux pas repondre",
    "ne peut pas repondre",
    "pas disponible",
    "non disponible",
    "ne trouve pas",
    "ne trouvent pas",
    "n'est pas indique",
    "ne sont pas indiques",
    "ne permet pas de repondre",
    "introuvable",
]


def is_refusal(answer: str) -> bool:
    normalized = normalize_for_match(answer)
    return any(normalize_for_match(marker) in normalized for marker in REFUSAL_MARKERS)
