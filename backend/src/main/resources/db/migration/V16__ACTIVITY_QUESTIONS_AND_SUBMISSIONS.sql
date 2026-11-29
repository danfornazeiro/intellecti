-- Questões de quiz/teste de conhecimento e entregas dos alunos.

CREATE TABLE activity_question (
    id             UUID PRIMARY KEY,
    activity_id    UUID        NOT NULL,
    statement      TEXT        NOT NULL,
    question_type  VARCHAR(20) NOT NULL CHECK (question_type IN ('MULTIPLE_CHOICE', 'TRUE_FALSE', 'SHORT_ANSWER')),
    correct_answer TEXT        NOT NULL,
    explanation    TEXT,
    points         INTEGER     NOT NULL DEFAULT 1 CHECK (points >= 0),
    order_index    INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT fk_activity_question_activity FOREIGN KEY (activity_id) REFERENCES activity(id) ON DELETE CASCADE
);
CREATE INDEX idx_activity_question_activity ON activity_question(activity_id);

CREATE TABLE activity_question_option (
    question_id  UUID    NOT NULL,
    option_order INTEGER NOT NULL,
    option_text  TEXT    NOT NULL,

    PRIMARY KEY (question_id, option_order),
    CONSTRAINT fk_question_option_question FOREIGN KEY (question_id) REFERENCES activity_question(id) ON DELETE CASCADE
);

CREATE TABLE activity_submission (
    id           UUID PRIMARY KEY,
    activity_id  UUID        NOT NULL,
    student_id   UUID        NOT NULL,
    answer_text  TEXT,
    status       VARCHAR(20) NOT NULL CHECK (status IN ('SUBMITTED', 'GRADED')),
    score        INTEGER,
    max_score    INTEGER     NOT NULL DEFAULT 0,
    feedback     TEXT,
    submitted_at TIMESTAMP   NOT NULL,
    graded_at    TIMESTAMP,

    CONSTRAINT fk_submission_activity FOREIGN KEY (activity_id) REFERENCES activity(id) ON DELETE CASCADE,
    CONSTRAINT fk_submission_student FOREIGN KEY (student_id) REFERENCES student(id) ON DELETE CASCADE,
    CONSTRAINT uk_submission_activity_student UNIQUE (activity_id, student_id)
);
CREATE INDEX idx_submission_student ON activity_submission(student_id);

CREATE TABLE activity_submission_answer (
    id            UUID PRIMARY KEY,
    submission_id UUID    NOT NULL,
    question_id   UUID    NOT NULL,
    answer        TEXT,
    correct       BOOLEAN NOT NULL DEFAULT FALSE,
    points_earned INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT fk_submission_answer_submission FOREIGN KEY (submission_id) REFERENCES activity_submission(id) ON DELETE CASCADE,
    CONSTRAINT fk_submission_answer_question FOREIGN KEY (question_id) REFERENCES activity_question(id) ON DELETE CASCADE
);

ALTER TABLE stored_file ADD COLUMN submission_id UUID;
ALTER TABLE stored_file ADD CONSTRAINT fk_stored_file_submission
    FOREIGN KEY (submission_id) REFERENCES activity_submission(id) ON DELETE CASCADE;
CREATE INDEX idx_stored_file_submission ON stored_file(submission_id);
