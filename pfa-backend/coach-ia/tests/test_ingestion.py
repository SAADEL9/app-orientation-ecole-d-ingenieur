import pytest

from conftest import import_document, make_pdf


@pytest.mark.asyncio
async def test_import_markdown_stores_passages_with_metadata(ctx):
    content = (
        "# Document fictif EFIT\n\n"
        "L'EFIT fictive propose des frais annuels de 12 345 dirhams "
        "pour la filière Génie Logiciel."
    )
    response = await import_document(
        ctx,
        content=content,
        filename="efit.md",
        title="Guide fictif EFIT",
        source="https://efit.example.invalid/guide",
        version="2026.1",
        school=" EFIT ",
        program="Génie Logiciel",
        level="Post-Bac",
    )
    assert response.status_code == 201, response.text
    body = response.json()
    assert body["created"] is True
    assert body["doc_id"]
    assert body["chunks"] >= 1
    assert body["school"] == "efit"
    assert body["program"] == "génie logiciel"
    assert body["level"] == "post-bac"
    assert body["indexed_at"]

    passages = await ctx.store.list_passages(body["doc_id"])
    assert len(passages) == body["chunks"]
    joined = " ".join(p["text"] for p in passages)
    assert "12 345 dirhams" in joined
    for passage in passages:
        assert passage["doc_id"] == body["doc_id"]
        assert passage["title"] == "Guide fictif EFIT"
        assert passage["source"] == "https://efit.example.invalid/guide"
        assert passage["version"] == "2026.1"
        assert passage["indexed_at"] == body["indexed_at"]
        assert passage["school"] == "efit"
        assert passage["program"] == "génie logiciel"
        assert passage["level"] == "post-bac"
        assert passage["index_run_id"]


@pytest.mark.asyncio
@pytest.mark.parametrize(
    ("filename", "content", "expected_text"),
    [
        ("notes.txt", "Texte fictif sur les admissions de l'EFIT.", "admissions"),
        (
            "brochure.pdf",
            make_pdf("Document fictif PDF EFIT frais 12345 dirhams"),
            "12345",
        ),
    ],
)
async def test_import_accepts_txt_and_pdf(ctx, filename, content, expected_text):
    if isinstance(content, str):
        content = content.encode("utf-8")
    response = await import_document(
        ctx,
        content=content,
        filename=filename,
        title=f"Fichier fictif {filename}",
        source="https://sample.example.invalid/doc",
        version="1.0",
        school="EFIT",
    )
    assert response.status_code == 201, response.text
    passages = await ctx.store.list_passages(response.json()["doc_id"])
    assert passages
    assert expected_text in " ".join(p["text"] for p in passages)


@pytest.mark.asyncio
async def test_import_identical_content_twice_adds_no_passages(ctx):
    content = "Document fictif identique : frais annuels 10 000 dirhams."
    first = await import_document(ctx, content=content, filename="a.md")
    assert first.status_code == 201
    first_body = first.json()
    assert first_body["created"] is True

    second = await import_document(
        ctx,
        content=content,
        filename="copie.md",
        title="Autre titre pour le même contenu",
    )
    assert second.status_code == 201
    second_body = second.json()
    assert second_body["doc_id"] == first_body["doc_id"]
    assert second_body["created"] is False
    assert second_body["chunks"] == first_body["chunks"]
    assert await ctx.store.count_passages(first_body["doc_id"]) == first_body["chunks"]


@pytest.mark.asyncio
async def test_import_rejects_unsupported_empty_corrupt_and_oversized(ctx):
    unsupported = await import_document(ctx, content=b"hello", filename="script.exe")
    assert unsupported.status_code == 415

    empty = await import_document(ctx, content=b"", filename="empty.txt")
    assert empty.status_code == 422

    blank = await import_document(ctx, content=b"   \n\t ", filename="blank.md")
    assert blank.status_code == 422

    corrupt_pdf = await import_document(
        ctx, content=b"not a pdf", filename="corrupt.pdf"
    )
    assert corrupt_pdf.status_code == 422

    too_big = await import_document(
        ctx,
        content=b"a" * (ctx.settings.max_upload_bytes + 1),
        filename="gros.txt",
    )
    assert too_big.status_code == 413
