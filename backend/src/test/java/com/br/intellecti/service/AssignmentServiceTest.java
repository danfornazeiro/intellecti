package com.br.intellecti.service;

import com.br.intellecti.dto.assignment.withStudents.mapper.AssignmentMapper;
import com.br.intellecti.dto.assignment.withoutStudents.response.mapper.AssignmentStudentMapper;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.models.lessons.Assignment;
import com.br.intellecti.models.lessons.AssignmentStudent;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.models.users.User;
import com.br.intellecti.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AssignmentServiceTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate TODAY = LocalDate.of(2027, 2, 1);

    private AssignmentRepository assignmentRepository;
    private AssignmentStudentRepository assignmentStudentRepository;
    private AssignmentService service;

    @BeforeEach
    void setUp() {
        assignmentRepository = mock(AssignmentRepository.class);
        assignmentStudentRepository = mock(AssignmentStudentRepository.class);
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZONE).toInstant(), ZONE);
        service = new AssignmentService(assignmentRepository, mock(TeacherRepository.class),
                mock(StudyPlanRepository.class), mock(StudentRepository.class), assignmentStudentRepository,
                new AssignmentMapper(), new AssignmentStudentMapper(), clock);
    }

    @Test
    void closeJobDeletesOnlyAssignmentsPastTheirDueDate() {
        Assignment expired = new Assignment();
        when(assignmentRepository.findByDueDateBefore(TODAY)).thenReturn(List.of(expired));

        service.closeExpiredAssignments();

        verify(assignmentRepository).findByDueDateBefore(TODAY);
        verify(assignmentRepository).deleteAll(List.of(expired));
    }

    @Test
    void studentCannotOpenAnotherStudentsAssignment() {
        UUID id = UUID.randomUUID();
        when(assignmentStudentRepository.findById(id)).thenReturn(Optional.of(assignmentFor("bia", TODAY)));

        assertThatThrownBy(() -> service.findOwnedStudentAssignment(id, "ana"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void studentCannotOpenAssignmentBeforeItIsAvailable() {
        UUID id = UUID.randomUUID();
        when(assignmentStudentRepository.findById(id)).thenReturn(Optional.of(assignmentFor("ana", TODAY.plusDays(1))));

        assertThatThrownBy(() -> service.findOwnedStudentAssignment(id, "ana"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void studentOpensOwnAvailableAssignment() {
        UUID id = UUID.randomUUID();
        AssignmentStudent own = assignmentFor("ana", TODAY);
        when(assignmentStudentRepository.findById(id)).thenReturn(Optional.of(own));

        assertThat(service.findOwnedStudentAssignment(id, "ana")).isSameAs(own);
    }

    private static AssignmentStudent assignmentFor(String username, LocalDate availableAt) {
        User user = new User();
        user.setUsername(username);
        Student student = new Student();
        student.setUser(user);
        Assignment assignment = new Assignment();
        assignment.setAvailableAt(availableAt);
        assignment.setDueDate(availableAt.plusDays(7));
        AssignmentStudent assignmentStudent = new AssignmentStudent();
        assignmentStudent.setStudent(student);
        assignmentStudent.setAssignment(assignment);
        return assignmentStudent;
    }
}
