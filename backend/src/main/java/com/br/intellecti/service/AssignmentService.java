package com.br.intellecti.service;

import com.br.intellecti.dto.assignment.withStudents.mapper.AssignmentMapper;
import com.br.intellecti.dto.assignment.withStudents.request.AssignmentRequestDTO;
import com.br.intellecti.dto.assignment.withStudents.response.AssignmentResponseDTO;
import com.br.intellecti.dto.assignment.withoutStudents.response.AssignmentStudentResponseDTO;
import com.br.intellecti.dto.assignment.withoutStudents.response.mapper.AssignmentStudentMapper;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.enums.AssignmentStatus;
import com.br.intellecti.models.enums.StudyPlanStatus;
import com.br.intellecti.models.lessons.Assignment;
import com.br.intellecti.models.lessons.AssignmentStudent;
import com.br.intellecti.models.lessons.StudyPlans;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.models.users.Teacher;
import com.br.intellecti.repository.AssignmentRepository;
import com.br.intellecti.repository.AssignmentStudentRepository;
import com.br.intellecti.repository.StudentRepository;
import com.br.intellecti.repository.StudyPlanRepository;
import com.br.intellecti.repository.TeacherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class AssignmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final TeacherRepository teacherRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final StudentRepository studentRepository;
    private final AssignmentStudentRepository assignmentStudentRepository;
    private final AssignmentMapper assignmentMapper;
    private final AssignmentStudentMapper assignmentStudentMapper;
    private final Clock clock;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             TeacherRepository teacherRepository,
                             StudyPlanRepository studyPlanRepository,
                             StudentRepository studentRepository,
                             AssignmentStudentRepository assignmentStudentRepository,
                             AssignmentMapper assignmentMapper,
                             AssignmentStudentMapper assignmentStudentMapper,
                             Clock clock) {
        this.assignmentRepository = assignmentRepository;
        this.teacherRepository = teacherRepository;
        this.studyPlanRepository = studyPlanRepository;
        this.studentRepository = studentRepository;
        this.assignmentStudentRepository = assignmentStudentRepository;
        this.assignmentMapper = assignmentMapper;
        this.assignmentStudentMapper = assignmentStudentMapper;
        this.clock = clock;
    }

    @Transactional
    public UUID createAssignment(String username, AssignmentRequestDTO dto) {
        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado."));
        StudyPlans studyPlan = studyPlanRepository.findById(dto.studyPlanId())
                .orElseThrow(() -> new NotFoundException("Plano de estudo não encontrado."));

        if (!studyPlan.getTeacher().getId().equals(teacher.getId())) {
            throw new ForbiddenException("Você só pode atribuir os seus próprios planos de estudo.");
        }
        if (studyPlan.getStudyPlanStatus() != StudyPlanStatus.PUBLISHED) {
            throw new BadRequestException("Publique o plano de estudo antes de atribuí-lo aos alunos.");
        }
        if (dto.dueDate().isBefore(dto.availableAt())) {
            throw new BadRequestException("O prazo final não pode ser anterior à data de início.");
        }
        if (dto.dueDate().isBefore(LocalDate.now(clock))) {
            throw new BadRequestException("O prazo final já passou.");
        }

        Assignment assignment = new Assignment();
        assignment.setTeacher(teacher);
        assignment.setStudyPlan(studyPlan);
        assignment.setAvailableAt(dto.availableAt());
        assignment.setDueDate(dto.dueDate());
        assignment.setStatus(AssignmentStatus.PUBLISHED);

        for (UUID studentId : new LinkedHashSet<>(dto.students())) {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new NotFoundException("Aluno não encontrado: " + studentId));
            AssignmentStudent assignmentStudent = new AssignmentStudent();
            assignmentStudent.setAssignment(assignment);
            assignmentStudent.setStudent(student);
            assignmentStudent.setCompleted(false);
            assignmentStudent.setPercentage(0D);
            assignment.getStudents().add(assignmentStudent);
        }
        return assignmentRepository.save(assignment).getId();
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponseDTO> getAllAssignments(String username) {
        return assignmentRepository.findByTeacherUserUsernameOrderByDueDateAsc(username).stream()
                .map(assignmentMapper::toDTO)
                .toList();
    }

    /**
     * Executa todo dia à meia-noite (fuso de app.timezone) e remove as atribuições cujo prazo expirou.
     * O progresso e as atribuições individuais são removidos em cascata.
     */
    @Scheduled(cron = "0 0 0 * * *", zone = "${app.timezone}")
    @Transactional
    public void closeExpiredAssignments() {
        List<Assignment> expired = assignmentRepository.findByDueDateBefore(LocalDate.now(clock));
        assignmentRepository.deleteAll(expired);
        if (!expired.isEmpty()) {
            log.info("Fechamento automático: {} atribuição(ões) expirada(s) removida(s).", expired.size());
        }
    }

    @Transactional(readOnly = true)
    public List<AssignmentStudentResponseDTO> studentAssignment(String username) {
        return assignmentStudentRepository.findByStudentUserUsernameOrderByAssignmentDueDateAsc(username)
                .stream()
                .map(assignmentStudentMapper::toDTO)
                .toList();
    }

    /**
     * Busca a atribuição individual garantindo que ela pertence ao aluno logado
     * e que já está disponível para estudo.
     */
    AssignmentStudent findOwnedStudentAssignment(UUID assignmentStudentId, String username) {
        AssignmentStudent assignmentStudent = assignmentStudentRepository.findById(assignmentStudentId)
                .orElseThrow(() -> new NotFoundException("Atribuição não encontrada."));
        if (!assignmentStudent.getStudent().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Esta atribuição pertence a outro aluno.");
        }
        if (assignmentStudent.getAssignment().getAvailableAt().isAfter(LocalDate.now(clock))) {
            throw new BadRequestException("Esta atribuição ainda não está disponível.");
        }
        return assignmentStudent;
    }
}
