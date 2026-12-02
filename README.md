# MutaGate

Mutation-gated test generation for Java test suites.

Mutation testing finds places where code could be broken without any test
failing. A language model writes a test aimed at that specific gap. The test
is kept only if it provably catches the break.

On four Java repositories built with AI tools, the kept tests raised the
mutation score, the share of small planted defects that the tests catch, from
60.4% to 96.5% and from 39.9% to 96.7%, and, on two Spring Boot APIs, from
16.3% to 100% and from 30.0% to 99.2% of the classes in scope
([Results](#results)).

## Why

Line coverage says a test executed a line, not that it would notice if the
line were wrong. Mutation testing measures the real thing: introduce a small
defect, called a mutant, and see whether any test fails. A test that fails
kills the mutant. A mutant no test kills is a measured gap.

[PIT](https://pitest.org), an open-source mutation-testing tool for Java,
finds those gaps but cannot fill them. MutaGate closes the loop.

## The gate

A generated test is kept only if it:

1. compiles,
2. passes against the unmodified code, every time it runs, and
3. kills the specific mutant it was written for.

A test that fails check 1 or 2 gets one repair: the model sees what went
wrong and tries once more. A test that still fails, or that misses its
mutant, is discarded. A program makes that call, not a person.

## Example

One of PIT's mutants in tarballfs changes the last line of
`SingleMemberArchivePaths.pathExists`:

```diff
- return entryName.indexOf('/') < 0;
+ return entryName.indexOf('/') <= 0;
```

With the change, an entry name that starts with a slash, such as `/name`,
counts as existing. The existing tests run this line, but none fails on the
change. The model's first try passed the gate:

```java
@Test
void pathExistsHandlesSlashPositions() {
  assertTrue(SingleMemberArchivePaths.pathExists("name"));
  assertFalse(SingleMemberArchivePaths.pathExists("/name"));
  assertFalse(SingleMemberArchivePaths.pathExists("dir/name"));
}
```

On the mutant, the second assertion fails, so the test kills it
([full file](results/tarballfs/targeted/kept/src/test/java/io/github/iachimoe/tarballfs/SingleMemberArchivePathsMutaGate1Test.java)).

## Status

Targeted runs work end to end: MutaGate finds the mutants a class's tests
miss, asks a model for one test per mutant, and keeps only the tests that
kill their own mutant. An untargeted control run, with one request per
method and no mutant named, measures what targeting adds.

## Results

Every selected class of four repositories,
[codegen](https://github.com/describeadmin/codegen) at `7697931`,
[tarballfs](https://github.com/iachimoe/tarballfs) at `9d0d8eb`,
[hospital-management](https://github.com/infinteco/hospital-management) at
`98de1b3`, and
[medical-event-tracker](https://github.com/ciaranmckenna/medical-event-tracker)
at `16a04e0`, with Claude Sonnet 5.5 at medium effort through Claude Code.

All four were built with AI tools and have thin test suites, the case
MutaGate focuses on: tarballfs's README says it was entirely generated with
Cursor, 23 of codegen's 28 commits and all 13 of hospital-management's have an
AI co-author, medical-event-tracker has kept a CLAUDE.md, Claude Code's
instructions file, since its 11th of 81 commits, and most classes in each have
no test class of their own. How they were chosen is in [`corpus/`](corpus/).

| Repository | Run | Mutation score, whole module | Tests kept | Kept tests that added a new kill | Attempts per kept test |
|---|---|---|---|---|---|
| codegen | Targeted | 60.4% → 96.5% (139 → 222 of 230 mutants) | 80 of 91 generated (88%) | 53 | 1.25 |
| codegen | Control | 60.4% → 83.9% (139 → 193) | 17 of 27 (63%) | 12 | 1.59 |
| tarballfs | Targeted | 39.9% → 96.7% (288 → 698 of 722 mutants) | 407 of 434 generated (94%) | 189 | 1.14 |
| tarballfs | Control | 39.9% → 92.7% (288 → 669) | 190 of 243 (78%) | 117 | 1.35 |
| hospital-management | Targeted | 16.3% → 100.0% (17 → 104 of 104 mutants in scope) | 86 of 87 generated (99%) | 73 | 1.03 |
| hospital-management | Control | 16.3% → 88.5% (17 → 92) | 62 of 64 (97%) | 46 | 1.08 |
| medical-event-tracker | Targeted | 30.0% → 99.2% (307 → 1,016 of 1,024 mutants in scope) | 709 of 717 generated (99%) | 373 | 1.02 |
| medical-event-tracker | Control | 30.0% → 93.9% (307 → 962) | 264 of 315 (84%) | 184 | 1.21 |

The control asks for a test of one of the class's methods in place of a
mutant: one request per method, longest first, and never more requests than
the class has targets. Compare mutants killed, not tests kept: a kept test
adds a new kill only if it kills a mutant no earlier kept test in its class
had killed.

On codegen, every mutant the control's tests killed, a targeted test killed
too; targeting killed 29 more. A first control run named methods again until
it matched the targeted run's 91 requests; it killed the same 54 mutants, so
its 64 repeated requests added nothing but cost.

On tarballfs the gap is narrower; why is not yet known. Targeting killed 31
mutants the control missed. The control killed 2 that targeting missed: with
the targeted tests, both of those mutants timed out, and PIT names no test for
a timeout, so the gate credited none.

hospital-management is a Spring Boot REST API. Two of its classes need a
running Spring application to test, and four are written by a code generator
during the build, with no source for the model to see. These six are left
out, and so are their mutants from its score, as PIT leaves out a class it is
told to skip; counting them, the targeted run reaches 68.0%. Its one
integration test needs a MySQL database in Docker, so it is left out of every
run, and the scores measure its unit tests. No kept test needed Spring or a
database: they call the classes directly, with Mockito standing in for the
repositories. As on codegen, the control killed nothing targeting missed;
targeting killed 12 more, 8 of them in two services with far more mutants
than methods.

medical-event-tracker is a second, larger Spring Boot API: 717 targets in 43
classes. Two classes that need a running Spring application are left out, and
their 10 mutants with them; counting those, the targeted run reaches 98.3%.
Again no kept test needed Spring or a database, and the control killed nothing
targeting missed; targeting killed 54 more, 38 of them in the service classes.
Of the 8 targets the targeted run missed, 6 are mutants no test can catch,
such as a removed call that set a field to the value it already had, and 2
shift a timestamp by microseconds. The two runs sent 1,044 requests, more than
one 5-hour window of a Pro plan allows; each stopped once at the limit and was
resumed.

Each request sends what every request about the class shares (the rules, the
class, its collaborators, its tests) as the system prompt, so later requests
read it from Claude's prompt cache. On codegen, against a first run without
caching, which kept the same 80 of 91 and reached 96.1%, input written to the
cache fell 71%, from 1,040,192 to 300,605 tokens, with 762,851 read from it
instead. On tarballfs, every request after a class's first read that system
prompt from the cache; the targeted run read 2,404,864 input tokens from it
and wrote 600,813.

### Do the gaps stay closed?

This check is not part of MutaGate's workflow. It was run once per repository
to test the targeted results above. The gate checks each class's kept tests in
a PIT run of that class alone. Here PIT was rerun on each whole repository
with every kept test of its targeted run added at once. As above, the two
Spring Boot repositories count only the classes in scope.

| | codegen | tarballfs | hospital-management | medical-event-tracker |
|---|---|---|---|---|
| Kept tests that still kill their own mutant | 80 of 80 | 407 of 407 | 86 of 86 | 709 of 709 |
| Mutants caught before, missed with the kept tests | 0 | 0 | 0 | 0 |
| Mutation score with the kept tests | 97.4% | 97.5% | 100.0% | 99.2% |

On codegen and tarballfs the scores are a little above the Results table's.
PIT counts a mutant that times out or runs out of memory as caught, but the
gate credits only a kill by a named test (see [Limits](#limits)): 2 such
mutants on codegen and 5 on tarballfs. On tarballfs, a kept test also killed
one mutant in another class, which a run of one class cannot see. On the two
Spring Boot repositories, the scores match the Results table's exactly.

The same tests were also run against other versions of each defect. MutaGate
uses PIT's default mutators. PIT's larger STRONGER set forces a condition
always true or always false, where the default set reverses it, and its ALL
set uses every mutator PIT has. Of the mutants these sets add that the
original tests missed, the share the kept tests caught:

| Mutator set | Lines | codegen | tarballfs | hospital-management | medical-event-tracker |
|---|---|---|---|---|---|
| STRONGER | Lines a kept test was aimed at | 88% (74 of 84) | 92% (302 of 330) | 91% (20 of 22) | 93% (396 of 425) |
| STRONGER | All lines | 69% (81 of 118) | 72% (333 of 461) | 81% (26 of 32) | 90% (418 of 465) |
| ALL | Lines a kept test was aimed at | 84% (149 of 177) | 93% (613 of 657) | 95% (123 of 130) | 95% (1,050 of 1,110) |
| ALL | All lines | 49% (360 of 729) | 67% (904 of 1,356) | 82% (298 of 365) | 85% (1,683 of 1,989) |

A test written for one mutant also catches most other versions of that defect
on its line. Some of the mutants still missed may change nothing a test can
observe; that was not checked.

### The local model and the cascade

MutaGate can also run gpt-oss-20b, OpenAI's open-weight model, on your own
machine, using none of your Claude plan. It was chosen on size and fit, not on
a comparison of quality. Of 11 open-weight builds shortlisted for a 24 GB Mac,
it was the only mixture-of-experts model that left room beside the builds; a
mixture of experts uses only part of the model for each token, so it answers
faster than a dense model of the same size. The others were too big, too tight
a fit, or smaller dense models.

With the cascade, the local model writes a test for every missed mutant first,
and Claude gets only the mutants its kept tests left undetected. On codegen,
with the same Claude setup as above:

| Run | Setup | Mutation score, whole module | Claude requests |
|---|---|---|---|
| Targeted | Claude alone | 60.4% → 96.5% | 100 |
| Targeted | Local model alone | 60.4% → 87.4% | 0 |
| Targeted | Cascade | 60.4% → 97.0% | 38 |
| Control | Claude alone | 60.4% → 83.9% | 27 |
| Control | Local model alone | 60.4% → 69.1% | 0 |
| Control | Cascade | 60.4% → 74.3% | 15 |

"Local model alone" is the cascade's first pass: the local model's kept tests,
before Claude's turn. The targeted cascade caught as many mutants as Claude
alone with 62% fewer Claude requests. The work moved to the local model: 128
requests, and nearly twice as many attempts per kept test. The control cascade
caught fewer than Claude alone. A control test is kept for any one new kill,
so a weak local test keeps its request from Claude; a targeted test must kill
its own mutant, so a kept local test closes the same gap a Claude test would.

Measured on Java 21, Maven 3.9.16, and PIT 1.30.0. Every run's details,
including each model reply and every kept test, are in [`results/`](results/).

## Limits

- Each result is from one run. Model replies vary, so another run can give
  different numbers; how much they vary is not measured.
- Some mutants change nothing a test can observe, so no test can kill them.
  They still count as missed.
- The gate keeps only tests that catch something. Whether a test is readable
  and worth keeping is left to whoever merges it.
- A kept test must pass on the code as it is, so where that code is wrong,
  the test can lock the wrong behavior in.
- A class's candidate tests are checked together, in one PIT run. If that run
  fails, all of them are rejected, good ones included. A mutant that times out
  earns no credit, since PIT names no test for a timeout.

## Running it

### Requirements

- Python 3.12 or newer.
- JDK 21 and Maven, with Maven running on JDK 21: `mvn -v` must report
  `Java version: 21`. MutaGate stops otherwise; point `JAVA_HOME` at a JDK 21.
- git.
- For model calls: [Claude Code](https://claude.com/claude-code), logged in
  with a Claude subscription. An API key is refused for now. If `claude` is
  not on your PATH, set `MUTAGATE_CLAUDE` to its path.

PIT needs no install: Maven downloads it on first use. MutaGate works on a
temporary copy of the target repository and never modifies the original.
Developed and measured on macOS; other systems are untested.

### Install

```sh
git clone https://github.com/kamil-urbanowski/mutagate.git
cd mutagate
python3 -m venv .venv
source .venv/bin/activate
pip install -e ".[dev]"
```

Run every command from this folder: MutaGate reads and writes `corpus/`,
`results/`, and `.mutagate/` here.

### See the committed results

```sh
mutagate summarize codegen
mutagate summarize tarballfs
mutagate summarize hospital-management
mutagate summarize medical-event-tracker
mutagate summarize codegen --provider cascade
```

Needs only the install. Each recomputes its repository's rows of the Results
tables above from the committed runs and prints them, with one line per class.

### Run it on codegen

1. Clone codegen into `work/` at the commit its baseline was measured on. The
   folder name must match the repository's folder in [`corpus/`](corpus/).

   ```sh
   git clone https://github.com/describeadmin/codegen.git work/codegen
   git -C work/codegen checkout 7697931
   ```

2. Run one class. `Layout` is the smallest: its tests miss one mutant.

   ```sh
   mutagate run --repo work/codegen --target io.github.describeadmin.codegen.model.Layout
   ```

   MutaGate asks the model for a test aimed at each mutant the class's tests
   miss, and keeps only the tests that pass the gate. It prints each test's
   verdict and the class's mutation score before and after, and replaces that
   class's committed run in `results/`. Model replies vary, so the numbers can
   differ from the committed run.

3. Recompute the whole-module scores: `mutagate summarize codegen`.

Requests count against your Claude plan's usage limits: one per missed mutant,
plus one retry when its test fails the gate's first two checks. The committed
codegen run covered all 10 classes, 91 missed mutants, in 100 requests;
`mutagate summarize codegen` lists the class names. Every reply is saved in
`.mutagate/replies/`, so if a run stops partway, at a usage limit for example,
running the same command again sends only the requests not yet answered.

To use a local model instead, on an Apple Silicon Mac, install with
`pip install -e ".[local]"` and add `--provider local`. MutaGate then runs
gpt-oss-20b, OpenAI's open-weight model, on your machine through
[mlx-lm](https://github.com/ml-explore/mlx-lm), using none of your Claude
plan. The first run downloads its 12 GB of weights, and while it runs it takes
about 13 GB of memory (measured on a 24 GB M4 Pro). Its runs are saved apart
from Claude's, in `results/<repo>/local/`, and
`mutagate summarize <repo> --provider local` sums them up.

With `--provider cascade`, the local model first writes a test for every
missed mutant, and Claude gets only the mutants its kept tests left
undetected, so only those requests count against your Claude plan. Cascade
runs are saved in `results/<repo>/cascade/`, and
`mutagate summarize <repo> --provider cascade` shows each model's part.

To choose the Claude model for `claude-code` or `cascade`, add
`--claude-model` with its full name, such as `claude-opus-5-5`. The committed
runs used the default, `claude-sonnet-5-5`.

To use another model, or no Claude Code, add `--provider offline`. MutaGate
then writes each prompt to `.mutagate/offline/prompt.txt` and waits for you to
save the model's reply to `.mutagate/offline/response.txt`.

### On another repository

MutaGate needs a single-module Maven project that builds on JDK 21, with
JUnit 5 tests, code in `src/main/java`, tests in `src/test/java`, and every
class in a package. A `pom.xml` that already declares PIT is not handled yet.

1. Clone it into `work/<name>`.
2. Record, by fully qualified name, in `corpus/<name>/`:
   - `exclusions.json`: each class to leave out with a one-line reason, or
     `{}`. The corpus leaves out classes that need a Spring context, a
     database, or another live service to run in a unit test, and classes the
     build generates with no source file in `src/main/java` (such as
     MapStruct's mapper implementations). Their mutants are left out of the
     score.
   - `failing-tests.json`: existing test classes to leave out of every PIT
     run, or `[]`: those that fail on the unmodified code, and those that
     cannot run without a live service, such as a database in Docker.

   MutaGate refuses to run without both.
3. `mutagate baseline --repo work/<name>` runs PIT across the whole project,
   saves `corpus/<name>/baseline.json`, and prints the baseline mutation score
   and the classes selected for runs.
4. `mutagate run` on each selected class, then `mutagate summarize <name>`.

### Tests

```sh
pytest                          # unit tests: a few seconds, no Java or model
MUTAGATE_INTEGRATION=1 pytest   # adds real Maven builds and PIT runs; still no model
MUTAGATE_LOCAL_MODEL=1 pytest tests/test_local_model.py   # one request to the local model
```

The integration tests need git, Maven, and JDK 21. They clone
GameZoneUnicesar into `work/` on first use and take a few minutes.

## License

MIT. See [LICENSE](LICENSE).
