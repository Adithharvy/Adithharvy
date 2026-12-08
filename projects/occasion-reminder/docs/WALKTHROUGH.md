# Review-call preparation

Run the application and read each implementation before using this guide. Be candid about AI assistance and verification status.

## A two-minute demo

1. Log in and show today's occasions and the next 30 days. Explain that today's date comes from the server's configured timezone.
2. Add a person with a birthday and optional original year. Open their occasion, change the notes, save, and refresh to show persistence.
3. Search for a person and filter by category/month. Switch to the calendar and click an event to edit it.
4. Import the downloadable CSV. Show the leap-day example and an unknown original year. Explain the 28 February observation rule.
5. Log out and enter a different account. Show that reminders are private.

## Be able to explain these files

| Area | Files | Explanation |
| --- | --- | --- |
| Authentication | `SecurityConfig`, `AuthService` | BCrypt verifies passwords; JWT subject identifies the owner; signature/issuer/expiry validated before controllers run |
| Schema | `V1__schema.sql` | User → people → occasions; DB constraints backstop application validation; Flyway versions schema changes |
| Date policy | `AnnualDates`, `Recurrence` | Build a date in the target year; clamp leap day; include today; otherwise advance one year |
| Read queries | `OccasionQueries` | Owner-scoped join; compute dates, filter, order, then paginate in SQL |
| Write path | `OccasionController`, `OccasionService` | Validate DTO → verify owned person → save within transaction → return computed DTO |
| CSV | `CsvImportService` | Parse and validate all bounded rows before writing; transaction gives all-or-nothing behaviour |
| React | `App`, `Views`, `OccasionForm` | Hooks fetch backend data, show states and update after mutation; localStorage keeps a bounded session across refresh |
| Tests | date vectors, service/import tests, integration tests | Independent expected dates, negative cases, mocked ownership rules and real PostgreSQL parity checks |

## Questions to practise

**Why not store birthdays as timestamps?** The event belongs to a calendar day and repeats annually. A UTC timestamp can shift the day in another timezone, and a fabricated year would imply a false age. Month/day plus optional original year matches the domain.

**What happens on 29 February?** In 2027 it is observed on 28 February; in 2028 on 29 February. After the observed date passes, calculate the next year's observed date. Gregorian centuries divisible by 100 must also be divisible by 400 to be leap years.

**Why calculate dates before pagination?** Fetching a page ordered by stored month/day and then sorting it in React would omit January birthdays from a December upcoming page. The database must sort by the actual next occurrence before LIMIT/OFFSET.

**Why have the date policy in Java and SQL?** Java needs it for write response DTOs, while SQL needs it for correct efficient read pagination. The shared CSV test vectors check both. A future refactor could return writes through the same read query to reduce duplication.

**Can someone send another user's person ID?** The service looks up the person by both ID and JWT owner. A foreign ID returns 404. Every read/update/delete similarly scopes by owner.

**What if the tenth CSV row is invalid?** All rows are checked before writes, and the import has one transaction. The whole import fails; no partial records remain.

**Is logging out server-side revocation?** No. The token is removed from the browser but remains valid until its eight-hour expiry. Production improvements include short-lived tokens, secure refresh-token rotation and revocation.

**Why localStorage?** It makes refresh persistence straightforward within the evaluation scope. Explain the XSS tradeoff honestly and how HttpOnly secure cookies would change the authentication and CSRF design.

**What is missing?** Optional lead times, notifications, ICS and greetings. Also clearly distinguish executed helper/date checks from full Maven/PostgreSQL/build/browser verification until you have run them.

## Likely live changes

- Change the leap-day rule to 1 March: update Java and SQL functions through a new migration, then change shared expected-date vectors. Do not edit an already-applied migration in a shared deployment.
- Add an occasion type: change enum, migrate the DB check constraint, update form options and CSV documentation, then test create/import.
- Add a “next 7 days” filter: use server today and today + 7; define whether today is separate; verify inclusion of the seventh day and a year boundary.
- Add a field: migrate the schema first, update entity/DTO/validation, then form and tests. Explain default/backfill behaviour for existing rows.
