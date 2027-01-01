import httpx
import pytest

from app.rag import is_recommendation_request, split_greeting
from app.recommendations import (
    QuestionnaireAbsentError,
    RecommendationAccessError,
    RecommendationClient,
    RecommendationResult,
    RecommendationUnavailableError,
)
from conftest import chat, import_document, parse_sse, sse_sources, stream_text


SAMPLE_ITEM = {
    "rang": 1,
    "filiereId": 7,
    "filiereNom": "Génie Logiciel",
    "ecole": {
        "id": 3,
        "nom": "EFIT",
        "statut": "PRIVE",
        "ville": "Casablanca",
        "typeConcours": "Dossier",
        "fraisScolaire": 45000,
    },
    "domaines": ["dev"],
    "formation": {
        "id": 11,
        "nom": "Cycle ingénieur Génie Logiciel",
        "niveau": "post-bac",
        "duree": 5,
        "alternance": False,
    },
    "score": 82,
    "admissible": True,
    "conditionsAcces": {
        "moyenneMin": 12.0,
        "matieresCle": ["Mathématiques", "Physique"],
        "typeConcours": "Dossier",
        "fraisScolaire": 45000,
        "statut": "PRIVE",
        "ville": "Casablanca",
        "niveau": "post-bac",
        "duree": 5,
    },
    "criteres": [
        {
            "cle": "academique",
            "libelle": "Adéquation académique",
            "explication": "Bon niveau en mathématiques.",
        }
    ],
    "pointsAttention": [
        {
            "code": "FRAIS_ELEVES",
            "gravite": "ATTENTION",
            "message": "Frais annuels élevés : 45 000 MAD.",
        }
    ],
}


class FakeRecommendationProvider:
    def __init__(self, result=None, error=None):
        self.result = result
        self.error = error
        self.calls: list[tuple[str, int]] = []

    async def get_recommendations(self, token: str, limit: int) -> RecommendationResult:
        self.calls.append((token, limit))
        if self.error is not None:
            raise self.error
        return self.result or RecommendationResult(items=[])


@pytest.mark.asyncio
@pytest.mark.parametrize(
    "question",
    ["Bonjour", "bonjour !", "Salutation", "salutations", "Salut, ça va ?"],
)
async def test_greeting_answers_directly_without_retrieval_or_llm(ctx, question):
    response = await chat(ctx, question)
    assert response.status_code == 200
    events = parse_sse(response.text)
    answer = stream_text(events)
    assert "Bonjour" in answer
    assert "Je ne dispose pas" not in answer
    assert sse_sources(events) == []
    assert ctx.llm.calls == []
    assert ctx.embedder.queries == []


@pytest.mark.asyncio
async def test_greeting_prefix_is_stripped_when_question_follows(ctx):
    await import_document(
        ctx,
        content="Document fictif EFIT : les frais annuels sont de 45 000 dirhams.",
        school="EFIT",
    )
    response = await chat(
        ctx,
        "Bonjour, quels sont les frais annuels de l'EFIT ?",
    )
    assert response.status_code == 200
    events = parse_sse(response.text)
    assert sse_sources(events)
    assert "bonjour" not in ctx.embedder.queries[-1].casefold()
    assert len(ctx.llm.calls) == 1


@pytest.mark.asyncio
@pytest.mark.parametrize(
    "question",
    [
        "Peux-tu me recommander des écoles ?",
        "Quelles filières me correspondent ?",
        "Bonjour, que me conseilles-tu pour mon profil ?",
    ],
)
async def test_recommendation_request_uses_provider_and_format_answer(ctx, question):
    provider = FakeRecommendationProvider(
        RecommendationResult(
            items=[SAMPLE_ITEM], profil_utilise=True, total=12
        )
    )
    ctx.app.state.coach.recommendations = provider

    response = await chat(ctx, question)
    assert response.status_code == 200
    events = parse_sse(response.text)
    answer = stream_text(events)
    assert "Génie Logiciel" in answer
    assert "EFIT" in answer
    assert "82/100" in answer
    assert "45 000 MAD" in answer
    assert "Frais annuels élevés" in answer
    assert "source" in answer.casefold() or "établissements" in answer.casefold()
    assert "Je ne dispose pas" not in answer
    assert sse_sources(events) == []

    assert len(provider.calls) == 1
    token, limit = provider.calls[0]
    assert token == ctx.student_token
    assert limit == 3
    assert ctx.llm.calls == []


