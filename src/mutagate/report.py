"""Metrics and the run ledger. Design: `docs/design/report.md`.

The only module that reads or writes `results/` and `corpus/`.
"""

import json
from collections import Counter
from collections.abc import Collection
from dataclasses import asdict, dataclass, field
from enum import Enum
from pathlib import Path

from .gate import SCREEN_VERDICTS, Candidate, GateResult, Verdict
from .mutants import Mutant, Status, is_detected, select_targets

CORPUS_DIR = Path("corpus")
RESULTS_DIR = Path("results")
# API runs are development checks, never measured results: saved here
# (gitignored), never in `results/`.
DEV_RUNS_DIR = Path(".mutagate/runs")
API = "api"
KEPT_DIR = "kept"
# A cascade run's `setup["provider"]`. Its two providers' setups follow under
# the `first_` and `second_` prefixes (`CASCADE_PASSES`).
CASCADE = "cascade"
CASCADE_PASSES = ("first", "second")
# Runs with these providers are saved in a folder of their own, so that they never
# replace the Claude-only runs, the measured setup.
SETUP_DIRS = {"local": "local", CASCADE: "cascade", API: "api"}

# The setup keys a run's replies depend on. Runs summarized together should
# share them; the summary lists every combination it found.
REPLY_SETTINGS = ("provider", "model", "effort", "system_prompt")
# Compared too where a run's setup has them: the local model's other settings,
# and a cascade's for each of its providers. Absent from Claude-only runs, so
# their combinations stay as they were.
_MORE_REPLY_SETTINGS = ("revision", "temperature", "top_p", "max_tokens")


class RunKind(str, Enum):
    TARGETED = "TARGETED"
    CONTROL = "CONTROL"


@dataclass
class Request:
    """One request to the model in a run, and how the screen judged the
    candidate made from its reply."""

    test_class: str
    attempt: int  # 1, or 2 for the repair
    reply: str
    tokens: dict[str, int] | None  # as the provider reported them; None if it reports none
    reused: bool  # read from the saved replies instead of sent
    screen: Verdict | None = None  # the screen's rejection; None if it passed
    detail: str = ""
    provider: str = ""  # the name of the provider that answered it


@dataclass
class RunMetrics:
    """One run's outcome, for one class."""

    repo: str
    target_class: str
    kind: RunKind
    setup: dict[str, str] = field(default_factory=dict)  # versions, commits, provider settings
    mutants_total: int = 0  # the class's
    undetected_before: int = 0
    newly_detected: int = 0  # undetected mutants that kept tests killed
    ledger: list[GateResult] = field(default_factory=list)  # one entry per candidate
    requests: list[Request] = field(default_factory=list)  # every request, in order

    @property
    def score_before(self) -> float:
        """The class's mutation score from the baseline."""
        return (self.mutants_total - self.undetected_before) / self.mutants_total

    @property
    def score_after(self) -> float:
        """The class's score counting the mutants kept tests newly killed."""
        return (
            self.mutants_total - self.undetected_before + self.newly_detected
        ) / self.mutants_total

    @property
    def kept(self) -> int:
        return sum(r.kept for r in self.ledger)

    @property
    def acceptance_rate(self) -> float:
        """Kept candidates divided by all candidates."""
        if not self.ledger:
            raise ValueError("no candidates")
        return self.kept / len(self.ledger)

    @property
    def attempts_per_kept_test(self) -> float | None:
        """Generations divided by tests kept; None when nothing was kept."""
        if not self.kept:
            return None
        return sum(r.candidate.attempts for r in self.ledger) / self.kept

    @property
    def tokens(self) -> dict[str, int]:
        """Every request's tokens, summed. Requests that report none add nothing."""
        total: Counter[str] = Counter()
        for request in self.requests:
            total.update(request.tokens or {})
        return dict(total)


# --------------------------------------------------------------------------
# Derived metrics. No extra runs.
# --------------------------------------------------------------------------


