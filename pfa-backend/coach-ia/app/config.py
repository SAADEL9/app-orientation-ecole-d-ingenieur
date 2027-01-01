from functools import lru_cache
from typing import Literal

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Configuration du service, surchargeable par variables d'environnement."""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    # Ollama (LLM + embeddings BGE-M3)
    ollama_base_url: str = "http://localhost:11434"
    ollama_llm_model: str = "gemma3:4b"
    ollama_embed_model: str = "bge-m3"
    ollama_num_ctx: int = Field(default=8192, ge=512)
    ollama_request_timeout: float = 120.0

    # Provider de génération. Les embeddings restent servis par Ollama.
    llm_provider: Literal["ollama", "openrouter"] = "ollama"
    openrouter_api_key: str | None = None
    openrouter_model: str = "openrouter/auto"
    openrouter_base_url: str = "https://openrouter.ai/api/v1"

    # Qdrant
    qdrant_url: str = "http://localhost:6333"
    qdrant_api_key: str | None = None
    qdrant_collection: str = "coach_passages"
    qdrant_documents_collection: str = "coach_documents"

    # Vérification JWT (RS256 uniquement, JWKS de l'auth-service)
    auth_jwks_uri: str = "http://localhost:8081/.well-known/jwks.json"
    auth_issuer: str = "orientation-auth"
    auth_roles_claim: str = "roles"

    # RAG
    # Seuil calibré avec eval/calibrate.py sur le jeu d'évaluation français.
    rag_min_score: float = Field(default=0.5891, ge=0.0, le=1.0)
    rag_top_k: int = Field(default=5, ge=1, le=20)
    rag_chunk_size: int = Field(default=800, ge=100)
    rag_chunk_overlap: int = Field(default=100, ge=0)
    followup_user_turns: int = Field(default=2, ge=0, le=5)

    # Recommandations personnalisées (recommendation-service)
    recommendation_service_url: str = "http://localhost:8084"
    recommendation_timeout: float = Field(default=8.0, gt=0)
    recommendation_top_n: int = Field(default=3, ge=1, le=10)

    # Limites d'entrée
    max_history_messages: int = Field(default=6, ge=0, le=20)
    max_history_chars: int = Field(default=4000, ge=0)
    max_question_chars: int = Field(default=2000, ge=1, le=8000)
    max_upload_bytes: int = Field(default=10_000_000, ge=1)


@lru_cache
def get_settings() -> Settings:
    return Settings()
