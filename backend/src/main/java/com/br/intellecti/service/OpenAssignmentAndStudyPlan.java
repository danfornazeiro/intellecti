package com.br.intellecti.service;

import com.br.intellecti.dto.assignment.OpenedAssignmentMapper;
import com.br.intellecti.dto.assignment.OpenedStudyPlanResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OpenAssignmentAndStudyPlan {

    private final AssignmentService assignmentService;
    private final OpenedAssignmentMapper openedAssignmentMapper;

    public OpenAssignmentAndStudyPlan(AssignmentService assignmentService,
                                      OpenedAssignmentMapper openedAssignmentMapper) {
        this.assignmentService = assignmentService;
        this.openedAssignmentMapper = openedAssignmentMapper;
    }

    /** Abre a atribuição do aluno logado e devolve o plano de estudo completo. */
    @Transactional(readOnly = true)
    public OpenedStudyPlanResponseDTO loadStudyPlan(UUID assignmentStudentId, String username) {
        return openedAssignmentMapper.toDTO(
                assignmentService.findOwnedStudentAssignment(assignmentStudentId, username));
    }
}