def headline_scores(baseline: list[Mutant], runs: list[RunMetrics]) -> tuple[float, float]:
    """Whole-module score before and after, for runs of one kind.

    "Before" is the baseline score. "After" adds every mutant that kept tests
    newly killed across the runs. The caller passes the baseline less the
    excluded classes (`mutants.in_scope`).
    """
    if len({r.kind for r in runs}) > 1:
        raise ValueError("headline scores are for runs of one kind")
    classes = [r.target_class for r in runs]
    if len(set(classes)) != len(classes):
        raise ValueError("a class was run more than once")
    detected = sum(is_detected(m) for m in baseline)
    newly = sum(r.newly_detected for r in runs)
    return detected / len(baseline), (detected + newly) / len(baseline)


def verdict_counts(runs: list[RunMetrics]) -> dict[Verdict, int]:
    """How many candidates got each verdict. Shows what the gate filtered out."""
    return dict(Counter(r.verdict for run in runs for r in run.ledger))


def kept_after_repair(runs: list[RunMetrics]) -> int:
    """Kept tests that needed the repair attempt. Shows what the repair adds."""
    return sum(r.kept and r.candidate.attempts == 2 for run in runs for r in run.ledger)


def by_provider(runs: list[RunMetrics]) -> dict[str, dict]:
    """Candidates, kept tests, requests, and tokens per provider, in the order
    the providers first appear: a cascade's Claude usage apart from the local
    model's."""
    counts: dict[str, dict] = {}
    for run in runs:
        for r in run.ledger:
            c = counts.setdefault(r.candidate.provider, _provider_counts())
            c["candidates"] += 1
            c["kept"] += r.kept
        for q in run.requests:
            c = counts.setdefault(q.provider, _provider_counts())
            c["requests"] += 1
            c["requests_reused"] += q.reused
            c["tokens"].update(q.tokens or {})
    return {p: {**c, "tokens": dict(c["tokens"])} for p, c in counts.items()}


def _provider_counts() -> dict:
    return {"candidates": 0, "kept": 0, "requests": 0, "requests_reused": 0, "tokens": Counter()}


def by_target_status(runs: list[RunMetrics]) -> dict[Status, tuple[int, int]]:
    """Targeted candidates and kept tests per target status: SURVIVED (the tests
    run the code but check the wrong thing) apart from NO_COVERAGE."""
    counts: dict[Status, tuple[int, int]] = {}
    for run in runs:
        for r in run.ledger:
            if r.candidate.target is not None:
                status = r.candidate.target.status
                candidates, kept = counts.get(status, (0, 0))
                counts[status] = (candidates + 1, kept + r.kept)
    return counts


def newly_detected_by_status(
    baseline: list[Mutant], runs: list[RunMetrics]
) -> dict[Status, tuple[int, int]]:
    """For runs of one kind, per baseline status, SURVIVED apart from
    NO_COVERAGE: the runs' classes' undetected mutants, and how many of them
    kept tests killed. Per run, those killed total its `newly_detected`."""
    counts: dict[Status, tuple[int, int]] = {}
    for run in runs:
        newly = _newly_detected(baseline, run)
        for m in select_targets(baseline, run.target_class):
            undetected, detected = counts.get(m.status, (0, 0))
            counts[m.status] = (undetected + 1, detected + (m in newly))
    return counts


def gate_rejections(runs: list[RunMetrics]) -> dict[str, int]:
    """The gate's value: candidates rejected at the screen, and those that passed
    it but were rejected at verification. A failed verification run judged no
    test, so its candidates are counted on their own."""
    counts = verdict_counts(runs)
    return {
        "rejected_at_screen": sum(n for v, n in counts.items() if v in SCREEN_VERDICTS),
        "rejected_at_verification": (
            counts.get(Verdict.MISSED_TARGET, 0) + counts.get(Verdict.NO_NEW_KILL, 0)
        ),
        "batch_failed": counts.get(Verdict.BATCH_FAILED, 0),
    }


