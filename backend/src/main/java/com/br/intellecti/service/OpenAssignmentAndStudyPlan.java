package com.br.intellecti.service;

import com.br.intellecti.dto.assignment.OpenedAssignmentMapper;
import com.br.intellecti.dto.assignment.OpenedStudyPlanResponseDTO;
import com.br.intellecti.models.lessons.AssignmentStudent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OpenAssignmentAndStudyPlan {

    private final AssignmentService assignmentService;
    private final StudentProgressService progressService;
    private final OpenedAssignmentMapper openedAssignmentMapper;

    public OpenAssignmentAndStudyPlan(AssignmentService assignmentService,
                                      StudentProgressService progressService,
                                      OpenedAssignmentMapper openedAssignmentMapper) {
        this.assignmentService = assignmentService;
        this.progressService = progressService;
        this.openedAssignmentMapper = openedAssignmentMapper;
    }

    /** Abre a atribuição do aluno logado e devolve o plano completo com o progresso dele. */
    @Transactional(readOnly = true)
    public OpenedStudyPlanResponseDTO loadStudyPlan(UUID assignmentStudentId, String username) {
        AssignmentStudent assignmentStudent = assignmentService.findOwnedStudentAssignment(assignmentStudentId, username);
        return openedAssignmentMapper.toDTO(assignmentStudent, progressService.toProgressDTO(assignmentStudent));
    }
}
