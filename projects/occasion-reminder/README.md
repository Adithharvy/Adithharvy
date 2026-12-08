# Occasio — Birthday and Occasion Reminder

A private space for the people and dates that matter. Built for the technical evaluation by Adith Harvy.

**Stack:** React 18 (Vite), Java 17 / Spring Boot 3.5, Spring Security, PostgreSQL 16, Flyway, JUnit 5 and Mockito.

## Portfolio source

This project is published in Adith Harvy's profile repository under `projects/occasion-reminder`.

```sh
git clone https://github.com/Adithharvy/Adithharvy.git
cd Adithharvy/projects/occasion-reminder
```

In the instructions below, "project root" means this directory containing `backend`, `frontend` and `docker-compose.yml`. The runnable repository workflow is `.github/workflows/occasion-reminder.yml` at the profile project root.

## What is included

- Register and log in using signed, expiring JWTs and BCrypt-hashed passwords.
- Add people and birthday, anniversary or custom occasions, with category, optional original year, notes and gift ideas.
- Edit and delete occasions; rename people or delete a person with all their occasions.
- Today's occasions and the next 30 days, including events across New Year.
- Paginated lists ordered by the actual next date, search by person/title/notes, exact category filter and original month filter.
- A Monday-first month calendar with search/category filtering.
- Atomic CSV import with UTF-8/BOM, quoted commas/newlines and row validation.
- Opt-in sample account, database migrations, Docker Compose, tests and CI configuration.

## Verification status — read before submitting

**GitHub Actions passed all 27 backend tests, including 5 real PostgreSQL integration tests, all 9 frontend tests, the Maven package build and the Vite production build.** [View the successful verification run](https://github.com/Adithharvy/Adithharvy/actions/runs/48071975192). The app also started locally with PostgreSQL, and the demo account displayed its saved dashboard data. See [VERIFICATION.md](VERIFICATION.md) for the scope of these checks.

Application Docker image builds and the complete manual UI checklist remain **unverified**. CI verifies the backend against a real isolated PostgreSQL service, but does not exercise every browser interaction or build the application containers. Do not describe these unexecuted checks as passed.

## Quick start with Docker (recommended)

Prerequisites: Docker Engine/Desktop with Compose v2, Git, and internet access to download dependencies/images. Linux/macOS environment setup also uses OpenSSL. Docker runs all application runtimes, so local Java/Node are unnecessary for this path.

From the project root, generate a private `.env`:

```powershell
# Windows PowerShell
powershell -ExecutionPolicy Bypass -File scripts/setup-env.ps1
docker compose up --build
```

```sh
# Linux / macOS
sh scripts/setup-env.sh
docker compose up --build
```

Alternatively copy `.env.example` to `.env` and replace its placeholder values. Do not commit `.env`. Initial builds can take several minutes. When Spring logs `Started ReminderApplication`, open **http://localhost:3000**. The direct backend health endpoint is **http://localhost:8080/api/health**. Frontend requests go through Nginx to the backend on the same origin.

Demo login: **demo@occasio.local**. Password: the `DEMO_PASSWORD` value in your generated `.env`. No hard-coded default password is included. There is one user role; each account owns an independent dataset. You can also register a fresh account in the UI.

The sample dataset is created only on the first start with `DEMO_ENABLED=true` and includes occasions today, within 30 days, a leap-day birthday and an unknown-year custom occasion. Existing demo accounts are preserved on restart; changing `DEMO_PASSWORD` does not reset an existing password.

```sh
docker compose down       # stop; keep database data
docker compose logs backend
```

Do not use `docker compose down -v` unless you intend to erase this app's local database volume.

## Run database, backend and frontend separately

Prerequisites: Java 17+, Maven 3.9+, Node.js 22+, npm, PostgreSQL 14+ (16 recommended). Generate `.env` as above first. Docker can supply only the database:

```sh
docker compose up -d db
```

PowerShell, in the root:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^([A-Z_]+)=(.*)$') {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
    }
}
$env:DB_URL = 'jdbc:postgresql://localhost:5432/occasions'
$env:DB_USER = 'occasions'
Set-Location backend
mvn spring-boot:run
```

Linux/macOS, in the root (source only your own generated `.env`):

```sh
set -a
. ./.env
set +a
export DB_URL=jdbc:postgresql://localhost:5432/occasions
export DB_USER=occasions
cd backend
mvn spring-boot:run
```

In a second terminal:

```sh
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api` to `localhost:8080`. If port 5173 is occupied, free it or explicitly configure the new CORS origin. For a locally installed PostgreSQL, create an `occasions` database owned by your configured user and set `DB_URL`, `DB_USER` and `DB_PASSWORD` accordingly; Flyway creates the schema at startup. Do not run migrations manually.

## Environment variables

| Variable | Purpose / default |
| --- | --- |
| `DB_URL` | JDBC URL; defaults to `jdbc:postgresql://localhost:5432/occasions` |
| `DB_USER` | Database user; default `occasions` |
| `DB_PASSWORD` | Required database password; generated locally |
| `JWT_SECRET` | Required signing secret; at least 32 UTF-8 bytes, generated locally |
| `APP_TIMEZONE` | Calendar date used by the app; default `Asia/Kolkata` |
| `CORS_ORIGIN` | Allowed direct browser origin for local development; default `http://localhost:5173` |
| `DOCKER_CORS_ORIGIN` | Compose backend's allowed browser origin; default `http://localhost:3000` |
| `PORT` | Backend port; default `8080` for local development |
| `DEMO_ENABLED` | `false` by default; generated local setup sets `true` |
| `DEMO_PASSWORD` | Required if demo data enabled; 10–72 printable ASCII characters |

