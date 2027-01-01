from dataclasses import dataclass
from typing import Any, Callable

import jwt
from fastapi import Depends, HTTPException, Request, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from jwt import PyJWKClient
from jwt.exceptions import PyJWTError, PyJWKClientError


class AuthError(Exception):
    def __init__(self, status_code: int, detail: str) -> None:
        super().__init__(detail)
        self.status_code = status_code
        self.detail = detail


@dataclass(frozen=True)
class Principal:
    subject: str
    roles: tuple[str, ...] = ()
    email: str | None = None


class JwtVerifier:
    """Vérifie des JWT RS256 émis par l'auth-service (JWKS configurable)."""

    ALGORITHM = "RS256"

    def __init__(
        self,
        jwks_uri: str,
        issuer: str,
        roles_claim: str = "roles",
        key_loader: Callable[[str], Any] | None = None,
    ) -> None:
        self._issuer = issuer
        self._roles_claim = roles_claim
        self._jwks_client = (
            None
            if key_loader is not None
            else PyJWKClient(jwks_uri, cache_keys=True, lifespan=300)
        )
        self._key_loader = key_loader

    def _load_public_key(self, token: str) -> Any:
        if self._key_loader is not None:
            return self._key_loader(token)
        assert self._jwks_client is not None
        return self._jwks_client.get_signing_key_from_jwt(token).key

    def verify(self, token: str) -> Principal:
        try:
            public_key = self._load_public_key(token)
            payload = jwt.decode(
                token,
                public_key,
                algorithms=[self.ALGORITHM],
                issuer=self._issuer,
                options={"require": ["exp", "iss", "sub"]},
            )
        except (PyJWTError, PyJWKClientError, OSError, ValueError) as exc:
            raise AuthError(
                status.HTTP_401_UNAUTHORIZED, "Jeton invalide ou expiré."
            ) from exc

        roles_raw = payload.get(self._roles_claim, [])
        if isinstance(roles_raw, str):
            roles = (roles_raw,)
        elif isinstance(roles_raw, list):
            roles = tuple(role for role in roles_raw if isinstance(role, str))
        else:
            roles = ()

        return Principal(
            subject=str(payload["sub"]),
            roles=roles,
            email=payload.get("email") if isinstance(payload.get("email"), str) else None,
        )


bearer_scheme = HTTPBearer(auto_error=False)


def get_verifier(request: Request) -> JwtVerifier:
    return request.app.state.verifier


async def get_current_principal(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
    verifier: JwtVerifier = Depends(get_verifier),
) -> Principal:
    if credentials is None or credentials.scheme.lower() != "bearer":
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authentification requise.",
            headers={"WWW-Authenticate": "Bearer"},
        )
    try:
        return verifier.verify(credentials.credentials)
    except AuthError as exc:
        raise HTTPException(
            status_code=exc.status_code,
            detail=exc.detail,
            headers={"WWW-Authenticate": "Bearer"},
        ) from exc


async def require_admin(
    principal: Principal = Depends(get_current_principal),
) -> Principal:
    if "ADMIN" not in {role.upper() for role in principal.roles}:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Rôle administrateur requis.",
        )
    return principal
