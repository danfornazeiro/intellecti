package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.ActivityMapper;
import com.br.intellecti.dto.activities.TeacherWeeklyActivityDTO;
import com.br.intellecti.dto.activities.WeeklyReviewDTO;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivitySubmission;
import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.models.enums.SubmissionStatus;
import com.br.intellecti.repository.ActivityRepository;
import com.br.intellecti.repository.ActivitySubmissionRepository;
import com.br.intellecti.service.files.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Recursos para estudos semanais: atividades de revisão com pontos e datas para cumprir. */
@Service
public class WeeklyReviewService {

    private final ActivityRepository activityRepository;
    private final ActivitySubmissionRepository submissionRepository;
    private final SubmissionService submissionService;
    private final FileStorageService fileStorageService;
    private final ActivityMapper mapper;
    private final Clock clock;

    public WeeklyReviewService(ActivityRepository activityRepository, ActivitySubmissionRepository submissionRepository,
                               SubmissionService submissionService, FileStorageService fileStorageService,
                               ActivityMapper mapper, Clock clock) {
        this.activityRepository = activityRepository;
        this.submissionRepository = submissionRepository;
        this.submissionService = submissionService;
        this.fileStorageService = fileStorageService;
        this.mapper = mapper;
        this.clock = clock;
    }

    /** Semana de segunda a domingo que contém a data (padrão: hoje). */
    public static LocalDate[] weekOf(LocalDate date) {
        LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new LocalDate[]{start, start.plusDays(6)};
    }

    @Transactional(readOnly = true)
    public WeeklyReviewDTO forStudent(String username, LocalDate date) {
        LocalDate[] week = weekOf(date == null ? LocalDate.now(clock) : date);
        List<Activity> activities = activityRepository.findWeeklyReviews(week[0], week[1], ActivityStatus.PUBLISHED);
        Map<UUID, ActivitySubmission> submissions = submissionService.submissionsByActivity(username,
                activities.stream().map(Activity::getId).toList());
        Map<UUID, List<com.br.intellecti.dto.files.AttachmentDTO>> files = fileStorageService.groupByActivity(
                activities.stream().map(Activity::getId).toList());

        List<ActivityDTO> items = activities.stream()
                .map(a -> mapper.toDTO(a, files.getOrDefault(a.getId(), List.of()), false, submissions.get(a.getId())))
                .toList();
        int total = activities.stream().mapToInt(Activity::maxScore).sum();
        int earned = submissions.values().stream()
                .filter(s -> s.getStatus() == SubmissionStatus.GRADED && s.getScore() != null)
                .mapToInt(ActivitySubmission::getScore).sum();
        int pending = (int) activities.stream().filter(a -> !submissions.containsKey(a.getId())).count();
        return new WeeklyReviewDTO(week[0], week[1], total, earned, pending, items);
    }

    @Transactional(readOnly = true)
    public List<TeacherWeeklyActivityDTO> forTeacher(String username, LocalDate date) {
        LocalDate[] week = weekOf(date == null ? LocalDate.now(clock) : date);
        return activityRepository.findTeacherWeeklyReviews(username, week[0], week[1]).stream()
                .map(a -> new TeacherWeeklyActivityDTO(mapper.toDTO(a), submissionRepository.countByActivityId(a.getId())))
                .toList();
    }
}
