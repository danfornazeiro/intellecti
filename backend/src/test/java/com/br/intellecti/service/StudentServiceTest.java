package com.br.intellecti.service;

import com.br.intellecti.dto.student.mapper.StudentMapper;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

    private StudentRepository repository;
    private StudentService service;
    private Student student;

    @BeforeEach
    void setUp() {
        repository = mock(StudentRepository.class);
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZONE).plusHours(10).toInstant(), ZONE);
        service = new StudentService(repository, new StudentMapper(), clock);
        student = new Student();
        when(repository.findByUserUsername("ana")).thenReturn(Optional.of(student));
    }

    @Test
    void firstLoginStartsStreakAtOne() {
        service.updateStudentStreak("ana");

        assertThat(student.getStreak()).isEqualTo(1);
        assertThat(student.getLastLoginDate()).isEqualTo(TODAY);
        assertThat(student.getLoggedDays()).containsExactly(TODAY);
        verify(repository).save(student);
    }

    @Test
    void loginOnConsecutiveDayIncrementsStreak() {
        student.setLastLoginDate(TODAY.minusDays(1));
        student.setStreak(4);

        service.updateStudentStreak("ana");

        assertThat(student.getStreak()).isEqualTo(5);
        assertThat(student.getLoggedDays()).contains(TODAY);
    }

    @Test
    void secondLoginOnSameDayKeepsStreak() {
        student.setLastLoginDate(TODAY);
        student.setStreak(3);

        service.updateStudentStreak("ana");

        assertThat(student.getStreak()).isEqualTo(3);
        verify(repository, never()).save(any());
    }

    @Test
    void gapOfMoreThanOneDayResetsStreak() {
        student.setLastLoginDate(TODAY.minusDays(3));
        student.setStreak(10);

        service.updateStudentStreak("ana");

        assertThat(student.getStreak()).isEqualTo(1);
    }
}
