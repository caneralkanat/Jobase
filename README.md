# Jobase

A job board with semantic search powered by PostgreSQL and pgvector. Search by meaning, not just keywords.

## What it does

Standard job boards match exact keywords. Jobase uses AI embeddings to understand meaning — searching "backend engineer" also surfaces "server-side developer" and "API specialist" roles. It also supports traditional keyword search and combines both approaches with hybrid search.

## Tech stack

- **Backend**: Spring Boot 3.4, Spring Data JPA, Hibernate 6
- **Database**: PostgreSQL 16 + pgvector 0.8.2
- **Search**: Full-text search (GIN index) + vector similarity search (HNSW index)
- **Infrastructure**: Docker, Docker Compose
- **Frontend**: Vanilla HTML/CSS/JS

## PostgreSQL features demonstrated

| Feature | Where |
|---|---|
| `VECTOR(768)` type + HNSW index | `schema.sql`, `JobRepository` |
| Full-text search with `tsvector` + GIN index | `schema.sql`, `searchByKeyword` |
| Hybrid search (FTS + vector) | `JobRepository.hybridSearch` |
| `JSONB` column with GIN index | `jobs.requirements`, `companies.metadata` |
| PostgreSQL arrays (`text[]`) with GIN index | `jobs.tags` |
| `GENERATED ALWAYS AS IDENTITY` | All primary keys |
| `TIMESTAMPTZ` for timezone-aware timestamps | `jobs.posted_at`, `applications.applied_at` |
| `GENERATED ALWAYS AS ... STORED` | `jobs.search_vector` |
| Partial index | `idx_jobs_active` — indexes only active jobs |
| Covering index | `idx_jobs_active` — ordered by `posted_at DESC` |
| `UNIQUE` constraint | `applications(job_id, email)` — prevents duplicate applications |
| `CHECK` constraint | `job_type`, `status`, `salary_range_check` |
| Transactional writes | `ApplicationService.apply()` with `@Transactional` |

## Schema design decisions

**Why `TIMESTAMPTZ` over `TIMESTAMP`?**
`TIMESTAMPTZ` stores in UTC and converts to the session timezone on retrieval. This means `posted_at` displays correctly regardless of where the user or server is located. `TIMESTAMP` stores whatever value you give it with no timezone awareness — a footgun in any multi-timezone system.

**Why a partial index on `is_active`?**
95%+ of queries filter `WHERE is_active = TRUE`. Indexing all rows including inactive ones wastes space and slows lookups. `idx_jobs_active` only indexes active jobs, making it smaller, faster, and more cache-friendly.

**Why `GENERATED ALWAYS AS ... STORED` for `search_vector`?**
Without it, you'd need to manually update `search_vector` every time `title` or `description` changes — error-prone and easy to forget. `STORED` means PostgreSQL computes and persists the `tsvector` automatically on insert/update. Zero maintenance, always consistent.

**Why HNSW over IVFFlat?**
HNSW (Hierarchical Navigable Small World) builds an index that can be queried immediately, even on an empty table. IVFFlat requires a full table scan first to cluster vectors, meaning you need data before building the index. HNSW also delivers better query accuracy at equivalent speeds. For new projects, HNSW is always the right choice.

**Why `UNIQUE (job_id, email)` on applications?**
This is a composite unique constraint — it prevents the same email from applying to the same job twice, while allowing the same email to apply to different jobs. PostgreSQL enforces this at the database level, making it race-condition safe regardless of how many concurrent requests arrive.

## Key queries

**Semantic search:**
```sql
SELECT * FROM jobs
WHERE is_active = TRUE
ORDER BY embedding <=> CAST(:embedding AS vector)
LIMIT 10;
```

**Hybrid search (keyword filter + vector ranking):**
```sql
SELECT * FROM jobs
WHERE is_active = TRUE
AND search_vector @@ plainto_tsquery('english', :keyword)
ORDER BY embedding <=> CAST(:embedding AS vector)
LIMIT 10;
```

**Full-text search:**
```sql
SELECT * FROM jobs
WHERE is_active = TRUE
AND search_vector @@ plainto_tsquery('english', :keyword)
ORDER BY posted_at DESC
LIMIT 20;
```

**Safe concurrent application (transaction):**
```sql
BEGIN;
SELECT id FROM jobs WHERE id = ? AND is_active = TRUE FOR UPDATE;
INSERT INTO applications (job_id, applicant, email) VALUES (?, ?, ?);
COMMIT;
```

## Running locally

**Prerequisites:** Docker, Docker Compose

```bash
git clone https://github.com/yourusername/jobase
cd jobase
cp .env.example .env
docker-compose up -d
./mvnw spring-boot:run
```

Open `frontend/index.html` in your browser.

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/jobs` | All active jobs with company names |
| `GET` | `/api/jobs/search?keyword=x` | Full-text search |
| `POST` | `/api/jobs/{id}/apply?applicant=x&email=x` | Apply for a job |

## Project structure

```
jobase/
├── docker-compose.yml
├── .env.example
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── app.js
└── src/main/
    ├── java/com/jobase/
    │   ├── controller/
    │   ├── service/
    │   ├── repository/
    │   ├── model/
    │   └── dto/
    └── resources/
        ├── application.properties
        └── db/
            ├── schema.sql
            └── seed.sql
```