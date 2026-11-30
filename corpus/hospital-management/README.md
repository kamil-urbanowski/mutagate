# hospital-management

- **Source:** [infinteco/hospital-management](https://github.com/infinteco/hospital-management) at
  [`98de1b3`](https://github.com/infinteco/hospital-management/commit/98de1b34023e0be880cb42f7d3e5f82aa57e638e).
  MIT.
- **Why chosen:** 13 of 13 commits AI co-authored (Claude). 2 test files for 47 main classes; 46 have no test class of their own. The corpus's first Spring Boot repo.
- **What it is:** A hospital management REST API: patients, doctors, appointments, and medical records, with JWT login and role-based access. Spring Boot 3.3.5 on Java 21, JPA on MySQL with Flyway, Lombok, and MapStruct. A web frontend sits in `frontend/`, outside the Maven build.

Reviewed 2026-11-30 on JDK 21.0.12.1 and Maven 3.9.16.

## Class exclusions

Six classes (`exclusions.json`): two by the selection rule, and four generated
at build time.

Selection rule: exclude any class that needs a Spring context, a database, or
another live external service to run in a unit test. Unit tests here have JUnit
5, Mockito, AssertJ, and spring-test's mock request and response objects, which
need no context; the existing `AppointmentServiceTest` already tests a service
with mocked repositories and no Spring context.

- **Left out:** `HospitalApplication` (its `main` starts Spring and connects to
  MySQL) and `config.SecurityConfig` (its `filterChain` needs Spring Security's
  `HttpSecurity`, which only a Spring context builds; its other four methods run
  without one, but the class is the unit of work).
- **Kept:** services with injected repositories and `CustomUserDetailsService`
  (dependencies arrive through the constructor and can be mocked); controllers
  (a test calls them directly with a mocked service; routing, validation, and
  `@PreAuthorize` are annotations, which PIT does not mutate); JPA entities
  (plain objects without a database); records, enums, and exceptions;
  `GlobalExceptionHandler` (its handlers can be called directly);
  `JwtAuthenticationFilter` (runs on spring-test's mock request and response);
  `AccessGuard`, `AppUserDetails`, `JwtService`, and `OpenApiConfig`.
- **Not listed:** the 5 repository and 4 mapper interfaces. They hold no code,
  so PIT makes no mutants in them and an entry would have no effect. The
  baseline confirms none has a mutant.

Generated classes: MapStruct writes `AppointmentMapperImpl`, `DoctorMapperImpl`,
`MedicalRecordMapperImpl`, and `PatientMapperImpl` at build time. They have no
source file in `src/main/java`, which the model needs, so they are left out
(selection rule, decided 2026-11-30). PIT mutated them: MapStruct's
`@Generated` annotation is source-only, so their bytecode carries none.
Lombok's generated methods do carry `@lombok.Generated` in their bytecode, and
the entities got no mutants.

`HospitalApplication` turned out to have no mutants; its entry was decided by
the rule before the baseline and has no effect.

## Failing existing tests

None fail. `mvn -B test` on an unmodified copy: 13 tests, 0 failures, 0 errors,
7 skipped. The 6 in `AppointmentServiceTest` pass. The 7 in
`HospitalIntegrationTest` are skipped: it starts Spring and a MySQL database in
Docker through Testcontainers, and turns itself off when Docker is missing, as
it is here.

`HospitalIntegrationTest` is listed in `failing-tests.json` and left out of
every PIT run, though it does not fail: it cannot run without a live database,
and leaving it out keeps the baseline the same whether or not Docker is
installed (decided 2026-11-30). The scores therefore measure the unit tests
only.

## Baseline ledger

`baseline.json`, from `mutagate baseline --repo work/hospital-management` on 2026-11-30.
It records the repo commit and tool versions it was measured on, then every
mutant.

| Measure | Value |
|---|---|
| Mutants in the ledger | 153 |
| In excluded classes, left out of the score | 49 (all NO_COVERAGE) |
| Mutants scored | 104 |
| KILLED | 17 |
| SURVIVED | 4 |
| NO_COVERAGE | 83 |
| Baseline mutation score | 17 / 104 = 16.3% |
| Classes selected | 20 of 25 with mutants |
| Targets (undetected mutants in selected classes) | 87 |

Not selected (excluded): `SecurityConfig` (13 mutants) and the four MapStruct
classes (36). Headline scores leave their mutants out of the total, as PIT
leaves out a class it is told to skip (decided 2026-11-30); counting them, the
baseline is 17 / 153 = 11.1%. Every other class with mutants has at least one
undetected, and 16 kept classes have no mutants. A second run of
`mutagate baseline` gave an identical ledger.
