package com.br.intellecti.dto.assignment;

import com.br.intellecti.dto.lessons.mapper.StudyPlanMapper;
import com.br.intellecti.models.lessons.AssignmentStudent;
import org.springframework.stereotype.Component;

@Component
public class OpenedAssignmentMapper {

    private final StudyPlanMapper studyPlanMapper;

    public OpenedAssignmentMapper(StudyPlanMapper studyPlanMapper) {
        this.studyPlanMapper = studyPlanMapper;
    }

    public OpenedStudyPlanResponseDTO toDTO(AssignmentStudent assignmentStudent) {
        return new OpenedStudyPlanResponseDTO(
                studyPlanMapper.toStudentDTO(assignmentStudent.getAssignment().getStudyPlan())
        );
    }
}
