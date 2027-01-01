import inspect
import json
import logging
from dataclasses import dataclass
from typing import AsyncIterator, Protocol

import httpx
from llama_index.core.llms import ChatMessage, MessageRole
from llama_index.llms.ollama import Ollama

from .config import Settings

logger = logging.getLogger(__name__)


@dataclass(frozen=True)
class LLMMessage:
    role: str
    content: str


class ChatLLM(Protocol):
    def astream(self, messages: list[LLMMessage]) -> AsyncIterator[str]: ...


class OllamaChatLLM:
    """LLM Ollama via l'intégration LlamaIndex, avec sortie en streaming."""

    def __init__(
        self,
        base_url: str,
        model: str,
        request_timeout: float = 120.0,
        num_ctx: int = 8192,
    ) -> None:
        self._llm = Ollama(
            model=model,
            base_url=base_url,
            request_timeout=request_timeout,
            context_window=num_ctx,
            temperature=0.1,
        )

    async def astream(self, messages: list[LLMMessage]) -> AsyncIterator[str]:
        chat_messages = [
            ChatMessage(role=MessageRole(message.role), content=message.content)
            for message in messages
        ]
        stream = self._llm.astream_chat(chat_messages)
        if inspect.isawaitable(stream):
            stream = await stream
        async for chunk in stream:
            delta = getattr(chunk, "delta", None)
            if delta:
                yield delta


class OpenRouterChatLLM:
    """Client de chat OpenRouter compatible Chat Completions, en SSE."""

    def __init__(
        self,
        api_key: str,
        model: str,
        base_url: str = "https://openrouter.ai/api/v1",
        request_timeout: float = 120.0,
    ) -> None:
        if not api_key.strip():
            raise ValueError(
                "OPENROUTER_API_KEY est obligatoire avec LLM_PROVIDER=openrouter."
            )
        self._api_key = api_key.strip()
        self._model = model
        self._url = f"{base_url.rstrip('/')}/chat/completions"
        self._request_timeout = request_timeout

    async def astream(self, messages: list[LLMMessage]) -> AsyncIterator[str]:
        headers = {
            "Authorization": f"Bearer {self._api_key}",
            "Content-Type": "application/json",
            "Accept": "text/event-stream",
            "X-Title": "Masari Coach IA",
        }
        payload = {
            "model": self._model,
            "messages": [
                {"role": message.role, "content": message.content}
                for message in messages
            ],
            "stream": True,
            "temperature": 0.1,
        }
        timeout = httpx.Timeout(self._request_timeout)
        async with httpx.AsyncClient(timeout=timeout) as client:
            async with client.stream(
                "POST", self._url, headers=headers, json=payload
            ) as response:
                response.raise_for_status()
                async for line in response.aiter_lines():
                    if not line.startswith("data:"):
                        continue
                    data = line[5:].strip()
                    if data == "[DONE]":
                        break
                    try:
                        event = json.loads(data)
                    except json.JSONDecodeError:
                        logger.warning("Événement SSE OpenRouter non JSON ignoré")
                        continue
                    if not isinstance(event, dict):
                        continue
                    if event.get("error"):
                        raise RuntimeError(
                            "OpenRouter a signalé une erreur de génération."
                        )
                    choices = event.get("choices")
                    if (
                        not isinstance(choices, list)
                        or not choices
                        or not isinstance(choices[0], dict)
                    ):
                        continue
                    delta = choices[0].get("delta", {})
                    content = delta.get("content") if isinstance(delta, dict) else None
                    if isinstance(content, str) and content:
                        yield content


def build_chat_llm(settings: Settings) -> ChatLLM:
    """Construit le provider de génération configuré pour le service."""
    if settings.llm_provider == "openrouter":
        if not settings.openrouter_api_key:
            raise ValueError(
                "OPENROUTER_API_KEY doit être défini avec LLM_PROVIDER=openrouter."
            )
        return OpenRouterChatLLM(
            api_key=settings.openrouter_api_key,
            model=settings.openrouter_model,
            base_url=settings.openrouter_base_url,
            request_timeout=settings.ollama_request_timeout,
        )
    return OllamaChatLLM(
        base_url=settings.ollama_base_url,
        model=settings.ollama_llm_model,
        request_timeout=settings.ollama_request_timeout,
        num_ctx=settings.ollama_num_ctx,
    )
