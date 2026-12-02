"""The API provider, against a stand-in HTTP server on this machine: no model is called."""

import http.client
import json
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import pytest

from mutagate.providers.api import URL, ApiProvider
from mutagate.providers.base import ProviderError, load
from mutagate.providers.local import MAX_TOKENS, MODEL

ANSWER = "```java\nclass ATest {}\n```"
# As mlx_lm.server sends gpt-oss's reply: every channel, with its markers.
CONTENT = (
    "<|channel|>analysis<|message|>The mutant flips a comparison.<|end|>"
    f"<|start|>assistant<|channel|>final<|message|>{ANSWER}"
)


def completion(content=CONTENT, finish_reason="stop", model=MODEL, **changes):
    result = {
        "id": "chatcmpl-1",
        "object": "chat.completion",
        "model": model,
        "choices": [
            {
                "index": 0,
                "finish_reason": finish_reason,
                "message": {"role": "assistant", "content": content},
            }
        ],
        "usage": {
            "prompt_tokens": 120,
            "completion_tokens": 40,
            "total_tokens": 160,
            "prompt_tokens_details": {"cached_tokens": 100},
        },
    }
    return {**result, **changes}


class StandIn(BaseHTTPRequestHandler):
    def do_POST(self):
        server = self.server
        body = self.rfile.read(int(self.headers["Content-Length"]))
        server.requests.append(
            {"path": self.path, "headers": dict(self.headers), "body": json.loads(body)}
        )
        status, answer, headers = server.answer
        data = answer if isinstance(answer, bytes) else json.dumps(answer).encode()
        self.send_response(status)
        for name, value in headers.items():
            self.send_header(name, value)
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def log_message(self, *args):
        pass


@pytest.fixture
def server():
    """A stand-in chat API on 127.0.0.1. Set `server.answer` to (status, body,
    headers); every request it got is in `server.requests`."""
    httpd = ThreadingHTTPServer(("127.0.0.1", 0), StandIn)
    httpd.requests, httpd.answer = [], (200, completion(), {})
    httpd.url = f"http://127.0.0.1:{httpd.server_address[1]}/v1"
    thread = threading.Thread(target=httpd.serve_forever, daemon=True)
    thread.start()
    yield httpd
    httpd.shutdown()
    httpd.server_close()


def test_the_request_is_a_chat_completion_with_the_local_settings(server):
    ApiProvider(server.url).complete("rules and class", "the target")
    [request] = server.requests
    assert request["path"] == "/v1/chat/completions"
    assert request["headers"]["Content-Type"] == "application/json"
    assert request["body"] == {
        "model": MODEL,
        "messages": [
            {"role": "system", "content": "rules and class"},
            {"role": "user", "content": "the target"},
        ],
        "temperature": 1.0,
        "top_p": 1.0,
        "max_tokens": MAX_TOKENS,
        "chat_template_kwargs": {"reasoning_effort": "medium"},
        "stream": False,
    }


def test_no_key_is_ever_sent(server, monkeypatch):
    for variable in ("OPENAI_API_KEY", "MUTAGATE_API_KEY", "API_KEY", "ANTHROPIC_API_KEY"):
        monkeypatch.setenv(variable, "sk-secret")
    ApiProvider(server.url).complete("s", "t")
    [request] = server.requests
    headers = {k.lower(): v for k, v in request["headers"].items()}
    assert "authorization" not in headers
    assert not any("sk-secret" in v for v in headers.values())
    assert "sk-secret" not in json.dumps(request["body"])


def test_no_proxy_is_used(server, monkeypatch):
    # A proxy could send the request to another machine.
    for variable in ("HTTP_PROXY", "http_proxy", "ALL_PROXY", "all_proxy"):
        monkeypatch.setenv(variable, "http://203.0.113.9:3128")
    monkeypatch.delenv("NO_PROXY", raising=False)
    monkeypatch.delenv("no_proxy", raising=False)
    assert ApiProvider(server.url).complete("s", "t") == ANSWER
    assert len(server.requests) == 1


def test_a_redirect_is_not_followed(server):
    server.answer = (307, b"", {"Location": "http://203.0.113.9/v1/chat/completions"})
    with pytest.raises(ProviderError, match="answered 307"):
        ApiProvider(server.url).complete("s", "t")
    assert len(server.requests) == 1


def test_the_reply_is_the_final_channel_and_its_tokens_are_kept(server):
    provider = ApiProvider(server.url)
    assert provider.complete("s", "t") == ANSWER
    assert provider.last_usage == {
        "input_tokens": 120,
        "output_tokens": 40,
        "cached_input_tokens": 100,
    }


def test_tokens_without_a_cache_count(server):
    usage = {"prompt_tokens": 7, "completion_tokens": 3, "total_tokens": 10}
    server.answer = (200, completion(usage=usage), {})
    provider = ApiProvider(server.url)
    provider.complete("s", "t")
    assert provider.last_usage == {"input_tokens": 7, "output_tokens": 3}


