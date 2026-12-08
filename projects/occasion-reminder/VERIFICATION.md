# Verification record

Recorded 8 December 2026. This distinguishes executed checks from remaining manual coverage.

## GitHub Actions result

[Verify Occasio run 1 - successful](https://github.com/Adithharvy/Adithharvy/actions/runs/48071975192)

Tested source commit: `b53c58bb57dc24d22797e66829c51d9b0bcdf521`.

Environment: Java 17, Node.js 22 and an isolated PostgreSQL 16 service. `ENABLE_DB_TESTS=true` enabled database integration coverage; no backend tests were skipped.

| Check | Result |
| --- | --- |
| AnnualDatesTest | 15 passed |
| OccasionServiceTest | 4 passed |
| CsvImportServiceTest | 3 passed |
| ApiIntegrationTest against real PostgreSQL | 5 passed |
| Backend total | 27 passed, 0 failures, 0 errors, 0 skipped |
| Maven verify/package | BUILD SUCCESS |
| Frontend helper/API-client tests | 9 passed, 0 failed |
| Frontend production build | Successful Vite build |

Integration coverage includes registration/login and BCrypt storage, invalid tokens, cross-user read/write/delete denial, person ownership checks, occasion updates/deletion, chronological pagination across New Year, day-30 inclusion, filtering, SQL/Java date-policy parity, CSV rollback and successful unknown-year leap-day import.

## Other executed checks

- Production `AnnualDates.java` compiled with Java 17 compatibility and ran through `DateRulesSmoke`: 14 checks passed.
- Local Spring Boot startup on port 8080 with PostgreSQL, frontend loading and demo account login/dashboard display succeeded.
- The local frontend's nine tests and Vite production build also passed.
- POM XML, application/Compose/CI YAML, package JSON, relative frontend imports and README file links were checked.
- Public-source selection excludes `.env`, local credentials, `node_modules`, build outputs and the database. Environment JWT/demo secret values were checked against the selected source before upload.

Date vectors cover December/January rollover; today inclusion; non-leap observations before/on/after 28 February; leap-year 29 February; Gregorian 2100 vs 2000; invalid 31 April and invalid month. Unknown original years remain unknown.

## Reproduce automated verification

Follow the README to configure a disposable PostgreSQL database whose name ends in `_test`. The integration setup verifies that suffix before deleting its test users. Never target a working database.

```sh
export DB_URL=jdbc:postgresql://localhost:5432/occasions_test
export DB_USER=occasions
export DB_PASSWORD=your-local-test-database-password
export ENABLE_DB_TESTS=true
cd backend
mvn verify
```

Use the README's PowerShell environment syntax on Windows.

Frontend:

```sh
cd frontend
npm ci
npm test
npm run build
```

The repository-root workflow `.github/workflows/occasion-reminder.yml` supplies its own isolated PostgreSQL database. Local environment files are not uploaded to CI.

## Still unverified

- Application Docker image builds and full Compose startup (CI uses PostgreSQL as a service, not the application Dockerfiles).
- Every browser interaction, keyboard accessibility, mobile viewport and full manual review checklist.
- Optional stretch features such as message delivery, lead times and ICS export; these are not implemented.

Initial package downloads were restricted in the authoring environment; an offline local Maven attempt could not resolve an uncached Surefire plugin. The subsequent successful GitHub Actions run above provides the full Maven/JUnit/PostgreSQL evidence. Do not treat local smoke checks as a substitute for the remaining manual coverage.