def redundant_kept(baseline: list[Mutant], runs: list[RunMetrics]) -> int:
    """Kept tests that killed no undetected mutant an earlier kept test in the
    same class run had not already killed. Reporting only; no verdict changes."""
    redundant = 0
    for run in runs:
        undetected = set(select_targets(baseline, run.target_class))
        killed: set[Mutant] = set()
        for r in run.ledger:
            if r.kept:
                new = {m for m in r.mutants_killed if m in undetected}
                redundant += new <= killed
                killed |= new
    return redundant


def compare(baseline: list[Mutant], runs: list[RunMetrics]) -> dict | None:
    """Targeted against control over the classes with a run of each kind, as
    saved in the summary; None when no class has both.

    Each side's after-score adds only its newly detected mutants in those
    classes, so it equals the kind's headline once every class has both runs.
    """
    by_kind = {kind: {r.target_class: r for r in runs if r.kind is kind} for kind in RunKind}
    classes = sorted(by_kind[RunKind.TARGETED].keys() & by_kind[RunKind.CONTROL].keys())
    if not classes:
        return None
    detected = sum(is_detected(m) for m in baseline)
    comparison: dict = {"classes": classes}
    newly: dict[RunKind, set[Mutant]] = {}
    for kind in RunKind:
        paired = [by_kind[kind][c] for c in classes]
        newly[kind] = {m for r in paired for m in _newly_detected(baseline, r)}
        kept = sum(r.kept for r in paired)
        attempts = sum(c.candidate.attempts for r in paired for c in r.ledger)
        comparison[kind.value.lower()] = {
            "score_after": (detected + sum(r.newly_detected for r in paired)) / len(baseline),
            "candidates": sum(len(r.ledger) for r in paired),
            "kept": kept,
            "kept_with_new_kill": kept - redundant_kept(baseline, paired),
            "attempts_per_kept_test": attempts / kept if kept else None,
        }
    targeted, control = newly[RunKind.TARGETED], newly[RunKind.CONTROL]
    comparison["newly_detected"] = {
        "targeted_only": len(targeted - control),  # what targeting adds over the control
        "control_only": len(control - targeted),
        "both": len(targeted & control),
    }
    return comparison


def _newly_detected(baseline: list[Mutant], run: RunMetrics) -> set[Mutant]:
    """The class's undetected mutants that the run's kept tests killed."""
    undetected = set(select_targets(baseline, run.target_class))
    return {m for r in run.ledger if r.kept for m in r.mutants_killed if m in undetected}


# --------------------------------------------------------------------------
# corpus/
# --------------------------------------------------------------------------


def write_baseline(
    repo: str, mutants: list[Mutant], setup: dict[str, str], root: Path = CORPUS_DIR
) -> Path:
    """Save a repository's baseline ledger, with the setup it was measured on."""
    path = root / repo / "baseline.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    ledger = {**setup, "mutants": [asdict(m) for m in mutants]}
    path.write_text(json.dumps(ledger, indent=2) + "\n", encoding="utf-8")
    return path


def read_baseline(repo: str, root: Path = CORPUS_DIR) -> list[Mutant]:
    """Load a repository's baseline ledger."""
    return [_mutant(m) for m in _read_json(root / repo / "baseline.json")["mutants"]]


def read_exclusions(repo: str, root: Path = CORPUS_DIR) -> dict[str, str]:
    """Classes excluded by the selection rule, each with its one-line reason.

    A missing file raises on purpose: a repo is reviewed before any run on it.
    """
    return dict(_read_json(root / repo / "exclusions.json"))


def read_failing_tests(repo: str, root: Path = CORPUS_DIR) -> set[str]:
    """Existing test classes left out of every PIT run: those that fail on
    unmodified code, and those that cannot run without a live service.

    A missing file raises on purpose: a repo is reviewed before any run on it.
    """
    return set(_read_json(root / repo / "failing-tests.json"))


def _read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def _mutant(m: dict) -> Mutant:
    return Mutant(
        **{
            **m,
            "indexes": tuple(m["indexes"]),
            "status": Status(m["status"]),
            "killing_tests": tuple(m["killing_tests"]),
        }
    )


# --------------------------------------------------------------------------
# results/
# --------------------------------------------------------------------------


