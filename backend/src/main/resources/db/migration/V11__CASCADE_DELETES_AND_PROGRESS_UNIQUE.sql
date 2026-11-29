-- Exclusões em cascata: remover um plano/atribuição remove automaticamente tudo que depende dele.

ALTER TABLE days DROP CONSTRAINT fk_days_study_plan;
ALTER TABLE days ADD CONSTRAINT fk_days_study_plan
    FOREIGN KEY (study_plan_id) REFERENCES study_plan(id) ON DELETE CASCADE;

ALTER TABLE contents DROP CONSTRAINT fk_contents_day;
ALTER TABLE contents ADD CONSTRAINT fk_contents_day
    FOREIGN KEY (day_id) REFERENCES days(id) ON DELETE CASCADE;

ALTER TABLE assignments DROP CONSTRAINT fk_assignment_study_plan;
ALTER TABLE assignments ADD CONSTRAINT fk_assignment_study_plan
    FOREIGN KEY (study_plan_id) REFERENCES study_plan(id) ON DELETE CASCADE;

ALTER TABLE assignment_student DROP CONSTRAINT fk_assignment_student_assignment;
ALTER TABLE assignment_student ADD CONSTRAINT fk_assignment_student_assignment
    FOREIGN KEY (assignment_id) REFERENCES assignments(id) ON DELETE CASCADE;

ALTER TABLE student_progress DROP CONSTRAINT fk_student_progress_assignment;
ALTER TABLE student_progress ADD CONSTRAINT fk_student_progress_assignment
    FOREIGN KEY (assignment_id) REFERENCES assignments(id) ON DELETE CASCADE;

ALTER TABLE student_progress DROP CONSTRAINT fk_student_progress_content;
ALTER TABLE student_progress ADD CONSTRAINT fk_student_progress_content
    FOREIGN KEY (content_id) REFERENCES contents(id) ON DELETE CASCADE;

-- Um aluno não pode receber a mesma atribuição duas vezes.
ALTER TABLE assignment_student
    ADD CONSTRAINT uk_assignment_student UNIQUE (assignment_id, student_id);

-- Um registro de progresso por aluno + atribuição + conteúdo.
ALTER TABLE student_progress
    ADD CONSTRAINT uk_student_progress UNIQUE (student_id, assignment_id, content_id);

CREATE INDEX IF NOT EXISTS idx_assignments_due_date ON assignments(due_date);
CREATE INDEX IF NOT EXISTS idx_study_plan_teacher ON study_plan(teacher_id);
