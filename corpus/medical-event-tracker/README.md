# medical-event-tracker

- **Source:** [ciaranmckenna/medical-event-tracker](https://github.com/ciaranmckenna/medical-event-tracker) at
  [`16a04e0`](https://github.com/ciaranmckenna/medical-event-tracker/commit/16a04e011777f292578e7ab49c0e46975fb65760).
  MIT.
- **Why chosen:** CLAUDE.md in commit #11 of 81. 92 main files; 77 have no test class of their own. A second Spring Boot repo, larger than hospital-management and with more logic of its own (correlation, timeline, and dashboard analytics).
- **What it is:** A REST API for tracking patients' medical events and medication doses and finding patterns between them, with JWT login and role-based access. Spring Boot 3.5.3 on Java 21, JPA on H2 (a file database when run, in memory in most tests). No Lombok or MapStruct: entities, mappers, and accessors are hand-written.

Reviewed 2026-12-01 on JDK 21.0.12.1 and Maven 3.9.16.

## Build setup

The pom runs `maven-toolchains-plugin`, which fails the build unless Maven
knows a JDK 21 toolchain. No `~/.m2/toolchains.xml` is added to the machine;
instead every Maven run for this repo, MutaGate's included, is given a
toolchains file through Maven's `MAVEN_ARGS` variable:

```sh
export MAVEN_ARGS="-t $PWD/work/toolchains-jdk21.xml"
```

The path must be absolute: MutaGate runs Maven from a temporary copy of the
repo, where a relative path would not resolve. `work/` is not committed, so
anyone reproducing this writes the file themselves, with `jdkHome` set to
their own JDK 21:

```xml
<toolchains>
  <toolchain>
    <type>jdk</type>
    <provides><version>21</version></provides>
    <configuration>
      <jdkHome>/path/to/jdk-21</jdkHome>
    </configuration>
  </toolchain>
</toolchains>
```

Here it names the Homebrew JDK that Maven already runs on, so the toolchain
changes nothing about which JDK compiles or tests. Someone whose
`~/.m2/toolchains.xml` already lists a JDK 21 needs none of this. The variable
is harmless for the other repos: Maven uses a toolchain only when a pom asks
for one.
Without it, `mvn -B validate` stops with "No toolchain found for type jdk".
MutaGate runs Maven with the caller's environment, so the variable reaches its
PIT runs.

## Class exclusions

Two classes (`exclusions.json`), both by the selection rule. No class is
generated at build time.

Selection rule: exclude any class that needs a Spring context, a database, or
another live external service to run in a unit test. Unit tests here have
JUnit 5, Mockito, AssertJ, and spring-test (mock requests and responses,
`ReflectionTestUtils`), which need no context; the existing service tests
already run on mocked repositories with no Spring context.

- **Left out:** `MedicalEventTrackerApplication` (its `main` starts Spring)
  and `config.SecurityConfig` (its `filterChain` needs Spring Security's
  `HttpSecurity`, which only a Spring context builds; its other two methods
  run without one, but the class is the unit of work).
- **Kept:**
  - services, controllers, `GlobalExceptionHandler`, `MapperServiceImpl`, and
    `config.DataLoader`: dependencies arrive through the constructor and can be
    mocked;
  - `JwtServiceImpl` and `UserServiceImpl`: their `@Value` fields have no
    context to fill them, but a test sets them with `ReflectionTestUtils`;
  - `SanitizedInputValidator`: its one `@Autowired` field is set the same way;
  - `util.AuthenticationHelper` and `JwtAuthenticationFilter`: they read and
    write Spring Security's `SecurityContextHolder`, a static holder a test
    sets directly; the filter runs on spring-test's mock request and response;
  - `repository.MedicalEventSpecification` and
    `repository.MedicationDosageSpecification`: each returns a lambda over
    JPA's criteria interfaces (`Root`, `CriteriaQuery`, `CriteriaBuilder`),
    which a test can call with Mockito mocks and check which predicates were
    built; no database runs;
  - JPA entities (plain objects without a database), records, enums,
    exceptions, `InputSanitizer`, and the validators.
- **Not listed:** the 6 repository and 11 service interfaces and the 3
  annotation types. They hold no code (no default or static methods), so PIT
  makes no mutants in them and an entry would have no effect.

Generated classes: none. Every compiled top-level class has a source file in
`src/main/java`; the 8 nested classes (`User$Role`, `Patient$Gender`, and
others) are compiled from their outer classes' files.

## Failing existing tests

None fail, and none is left out (`failing-tests.json` is empty).
`mvn -B test` on an unmodified copy: 175 tests, 0 failures, 0 errors,
0 skipped, 11 s.

No test needs a live external service. Ten of the 22 test classes start
Spring. Nine of them (five integration, two controller, two repository tests)
use the `test` profile's in-memory H2 database, which runs inside the test JVM.
`MedicalEventTrackerApplicationTests` (`contextLoads`) starts Spring with the
app's own settings: an H2 file database under `data/` in the working folder,
seeded with four users by `DataLoader`. It passed on a fresh copy and again
with the file already there (`spring.sql.init.mode=never`, and `DataLoader`
skips seeding when users exist). The file made by these checks was deleted, so
the clone holds none.

## Baseline ledger

`baseline.json`, from `mutagate baseline --repo work/medical-event-tracker` on
2026-12-01, with `MAVEN_ARGS` set as above; 3 min 42 s. It records the repo
commit and tool versions it was measured on, then every mutant.

| Measure | Value |
|---|---|
| Mutants in the ledger | 1,034 |
| In excluded classes, left out of the score | 10 (all SURVIVED, in `SecurityConfig`) |
| Mutants scored | 1,024 |
| KILLED | 307 |
| SURVIVED | 211 |
| NO_COVERAGE | 506 |
| Baseline mutation score | 307 / 1,024 = 30.0% |
| Classes selected | 43 of 47 kept classes with mutants |
| Targets (undetected mutants in selected classes) | 717 (211 SURVIVED, 506 NO_COVERAGE) |

Not selected: `SecurityConfig` (excluded), and four kept classes whose mutants
the existing suite all detects (`AnalyticsController`, `AnalyticsServiceImpl`,
`AuthResponse`, `PagedMedicalEventResponse`). `MedicalEventTrackerApplication`
has no mutants, and 23 other kept classes (records, enums, and exceptions with
no logic) have none either. Counting the excluded class's mutants, the
baseline is 307 / 1,034 = 29.7%. A second run of `mutagate baseline` gave an
identical ledger, so the startup test's database file (above) did not change
any result.
