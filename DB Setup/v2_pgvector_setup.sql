-- Enable pgvector extension for native vector operations
CREATE EXTENSION IF NOT EXISTS vector;

-- Table for storing student resume feature embeddings
CREATE TABLE IF NOT EXISTS student_vectors (
    student_id BIGINT PRIMARY KEY REFERENCES students(student_id) ON DELETE CASCADE,
    embedding_text TEXT NOT NULL,
    embedding vector(384) NOT NULL,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Table for storing job/placement drive requirement embeddings
CREATE TABLE IF NOT EXISTS job_vectors (
    drive_id BIGINT PRIMARY KEY REFERENCES placement_drives(drive_id) ON DELETE CASCADE,
    embedding_text TEXT NOT NULL,
    embedding vector(384) NOT NULL,
    updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Table for caching computed recommendations and fit breakdown
CREATE TABLE IF NOT EXISTS student_job_recommendations (
    recommendation_id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL REFERENCES students(student_id) ON DELETE CASCADE,
    drive_id BIGINT NOT NULL REFERENCES placement_drives(drive_id) ON DELETE CASCADE,
    similarity_score DOUBLE PRECISION NOT NULL,
    skill_match_percentage DOUBLE PRECISION NOT NULL,
    overall_fit_score DOUBLE PRECISION NOT NULL,
    calculated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_student_drive UNIQUE (student_id, drive_id)
);

-- HNSW Vector Index for fast cosine similarity search (<=> operator)
CREATE INDEX IF NOT EXISTS idx_student_vectors_embedding ON student_vectors USING hnsw (embedding vector_cosine_ops);
CREATE INDEX IF NOT EXISTS idx_job_vectors_embedding ON job_vectors USING hnsw (embedding vector_cosine_ops);
