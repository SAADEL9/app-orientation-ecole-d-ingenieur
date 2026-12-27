import pytest

from conftest import (
    chat,
    import_document,
    parse_sse,
    reindex_document,
    sse_sources,
)


@pytest.mark.asyncio
async def test_reindex_replaces_old_passages_without_duplicates(ctx):
    old_text = (
        "Document fictif EFIT version 1. Les frais annuels sont de 11 111 dirhams."
    )
    imported = await import_document(
        ctx,
        content=old_text,
        title="Guide fictif EFIT",
        source="https://efit.example.invalid/guide",
        version="1.0",
        school="EFIT",
    )
    assert imported.status_code == 201
    doc_id = imported.json()["doc_id"]
    old_count = imported.json()["chunks"]
    assert await ctx.store.count_passages(doc_id) == old_count

    new_text = (
        "Document fictif EFIT version 2. Les frais annuels sont de 22 222 dirhams."
    )
    reindexed = await reindex_document(
        ctx,
        doc_id,
        content=new_text,
        title="Guide fictif EFIT",
        source="https://efit.example.invalid/guide",
        version="2.0",
        school="EFIT",
    )
    assert reindexed.status_code == 200, reindexed.text
    body = reindexed.json()
    assert body["doc_id"] == doc_id
    assert body["replaced"] is True
    assert body["version"] == "2.0"
    assert body["chunks"] == old_count

    passages = await ctx.store.list_passages(doc_id)
    assert len(passages) == body["chunks"]
    texts = " ".join(p["text"] for p in passages)
    assert "22 222" in texts
    assert "11 111" not in texts
    assert {p["version"] for p in passages} == {"2.0"}
    assert len({p["index_run_id"] for p in passages}) == 1

    response = await chat(
        ctx,
        "Quels sont les frais annuels de l'EFIT ?",
        filters={"school": "EFIT"},
    )
    assert response.status_code == 200
    events = parse_sse(response.text)
    sources = sse_sources(events)
    assert len(sources) == 1
    assert sources[0]["version"] == "2.0"
    system_message = ctx.llm.calls[-1][0].content
    assert "22 222" in system_message
    assert "11 111" not in system_message


@pytest.mark.asyncio
async def test_reindex_with_different_chunk_count_removes_all_old_chunks(ctx):
    imported = await import_document(
        ctx,
        content="Court document fictif sur l'EFIT.",
        school="EFIT",
    )
    doc_id = imported.json()["doc_id"]

    long_content = " ".join(
        f"Phrase fictive numéro {index} sur les admissions de l'EFIT." for index in range(1, 30)
    )
    reindexed = await reindex_document(
        ctx,
        doc_id,
        content=long_content,
        title="Guide fictif EFIT",
        source="https://efit.example.invalid/guide",
        version="3.0",
        school="EFIT",
    )
    assert reindexed.status_code == 200
    body = reindexed.json()
    assert body["chunks"] > 1
    assert await ctx.store.count_passages(doc_id) == body["chunks"]
    passages = await ctx.store.list_passages(doc_id)
    assert len(passages) == body["chunks"]
    assert all("Phrase fictive" in passage["text"] for passage in passages)


@pytest.mark.asyncio
async def test_reindex_failure_keeps_previous_version(ctx):
    original = await import_document(
        ctx,
        content="Version 1 fictive de l'EFIT : frais 11 111 dirhams.",
        school="EFIT",
        version="1.0",
    )
    doc_id = original.json()["doc_id"]
    old_chunks = original.json()["chunks"]

    real_delete = ctx.store.delete_passages

    async def failing_delete(doc, keep_run_id=None):
        if keep_run_id is not None:
            raise RuntimeError("Qdrant indisponible")
        return await real_delete(doc, keep_run_id=keep_run_id)

    ctx.store.delete_passages = failing_delete
    with pytest.raises(RuntimeError):
        await reindex_document(
            ctx,
            doc_id,
            content="Version 2 fictive de l'EFIT : frais 22 222 dirhams.",
            school="EFIT",
            version="2.0",
        )

    passages = await ctx.store.list_passages(doc_id)
    assert len(passages) == old_chunks
    assert {p["version"] for p in passages} == {"1.0"}
    assert "11 111" in " ".join(p["text"] for p in passages)
    document = await ctx.store.get_document(doc_id)
    assert document is not None
    assert document["version"] == "1.0"
    assert document["chunks"] == old_chunks


@pytest.mark.asyncio
async def test_reindex_unknown_doc_id_returns_404(ctx):
    response = await reindex_document(ctx, "123e4567-e89b-12d3-a456-426614174000")
    assert response.status_code == 404

    malformed = await reindex_document(ctx, "not-a-uuid")
    assert malformed.status_code == 404