Compose uses the internal host `db` regardless of the local `DB_URL`, and uses `DOCKER_CORS_ORIGIN` for its web origin. Its database, API and web ports bind to loopback for local evaluation. This is a development/review configuration, not a public production deployment.

## Date and recurrence assumptions

1. Every occasion repeats annually. Store month/day separately from the optional original year; an unknown year stays `null` rather than using a fabricated birth year.
2. **29 February is observed on 28 February in non-leap years**, and on 29 February in leap years. Gregorian century rules apply: 2000 is leap; 2100 is not.
3. `nextDate` includes today. If this year's observed date has passed, use next year's date. Dates are calendar dates; no UTC timestamp conversion is used for birthdays.
4. The dashboard shows today separately, then **tomorrow through today + 30 days, inclusive**, sorted chronologically. The original year is used to show the age/years at the displayed occurrence, not the person's age as of today.
5. Known original dates must be valid and no later than today. A known `2001-02-29` is invalid even though an unknown-year `--02-29` is supported. Years are 1–9998.
6. All users share `APP_TIMEZONE`; per-user timezones are a future improvement. The frontend gets today's date from `/api/health` and checks for a new date every minute.
7. Calendar browsing covers the current calendar year and the next five years. Range queries are limited to 366 inclusive days and return the first occurrence on or after `from`, at most one per stored occasion. This avoids duplicate annual entries in list pages.
8. The month filter refers to the **stored month**. Category matching is exact and case-sensitive. Text search is case-insensitive and treats `%` and `_` literally.

## CSV import

Use [frontend/public/sample-occasions.csv](frontend/public/sample-occasions.csv), also downloadable in the UI.

```csv
name,type,title,date,category,notes
Maya Thomas,BIRTHDAY,Birthday,2002-12-20,Friends,"Gift idea: tea, and a book"
Leela Menon,BIRTHDAY,Birthday,--02-29,Family,Year unknown
```

Headers must appear exactly in that order. `type` is `BIRTHDAY`, `ANNIVERSARY` or `CUSTOM`. `date` is `YYYY-MM-DD` or `--MM-DD` for an unknown year. Custom occasions require a title. Files must be UTF-8 (BOM supported), nonempty and at most 1,000,000 bytes, with at most 500 data rows. Standard CSV quoting supports commas and multiline notes.

All rows are parsed and validated before any writes, and the operation uses one transaction. Any invalid row rejects the entire import with a row number. Person names reuse the first case-insensitive matching person in the user's account; repeated names in the file share a person. Two different people with identical names should be entered manually. Import is append-only: re-importing creates more occasions, not an update. Existing occasions are never silently overwritten.

## REST API overview

Prefix: `/api`. Authentication: `Authorization: Bearer <token>` on every private request. Swagger is not required; this table and [docs/API.http](docs/API.http) document requests.

| Method | Path | Behaviour |
| --- | --- | --- |
| `GET` | `/health` | Public status, today's app date and timezone |
| `POST` | `/auth/register` | `{email,password}` → `201 {token,email,expiresIn}` |
| `POST` | `/auth/login` | `{email,password}` → `200 {token,email,expiresIn}` |
| `GET` | `/occasions` | Paginated, sorted occasions with computed date/age |
| `GET` | `/occasions/{id}` | One owned occasion; foreign/absent IDs return `404` |
| `POST` | `/occasions` | Create; `201`, response DTO and `Location` header |
| `PUT` | `/occasions/{id}` | Full replacement of editable fields; `200` |
| `DELETE` | `/occasions/{id}` | Delete; `204` |
| `POST` | `/occasions/import` | Multipart `file`; `200 {imported:n}` |
| `GET` | `/people` | Paginated owned people |
| `POST` | `/people` | `{name}` → `201` |
| `PUT` | `/people/{id}` | Rename owned person; `200` |
| `DELETE` | `/people/{id}` | Delete owned person and all their occasions; `204` |

