"""A real model server answers through the API provider. Needs a server on this
machine at the provider's default address, such as `mlx_lm.server` serving the
local model (`docs/design/providers.md`). Opt in with MUTAGATE_API_SERVER=1."""

import pytest

from mutagate.providers.api import ApiProvider

pytestmark = pytest.mark.api_server


def test_the_server_answers_with_its_final_channel_only():
    provider = ApiProvider()
    reply = provider.complete(
        "Answer with one Java code block and nothing else.",
        "Write a Java method `int twice(int x)` that returns twice its argument.",
    )
    assert "```" in reply and "twice" in reply
    assert "<|" not in reply  # no channel or end markers
    assert provider.last_usage["input_tokens"] > 0
    assert 0 < provider.last_usage["output_tokens"] <= int(provider.settings["max_tokens"])
