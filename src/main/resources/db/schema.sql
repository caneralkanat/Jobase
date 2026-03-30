-- Jobase Schema
-- PostgreSQL 16+ with pgvector 0.8.2

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE companies (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        TEXT NOT NULL,
    website     TEXT,
    metadata    JSONB,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE jobs (
    id              INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id      INT NOT NULL REFERENCES companies(id),
    title           TEXT NOT NULL,
    description     TEXT NOT NULL,
    location        TEXT NOT NULL,
    job_type        TEXT NOT NULL CHECK (job_type IN ('remote', 'hybrid', 'onsite')),
    salary_min      NUMERIC(10,2),
    salary_max      NUMERIC(10,2),
    tags            TEXT[],
    requirements    JSONB,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    embedding       VECTOR(768),
    search_vector   TSVECTOR GENERATED ALWAYS AS (
                        to_tsvector('english', title || ' ' || description)
                    ) STORED,
    posted_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMPTZ,

    CONSTRAINT salary_range_check CHECK (salary_max >= salary_min)
);

CREATE TABLE applications (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    job_id      INT NOT NULL REFERENCES jobs(id),
    applicant   TEXT NOT NULL,
    email       TEXT NOT NULL,
    status      TEXT NOT NULL DEFAULT 'pending'
                CHECK (status IN ('pending', 'reviewed', 'rejected', 'accepted')),
    applied_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (job_id, email)
);

-- Indexes
-- Semantic search (pgvector HNSW)
CREATE INDEX idx_jobs_embedding
    ON jobs USING hnsw (embedding vector_cosine_ops);

-- Full-text search
CREATE INDEX idx_jobs_fts
    ON jobs USING GIN(search_vector);

-- Tag filtering
CREATE INDEX idx_jobs_tags
    ON jobs USING GIN(tags);

-- Company lookup
CREATE INDEX idx_jobs_company
    ON jobs(company_id);

-- Partial index: most queries only touch active jobs
CREATE INDEX idx_jobs_active
    ON jobs(posted_at DESC) WHERE is_active = TRUE;

-- Application lookups
CREATE INDEX idx_applications_job
    ON applications(job_id);