import hashlib
import re
from io import BytesIO
from pathlib import Path

from llama_index.core import Document
from llama_index.core.node_parser import SentenceSplitter
from pypdf import PdfReader

ALLOWED_EXTENSIONS = {".pdf", ".md", ".markdown", ".txt"}


class DocumentExtractionError(ValueError):
    """Erreur de lecture ou de format du document importé."""


class UnsupportedDocumentType(DocumentExtractionError):
    """Extension de fichier non prise en charge."""


def normalize_filter_value(value: str | None) -> str | None:
    if value is None:
        return None
    normalized = " ".join(value.strip().casefold().split())
    return normalized or None


def extract_text(filename: str, data: bytes) -> str:
    extension = Path(filename).suffix.lower()
    if extension not in ALLOWED_EXTENSIONS:
        raise UnsupportedDocumentType(
            "Format non pris en charge. Formats acceptés : PDF, Markdown (.md), texte (.txt)."
        )
    if not data:
        raise DocumentExtractionError("Le fichier est vide.")

    if extension == ".pdf":
        try:
            reader = PdfReader(BytesIO(data))
            if reader.is_encrypted:
                try:
                    reader.decrypt("")
                except Exception as exc:
                    raise DocumentExtractionError(
                        "Les PDF chiffrés ne sont pas pris en charge."
                    ) from exc
            text = "\n\n".join(
                (page.extract_text() or "") for page in reader.pages
            )
        except DocumentExtractionError:
            raise
        except Exception as exc:
            raise DocumentExtractionError("PDF illisible ou corrompu.") from exc
    else:
        try:
            text = data.decode("utf-8-sig")
        except UnicodeDecodeError as exc:
            raise DocumentExtractionError(
                "Le fichier texte doit être encodé en UTF-8."
            ) from exc

    text = text.replace("\r\n", "\n").replace("\r", "\n").strip()
    if not text:
        raise DocumentExtractionError(
            "Aucun texte exploitable n'a été trouvé dans le document."
        )
    return text


def content_hash(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def _split_sentences(text: str) -> list[str]:
    """Découpage de phrases simple, sans dépendre des données NLTK."""
    sentences = re.split(r"(?<=[.!?])\s+|\n+", text)
    return [sentence for sentence in sentences if sentence.strip()]


def split_passages(text: str, chunk_size: int, chunk_overlap: int) -> list[str]:
    """Découpe le texte en passages avec le SentenceSplitter de LlamaIndex.

    Le tokenizer compte les caractères (pas de téléchargement tiktoken/NLTK) :
    chunk_size et chunk_overlap sont donc exprimés en caractères.
    """
    document = Document(text=text)
    splitter = SentenceSplitter(
        chunk_size=chunk_size,
        chunk_overlap=chunk_overlap,
        tokenizer=lambda value: list(value),
        chunking_tokenizer_fn=_split_sentences,
    )
    nodes = splitter.get_nodes_from_documents([document])
    passages = [
        node.get_content(metadata_mode="none").strip()
        for node in nodes
    ]
    return [passage for passage in passages if passage]
