-- Arquivos anexados (materiais de aula, atividades e entregas dos alunos).
-- Armazenados no próprio PostgreSQL para não depender de disco local do servidor.
CREATE TABLE stored_file (
    id            UUID PRIMARY KEY,
    original_name VARCHAR(255) NOT NULL,
    content_type  VARCHAR(150) NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    data          BYTEA        NOT NULL,
    uploaded_by   UUID         NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    content_id    UUID,

    CONSTRAINT fk_stored_file_user FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_stored_file_content FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE
);

CREATE INDEX idx_stored_file_content ON stored_file(content_id);