def write_run(metrics: RunMetrics, root: Path | None = None) -> Path:
    """Save one run: its metrics, its run ledger and requests, and the source of
    every kept test.

    By default in `results/`, or an API run in `DEV_RUNS_DIR`. Replaces the
    class's earlier run of the same kind in the same folder (`SETUP_DIRS`),
    kept tests included.
    """
    provider = metrics.setup.get("provider")
    if root is None:
        root = DEV_RUNS_DIR if provider == API else RESULTS_DIR
    if provider == API and root.resolve() == RESULTS_DIR.resolve():
        raise ValueError("an API run is a development check and is never saved in results/")
    folder = _folder(root, metrics.repo, provider) / metrics.kind.value.lower()
    path = folder / f"{metrics.target_class}.json"
    if path.is_file():
        for entry in _read_json(path)["ledger"]:
            if entry["verdict"] == Verdict.KEPT.value:
                (folder / KEPT_DIR / entry["path"]).unlink(missing_ok=True)
    for r in metrics.ledger:
        if r.kept:
            kept = folder / KEPT_DIR / r.candidate.path
            kept.parent.mkdir(parents=True, exist_ok=True)
            kept.write_text(r.candidate.source, encoding="utf-8")

    run = {
        "repo": metrics.repo,
        "class": metrics.target_class,
        "kind": metrics.kind.value,
        "setup": metrics.setup,
        "score_before": metrics.score_before,
        "score_after": metrics.score_after,
        "mutants_total": metrics.mutants_total,
        "undetected_before": metrics.undetected_before,
        "newly_detected": metrics.newly_detected,
        "candidates": len(metrics.ledger),
        "kept": metrics.kept,
        "acceptance_rate": metrics.acceptance_rate if metrics.ledger else None,
        "attempts_per_kept_test": metrics.attempts_per_kept_test,
        "tokens": metrics.tokens,
        "ledger": [_result_json(r) for r in metrics.ledger],
        "requests": [asdict(q) for q in metrics.requests],
    }
    folder.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(run, indent=2) + "\n", encoding="utf-8")
    return path


def read_runs(repo: str, root: Path = RESULTS_DIR, provider: str | None = None) -> list[RunMetrics]:
    """Load every saved run for a repository, of every kind, from the folder of
    `provider`'s runs (`SETUP_DIRS`); by default, the Claude-only runs'."""
    return [
        _run(_read_json(path))
        for kind in RunKind
        for path in sorted((_folder(root, repo, provider) / kind.value.lower()).glob("*.json"))
    ]


def _folder(root: Path, repo: str, provider: str | None) -> Path:
    """Where a repository's runs with that provider, and their summary, are saved."""
    setup = SETUP_DIRS.get(provider or "")
    return root / repo / setup if setup else root / repo


