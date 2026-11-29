package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.PointsDTO;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.repository.ActivitySubmissionRepository;
import com.br.intellecti.repository.AssignmentStudentRepository;
import com.br.intellecti.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Placar de pontos. Total = pontos das atividades corrigidas (inclui revisão semanal)
 * + notas das atribuições de planos de estudo (questões de fixação).
 */
@Service
public class PointsService {

    private final StudentRepository studentRepository;
    private final ActivitySubmissionRepository submissionRepository;
    private final AssignmentStudentRepository assignmentStudentRepository;

    public PointsService(StudentRepository studentRepository, ActivitySubmissionRepository submissionRepository,
                         AssignmentStudentRepository assignmentStudentRepository) {
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
        this.assignmentStudentRepository = assignmentStudentRepository;
    }

    /** Ranking de todos os alunos, do maior para o menor total. */
    @Transactional(readOnly = true)
    public List<PointsDTO> ranking() {
        Map<UUID, long[]> activity = new HashMap<>();
        for (Object[] row : submissionRepository.sumPointsByStudent()) {
            activity.put((UUID) row[0], new long[]{toLong(row[1]), toLong(row[2]), toLong(row[3])});
        }
        Map<UUID, Long> assignments = new HashMap<>();
        for (Object[] row : assignmentStudentRepository.sumGradesByStudent()) {
            assignments.put((UUID) row[0], Math.round(((Number) row[1]).doubleValue()));
        }

        List<PointsDTO> unranked = new ArrayList<>();
        for (Student student : studentRepository.findAll()) {
            long[] a = activity.getOrDefault(student.getId(), new long[3]);
            int assignmentPoints = assignments.getOrDefault(student.getId(), 0L).intValue();
            int activityPoints = (int) a[0];
            unranked.add(new PointsDTO(student.getId(), student.getUser().getUsername(), student.getFirstName(),
                    student.getLastName(), activityPoints + assignmentPoints, activityPoints, (int) a[1],
                    assignmentPoints, a[2], student.getStreak() == null ? 0 : student.getStreak(), 0));
        }
        unranked.sort(Comparator.comparingInt(PointsDTO::totalPoints).reversed()
                .thenComparing(PointsDTO::firstName, String.CASE_INSENSITIVE_ORDER));

        List<PointsDTO> ranked = new ArrayList<>();
        int rank = 0;
        Integer previous = null;
        for (int i = 0; i < unranked.size(); i++) {
            PointsDTO p = unranked.get(i);
            if (previous == null || p.totalPoints() != previous) {
                rank = i + 1;
                previous = p.totalPoints();
            }
            ranked.add(new PointsDTO(p.studentId(), p.username(), p.firstName(), p.lastName(), p.totalPoints(),
                    p.activityPoints(), p.weeklyReviewPoints(), p.assignmentPoints(), p.gradedActivities(),
                    p.streak(), rank));
        }
        return ranked;
    }

    @Transactional(readOnly = true)
    public PointsDTO myPoints(String username) {
        return ranking().stream()
                .filter(p -> p.username().equals(username))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Aluno não encontrado."));
    }

    static long toLong(Object value) {
        return value == null ? 0 : ((Number) value).longValue();
    }
}
