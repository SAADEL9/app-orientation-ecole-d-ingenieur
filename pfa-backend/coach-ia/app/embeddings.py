from typing import Protocol

from llama_index.embeddings.ollama import OllamaEmbedding


class Embedder(Protocol):
    async def embed_texts(self, texts: list[str]) -> list[list[float]]: ...

    async def embed_query(self, text: str) -> list[float]: ...


class OllamaEmbedder:
    """Embeddings BGE-M3 servis par Ollama via l'intégration LlamaIndex."""

    def __init__(
        self,
        base_url: str,
        model: str,
        batch_size: int = 32,
        request_timeout: float = 120.0,
    ) -> None:
        self._model = OllamaEmbedding(
            model_name=model,
            base_url=base_url,
            embed_batch_size=batch_size,
            client_kwargs={"timeout": request_timeout},
        )

    async def embed_texts(self, texts: list[str]) -> list[list[float]]:
        if not texts:
            return []
        embeddings = await self._model.aget_text_embedding_batch(texts)
        return [list(map(float, embedding)) for embedding in embeddings]

    async def embed_query(self, text: str) -> list[float]:
        embedding = await self._model.aget_query_embedding(text)
        return list(map(float, embedding))
