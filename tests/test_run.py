"""Whole runs of a small repo's class, with stand-ins for Maven and the model; every
step between them is real. `test_run_integration.py` makes such runs with real builds."""

import json
import re
import threading
import xml.etree.ElementTree as ET
from dataclasses import dataclass
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

import click
import pytest
from click.testing import CliRunner

from mutagate import cli, pit, report
from mutagate.gate import Verdict
from mutagate.mutants import Mutant, Status
from mutagate.providers.base import SavedReplies

CLASS = "pkg.Counter"
NAME = "pkg.CounterMutaGate{}Test".format
NO_TEST = "Sorry, I cannot write that test."
PIT_GOAL = "org.pitest:pitest-maven:mutationCoverage"

POM = """<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>demo</groupId>
  <artifactId>demo</artifactId>
  <version>1.0</version>
</project>
"""

COUNTER = """\
package pkg;

public class Counter {
    private int count;

    public void add(int n) {
        if (n < 0) {
            throw new IllegalArgumentException();
        }
        count += n;
    }

    public void reset() {
        count = 0;
    }

    public int count() {
        return count;
    }
}
"""


def mutant(line, method, status, killing_tests=()):
    return Mutant("Counter.java", CLASS, method, "()V", line, "M", (0,), "d", status, killing_tests)


# Targets on lines 7, 10, and 14, so a targeted run's requests 1, 2, and 3.
BASELINE = [
    mutant(7, "add", Status.SURVIVED),
    mutant(10, "add", Status.SURVIVED),
    mutant(14, "reset", Status.NO_COVERAGE),
    mutant(18, "count", Status.KILLED, ("pkg.CounterTest#counts",)),
]


def reply(simple, build):
    """A reply holding one test, whose comment tells FakeMaven how its build goes."""
    return (
        f"```java\npackage pkg;\n\nimport org.junit.jupiter.api.Test;\n\n"
        f"class {simple} {{\n    // build: {build}\n    @Test\n    void checks() {{}}\n}}\n```\n"
    )


class Scripted:
    """Answers request n with a test for the next build in `script[n]`; a None
    there, or none left, is a reply with no test."""

    version = "1"
    last_usage = None

    def __init__(self, script, name="scripted"):
        self.script = {n: list(builds) for n, builds in script.items()}
        self.name = name
        self.settings = {"model": name}
        self.asked = []  # each request's number, in order
        self.released = False

    def complete(self, shared, task):
        simple = re.search(r"^Class name: (\w+)$", task, re.MULTILINE).group(1)
        n = int(re.fullmatch(r"CounterMutaGate(\d+)Test", simple).group(1))
        self.asked.append(n)
        queued = self.script.get(n)
        build = queued.pop(0) if queued else None
        return NO_TEST if build is None else reply(simple, build)

    def release(self):  # as the local model frees its memory before a second pass
        self.released = True


class FakeMaven:
    """Stands in for `pit._mvn`. Each test in the copy says in a comment how its
    build goes: `does not compile`, `fails`, or `kills` and the lines of the
    mutants it kills. A PIT run reports the baseline with those kills added."""

    def __init__(self):
        self.pit_fails = False
        self.pit_args = []
        self.pit_runs = []  # the numbers of the candidates in the copy at each PIT run

    def __call__(self, workspace, args):
        builds = {}
        for path in (workspace / pit.TEST_SOURCES).rglob("*.java"):
            found = re.search(r"// build: (.+)", path.read_text())
            builds[path.stem] = found.group(1) if found else ""
        if "does not compile" in builds.values():
            return False, "[ERROR] COMPILATION ERROR :\n[ERROR] cannot find symbol"
        if args[0] == "test":
            simple = args[1].rpartition(".")[2]
            if builds[simple] == "fails":
                return False, f"[ERROR]   {simple}.checks:7 expected: <1> but was: <2>"
        if PIT_GOAL in args:
            return self._pit(workspace, args, builds)
        return True, "BUILD SUCCESS"

    def _pit(self, workspace, args, builds):
        self.pit_args.append(args)
        self.pit_runs.append(
            sorted(int(n) for n in re.findall(r"MutaGate(\d+)Test", " ".join(builds)))
        )
        if self.pit_fails:
            return False, "[ERROR] Minion exited abnormally due to MEMORY_ERROR"
        root = ET.Element("mutations")
        for m in BASELINE:
            killers = [t.split("#") for t in m.killing_tests]
            killers += [
                (f"pkg.{simple}", "checks")
                for simple, build in builds.items()
                if build.startswith("kills") and str(m.line) in build.split()[1:]
            ]
            entry = ET.SubElement(root, "mutation", status="KILLED" if killers else m.status.value)
            for tag, value in [
                ("sourceFile", m.source_file),
                ("mutatedClass", m.mutated_class),
                ("mutatedMethod", m.mutated_method),
                ("methodDescription", m.method_description),
                ("lineNumber", m.line),
                ("mutator", m.mutator),
                ("description", m.description),
                (
                    "killingTests",
                    "|".join(
                        f"{c}.[engine:junit-jupiter]/[class:{c}]/[method:{method}()]"
                        for c, method in killers
                    ),
                ),
            ]:
                ET.SubElement(entry, tag).text = str(value)
            indexes = ET.SubElement(entry, "indexes")
            for i in m.indexes:
                ET.SubElement(indexes, "index").text = str(i)
        reports = workspace / "target" / "pit-reports"
        reports.mkdir(parents=True, exist_ok=True)
        ET.ElementTree(root).write(reports / pit.REPORT_FILE)
        return True, "BUILD SUCCESS"