`GET /occasions` accepts `page` (zero-based), `size` (1–100, default 20), `search` (max 120), `category` (max 40), `month` (1–12), `from` and `to` (`YYYY-MM-DD`). Default `from` is today; omit `to` to show the next annual occurrence of every match. Pagination is applied **after date sorting in PostgreSQL**. Stable tie breakers are name and UUID. `/people` accepts `page` and `size` (default 100, max 100).

All list responses have `{items,page,size,totalElements,totalPages}`. Occasion DTOs contain `id`, `personId`, `personName`, `type`, `title`, `month`, `day`, `year`, `category`, `notes`, `nextDate`, `years`, `daysUntil`. Password hashes and persistence entities are never serialized.

Create/update body:

```json
{
  "personId": null,
  "personName": "Maya Thomas",
  "type": "BIRTHDAY",
  "title": "Birthday",
  "month": 12,
  "day": 20,
  "year": 2002,
  "category": "Friends",
  "notes": "Gift idea: a sketchbook"
}
```

Choose an owned `personId` to reuse someone; then `personName` is ignored. Otherwise a nonblank `personName` creates a person. Names need not be unique. Moving/deleting an occasion leaves its former person available; the People screen can rename/remove them.

Errors use the same JSON shape, including authentication failures:

```json
{"timestamp":"2026-12-08T10:00:00Z","status":400,"message":"Please check the form fields.","fields":{"title":"must not be blank"}}
```

Expected codes include `400` invalid input/import/range, `401` missing/invalid/expired login, `403` denied access, `404` absent/foreign-owned data, `409` duplicate email/data conflict, `405` wrong method, `415` unsupported content type, and generic `500` without implementation details. Foreign-owned resources deliberately return `404` to avoid revealing another user's data.

## Database design

| Table | Key columns | Relationships and constraints |
| --- | --- | --- |
| `app_users` | UUID `id`, normalized unique `email`, `password_hash` | One user owns many people; email uniqueness enforced in DB |
| `people` | UUID `id`, `user_id`, nonblank `name` | FK to users with delete cascade; indexed by owner and lowercased name |
| `occasions` | UUID `id`, `person_id`, `type`, `title`, `month`, `day`, nullable `original_year`, `category`, `notes` | FK to people with delete cascade; checks on type, valid recurring date and known leap year; indexes on person and category/month |

`V1__schema.sql` also defines immutable `annual_date` and `next_occurrence` functions. They clamp leap day to February's last day for the target year. Read queries join through the owner, compute next dates in SQL, filter, sort and paginate. Writes use JPA; date-sensitive reads use a small JDBC query class to keep the SQL policy explicit and avoid loading/sorting an entire account in Java. Java has the equivalent pure policy for write responses; integration tests compare both implementations against shared vectors.

## Security and key decisions

- Spring Security verifies HS256 JWT signature, issuer and expiry. Tokens last 8 hours. No server session is created. Every data operation scopes by the JWT subject; caller-supplied owner IDs are never accepted.
- BCrypt cost 12; passwords are 10–72 printable ASCII characters to avoid BCrypt's byte-limit truncation. Emails are normalized to lowercase. Login uses a dummy hash check for missing accounts.
- Access tokens are stored in `localStorage` so refresh works. This is an explicit evaluation-scope tradeoff: XSS could expose them. React escapes text, and no untrusted HTML is rendered. A production version should use short-lived access tokens and rotated refresh tokens in secure HttpOnly cookies, with corresponding CSRF protection.
- Logout removes the local token; an already issued token remains valid until expiry. Token revocation, password reset, email verification and authentication rate limiting are future production work.
- Only a configured CORS origin is allowed. CSRF is disabled because APIs authenticate through an explicit bearer header, not automatically sent cookies. Use HTTPS if deployed beyond localhost.
- Secrets come from the environment. Demo data is explicitly opt-in. Database migrations contain no user passwords. SQL uses bound parameters.
- Controllers accept DTOs, services own validation/transactions, repositories persist, and one advice handles application errors. People and occasions both use owner-scoped service methods.
- No scheduled email/SMS delivery is claimed. This core reminder experience is a dashboard/calendar; lead times, ICS export and greeting templates are optional stretch items and are not implemented.

