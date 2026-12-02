# MutaGate

Mutation-gated test generation for Java test suites.

Mutation testing finds places where code could be broken without any test
failing. A language model writes a test aimed at that specific gap. The test
is kept only if it provably catches the break.

On four Java repositories built with AI tools, the kept tests raised the
mutation score, the share of small planted defects that the tests catch:

| Repository | Before | After |
|---|---|---|
| codegen | 60.4% | 96.5% |
| tarballfs | 39.9% | 96.7% |
| hospital-management (Spring Boot API) | 16.3% | 100% |
| medical-event-tracker (Spring Boot API) | 30.0% | 99.2% |

For the two Spring Boot APIs, the scores count only the classes in scope.
Details are in [Results](#results).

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

## Results

MutaGate ran on every selected class of four Java repositories. All four were
built with AI tools and have thin test suites, the case MutaGate focuses on:
most classes in each have no test class of their own. How they were chosen is
in [`corpus/`](corpus/).

| Repository | Commit | Built with AI |
|---|---|---|
| [codegen](https://github.com/describeadmin/codegen) | `7697931` | 23 of 28 commits have an AI co-author |
| [tarballfs](https://github.com/iachimoe/tarballfs) | `9d0d8eb` | Its README says it was entirely generated with Cursor |
| [hospital-management](https://github.com/infinteco/hospital-management) | `98de1b3` | All 13 commits have an AI co-author |
| [medical-event-tracker](https://github.com/ciaranmckenna/medical-event-tracker) | `16a04e0` | Has kept a CLAUDE.md, Claude Code's instructions file, since its 11th of 81 commits |

Every run used Claude Sonnet 5.5 at medium effort through Claude Code, on
Java 21, Maven 3.9.16, and PIT 1.30.0. Every run's details, including each
model reply and every kept test, are in [`results/`](results/).

Each repository had two runs. A **targeted** run asks for one test per mutant
the tests miss. A **control** run names no mutant: it asks for a test of one
of the class's methods, one request per method, longest first, and never more
requests than the class has targets. The control measures what targeting adds.

Mutation score of the whole module:

| Repository | Mutants | Before | After targeted run | After control run |
|---|---|---|---|---|
| codegen | 230 | 60.4% | 96.5% | 83.9% |
| tarballfs | 722 | 39.9% | 96.7% | 92.7% |
| hospital-management | 104 in scope | 16.3% | 100.0% | 88.5% |
| medical-event-tracker | 1,024 in scope | 30.0% | 99.2% | 93.9% |

The two Spring Boot APIs count only the classes in scope; see
[The Spring Boot APIs](#the-spring-boot-apis).

Compare mutants killed, not tests kept: a kept test adds a new kill only if it
kills a mutant no earlier kept test in its class had killed.

| Repository | Run | Mutants killed | Tests kept, of generated | Kept tests with a new kill | Attempts per kept test |
|---|---|---|---|---|---|
| codegen | Targeted | 139 → 222 | 80 of 91 (88%) | 53 | 1.25 |
| codegen | Control | 139 → 193 | 17 of 27 (63%) | 12 | 1.59 |
| tarballfs | Targeted | 288 → 698 | 407 of 434 (94%) | 189 | 1.14 |
| tarballfs | Control | 288 → 669 | 190 of 243 (78%) | 117 | 1.35 |
| hospital-management | Targeted | 17 → 104 | 86 of 87 (99%) | 73 | 1.03 |
| hospital-management | Control | 17 → 92 | 62 of 64 (97%) | 46 | 1.08 |
| medical-event-tracker | Targeted | 307 → 1,016 | 709 of 717 (99%) | 373 | 1.02 |
| medical-event-tracker | Control | 307 → 962 | 264 of 315 (84%) | 184 | 1.21 |

### What targeting adds

On three of the four repositories, the control killed no mutant that
targeting missed.

- **codegen:** targeting killed 29 more. A first control run named methods
  again until it matched the targeted run's 91 requests. It killed the same
  54 mutants, so its 64 repeated requests added nothing but cost.
- **tarballfs:** the gap is narrower; why is not yet known. Targeting killed
  31 mutants the control missed. The control killed 2 that targeting missed:
  with the targeted tests, both timed out, and PIT names no test for a
  timeout, so the gate credited none.
- **hospital-management:** targeting killed 12 more, 8 of them in two
  services with far more mutants than methods.
- **medical-event-tracker:** targeting killed 54 more, 38 of them in the
  service classes.

### The Spring Boot APIs

- **hospital-management** is a Spring Boot REST API. Six classes are left
  out, with their mutants, as PIT leaves out a class it is told to skip: two
  need a running Spring application to test, and four are written by a code
  generator during the build, with no source for the model to see. Counting
  them, the targeted run reaches 68.0%. Its one integration test needs a MySQL
  database in Docker, so it is left out of every run, and the scores measure
  its unit tests.
- **medical-event-tracker** is a second, larger Spring Boot API: 717 targets
  in 43 classes. Two classes that need a running Spring application are left
  out, with their 10 mutants; counting them, the targeted run reaches 98.3%.
  Of the 8 targets the targeted run missed, 6 are mutants no test can catch,
  such as a removed call that set a field to the value it already had, and 2
  shift a timestamp by microseconds.

No kept test on either needed Spring or a database. On hospital-management,
they call the classes directly, with Mockito standing in for the repositories.

### Do the gaps stay closed?

This check is not part of MutaGate's workflow; it was run once per repository
to test the targeted results above. The gate checks each class's kept tests in
a PIT run of that class alone. Here, PIT was rerun on each whole repository
with every kept test of its targeted run added at once. The Spring Boot APIs
again count only the classes in scope.

| | codegen | tarballfs | hospital-management | medical-event-tracker |
|---|---|---|---|---|
| Kept tests that still kill their own mutant | 80 of 80 | 407 of 407 | 86 of 86 | 709 of 709 |
| Mutants caught before, missed with the kept tests | 0 | 0 | 0 | 0 |
| Mutation score with the kept tests | 97.4% | 97.5% | 100.0% | 99.2% |

On the Spring Boot APIs, the scores match the targeted runs' above exactly.
On codegen and tarballfs they are a little higher, for two reasons. PIT counts a
mutant that times out or runs out of memory as caught, but the gate credits
only a kill by a named test (see [Limits](#limits)): 2 such mutants on codegen
and 5 on tarballfs. And on tarballfs, a kept test also killed one mutant in
another class, which a run of one class cannot see.

The kept tests were also run against other versions of each defect, from
PIT's stronger mutator sets. A test written for one mutant also catches most
other versions of that defect on its line.

<details>
<summary>Results with PIT's stronger mutator sets</summary>

MutaGate uses PIT's default mutators. PIT's larger STRONGER set forces a
condition always true or always false, where the default set reverses it, and
its ALL set uses every mutator PIT has. Of the mutants these sets add that the
original tests missed, the share the kept tests caught. "Targeted" lines are
those a kept test was aimed at.

| Mutator set | Lines | codegen | tarballfs | hospital-management | medical-event-tracker |
|---|---|---|---|---|---|
| STRONGER | Targeted | 88% (74 of 84) | 92% (302 of 330) | 91% (20 of 22) | 93% (396 of 425) |
| STRONGER | Every line | 69% (81 of 118) | 72% (333 of 461) | 81% (26 of 32) | 90% (418 of 465) |
| ALL | Targeted | 84% (149 of 177) | 93% (613 of 657) | 95% (123 of 130) | 95% (1,050 of 1,110) |
| ALL | Every line | 49% (360 of 729) | 67% (904 of 1,356) | 82% (298 of 365) | 85% (1,683 of 1,989) |

Some of the mutants still missed may change nothing a test can observe; that
was not checked.

</details>

### Prompt caching

Each request sends what every request about a class shares (the rules, the
class, its collaborators, its tests) as the system prompt, so later requests
about the class read it from Claude's prompt cache. On tarballfs, every
request after a class's first did.

| Targeted run | Input tokens written to the cache | Input tokens read from it |
|---|---|---|
| codegen, earlier run without the shared system prompt | 1,040,192 | 0 |
| codegen | 300,605 (71% less) | 762,851 |
| tarballfs | 600,813 | 2,404,864 |

The earlier codegen run kept the same 80 of 91 tests and reached 96.1%.

### The local model and the cascade

MutaGate can also run gpt-oss-20b, OpenAI's open-weight model, on your own
machine, using none of your Claude plan. It was chosen on size and fit, not on
a comparison of quality.

<details>
<summary>Why gpt-oss-20b</summary>

Of 11 open-weight builds shortlisted for a 24 GB Mac, it was the only
mixture-of-experts model that left room beside the builds. A mixture of
experts uses only part of the model for each token, so it answers faster than
a dense model of the same size. The others were too big, too tight a fit, or
smaller dense models.

</details>

With the cascade, the local model writes a test for every missed mutant first,
and Claude gets only the mutants its kept tests left undetected. On codegen,
with the same Claude setup as above, from a mutation score of 60.4%:

| Run | Setup | Mutation score after | Claude requests |
|---|---|---|---|
| Targeted | Claude alone | 96.5% | 100 |
| Targeted | Local model alone | 87.4% | 0 |
| Targeted | Cascade | 97.0% | 38 |
| Control | Claude alone | 83.9% | 27 |
| Control | Local model alone | 69.1% | 0 |
| Control | Cascade | 74.3% | 15 |

"Local model alone" is the cascade's first pass: the local model's kept tests,
before Claude's turn.

- **Targeted:** the cascade caught as many mutants as Claude alone with 62%
  fewer Claude requests. The work moved to the local model: 128 requests, and
  nearly twice as many attempts per kept test.
- **Control:** the cascade caught fewer than Claude alone. A control test is
  kept for any one new kill, so a weak local test keeps its request from
  Claude; a targeted test must kill its own mutant, so a kept local test
  closes the same gap a Claude test would.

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
- MutaGate never sends an API key. The `api` provider uses the
  OpenAI-compatible chat format that hosted model APIs also use, and is tested
  against a free model server running on the same machine. Using a hosted API
  would mainly add the key, sent in a request header, and a server address on
  another machine. That part is left out because it couldn't be tested without
  paying for a key.

## Running it

### Requirements

- Python 3.12 or newer.
- JDK 21 and Maven, with Maven running on JDK 21: `mvn -v` must report
  `Java version: 21`. MutaGate stops otherwise; point `JAVA_HOME` at a JDK 21.
- git.
- For model calls: [Claude Code](https://claude.com/claude-code), logged in
  with a Claude subscription; MutaGate refuses API keys. If `claude` is not
  on your PATH, set `MUTAGATE_CLAUDE` to its path.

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

   To run the control instead, add `--control`. Each request then names one of
   the class's methods in place of a mutant, each method at most once. The run
   replaces the class's committed control run, in `results/codegen/control/`.

3. Recompute the whole-module scores: `mutagate summarize codegen`. It also
   compares targeted and control runs over the classes run both ways.

Requests count against your Claude plan's usage limits: one per missed mutant,
plus one retry when its test fails the gate's first two checks. The committed
codegen run covered all 10 classes, 91 missed mutants, in 100 requests;
`mutagate summarize codegen` lists the class names. Every reply is saved in
`.mutagate/replies/`, so if a run stops partway, at a usage limit for example,
running the same command again sends only the requests not yet answered.
medical-event-tracker's two committed runs sent 1,044 requests, more than one
5-hour window of a Pro plan allows; each stopped once at the limit and was
resumed this way.

To choose which model writes the tests, add `--provider`:

| `--provider` | Who writes the tests | Uses your Claude plan |
|---|---|---|
| `claude-code` (default) | Claude, through Claude Code | Yes |
| `local` | gpt-oss-20b, OpenAI's open-weight model, on your machine | No |
| `cascade` | The local model first, then Claude for the mutants its kept tests left undetected | Only for Claude's requests |
| `api` | A model served on your machine through an OpenAI-compatible API | No |
| `offline` | Any model, with you passing each prompt and reply | No |

- `local` and `cascade` need an Apple Silicon Mac and
  `pip install -e ".[local]"`. The local model runs through
  [mlx-lm](https://github.com/ml-explore/mlx-lm). The first run downloads its
  12 GB of weights, and while it runs it takes about 13 GB of memory (measured
  on a 24 GB M4 Pro).
- `local` and `cascade` runs are saved apart from Claude's, in
  `results/<repo>/local/` and `results/<repo>/cascade/`.
  `mutagate summarize <repo> --provider local` sums them up, and
  `--provider cascade` shows each model's part.
- To choose the Claude model for `claude-code` or `cascade`, add
  `--claude-model` with its full name, such as `claude-opus-5-5`. The
  committed runs used the default, `claude-sonnet-5-5`.
- `api` sends each request to a model server on your own machine
  (`localhost`, `127.0.0.1`, or `::1`); MutaGate refuses any other address
  and never sends a key. By default it asks `http://localhost:8080/v1` for
  `mlx-community/gpt-oss-20b-MXFP4-Q8`, with the local model's settings;
  `--api-url` and `--api-model` change them. With the `local` install, start
  the server first, in another terminal:
  `mlx_lm.server --model mlx-community/gpt-oss-20b-MXFP4-Q8`. `api` runs are
  development checks, saved in `.mutagate/runs/<repo>/api/`, never in
  `results/`, and `summarize` does not read them.
- With `offline`, MutaGate writes each prompt to
  `.mutagate/offline/prompt.txt` and waits for you to save the model's reply
  to `.mutagate/offline/response.txt`.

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

### From a Maven build

The Maven plugin in [`maven-plugin/`](maven-plugin/) runs MutaGate from a
project's own build, with no Python to install. On first use it downloads a
pinned Python 3.12 build from
[python-build-standalone](https://github.com/astral-sh/python-build-standalone),
refuses it unless its checksum matches the pin, and installs MutaGate with it
in `~/.mutagate/runtime/`. The plugin is not published; install it from this
repository with `mvn install` in `maven-plugin/`. Then, in the project's
folder, with Maven on JDK 21:

```sh
mvn io.github.kamil-urbanowski:mutagate-maven-plugin:0.1.0:baseline
mvn io.github.kamil-urbanowski:mutagate-maven-plugin:0.1.0:run -Dmutagate.target=com.example.Pricing
mvn io.github.kamil-urbanowski:mutagate-maven-plugin:0.1.0:summarize
```

To shorten these to `mvn mutagate:baseline`, add
`<pluginGroup>io.github.kamil-urbanowski</pluginGroup>` under `<pluginGroups>`
in `~/.m2/settings.xml`.

- MutaGate's files for the project go in a `mutagate/` folder at its root,
  laid out as in this repository. Before the baseline, write
  `mutagate/corpus/<name>/exclusions.json` and `failing-tests.json`, where
  `<name>` is the project's folder name (step 2 above). The team can commit the
  folder; `-Dmutagate.dataDir` moves it. MutaGate still never changes the
  project's code or tests.
- `run` takes the command's options as properties: `-Dmutagate.control`,
  `-Dmutagate.provider`, `-Dmutagate.claudeModel`, `-Dmutagate.apiUrl`,
  `-Dmutagate.apiModel`. `summarize` takes `-Dmutagate.provider`. The other
  requirements stay: Claude Code for `claude-code` and `cascade`, an Apple
  Silicon Mac for `local` and `cascade` (the plugin installs their runtime).
- MutaGate's builds use the Maven and the JDK the plugin runs on.
- The first run needs network access to GitHub and PyPI. Pinned Python builds
  exist for macOS and Linux on x86_64 and arm64; only macOS on Apple Silicon
  is tested.

### Tests

```sh
pytest                          # unit tests: a few seconds, no Java or model
MUTAGATE_INTEGRATION=1 pytest   # adds real Maven builds and PIT runs; still no model
MUTAGATE_LOCAL_MODEL=1 pytest tests/test_local_model.py   # one request to the local model
MUTAGATE_API_SERVER=1 pytest tests/test_api_server.py     # one request to a running model server
(cd maven-plugin && mvn test)      # the Maven plugin's tests: no Python, no download
```

The integration tests need git, Maven, and JDK 21, and take a few minutes.
They run on
[GameZoneUnicesar](https://github.com/adbautistar/GameZoneUnicesar), a Java
repository used only for these tests, which they clone into `work/` on first
use.

## License

MIT. See [LICENSE](LICENSE).
