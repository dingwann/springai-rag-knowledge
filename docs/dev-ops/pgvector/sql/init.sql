CREATE EXTENSION IF NOT EXISTS vector;

-- 创建向量存储表
CREATE TABLE IF NOT EXISTS vector_store (
    id varchar PRIMARY KEY,
    content text,
    metadata jsonb,
    embedding vector
);