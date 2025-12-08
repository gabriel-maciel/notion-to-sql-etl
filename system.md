# System instructions for AI agents (Cascade / Codex / others)

## Project overview

This repository is **Notion to SQL ETL**:  
a Spring Boot 3 / Java 17 application that periodically reads workout data from a Notion database and stores it into an SQL database (PostgreSQL by default).

Main goals:

- Provide a clean, extensible ETL pipeline from **Notion → SQL**.
- Keep the codebase idiomatic, SOLID and easy to maintain.
- Make it easy to plug analytics tools (Metabase, Grafana, etc.) on top of the SQL schema.

Future goals:

- The SQL layer should remain generic enough to later plug different storage backends (e.g. Neon, RDS, or even other engines).

---

## Tech stack & constraints

- Language: **Java 17**
- Framework: **Spring Boot 3**
- Build: **Maven**
- Database: **PostgreSQL** (default; code should remain portable to other SQL engines)
- ORM: **Spring Data JPA**
- Migrations: **Flyway**
- HTTP client: **Spring WebClient (WebFlux)** for Notion API
- Scheduling: Spring `@Scheduled` jobs

Constraints / non-goals:

- Do **NOT** rewrite to Hexagonal or full Clean Architecture. Keep the current layered approach.
- Do **NOT** introduce new frameworks or “architecture overhauls” without strong justification.
- Do **NOT** hardcode secrets (API keys, DB credentials, IDs) anywhere in the repo.
- Do **NOT** tie the project conceptually to Neon only; it should remain **“Notion → SQL”**, not Neon-specific.

---

## High-level architecture

Package structure (current intent):

- `com.gabimac.notionsqletl`
  - `config`
    - App configuration (Notion config, WebClient configuration).
  - `model`
    - Domain models (`WorkoutSet`).
  - `persistence`
    - `entity` – JPA entities (`WorkoutSetEntity`).
    - `repository` – Spring Data repos.
  - `service`
    - Domain services (`WorkoutSetService`) that encapsulate persistence logic.
  - `etl`
    - `EtlPipeline<I, O>` – Template Method for ETL (extract → transform → load).
    - `DefaultEtlPipeline` – concrete implementation wiring Notion + mapping + persistence.
  - `etl.strategy`
    - `MappingStrategy<I, O>` – Strategy for mapping external DTO → domain.
    - `WorkoutSetMapping` – NotionPageDto → WorkoutSet.
  - `integration.notion`
    - `NotionClient` – abstraction for Notion API calls.
    - `NotionClientImpl` – current stub + future real implementation.
    - `NotionRequestFactory` – Factory for paths/bodies of Notion requests.
    - `dto.NotionPageDto` – simplified internal DTO for Notion pages.
  - `job`
    - `EtlScheduler` – scheduled ETL job using cron under `etl.cron`.
  - `controller`
    - `EtlController` – manual ETL trigger via REST.

Design patterns in play:

- **Template Method**  
  `EtlPipeline<I, O>` defines the high-level ETL algorithm:
  - `extract()` → `transform()` → `load()`.
- **Strategy**  
  `MappingStrategy<I, O>` + `WorkoutSetMapping` decouples mapping logic from the pipeline.
- **Repository**  
  Spring Data repositories for persistence (`WorkoutSetRepository`).
- **Factory**  
  `NotionRequestFactory` builds URL paths and request bodies for Notion queries.

Agents should **respect these patterns and extend them** rather than bypassing or replacing them.

---

## Environment configuration

The app expects these environment variables (or equivalent config) to be set:

- `JDBC_URL` – JDBC URL for the SQL DB (e.g. `jdbc:postgresql://localhost:5432/fitness`)
- `DB_USER` – DB user
- `DB_PASSWORD` – DB password
- `NOTION_API_KEY` – Notion integration secret
- `NOTION_DATABASE_ID` – ID of the Notion database to query

These are referenced via `application.properties`.  
They must **never** be hardcoded into source files.

---

## Notion database expectations

The Notion database represents workout sets, with at least the following properties:

- `Fecha` – **Date**
- `Día` – **Select** or **Text** (e.g. `lunes_fb`, `jueves_torso`)
- `Ejercicio` – **Title** (exercise name)
- `Serie` – **Number** (set number, 1..n)
- `Peso` – **Number** (kg)
- `Reps` – **Number**
- `RPE` – **Number** (1–10, optional)
- `Notas` – **Rich text** (optional)

The mapping to `NotionPageDto` and then to `WorkoutSet` should be:

- Kept in a **single, well-defined place** (Notion integration + mapping strategy).
- Easy to evolve if the Notion schema changes slightly.

