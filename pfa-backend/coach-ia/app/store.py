from dataclasses import dataclass
from typing import Any

from qdrant_client import AsyncQdrantClient
from qdrant_client.http import models as qm


@dataclass
class RetrievedPassage:
    text: str
    score: float
    payload: dict[str, Any]


class QdrantVectorStore:
    """Stockage Qdrant : passages vectorisés + registre des documents."""

    def __init__(
        self,
        url: str,
        api_key: str | None,
        passages_collection: str,
        documents_collection: str,
        client: AsyncQdrantClient | None = None,
    ) -> None:
        self._owns_client = client is None
        self.client = client or AsyncQdrantClient(
            url=url, api_key=api_key or None, check_compatibility=False
        )
        self.passages_collection = passages_collection
        self.documents_collection = documents_collection

    async def close(self) -> None:
        if self._owns_client:
            await self.client.close()

    async def ensure_passages_collection(self, vector_size: int) -> None:
        if await self.client.collection_exists(self.passages_collection):
            return
        await self.client.create_collection(
            collection_name=self.passages_collection,
            vectors_config=qm.VectorParams(
                size=vector_size, distance=qm.Distance.COSINE
            ),
        )
        for field in ("doc_id", "school", "program", "level"):
            await self.client.create_payload_index(
                collection_name=self.passages_collection,
                field_name=field,
                field_schema=qm.PayloadSchemaType.KEYWORD,
            )

    async def ensure_documents_collection(self) -> None:
        if await self.client.collection_exists(self.documents_collection):
            return
        await self.client.create_collection(
            collection_name=self.documents_collection,
            vectors_config={},
        )
        for field in ("doc_id", "content_hash", "school"):
            await self.client.create_payload_index(
                collection_name=self.documents_collection,
                field_name=field,
                field_schema=qm.PayloadSchemaType.KEYWORD,
            )

    # --- Registre des documents -------------------------------------------

    async def get_document(self, doc_id: str) -> dict[str, Any] | None:
        await self.ensure_documents_collection()
        points = await self.client.retrieve(
            collection_name=self.documents_collection,
            ids=[doc_id],
            with_payload=True,
            with_vectors=False,
        )
        if not points:
            return None
        payload = points[0].payload or {}
        return dict(payload)

    async def find_document_by_hash(self, content_hash: str) -> dict[str, Any] | None:
        await self.ensure_documents_collection()
        records, _ = await self.client.scroll(
            collection_name=self.documents_collection,
            scroll_filter=qm.Filter(
                must=[
                    qm.FieldCondition(
                        key="content_hash",
                        match=qm.MatchValue(value=content_hash),
                    )
                ]
            ),
            limit=1,
            with_payload=True,
            with_vectors=False,
        )
        if not records:
            return None
        return dict(records[0].payload or {})

    async def save_document(self, metadata: dict[str, Any]) -> None:
        await self.ensure_documents_collection()
        await self.client.upsert(
            collection_name=self.documents_collection,
            points=[
                qm.PointStruct(
                    id=metadata["doc_id"],
                    vector={},
                    payload=metadata,
                )
            ],
        )

    async def list_documents(self) -> list[dict[str, Any]]:
        await self.ensure_documents_collection()
        records, _ = await self.client.scroll(
            collection_name=self.documents_collection,
            limit=1000,
            with_payload=True,
            with_vectors=False,
        )
        return [dict(record.payload or {}) for record in records]

    async def find_official_source(self, school: str) -> str | None:
        await self.ensure_documents_collection()
        records, _ = await self.client.scroll(
            collection_name=self.documents_collection,
            scroll_filter=qm.Filter(
                must=[
                    qm.FieldCondition(
                        key="school",
                        match=qm.MatchValue(value=school),
                    )
                ]
            ),
            limit=1,
            with_payload=True,
            with_vectors=False,
        )
        if not records:
            return None
        source = (records[0].payload or {}).get("source")
        return source if isinstance(source, str) and source else None

    # --- Passages ----------------------------------------------------------

    async def upsert_passages(self, points: list[qm.PointStruct]) -> None:
        if not points:
            return
        await self.client.upsert(
            collection_name=self.passages_collection,
            points=points,
            wait=True,
        )

    async def delete_passages(
        self, doc_id: str, keep_run_id: str | None = None
    ) -> None:
        must: list[qm.Condition] = [
            qm.FieldCondition(key="doc_id", match=qm.MatchValue(value=doc_id))
        ]
        must_not: list[qm.Condition] | None = None
        if keep_run_id is not None:
            must_not = [
                qm.FieldCondition(
                    key="index_run_id", match=qm.MatchValue(value=keep_run_id)
                )
            ]
        await self.client.delete(
            collection_name=self.passages_collection,
            points_selector=qm.FilterSelector(
                filter=qm.Filter(must=must, must_not=must_not)
            ),
            wait=True,
        )

    async def delete_passages_run(self, doc_id: str, run_id: str) -> None:
        await self.client.delete(
            collection_name=self.passages_collection,
            points_selector=qm.FilterSelector(
                filter=qm.Filter(
                    must=[
                        qm.FieldCondition(
                            key="doc_id", match=qm.MatchValue(value=doc_id)
                        ),
                        qm.FieldCondition(
                            key="index_run_id", match=qm.MatchValue(value=run_id)
                        ),
                    ]
                )
            ),
            wait=True,
        )

    async def count_passages(self, doc_id: str) -> int:
        await self.ensure_documents_collection()
        if not await self.client.collection_exists(self.passages_collection):
            return 0
        result = await self.client.count(
            collection_name=self.passages_collection,
            count_filter=qm.Filter(
                must=[
                    qm.FieldCondition(
                        key="doc_id", match=qm.MatchValue(value=doc_id)
                    )
                ]
            ),
            exact=True,
        )
        return int(result.count)

    async def list_passages(self, doc_id: str) -> list[dict[str, Any]]:
        if not await self.client.collection_exists(self.passages_collection):
            return []
        records, _ = await self.client.scroll(
            collection_name=self.passages_collection,
            scroll_filter=qm.Filter(
                must=[
                    qm.FieldCondition(
                        key="doc_id", match=qm.MatchValue(value=doc_id)
                    )
                ]
            ),
            limit=1000,
            with_payload=True,
            with_vectors=False,
        )
        return [dict(record.payload or {}) for record in records]

    async def search(
        self,
        query_vector: list[float],
        filters: dict[str, str] | None = None,
        limit: int = 5,
        min_score: float = 0.0,
    ) -> list[RetrievedPassage]:
        if not await self.client.collection_exists(self.passages_collection):
            return []
        conditions = [
            qm.FieldCondition(key=key, match=qm.MatchValue(value=value))
            for key, value in (filters or {}).items()
        ]
        response = await self.client.query_points(
            collection_name=self.passages_collection,
            query=query_vector,
            query_filter=qm.Filter(must=conditions) if conditions else None,
            limit=limit,
            with_payload=True,
            with_vectors=False,
            score_threshold=min_score,
        )
        passages: list[RetrievedPassage] = []
        for point in response.points:
            payload = dict(point.payload or {})
            passages.append(
                RetrievedPassage(
                    text=str(payload.get("text", "")),
                    score=float(point.score),
                    payload=payload,
                )
            )
        return passages
