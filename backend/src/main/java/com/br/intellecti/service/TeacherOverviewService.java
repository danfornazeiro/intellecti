package com.br.intellecti.service;

import com.br.intellecti.dto.activities.ActivityMapper;
import com.br.intellecti.dto.student.mapper.StudentMapper;
import com.br.intellecti.dto.teacher.StudentDetailDTO;
import com.br.intellecti.dto.teacher.TeacherOverviewDTO;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.service.files.FileStorageService;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivitySubmission;
import com.br.intellecti.models.enums.StudyPlanStatus;
import com.br.intellecti.models.enums.SubmissionStatus;
import com.br.intellecti.models.lessons.Assignment;
import com.br.intellecti.models.lessons.AssignmentStudent;
import com.br.intellecti.repository.ActivitySubmissionRepository;
import com.br.intellecti.repository.ActivityTopicRepository;
import com.br.intellecti.repository.AssignmentRepository;
import com.br.intellecti.repository.StudentRepository;
import com.br.intellecti.repository.StudyPlanRepository;
import com.br.intellecti.service.activities.PointsService;
import com.br.intellecti.service.activities.WeeklyReviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TeacherOverviewService {

    private static final int WEEKS = 8;

    private final StudentRepository studentRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final AssignmentRepository assignmentRepository;
    private final ActivityTopicRepository topicRepository;
    private final ActivitySubmissionRepository submissionRepository;
    private final PointsService pointsService;
    private final StudentMapper studentMapper;
    private final ActivityMapper activityMapper;
    private final FileStorageService fileStorageService;
    private final Clock clock;

    public TeacherOverviewService(StudentRepository studentRepository, StudyPlanRepository studyPlanRepository,
                                  AssignmentRepository assignmentRepository, ActivityTopicRepository topicRepository,
                                  ActivitySubmissionRepository submissionRepository, PointsService pointsService,
                                  StudentMapper studentMapper, ActivityMapper activityMapper,
                                  FileStorageService fileStorageService, Clock clock) {
        this.studentRepository = studentRepository;
        this.studyPlanRepository = studyPlanRepository;
        this.assignmentRepository = assignmentRepository;
        this.topicRepository = topicRepository;
        this.submissionRepository = submissionRepository;
        this.pointsService = pointsService;
        this.studentMapper = studentMapper;
        this.activityMapper = activityMapper;
        this.fileStorageService = fileStorageService;
        this.clock = clock;
    }

    /** Detalhe de um aluno, limitado às atribuições e atividades do professor logado. */
    @Transactional(readOnly = true)
    public StudentDetailDTO studentDetail(java.util.UUID studentId, String username) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Aluno não encontrado."));
        var points = pointsService.ranking().stream()
                .filter(p -> p.studentId().equals(studentId)).findFirst().orElse(null);
        List<StudentDetailDTO.AssignmentRow> assignments = assignmentRepository
                .findByTeacherUserUsernameOrderByDueDateAsc(username).stream()
                .flatMap(a -> a.getStudents().stream())
                .filter(as -> as.getStudent().getId().equals(studentId))
                .map(as -> new StudentDetailDTO.AssignmentRow(as.getId(), as.getAssignment().getStudyPlan().getTitle(),
                        as.getAssignment().getDueDate(), as.getPercentage() == null ? 0 : as.getPercentage(),
                        Boolean.TRUE.equals(as.getCompleted()), as.getGrade()))
                .toList();
        List<ActivitySubmission> subs = submissionRepository
                .findByActivityTopicTeacherUserUsernameOrderBySubmittedAtDesc(username).stream()
                .filter(s -> s.getStudent().getId().equals(studentId))
                .toList();
        var files = fileStorageService.groupBySubmission(subs.stream().map(ActivitySubmission::getId).toList());
        return new StudentDetailDTO(studentMapper.toDTO(student), points, assignments,
                subs.stream().map(s -> activityMapper.toSubmissionDTO(s, files.getOrDefault(s.getId(), List.of()), true)).toList());
    }

    @Transactional(readOnly = true)
    public TeacherOverviewDTO overview(String username) {
        LocalDate today = LocalDate.now(clock);
        var plans = studyPlanRepository.findByTeacherUserUsernameOrderByCreatedAtDesc(username);
        List<Assignment> assignments = assignmentRepository.findByTeacherUserUsernameOrderByDueDateAsc(username);
        List<AssignmentStudent> assignmentStudents = assignments.stream().flatMap(a -> a.getStudents().stream()).toList();
        List<Activity> activities = topicRepository.findByTeacherUserUsernameOrderByTitleAsc(username).stream()
                .flatMap(t -> t.getActivities().stream()).toList();
        List<ActivitySubmission> submissions =
                submissionRepository.findByActivityTopicTeacherUserUsernameOrderBySubmittedAtDesc(username);
        List<ActivitySubmission> graded = submissions.stream()
                .filter(s -> s.getStatus() == SubmissionStatus.GRADED && s.getScore() != null && s.getMaxScore() > 0)
                .toList();

        double avgCompletion = round(assignmentStudents.stream()
                .mapToDouble(as -> as.getPercentage() == null ? 0 : as.getPercentage()).average().orElse(0));
        double avgScore = round(graded.stream()
                .mapToDouble(s -> s.getScore() * 100.0 / s.getMaxScore()).average().orElse(0));

        LocalDate thisWeek = WeeklyReviewService.weekOf(today)[0];
        long activeThisWeek = studentRepository.findAll().stream()
                .filter(st -> st.getLastLoginDate() != null && !st.getLastLoginDate().isBefore(thisWeek))
                .count();

        List<TeacherOverviewDTO.WeekPoint> weekly = new ArrayList<>();
        for (int i = WEEKS - 1; i >= 0; i--) {
            LocalDate start = thisWeek.minusWeeks(i);
            LocalDate end = start.plusDays(7);
            List<ActivitySubmission> inWeek = submissions.stream()
                    .filter(s -> !s.getSubmittedAt().toLocalDate().isBefore(start) && s.getSubmittedAt().toLocalDate().isBefore(end))
                    .toList();
            weekly.add(new TeacherOverviewDTO.WeekPoint(start, inWeek.size(),
                    inWeek.stream().filter(s -> s.getStatus() == SubmissionStatus.GRADED).count()));
        }

        List<TeacherOverviewDTO.AssignmentProgress> assignmentProgress = assignments.stream()
                .map(a -> new TeacherOverviewDTO.AssignmentProgress(a.getId(), a.getStudyPlan().getTitle(), a.getDueDate(),
                        a.getStudents().size(),
                        round(a.getStudents().stream().mapToDouble(s -> s.getPercentage() == null ? 0 : s.getPercentage()).average().orElse(0)),
                        a.getStudents().stream().filter(s -> Boolean.TRUE.equals(s.getCompleted())).count()))
                .toList();

        Map<Activity, List<ActivitySubmission>> byActivity = graded.stream()
                .collect(Collectors.groupingBy(ActivitySubmission::getActivity));
        List<TeacherOverviewDTO.ActivityDifficulty> hardest = byActivity.entrySet().stream()
                .map(e -> new TeacherOverviewDTO.ActivityDifficulty(e.getKey().getId(), e.getKey().getTitle(),
                        e.getKey().getTopic().getTitle(),
                        round(e.getValue().stream().mapToDouble(s -> s.getScore() * 100.0 / s.getMaxScore()).average().orElse(0)),
                        e.getValue().size()))
                .sorted(Comparator.comparingDouble(TeacherOverviewDTO.ActivityDifficulty::avgPercentage))
                .limit(5)
                .toList();

        List<TeacherOverviewDTO.RecentSubmission> recent = submissions.stream().limit(8)
                .map(s -> new TeacherOverviewDTO.RecentSubmission(s.getId(), s.getActivity().getId(),
                        s.getActivity().getTopic().getId(),
                        (s.getStudent().getFirstName() + " " + s.getStudent().getLastName()).trim(),
                        s.getActivity().getTitle(), s.getStatus().name(), s.getScore(), s.getMaxScore(), s.getSubmittedAt()))
                .toList();

        return new TeacherOverviewDTO(
                studentRepository.count(),
                plans.size(),
                plans.stream().filter(p -> p.getStudyPlanStatus() == StudyPlanStatus.PUBLISHED).count(),
                assignments.size(),
                assignments.stream().filter(a -> !a.getAvailableAt().isAfter(today) && !a.getDueDate().isBefore(today)).count(),
                activities.size(),
                activities.stream().filter(Activity::isPublished).count(),
                submissions.size(),
                submissions.stream().filter(s -> s.getStatus() == SubmissionStatus.SUBMITTED).count(),
                avgCompletion,
                avgScore,
                activeThisWeek,
                weekly,
                assignmentProgress,
                hardest,
                recent,
                pointsService.ranking().stream().limit(5).toList());
    }

    private static double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