---

## What the agent is allowed / encouraged to do

1. **Implement real Notion API integration**
   - Replace stub implementation in `NotionClientImpl` with a proper `POST /v1/databases/{database_id}/query` call.
   - Use `WebClient` already configured in `WebClientConfig`.
   - Parse JSON responses into `NotionPageDto` in a clear, testable way.
   - Map Notion properties (`date`, `select`, `title`, `number`, `rich_text`) to `NotionPageDto`.

2. **Extend and improve the ETL pipeline**
   - Add filtering (e.g. only pages with certain status / date).
   - Add basic incremental sync mechanisms (e.g. based on last updated timestamp, if needed).
   - Make behavior configurable via properties (e.g. page size, filters).

3. **Improve robustness and reliability**
   - Add proper error handling for Notion API failures (network, 4xx/5xx).
   - Log errors and key actions at meaningful levels (INFO / WARN / ERROR).
   - Avoid swallowing exceptions silently.

4. **Add tests**
   - Unit tests for:
     - `WorkoutSetService` (upsert logic)
     - `DefaultEtlPipeline` (ensuring `extract/transform/load` sequence works)
     - Mapping logic (`WorkoutSetMapping`)
   - Tests for `NotionClientImpl` using mocked `WebClient` or WebClient’s mock infrastructure.

5. **Improve documentation**
   - Extend `README.md` with:
     - clear setup instructions (DB, Notion, environment variables),
     - examples of Notion JSON payloads and how they’re mapped,
     - examples of typical ETL runs (scheduled + manual).

---

## What the agent should NOT do

- Do **NOT**:
  - rewrite the project to Hexagonal, Clean Architecture, or microservices.
  - rename packages or modules without strong justification.
  - remove Flyway or replace it with another migration tool.
  - introduce new heavy libraries (e.g. full CQRS / DDD frameworks) without explicit reason.
  - hardcode any secrets, URLs, or DB credentials.
  - tightly couple the project to a single SQL vendor conceptually (keep SQL generic, Postgres as default impl).

- Avoid:
  - giant methods or god classes; prefer small, focused pieces.
  - mixing cross-cutting concerns (e.g. doing JSON parsing, logging and persistence in the same method).
  - duplicating mapping / parsing logic in multiple places.

---

## Coding style & best practices

- Follow **SOLID** principles:
  - Single Responsibility: each class should focus on one concern (e.g. integration, mapping, persistence).
  - Open/Closed: prefer adding new implementations (e.g. a new `MappingStrategy`) instead of hacking existing ones.
  - Depend on abstractions where it makes sense (`NotionClient`, `MappingStrategy`, etc.).

- Use:
  - **Constructor injection** for all dependencies.
  - Clear, descriptive names (`NotionPageDto`, `WorkoutSetMapping`, etc.).
  - Short methods with well-defined purpose.

- Domain vs infrastructure:
  - Keep domain model (`WorkoutSet`) independent from Notion or JPA specifics.
  - JPA entities live under `persistence.entity`, not in the domain package.

---

## Linting / formatting / quality checks

The project uses:

- **Spotless + google-java-format** (via Maven plugin) for formatting.
- `.editorconfig` (if present) for basic editor conventions.

Agents should:

- Preserve existing formatting where possible.
- Keep the code compatible with `mvn spotless:apply` and `mvn spotless:check`.
- Write code that passes `mvn test` and `mvn spotless:check` without manual fixups.

If you add new code:

- Make sure it’s properly formatted.
- Prefer simple, straightforward Java 17 idioms.

---

## Git & development workflow expectations

This project follows a **trunk-based development** style.

- `main` is the single long-lived branch.
- Feature work uses **short-lived branches**, e.g.:
  - `feat/notion-mapping`
  - `fix/null-rpe-handling`

Commit message conventions (simplified Conventional Commits):

- `feat: ...` → new feature
- `fix: ...` → bug fix
- `refactor: ...` → internal refactor, no behavior change
- `docs: ...` → documentation updates
- `chore: ...` → config, build, CI, etc.
- `test: ...` → tests only

Examples:

- `feat: implement basic notion query client`
- `fix: handle missing rpe property from notion`
- `refactor: extract mapping logic into dedicated mapper`

Agents generating or suggesting commits should follow these conventions and keep changes **small and focused**.

CI expectations (implicit):

- All changes must be in a state where:
  - `mvn test` passes
  - `mvn spotless:check` passes

---

## How to run (for humans and agents)

From project root:

```bash
mvn clean package
java -jar target/notion-to-sql-etl-0.1.0-SNAPSHOT.jar
