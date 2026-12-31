import logging
from dataclasses import dataclass
from typing import Any, Protocol

import httpx

logger = logging.getLogger(__name__)


class QuestionnaireAbsentError(LookupError):
    """Aucun questionnaire enregistré pour l'utilisateur."""


class RecommendationAccessError(PermissionError):
    """Le compte n'a pas accès aux recommandations personnalisées."""


class RecommendationUnavailableError(RuntimeError):
    """Le service de recommandation est indisponible ou a renvoyé une erreur."""


@dataclass(frozen=True)
class RecommendationResult:
    items: list[dict[str, Any]]
    profil_utilise: bool = False
    total: int = 0


class RecommendationProvider(Protocol):
    async def get_recommendations(
        self, token: str, limit: int
    ) -> RecommendationResult: ...


class RecommendationClient:
    """Client HTTP du recommendation-service, authentifié par le JWT de l'utilisateur."""

    def __init__(
        self,
        base_url: str,
        request_timeout: float = 8.0,
        client: httpx.AsyncClient | None = None,
    ) -> None:
        self._base_url = base_url.rstrip("/")
        self._request_timeout = request_timeout
        self._client = client

    async def get_recommendations(
        self, token: str, limit: int
    ) -> RecommendationResult:
        url = f"{self._base_url}/recommendation/recommandations"
        params = {"page": 0, "size": max(1, min(limit, 50))}
        headers = {"Authorization": f"Bearer {token}"}
        try:
            if self._client is not None:
                response = await self._client.get(url, params=params, headers=headers)
            else:
                async with httpx.AsyncClient(timeout=self._request_timeout) as client:
                    response = await client.get(url, params=params, headers=headers)
        except httpx.HTTPError as exc:
            logger.warning("Service de recommandation injoignable : %s", exc)
            raise RecommendationUnavailableError() from exc

        if response.status_code == 404:
            raise QuestionnaireAbsentError()
        if response.status_code in (401, 403):
            raise RecommendationAccessError()
        if response.status_code >= 400:
            logger.warning(
                "Le service de recommandation a répondu %s", response.status_code
            )
            raise RecommendationUnavailableError()

        try:
            data = response.json()
        except ValueError as exc:
            raise RecommendationUnavailableError() from exc
        items = data.get("items") if isinstance(data, dict) else None
        if not isinstance(items, list):
            raise RecommendationUnavailableError()
        total = data.get("total")
        return RecommendationResult(
            items=[item for item in items if isinstance(item, dict)],
            profil_utilise=bool(data.get("profilUtilise")),
            total=total if isinstance(total, int) else len(items),
        )