@dataclass
class Demo:
    repo: Path
    corpus: Path
    maven: FakeMaven

    def run(self, provider, second=None, control=False):
        def saved(p):
            return SavedReplies(p, self.repo.parent / "replies")

        run = cli.run_control if control else cli.run_targeted
        return run(
            self.repo, CLASS, saved(provider), self.corpus, saved(second) if second else None
        )


@pytest.fixture
def demo(tmp_path, monkeypatch):
    """The repo `demo` and its corpus files, with FakeMaven in place of Maven."""
    repo = tmp_path / "demo"
    for path, text in {
        "pom.xml": POM,
        "src/main/java/pkg/Counter.java": COUNTER,
        "src/test/java/pkg/CounterTest.java": "package pkg;\n\nclass CounterTest { Counter c; }\n",
    }.items():
        (repo / path).parent.mkdir(parents=True, exist_ok=True)
        (repo / path).write_text(text)
    corpus = tmp_path / "corpus"
    report.write_baseline("demo", BASELINE, {}, root=corpus)
    (corpus / "demo" / "exclusions.json").write_text("{}")
    (corpus / "demo" / "failing-tests.json").write_text('["pkg.FlakyTest"]')

    maven = FakeMaven()
    monkeypatch.setattr(pit, "_mvn", maven)
    monkeypatch.setattr(pit, "check_toolchain", lambda cwd: ("3.9.16", "21"))
    monkeypatch.setattr(pit, "describe_setup", lambda repo: {"repo_commit": "abc"})
    monkeypatch.setattr(pit, "describe_tool", lambda: {"mutagate_commit": "def"})
    return Demo(repo, corpus, maven)


def test_a_targeted_run_screens_repairs_and_verifies(demo):
    metrics = demo.run(
        Scripted({1: ["kills 7"], 2: ["does not compile", "kills 10"], 3: ["fails", "fails"]})
    )

    assert [(r.verdict, r.candidate.attempts) for r in metrics.ledger] == [
        (Verdict.KEPT, 1),
        (Verdict.KEPT, 2),
        (Verdict.FAILED_ON_UNMODIFIED_CODE, 2),
    ]
    assert [(q.test_class, q.attempt, q.screen) for q in metrics.requests] == [
        (NAME(1), 1, None),
        (NAME(2), 1, Verdict.DID_NOT_COMPILE),
        (NAME(2), 2, None),
        (NAME(3), 1, Verdict.FAILED_ON_UNMODIFIED_CODE),
        (NAME(3), 2, Verdict.FAILED_ON_UNMODIFIED_CODE),
    ]
    # One PIT run, without the test the screen rejected, scoped to the class and
    # leaving out the corpus's failing tests.
    assert demo.maven.pit_runs == [[1, 2]]
    (args,) = demo.maven.pit_args
    assert {
        "-DtargetClasses=pkg.Counter,pkg.Counter$*",
        "-DexcludedTestClasses=pkg.FlakyTest",
    } <= set(args)
    assert (metrics.mutants_total, metrics.undetected_before, metrics.newly_detected) == (4, 3, 2)


def test_a_failed_pit_run_fails_the_screened_batch(demo):
    demo.maven.pit_fails = True
    metrics = demo.run(Scripted({1: ["kills 7"], 3: ["kills 14"]}))

    assert [r.verdict for r in metrics.ledger] == [
        Verdict.BATCH_FAILED,
        Verdict.NO_USABLE_TEST,  # rejected at the screen, before PIT
        Verdict.BATCH_FAILED,
    ]
    assert metrics.ledger[0].detail.startswith("PIT run failed")
    assert "MEMORY_ERROR" in metrics.ledger[0].detail
    assert metrics.newly_detected == 0