def write_summary(
    repo: str,
    baseline: list[Mutant],
    runs: list[RunMetrics],
    selected: Collection[str] = (),
    root: Path = RESULTS_DIR,
    provider: str | None = None,
) -> tuple[Path, dict]:
    """Save the repository's headline scores for each run kind, and the derived
    metrics, with the comparison when a class has runs of both kinds, next to
    the runs of `provider` (`read_runs`).
    `selected` are the classes the selection rule picks; any without a run are
    listed as not run. Returns the file's path and what it holds."""
    detected = sum(is_detected(m) for m in baseline)
    summary = {
        "repo": repo,
        "mutants_total": len(baseline),
        "detected_before": detected,
    }
    for kind in RunKind:
        of_kind = [r for r in runs if r.kind is kind]
        if not of_kind:
            continue
        before, after = headline_scores(baseline, of_kind)
        candidates = sum(len(r.ledger) for r in of_kind)
        kept = sum(r.kept for r in of_kind)
        attempts = sum(r.candidate.attempts for run in of_kind for r in run.ledger)
        tokens: Counter[str] = Counter()
        for run in of_kind:
            tokens.update(run.tokens)
        stats = {
            "score_before": before,
            "score_after": after,
            "detected_after": detected + sum(r.newly_detected for r in of_kind),
            "newly_detected_by_status": {
                s.value: {"undetected": u, "newly_detected": n}
                for s, (u, n) in sorted(newly_detected_by_status(baseline, of_kind).items())
            },
            "candidates": candidates,
            "kept": kept,
            "acceptance_rate": kept / candidates if candidates else None,
            "attempts_per_kept_test": attempts / kept if kept else None,
            "kept_after_repair": kept_after_repair(of_kind),
            "redundant_kept": redundant_kept(baseline, of_kind),
            "verdicts": {v.value: n for v, n in sorted(verdict_counts(of_kind).items())},
            "gate": {
                stage: {"count": n, "share": n / candidates if candidates else None}
                for stage, n in gate_rejections(of_kind).items()
            },
            "by_target_status": {
                s.value: {"candidates": c, "kept": k}
                for s, (c, k) in sorted(by_target_status(of_kind).items())
            },
            "requests": sum(len(r.requests) for r in of_kind),
            "requests_reused": sum(q.reused for r in of_kind for q in r.requests),
            "tokens": dict(tokens),
            "settings": [dict(s) for s in sorted({_reply_settings(r.setup) for r in of_kind})],
            "classes_not_run": sorted(set(selected) - {r.target_class for r in of_kind}),
            "classes": [
                {
                    "class": r.target_class,
                    "candidates": len(r.ledger),
                    "kept": r.kept,
                    "score_before": r.score_before,
                    "score_after": r.score_after,
                }
                for r in of_kind
            ],
        }
        if kind is RunKind.CONTROL:
            del stats["by_target_status"]  # control candidates have no target
        providers = by_provider(of_kind)
        if len(providers) > 1:  # a cascade; with one provider it repeats the totals
            stats["by_provider"] = providers
        summary[kind.value.lower()] = stats
    comparison = compare(baseline, runs)
    if comparison is not None:
        summary["comparison"] = comparison
    path = _folder(root, repo, provider) / "summary.json"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    return path, summary


def _reply_settings(setup: dict[str, str]) -> tuple[tuple[str, str], ...]:
    """The run's settings that shape its replies (`REPLY_SETTINGS`), as one
    hashable combination."""
    names = REPLY_SETTINGS + _MORE_REPLY_SETTINGS
    more = (*_MORE_REPLY_SETTINGS, *(f"{p}_{n}" for p in CASCADE_PASSES for n in names))
    return tuple((k, setup.get(k, "")) for k in REPLY_SETTINGS) + tuple(
        (k, setup[k]) for k in more if k in setup
    )


def _result_json(r: GateResult) -> dict:
    c = r.candidate
    return {
        "test_class": c.test_class,
        "path": c.path.as_posix(),
        "target": asdict(c.target) if c.target else None,
        "attempts": c.attempts,
        "provider": c.provider,
        "verdict": r.verdict.value,
        "detail": r.detail,
        "mutants_killed": [asdict(m) for m in r.mutants_killed],
        "source": c.source,
    }


def _run(run: dict) -> RunMetrics:
    # Run files from before providers were recorded per candidate and per
    # request had one provider, the setup's.
    provider = run["setup"].get("provider", "")
    ledger = [
        GateResult(
            Candidate(
                e["test_class"],
                Path(e["path"]),
                e["source"],
                _mutant(e["target"]) if e["target"] else None,
                e["attempts"],
                e.get("provider", provider),
            ),
            Verdict(e["verdict"]),
            e["detail"],
            tuple(_mutant(m) for m in e["mutants_killed"]),
        )
        for e in run["ledger"]
    ]
    requests = [
        Request(
            **{"provider": provider, **q, "screen": Verdict(q["screen"]) if q["screen"] else None}
        )
        for q in run["requests"]
    ]
    return RunMetrics(
        repo=run["repo"],
        target_class=run["class"],
        kind=RunKind(run["kind"]),
        setup=run["setup"],
        mutants_total=run["mutants_total"],
        undetected_before=run["undetected_before"],
        newly_detected=run["newly_detected"],
        ledger=ledger,
        requests=requests,
    )
