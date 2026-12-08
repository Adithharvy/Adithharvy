# Verification record

Recorded 8 December 2026. This distinguishes executed checks from tests supplied for later execution.

## Executed and passed

| Check | Result |
| --- | --- |
| Production `AnnualDates.java` compiled and executed through `DateRulesSmoke` | 14 checks passed: 12 shared vectors and 2 age/unknown-year checks |
| Frontend helper/API-client tests with Node's built-in runner | 9 tests passed, 0 failed |
| Frontend production build | Vite 6.4.6 successfully built 35 modules; output generated in `frontend/dist` |
| Local application smoke check | Spring Boot started on port 8080 with PostgreSQL; frontend loaded; demo account login showed 1 occasion today, 3 upcoming and 5 total |
| Source review | Owner checks, validation, transaction boundaries, date policy, environment-only credentials and frontend error/session handling reviewed |
| Configuration/static checks | POM XML, application/Compose/CI YAML, package JSON, 21 relative frontend imports and README file links validated; CSS formatting preserved non-whitespace tokens |

Java date vectors include a December/January rollover; today inclusion; non-leap observation before/on/after 28 February; leap-year 29 February; 2100 vs 2000; invalid 31 April and invalid month. The runner executes the actual production date class without framework stubs.

Commands (from the project root, with Java on PATH):

```sh
mkdir -p ../work/date-checks
javac --release 17 -d ../work/date-checks backend/src/main/java/com/adith/reminder/occasion/AnnualDates.java scripts/DateRulesSmoke.java
java -cp ../work/date-checks DateRulesSmoke backend/src/test/resources/date-cases.csv
node --test frontend/test/*.test.js
```

Expected summary:

```text
14 date-rule checks passed against production AnnualDates.java
tests 9
pass 9
fail 0
```

## Supplied, not yet executed

- Full Maven verify/package and JUnit/Mockito test suite. Spring Boot itself compiled and started successfully in the local smoke check.
- Real PostgreSQL/Flyway/MockMvc integration tests, including SQL-vs-Java date parity and ownership isolation.
- Docker image builds and Compose startup.
- Browser UI, keyboard accessibility, mobile layout and end-to-end workflows.

Initial dependency downloads were unavailable in the restricted environment. Java 21, Maven 3.9.9 and PostgreSQL 16 were subsequently configured for local execution. The local application smoke check and frontend build succeeded. A separate `mvn -o -B verify` attempt could not execute the JUnit suite because Surefire 3.5.6 was not cached, and the restricted environment could not download it. The passed smoke/helper/build checks do **not** establish that every backend test or full application workflow passes.

## Before submitting

Run `scripts/verify.ps1` or `sh scripts/verify.sh` on a network-enabled development machine. For integration coverage, configure a disposable database ending in `_test` and set `ENABLE_DB_TESTS=true` as explained in the README. CI provides an equivalent isolated PostgreSQL test job. Complete the README's manual review checklist and update this record with actual results before claiming full verification. The generated npm lockfile is now included.
