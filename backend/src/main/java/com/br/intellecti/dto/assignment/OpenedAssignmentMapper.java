package com.br.intellecti.dto.assignment;

import com.br.intellecti.dto.lessons.mapper.StudyPlanMapper;
import com.br.intellecti.dto.progress.AssignmentProgressDTO;
import com.br.intellecti.models.lessons.AssignmentStudent;
import org.springframework.stereotype.Component;

@Component
public class OpenedAssignmentMapper {

    private final StudyPlanMapper studyPlanMapper;

    public OpenedAssignmentMapper(StudyPlanMapper studyPlanMapper) {
        this.studyPlanMapper = studyPlanMapper;
    }

    public OpenedStudyPlanResponseDTO toDTO(AssignmentStudent assignmentStudent, AssignmentProgressDTO progress) {
        return new OpenedStudyPlanResponseDTO(
                studyPlanMapper.toStudentDTO(assignmentStudent.getAssignment().getStudyPlan()),
                progress,
                assignmentStudent.getAssignment().getAvailableAt(),
                assignmentStudent.getAssignment().getDueDate()
        );
    }
}