@pytest.mark.asyncio
async def test_recommendation_without_questionnaire_asks_user_to_fill_it(ctx):
    provider = FakeRecommendationProvider(error=QuestionnaireAbsentError())
    ctx.app.state.coach.recommendations = provider
    response = await chat(ctx, "Donne-moi tes recommandations")
    assert response.status_code == 200
    events = parse_sse(response.text)
    answer = stream_text(events)
    assert "questionnaire" in answer.casefold()
    assert "Je ne dispose pas" not in answer
    assert sse_sources(events) == []
    assert ctx.llm.calls == []


@pytest.mark.asyncio
async def test_recommendation_access_error_and_unavailable_are_explained(ctx):
    ctx.app.state.coach.recommendations = FakeRecommendationProvider(
        error=RecommendationAccessError()
    )
    forbidden = parse_sse((await chat(ctx, "Recommande-moi une école")).text)
    assert "comptes étudiants" in stream_text(forbidden)
    assert sse_sources(forbidden) == []

    ctx.app.state.coach.recommendations = FakeRecommendationProvider(
        error=RecommendationUnavailableError()
    )
    unavailable = parse_sse(
        (await chat(ctx, "Recommande-moi une école")).text
    )
    assert "indisponible" in stream_text(unavailable)
    assert sse_sources(unavailable) == []
    assert ctx.llm.calls == []


@pytest.mark.asyncio
async def test_empty_recommendations_do_not_call_llm(ctx):
    ctx.app.state.coach.recommendations = FakeRecommendationProvider(
        RecommendationResult(items=[], profil_utilise=False, total=0)
    )
    events = parse_sse(
        (await chat(ctx, "Quelles écoles me correspondent ?")).text
    )
    assert "aucune recommandation" in stream_text(events)
    assert sse_sources(events) == []
    assert ctx.llm.calls == []


def test_greeting_and_recommendation_detection():
    assert split_greeting("Bonjour") == (True, "")
    assert split_greeting("Salutation !") == (True, "")
    assert split_greeting("Bonjour, quelles sont les frais ?") == (
        True,
        "quelles sont les frais ?",
    )
    assert split_greeting("Quels sont les frais ?")[0] is False
    assert is_recommendation_request("Quelles écoles me correspondent ?") is True
    assert is_recommendation_request("Peux-tu me conseiller une filière ?") is True
    assert is_recommendation_request("Quels sont les frais de l'EFIT ?") is False
    assert is_recommendation_request("Quelles sont les filières de l'EMSI ?") is False


@pytest.mark.asyncio
async def test_recommendation_client_maps_responses_and_forwards_token():
    seen = {}

    def handler(request: httpx.Request) -> httpx.Response:
        seen["url"] = str(request.url)
        seen["auth"] = request.headers.get("authorization")
        return httpx.Response(
            200,
            json={
                "items": [SAMPLE_ITEM],
                "profilUtilise": True,
                "total": 12,
            },
        )

    async with httpx.AsyncClient(transport=httpx.MockTransport(handler)) as http:
        client = RecommendationClient(
            base_url="http://recommendation-service:8084",
            client=http,
        )
        result = await client.get_recommendations("student-jwt", 5)

    assert seen["url"].startswith(
        "http://recommendation-service:8084/recommendation/recommandations?"
    )
    assert "size=5" in seen["url"]
    assert seen["auth"] == "Bearer student-jwt"
    assert result.total == 12
    assert result.profil_utilise is True
    assert result.items[0]["filiereNom"] == "Génie Logiciel"


@pytest.mark.asyncio
@pytest.mark.parametrize(
    ("status_code", "exception"),
    [
        (404, QuestionnaireAbsentError),
        (403, RecommendationAccessError),
        (500, RecommendationUnavailableError),
    ],
)
async def test_recommendation_client_maps_errors(status_code, exception):
    def handler(request: httpx.Request) -> httpx.Response:
        return httpx.Response(status_code, json={"detail": "erreur"})

    async with httpx.AsyncClient(transport=httpx.MockTransport(handler)) as http:
        client = RecommendationClient(
            base_url="http://recommendation-service:8084",
            client=http,
        )
        with pytest.raises(exception):
            await client.get_recommendations("student-jwt", 5)
