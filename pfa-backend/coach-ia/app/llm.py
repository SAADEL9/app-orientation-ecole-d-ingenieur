import inspect
from dataclasses import dataclass
from typing import AsyncIterator, Protocol

from llama_index.core.llms import ChatMessage, MessageRole
from llama_index.llms.ollama import Ollama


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
