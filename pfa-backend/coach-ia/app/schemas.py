from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, field_validator

# Plafonds absolus de validation Pydantic ; les limites configurables
# (Settings.max_history_messages, max_history_chars, max_question_chars)
# sont contrôlées par le service et renvoient 422 si dépassées.
HARD_MAX_HISTORY_MESSAGES = 20
HARD_MAX_HISTORY_CHARS = 20_000
HARD_MAX_MESSAGE_CHARS = 4000
HARD_MAX_QUESTION_CHARS = 8000


class ChatFilters(BaseModel):
    model_config = ConfigDict(extra="forbid")

    school: str | None = Field(default=None, max_length=200)
    program: str | None = Field(default=None, max_length=200)
    level: str | None = Field(default=None, max_length=100)

    @field_validator("school", "program", "level")
    @classmethod
    def empty_to_none(cls, value: str | None) -> str | None:
        if value is None:
            return None
        value = value.strip()
        return value or None


class ChatHistoryMessage(BaseModel):
    model_config = ConfigDict(extra="forbid")

    role: Literal["user", "assistant"]
    content: str = Field(min_length=1, max_length=HARD_MAX_MESSAGE_CHARS)

    @field_validator("content")
    @classmethod
    def content_not_blank(cls, value: str) -> str:
        if not value.strip():
            raise ValueError("Le contenu du message ne peut pas être vide")
        return value


class ChatRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    question: str = Field(min_length=1, max_length=HARD_MAX_QUESTION_CHARS)
    filters: ChatFilters | None = None
    history: list[ChatHistoryMessage] = Field(
        default_factory=list, max_length=HARD_MAX_HISTORY_MESSAGES
    )

    @field_validator("question")
    @classmethod
    def question_not_blank(cls, value: str) -> str:
        if not value.strip():
            raise ValueError("La question ne peut pas être vide")
        return value


class DocumentInfo(BaseModel):
    doc_id: str
    title: str
    source: str
    version: str
    indexed_at: str
    school: str | None = None
    program: str | None = None
    level: str | None = None
    chunks: int


class ImportResponse(DocumentInfo):
    created: bool


class ReindexResponse(DocumentInfo):
    replaced: bool


class SourceInfo(BaseModel):
    doc_id: str
    title: str
    source: str
    version: str
    indexed_at: str
    school: str | None = None
    program: str | None = None
    level: str | None = None
    score: float
