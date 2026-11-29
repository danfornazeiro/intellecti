-- Resposta do aluno à questão de fixação de cada conteúdo.
ALTER TABLE student_progress
    ADD COLUMN answer TEXT,
    ADD COLUMN correct BOOLEAN,
    ADD COLUMN points_earned INTEGER NOT NULL DEFAULT 0;

CREATE INDEX IF NOT EXISTS idx_student_progress_student_assignment
    ON student_progress(student_id, assignment_id);
