package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.ActivityMapper;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivitySubmission;
import com.br.intellecti.models.activities.ActivityTopic;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.repository.ActivityRepository;
import com.br.intellecti.repository.ActivitySubmissionRepository;
import com.br.intellecti.repository.ActivityTopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Aluno navega pelas abas e pastas e vê somente atividades publicadas. */
@Service
public class StudentActivityService {

    private final ActivityTopicRepository topicRepository;
    private final ActivityRepository activityRepository;
    private final ActivitySubmissionRepository submissionRepository;
    private final ActivityMapper mapper;

    public StudentActivityService(ActivityTopicRepository topicRepository, ActivityRepository activityRepository,
                                  ActivitySubmissionRepository submissionRepository, ActivityMapper mapper) {
        this.topicRepository = topicRepository;
        this.activityRepository = activityRepository;
        this.submissionRepository = submissionRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<TopicDTO> listTopics(ActivityCategory category) {
        return topicRepository.findVisibleTopics(category, ActivityStatus.PUBLISHED).stream()
                .map(t -> mapper.toSummary(t, Activity::isPublished))
                .toList();
    }

    @Transactional(readOnly = true)
    public TopicDTO getTopic(UUID topicId, String username) {
        ActivityTopic topic = topicRepository.findById(topicId)
                .filter(t -> t.getActivities().stream().anyMatch(Activity::isPublished))
                .orElseThrow(() -> new NotFoundException("Pasta não encontrada."));
        List<UUID> ids = topic.getActivities().stream().filter(Activity::isPublished).map(Activity::getId).toList();
        Map<UUID, ActivitySubmission> submissions = ids.isEmpty() ? Map.of()
                : submissionRepository.findByStudentUserUsernameAndActivityIdIn(username, ids).stream()
                .collect(Collectors.toMap(s -> s.getActivity().getId(), Function.identity()));
        return mapper.toDetail(topic, Activity::isPublished, false, submissions);
    }

    @Transactional(readOnly = true)
    public ActivityDTO getActivity(UUID activityId, String username) {
        Activity activity = findPublished(activityId);
        ActivitySubmission mine = submissionRepository.findByActivityIdAndStudentUserUsername(activityId, username)
                .orElse(null);
        return mapper.toStudentDTO(activity, mine);
    }

    public Activity findPublished(UUID activityId) {
        return activityRepository.findById(activityId)
                .filter(Activity::isPublished)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));
    }
}
