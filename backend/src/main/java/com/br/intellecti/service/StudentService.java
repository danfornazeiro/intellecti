package com.br.intellecti.service;

import com.br.intellecti.dto.student.StudentResponseGetAllDTO;
import com.br.intellecti.dto.student.mapper.StudentMapper;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final Clock clock;

    public StudentService(StudentRepository studentRepository, StudentMapper studentMapper, Clock clock) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<StudentResponseGetAllDTO> getStudents() {
        return studentRepository.findAllByOrderByFirstNameAsc().stream()
                .map(studentMapper::toDTO)
                .toList();
    }

    /**
     * Atualiza a sequência de estudos (streak) no login:
     * mesmo dia mantém, dia seguinte soma 1, qualquer intervalo maior reinicia em 1.
     */
    @Transactional
    public void updateStudentStreak(String username) {
        Student student = studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Aluno não encontrado."));
        LocalDate today = LocalDate.now(clock);
        LocalDate lastLogin = student.getLastLoginDate();

        if (today.equals(lastLogin)) {
            return;
        }
        boolean consecutive = lastLogin != null && lastLogin.plusDays(1).equals(today);
        int currentStreak = student.getStreak() == null ? 0 : student.getStreak();
        student.setStreak(consecutive ? currentStreak + 1 : 1);
        student.setLastLoginDate(today);
        student.getLoggedDays().add(today);
        studentRepository.save(student);
    }
}