def test_a_reply_cut_off_while_reasoning_is_empty(server):
    cut = "<|channel|>analysis<|message|>Still reasoning when the limit"
    server.answer = (200, completion(cut, finish_reason="length"), {})
    assert ApiProvider(server.url).complete("s", "t") == ""


def test_a_reply_ended_on_a_tool_call_is_empty(server):
    call = (
        "<|channel|>analysis<|message|>Run it.<|end|>"
        "<|start|>assistant<|channel|>commentary to=functions.bash<|message|>{}"
    )
    server.answer = (200, completion(call, finish_reason="tool_calls"), {})
    assert ApiProvider(server.url).complete("s", "t") == ""


def test_an_answer_without_channels_is_the_reply_and_reasoning_is_not_kept(server):
    # A server that splits the reasoning out sends the answer alone.
    answer = completion(ANSWER)
    answer["choices"][0]["message"]["reasoning"] = "The mutant flips a comparison."
    server.answer = (200, answer, {})
    assert ApiProvider(server.url).complete("s", "t") == ANSWER


def test_no_content_is_an_empty_reply(server):
    server.answer = (200, completion(None, finish_reason="length"), {})
    assert ApiProvider(server.url).complete("s", "t") == ""


@pytest.mark.parametrize(
    "answer, match",
    [
        ((200, completion(model="another-model"), {}), "expected a reply from"),
        ((200, completion(finish_reason="content_filter"), {}), "ended early"),
        ((200, completion(finish_reason=None), {}), "ended early"),
        ((200, b"not json", {}), "not a chat completion"),
        ((200, {"choices": []}, {}), "not a chat completion"),
        ((200, completion(content=["a", "list"]), {}), "not text"),
        ((500, {"error": "out of memory"}, {}), "answered 500.*out of memory"),
        ((404, b"Not Found", {}), "answered 404"),
    ],
    ids=[
        "another model",
        "filtered",
        "no finish reason",
        "not json",
        "no choice",
        "content not text",
        "server error",
        "wrong path",
    ],
)
def test_anything_but_a_whole_reply_stops_the_run(server, answer, match):
    server.answer = answer
    provider = ApiProvider(server.url)
    with pytest.raises(ProviderError, match=match):
        provider.complete("s", "t")
    assert provider.last_usage is None


def test_an_unreachable_server_stops_the_run(server):
    url = server.url
    server.shutdown()
    server.server_close()
    with pytest.raises(ProviderError, match="could not reach"):
        ApiProvider(url).complete("s", "t")


def test_a_server_too_slow_stops_the_run(monkeypatch):
    def slow(self):
        raise TimeoutError("timed out")

    monkeypatch.setattr(http.client.HTTPConnection, "connect", slow)
    with pytest.raises(ProviderError, match="did not answer within 5 seconds"):
        ApiProvider(timeout=5).complete("s", "t")


def test_a_name_that_leads_to_another_machine_sends_nothing(server, monkeypatch):
    class Remote:
        def getpeername(self):
            return ("203.0.113.9", 8080)

        def close(self):
            pass

    def connect(self):
        self.sock = Remote()

    monkeypatch.setattr(http.client.HTTPConnection, "connect", connect)
    with pytest.raises(ProviderError, match="203.0.113.9, not this machine; nothing was sent"):
        ApiProvider(server.url).complete("s", "t")
    assert server.requests == []


@pytest.mark.parametrize(
    "url",
    [
        "http://localhost:8080/v1",
        "http://127.0.0.1:8080/v1",
        "http://[::1]:8080/v1",
        "http://LOCALHOST:9000/v1/",
        "http://127.0.0.1/v1",
    ],
)
def test_an_address_on_this_machine_is_accepted(url):
    ApiProvider(url)


@pytest.mark.parametrize(
    "url",
    [
        "http://api.openai.com/v1",
        "https://localhost:8080/v1",
        "http://192.168.1.20:8080/v1",
        "http://127.0.0.2:8080/v1",
        "http://localhost.example.com/v1",
        "http://user:key@localhost:8080/v1",
        "http://localhost:8080/v1?key=sk-secret",
        "http://localhost:99999/v1",
        "localhost:8080/v1",
    ],
)
def test_an_address_not_on_this_machine_is_refused(url):
    with pytest.raises(ValueError):
        ApiProvider(url)


def test_the_settings_are_the_local_providers_without_the_address(server):
    provider = ApiProvider(server.url, model="some/model")
    assert provider.name == "api"
    assert provider.version == ""
    assert provider.settings == {
        "model": "some/model",
        "effort": "medium",
        "temperature": "1.0",
        "top_p": "1.0",
        "max_tokens": str(MAX_TOKENS),
    }
    assert ApiProvider("http://localhost:9999/v1", model="some/model").settings == provider.settings


def test_load():
    provider = load("api")
    assert isinstance(provider, ApiProvider)
    assert provider.url == URL == "http://localhost:8080/v1"
    assert provider.settings["model"] == MODEL
    given = load("api", api_url="http://127.0.0.1:9000/v1", api_model="other/model")
    assert given.url == "http://127.0.0.1:9000/v1"
    assert given.settings["model"] == "other/model"
    with pytest.raises(ValueError):
        load("api", api_url="http://example.com/v1")
