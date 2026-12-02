"""API provider: a model behind an OpenAI-compatible chat API on this machine. Design: `docs/design/providers.md`.

MutaGate refuses API keys, so this provider reads no key variable, sends no
Authorization header, and talks only to a server on this machine.
"""

import http.client
import ipaddress
import json
from urllib.parse import urlsplit

from .base import ProviderError
from .local import _CHANNEL, EFFORT, MAX_TOKENS, MODEL, TEMPERATURE, TOP_P
from .local import _answer as _final_channel

URL = "http://localhost:8080/v1"  # mlx_lm.server's default address
# A remote address with no key could still be a paid service.
LOCAL_HOSTS = frozenset({"localhost", "127.0.0.1", "::1"})

# How long one request may take before the run stops.
TIMEOUT_SECONDS = 600

# Why a reply may end: its answer is done, it reached `max_tokens` (the screen
# judges what it holds), or it ended on a tool call (it holds no answer).
_FINISHED = frozenset({"stop", "length", "tool_calls"})


class ApiProvider:
    name = "api"
    version = ""  # the API reports none

    def __init__(self, url: str = URL, model: str = MODEL, timeout: float = TIMEOUT_SECONDS):
        """Raises ValueError, before any request, for an address not on this machine."""
        parts = urlsplit(url)
        try:
            port = parts.port
        except ValueError as e:
            raise ValueError(f"{url}: {e}") from e
        # A username or password in the address would be a credential.
        if (
            parts.scheme != "http"
            or parts.hostname not in LOCAL_HOSTS
            or parts.username is not None
            or parts.password is not None
            or parts.query
            or parts.fragment
        ):
            raise ValueError(
                f"{url}: the API must be a server on this machine, such as {URL}; "
                f"its host must be {', '.join(sorted(LOCAL_HOSTS))}"
            )
        self.url = url
        self.timeout = timeout
        self._host, self._port = parts.hostname, port
        self._path = parts.path.rstrip("/") + "/chat/completions"
        # The local provider's settings, so an API run uses the same model and
        # settings. Not the address: it does not shape the reply, and a new
        # port must not resend every saved request.
        self.settings = {
            "model": model,
            "effort": EFFORT,
            "temperature": str(TEMPERATURE),
            "top_p": str(TOP_P),
            "max_tokens": str(MAX_TOKENS),
        }
        self.last_usage: dict[str, int] | None = None

    def complete(self, shared: str, task: str) -> str:
        """One chat completion; the reply text. Raises ProviderError on any failure.

        `shared` is the system message, so a server's own prefix cache can reuse
        it across a class's requests; `task` is the user message.
        """
        body = {
            "model": self.settings["model"],
            "messages": [
                {"role": "system", "content": shared},
                {"role": "user", "content": task},
            ],
            # Always sent: mlx_lm.server's defaults are temperature 0 and 512 tokens.
            "temperature": TEMPERATURE,
            "top_p": TOP_P,
            "max_tokens": MAX_TOKENS,
            # mlx_lm.server reads the effort only from here, not from a top-level
            # `reasoning_effort`.
            "chat_template_kwargs": {"reasoning_effort": self.settings["effort"]},
            "stream": False,
        }
        status, data = self._post(json.dumps(body).encode("utf-8"))
        text = data.decode("utf-8", errors="replace")
        if status != 200:
            raise ProviderError(f"the model server at {self.url} answered {status}: {text[-2000:]}")
        try:
            result = json.loads(text)
            choice = result["choices"][0]
            content = choice["message"].get("content") or ""
            finish, model = choice.get("finish_reason"), result.get("model")
            usage = result.get("usage")
        except (ValueError, LookupError, TypeError, AttributeError) as e:
            raise ProviderError(
                f"the model server's answer is not a chat completion: {text[-2000:]}"
            ) from e
        if not isinstance(content, str):
            raise ProviderError(f"the model server's answer is not text: {content!r}")
        if model != self.settings["model"]:
            raise ProviderError(
                f"expected a reply from {self.settings['model']}; the server answered as {model!r}"
            )
        if finish not in _FINISHED:
            raise ProviderError(f"the reply ended early: {finish!r}")
        self.last_usage = _tokens(usage)
        return _answer(content)

    def _post(self, body: bytes) -> tuple[int, bytes]:
        """POST the request; the status and the body of the answer.

        http.client, not urllib: it reads no proxy variable and follows no
        redirect, either of which could send the request to another machine.
        """
        connection = http.client.HTTPConnection(self._host, self._port, timeout=self.timeout)
        try:
            connection.connect()
            # `localhost` is a name, so check where it led before sending anything.
            peer = connection.sock.getpeername()[0]
            if not _loopback(peer):
                raise ProviderError(f"{self.url} led to {peer}, not this machine; nothing was sent")
            connection.request("POST", self._path, body, {"Content-Type": "application/json"})
            response = connection.getresponse()
            return response.status, response.read()
        except TimeoutError as e:
            raise ProviderError(
                f"the model server at {self.url} did not answer within {self.timeout} seconds"
            ) from e
        except (OSError, http.client.HTTPException) as e:
            raise ProviderError(f"could not reach the model server at {self.url}: {e}") from e
        finally:
            connection.close()


def _loopback(address: str) -> bool:
    try:
        return ipaddress.ip_address(address.partition("%")[0]).is_loopback
    except ValueError:
        return False


def _answer(content: str) -> str:
    """The answer in a reply.

    A server that passes gpt-oss's channels through, as mlx_lm.server does,
    sends its reasoning too: only the final channel is the answer, and a reply
    with channels but no answer is empty. A server that splits the reasoning
    out sends the answer alone.
    """
    return _final_channel(content) if _CHANNEL in content else content


def _tokens(usage) -> dict[str, int] | None:
    """The request's tokens: the prompt, template included, and the reply,
    reasoning included; and, when the server reports it, the part of the prompt
    read from its prefix cache, which `input_tokens` already counts."""
    if not isinstance(usage, dict):
        return None
    tokens = {
        "input_tokens": usage.get("prompt_tokens", 0),
        "output_tokens": usage.get("completion_tokens", 0),
    }
    cached = (usage.get("prompt_tokens_details") or {}).get("cached_tokens")
    if cached is not None:
        tokens["cached_input_tokens"] = cached
    return tokens
