-- Biblioteca de atividades: abas (categoria) -> pastas (tema) -> atividades.

CREATE TABLE activity_topic (
    id          UUID PRIMARY KEY,
    teacher_id  UUID         NOT NULL,
    category    VARCHAR(30)  NOT NULL CHECK (category IN ('GRAMMAR', 'VOCABULARY', 'SKILLS')),
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    audience    VARCHAR(20)  NOT NULL DEFAULT 'ALL' CHECK (audience IN ('KIDS', 'TEENS', 'ADULTS', 'ALL')),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP,

    CONSTRAINT fk_activity_topic_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id) ON DELETE CASCADE
);

CREATE TABLE activity (
    id            UUID PRIMARY KEY,
    topic_id      UUID         NOT NULL,
    type          VARCHAR(30)  NOT NULL CHECK (type IN ('EXPLANATION', 'VIDEO', 'WRITING_EXERCISE', 'WORDWALL_GAME',
                                                         'NOTEBOOK_EXERCISE', 'QUIZ', 'KNOWLEDGE_TEST')),
    title         VARCHAR(255) NOT NULL,
    instructions  TEXT,
    content       TEXT,
    external_url  VARCHAR(1000),
    points        INTEGER      NOT NULL DEFAULT 0 CHECK (points >= 0),
    available_at  DATE,
    due_date      DATE,
    weekly_review BOOLEAN      NOT NULL DEFAULT FALSE,
    status        VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED')),
    order_index   INTEGER      NOT NULL DEFAULT 0,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP,

    CONSTRAINT fk_activity_topic FOREIGN KEY (topic_id) REFERENCES activity_topic(id) ON DELETE CASCADE,
    CONSTRAINT ck_activity_dates CHECK (due_date IS NULL OR available_at IS NULL OR due_date >= available_at)
);

CREATE INDEX idx_activity_topic_teacher_category ON activity_topic(teacher_id, category);
CREATE INDEX idx_activity_topic ON activity(topic_id);
CREATE INDEX idx_activity_due_date ON activity(due_date);

ALTER TABLE stored_file ADD COLUMN activity_id UUID;
ALTER TABLE stored_file ADD CONSTRAINT fk_stored_file_activity
    FOREIGN KEY (activity_id) REFERENCES activity(id) ON DELETE CASCADE;
CREATE INDEX idx_stored_file_activity ON stored_file(activity_id);