def test_a_control_run_names_methods_and_keeps_new_kills(demo):
    provider = Scripted({1: ["kills 7"], 2: ["kills 18"]})
    metrics = demo.run(provider, control=True)

    assert [r.verdict for r in metrics.ledger] == [
        Verdict.KEPT,
        Verdict.NO_NEW_KILL,  # line 18 was detected before
        Verdict.NO_USABLE_TEST,
    ]
    assert all(r.candidate.target is None for r in metrics.ledger)
    assert provider.asked == [1, 2, 3, 3]  # one request per method, and one repair
    assert metrics.newly_detected == 1


def test_a_cascade_gives_the_second_provider_what_the_first_left(demo):
    first = Scripted({1: ["kills 7"]}, name="first")
    second = Scripted({2: ["kills 10"], 3: ["kills 14"]}, name="second")
    metrics = demo.run(first, second)

    assert [(r.candidate.provider, r.verdict) for r in metrics.ledger] == [
        ("first", Verdict.KEPT),
        ("first", Verdict.NO_USABLE_TEST),
        ("first", Verdict.NO_USABLE_TEST),
        ("second", Verdict.KEPT),
        ("second", Verdict.KEPT),
    ]
    assert first.released and not second.released
    assert second.asked == [2, 3]
    # A fresh copy for the second pass, holding the first pass's kept test.
    assert demo.maven.pit_runs == [[1], [1, 2, 3]]
    assert metrics.newly_detected == 3
    assert metrics.setup["provider"] == report.CASCADE


def test_a_test_file_already_in_the_repo_is_never_replaced(demo):
    existing = demo.repo / "src/test/java/pkg/CounterMutaGate2Test.java"
    existing.write_text("package pkg;\n\nclass CounterMutaGate2Test {}\n")
    provider = Scripted({})
    with pytest.raises(click.ClickException, match="never replaces a file"):
        demo.run(provider)
    assert provider.asked == []


def test_a_class_outside_the_selection_is_refused(demo):
    (demo.corpus / "demo" / "exclusions.json").write_text('{"pkg.Counter": "needs a database"}')
    with pytest.raises(click.ClickException, match="not one of demo's selected classes"):
        demo.run(Scripted({}))


def test_a_run_from_uncommitted_code_says_so(demo, monkeypatch, capsys):
    monkeypatch.setattr(pit, "describe_tool", lambda: {"mutagate_commit": "def-dirty"})
    metrics = demo.run(Scripted({}))
    assert "uncommitted changes" in capsys.readouterr().out
    assert metrics.setup["mutagate_commit"] == "def-dirty"


def test_an_api_run_is_saved_as_a_development_check(demo, monkeypatch):
    """`mutagate run --provider api`, through a stand-in chat API on this machine
    that answers as mlx_lm.server does, with gpt-oss's channels."""
    scripted = Scripted({1: ["kills 7"], 2: ["does not compile", "kills 10"]})

    class ChatApi(BaseHTTPRequestHandler):
        def do_POST(self):
            body = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
            system, user = (m["content"] for m in body["messages"])
            content = (
                "<|channel|>analysis<|message|>Reasoning.<|end|>"
                "<|start|>assistant<|channel|>final<|message|>" + scripted.complete(system, user)
            )
            choice = {"index": 0, "finish_reason": "stop", "message": {"content": content}}
            usage = {"prompt_tokens": 50, "completion_tokens": 20}
            data = json.dumps({"model": body["model"], "choices": [choice], "usage": usage})
            self.send_response(200)
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data.encode())

        def log_message(self, *args):
            pass

    server = ThreadingHTTPServer(("127.0.0.1", 0), ChatApi)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    monkeypatch.chdir(demo.repo.parent)  # where corpus/ is
    command = ["run", "--repo", str(demo.repo), "--target", CLASS, "--provider", "api"]
    command += ["--api-url", f"http://127.0.0.1:{server.server_address[1]}/v1"]
    try:
        first = CliRunner().invoke(cli.main, command)
        again = CliRunner().invoke(cli.main, command)
    finally:
        server.shutdown()
        server.server_close()

    assert first.exit_code == 0, first.output
    path = Path(".mutagate/runs/demo/api/targeted/pkg.Counter.json")
    assert f"Saved {path}" in first.output
    assert not Path("results").exists()
    saved = json.loads(path.read_text())
    assert saved["setup"]["provider"] == "api"
    assert [e["verdict"] for e in saved["ledger"]] == ["KEPT", "KEPT", "NO_USABLE_TEST"]
    assert [q["reply"].startswith("```java") for q in saved["requests"]] == [True] * 3 + [False] * 2
    assert all(q["tokens"] == {"input_tokens": 50, "output_tokens": 20} for q in saved["requests"])
    assert len(list(path.parent.glob("kept/**/*.java"))) == 2
    # Run again, every reply is reused from the saved replies: nothing is sent.
    assert again.exit_code == 0, again.output
    assert len(scripted.asked) == 5
    assert "Requests: 0 sent, 5 reused" in again.output
