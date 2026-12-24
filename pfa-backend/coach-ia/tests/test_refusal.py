import pytest

from conftest import chat, import_document, parse_sse, sse_sources, stream_text


@pytest.mark.asyncio
async def test_uncovered_question_is_refused_without_calling_llm(ctx):
    await import_document(
        ctx,
        content="Document fictif EFIT : les frais annuels sont de 45 000 dirhams.",
        school="EFIT",
        source="https://efit.example.invalid/frais",
    )
    response = await chat(ctx, "Quelle est la recette de la pastilla au poulet ?")
    assert response.status_code == 200
    events = parse_sse(response.text)
    answer = stream_text(events)

    assert "Je ne dispose pas" in answer
    assert "source officielle" in answer
    assert sse_sources(events) == []
    assert ctx.llm.calls == []
    assert [event for event, _ in events][-1] == "done"


@pytest.mark.asyncio
async def test_refusal_points_to_school_official_source_when_known(ctx):
    official = "https://efit.example.invalid/source-officielle"
    await import_document(
        ctx,
        content="Document fictif EFIT : les frais annuels sont de 45 000 dirhams.",
        school="EFIT",
        source=official,
    )
    response = await chat(
        ctx,
        "Quelle est la recette de la pastilla au poulet ?",
        filters={"school": "EFIT"},
    )
    assert response.status_code == 200
    events = parse_sse(response.text)
    answer = stream_text(events)
    assert "Je ne dispose pas" in answer
    assert official in answer
    assert sse_sources(events) == []
    assert ctx.llm.calls == []


@pytest.mark.asyncio
async def test_relevance_threshold_controls_refusal(ctx):
    await import_document(
        ctx,
        content="Document fictif EFIT : les frais annuels sont de 45 000 dirhams.",
        school="EFIT",
    )
    question = "Quels sont les frais annuels de l'EFIT ?"

    covered = await chat(ctx, question, filters={"school": "EFIT"})
    assert covered.status_code == 200
    assert sse_sources(parse_sse(covered.text))
    assert len(ctx.llm.calls) == 1

    ctx.settings.rag_min_score = 1.0
    refused = await chat(ctx, question, filters={"school": "EFIT"})
    assert refused.status_code == 200
    events = parse_sse(refused.text)
    assert "Je ne dispose pas" in stream_text(events)
    assert sse_sources(events) == []
    assert len(ctx.llm.calls) == 1


@pytest.mark.asyncio
async def test_llm_refusal_returns_no_sources(ctx):
    await import_document(
        ctx,
        content="Document fictif EFIT : les frais annuels sont de 45 000 dirhams.",
        school="EFIT",
    )
    ctx.llm.chunks = [
        "Je ne dispose pas de cette information dans les passages fournis."
    ]
    response = await chat(
        ctx,
        "Quels sont les frais annuels de l'EFIT ?",
        filters={"school": "EFIT"},
    )
    assert response.status_code == 200
    events = parse_sse(response.text)
    assert "Je ne dispose pas" in stream_text(events)
    assert sse_sources(events) == []
    assert len(ctx.llm.calls) == 1