## Tests

Unit tests do not need PostgreSQL:

```sh
cd backend
mvn test
```

They cover shared recurrence vectors (including negative cases), known/unknown years, ownership isolation with Mockito, pagination/range rejection, CSV validation before writes, malformed/empty imports, UTF-8 BOM, quoting and unknown-year leap days.

Integration tests use **a disposable PostgreSQL database whose name ends in `_test`**. They run Flyway and real HTTP security/controller/service/database paths through MockMvc. Their setup verifies that suffix and deletes all users before each test. Never point them at your working database.

Example with the local Compose database (start `db` first), from the root:

```sh
docker compose exec db createdb -U occasions occasions_test
```

Load `.env` as shown earlier, then override the database URL for the test process:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/occasions_test'
$env:DB_USER = 'occasions'
$env:ENABLE_DB_TESTS = 'true'
Set-Location backend
mvn verify
```

```sh
export DB_URL=jdbc:postgresql://localhost:5432/occasions_test
export DB_USER=occasions
export ENABLE_DB_TESTS=true
cd backend
mvn verify
```

Unset `ENABLE_DB_TESTS` and restore the normal `DB_URL` before running the application. Integration tests verify auth/hash storage, foreign-owner read/write/delete denial, chronological paging across New Year, day-30 inclusion, filtering, SQL/Java date-policy parity and atomic CSV import. They are skipped unless `ENABLE_DB_TESTS=true`. `the repository-root .github/workflows/occasion-reminder.yml` enables them against a dedicated PostgreSQL service.

Frontend tests and build:

```sh
cd frontend
npm install
npm test
npm run build
```

The frontend tests use Node's built-in test runner (no extra test libraries). They cover date-only formatting, window boundaries, calendar alignment, form date validation, session persistence, expired-session handling, 204 responses, request encoding and visible API errors.

An offline Java date smoke runner is also provided. Compile `AnnualDates.java` and `scripts/DateRulesSmoke.java` with `javac`, then pass `backend/src/test/resources/date-cases.csv` to `DateRulesSmoke`. This is a focused fallback, not a substitute for Maven/JUnit or integration testing.

## Manual review checklist

- [ ] Build/start Compose from a fresh volume; log in with the generated demo credentials.
- [ ] Register a second account; confirm demo occasions are absent there.
- [ ] Add/edit/delete a birthday, anniversary and named custom occasion.
- [ ] Save an unknown year and a leap-day birthday; reject April 31 and known 2001-02-29.
- [ ] Refresh the page while logged in; verify the session and saved records remain.
- [ ] Check search, custom category, month filters, list pages and calendar navigation.
- [ ] Import the sample CSV; reject an import with a valid first row and invalid second row without partial writes.
- [ ] Rename a person with multiple occasions; delete a person and verify their occasions disappear.
- [ ] Test at narrow mobile and desktop widths; use keyboard-only dialog navigation.
- [ ] Run `mvn verify` with database integration tests enabled and `npm test && npm run build`.
- [ ] Review the code and practise explaining it using [docs/WALKTHROUGH.md](docs/WALKTHROUGH.md).

## What I would improve with more time

After full runtime/browser verification: authentication rate limits, secure refresh-token rotation, per-user timezones, reminder lead times, a background delivery queue, ICS export, greeting templates, CSV preview/deduplication and optimistic locking. For large accounts, add PostgreSQL trigram indexes for contains-search after measuring real query plans. Add React interaction/accessibility tests and Playwright end-to-end coverage, and pin container digests. The npm lockfile is included for reproducible frontend dependency installation.

## AI tool usage declaration

OpenAI ChatGPT/Codex assisted with interpreting the brief, drafting the backend and frontend implementation, date-policy design, test cases, documentation and code review. The author must review, run and understand the code before submission and be prepared to explain or change it during the review call. The verification limitations above are stated explicitly; no unavailable build or integration run is claimed as passed.

## Submission

The package includes `/backend`, `/frontend`, Flyway scripts, tests, `.env.example`, Compose and a local Git history with separate implementation commits. Submit a GitHub repository with that history or the provided zip; invite only the reviewer named in the assignment email. No application has been emailed or submitted automatically.

The zip includes `history.bundle` to preserve commits during transfer. After extraction, restore a full Git checkout with:

```sh
git clone history.bundle birthday-reminder-with-history
```

Run that command from the extracted `birthday-reminder` folder. The new checkout contains the source and meaningful commits. Keep `.env` private when pushing to your own GitHub repository.
