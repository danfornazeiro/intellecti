package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.ActivityMapper;
import com.br.intellecti.dto.activities.ActivityRequestDTO;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.dto.activities.TopicRequestDTO;
import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivityTopic;
import com.br.intellecti.models.enums.ActivityAudience;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.models.enums.ActivityType;
import com.br.intellecti.models.users.Teacher;
import com.br.intellecti.repository.ActivityRepository;
import com.br.intellecti.repository.ActivityTopicRepository;
import com.br.intellecti.repository.TeacherRepository;
import com.br.intellecti.service.files.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/** Professor organiza a biblioteca: abas -> pastas de tema -> atividades. */
@Service
public class ActivityLibraryService {

    private final ActivityTopicRepository topicRepository;
    private final ActivityRepository activityRepository;
    private final TeacherRepository teacherRepository;
    private final ActivityMapper mapper;
    private final FileStorageService fileStorageService;

    public ActivityLibraryService(ActivityTopicRepository topicRepository, ActivityRepository activityRepository,
                                  TeacherRepository teacherRepository, ActivityMapper mapper,
                                  FileStorageService fileStorageService) {
        this.topicRepository = topicRepository;
        this.activityRepository = activityRepository;
        this.teacherRepository = teacherRepository;
        this.mapper = mapper;
        this.fileStorageService = fileStorageService;
    }

    // ---------- Pastas ----------

    @Transactional(readOnly = true)
    public List<TopicDTO> listTopics(String username, ActivityCategory category) {
        List<ActivityTopic> topics = category == null
                ? topicRepository.findByTeacherUserUsernameOrderByTitleAsc(username)
                : topicRepository.findByTeacherUserUsernameAndCategoryOrderByTitleAsc(username, category);
        return topics.stream().map(t -> mapper.toSummary(t, a -> true)).toList();
    }

    @Transactional(readOnly = true)
    public TopicDTO getTopic(UUID topicId, String username) {
        return mapper.toDetail(findOwnedTopic(topicId, username), a -> true);
    }

    @Transactional
    public TopicDTO createTopic(TopicRequestDTO dto, String username) {
        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado."));
        ActivityTopic topic = new ActivityTopic();
        topic.setTeacher(teacher);
        applyTopic(topic, dto);
        return mapper.toDetail(topicRepository.save(topic), a -> true);
    }

    @Transactional
    public TopicDTO updateTopic(UUID topicId, TopicRequestDTO dto, String username) {
        ActivityTopic topic = findOwnedTopic(topicId, username);
        applyTopic(topic, dto);
        return mapper.toDetail(topicRepository.saveAndFlush(topic), a -> true);
    }

    @Transactional
    public void deleteTopic(UUID topicId, String username) {
        topicRepository.delete(findOwnedTopic(topicId, username));
    }

    // ---------- Atividades ----------

    @Transactional
    public ActivityDTO createActivity(UUID topicId, ActivityRequestDTO dto, String username) {
        ActivityTopic topic = findOwnedTopic(topicId, username);
        Activity activity = new Activity();
        activity.setTopic(topic);
        if (dto.orderIndex() == null) {
            activity.setOrderIndex(topic.getActivities().size() + 1);
        }
        applyActivity(activity, dto);
        topic.getActivities().add(activity);
        return mapper.toDTO(activityRepository.save(activity), List.of());
    }

    @Transactional(readOnly = true)
    public ActivityDTO getActivity(UUID activityId, String username) {
        return mapper.toDTO(findOwnedActivity(activityId, username));
    }

    @Transactional
    public ActivityDTO updateActivity(UUID activityId, ActivityRequestDTO dto, String username) {
        Activity activity = findOwnedActivity(activityId, username);
        if (activity.getType() != dto.type()) {
            throw new BadRequestException("O tipo da atividade não pode ser alterado. Crie uma nova atividade.");
        }
        applyActivity(activity, dto);
        return mapper.toDTO(activityRepository.saveAndFlush(activity));
    }

    @Transactional
    public void deleteActivity(UUID activityId, String username) {
        Activity activity = findOwnedActivity(activityId, username);
        activity.getTopic().getActivities().remove(activity);
        activityRepository.delete(activity);
    }

    @Transactional
    public AttachmentDTO attachFile(UUID activityId, MultipartFile file, String username) {
        Activity activity = findOwnedActivity(activityId, username);
        UUID uploader = activity.getTopic().getTeacher().getUser().getId();
        return fileStorageService.store(file, uploader, stored -> stored.setActivityId(activity.getId()));
    }

    // ---------- Regras ----------

    public ActivityTopic findOwnedTopic(UUID topicId, String username) {
        ActivityTopic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new NotFoundException("Pasta não encontrada."));
        if (!topic.getTeacher().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Esta pasta pertence a outro professor.");
        }
        return topic;
    }

    public Activity findOwnedActivity(UUID activityId, String username) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new NotFoundException("Atividade não encontrada."));
        if (!activity.getTopic().getTeacher().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Esta atividade pertence a outro professor.");
        }
        return activity;
    }

    private static void applyTopic(ActivityTopic topic, TopicRequestDTO dto) {
        topic.setCategory(dto.category());
        topic.setTitle(dto.title().trim());
        topic.setDescription(blankToNull(dto.description()));
        topic.setAudience(dto.audience() == null ? ActivityAudience.ALL : dto.audience());
    }

    private static void applyActivity(Activity activity, ActivityRequestDTO dto) {
        String url = blankToNull(dto.externalUrl());
        if (url != null && !isHttpUrl(url)) {
            throw new BadRequestException("Informe um link válido começando com http:// ou https://.");
        }
        if (dto.type() == ActivityType.WORDWALL_GAME && url == null) {
            throw new BadRequestException("Informe o link de acesso do jogo do Wordwall.");
        }
        if (dto.availableAt() != null && dto.dueDate() != null && dto.dueDate().isBefore(dto.availableAt())) {
            throw new BadRequestException("O prazo final não pode ser anterior à data de início.");
        }
        boolean weekly = Boolean.TRUE.equals(dto.weeklyReview());
        if (weekly && (dto.availableAt() == null || dto.dueDate() == null)) {
            throw new BadRequestException("Atividades de revisão semanal precisam de data de início e prazo final.");
        }

        activity.setType(dto.type());
        activity.setTitle(dto.title().trim());
        activity.setInstructions(blankToNull(dto.instructions()));
        activity.setContent(blankToNull(dto.content()));
        activity.setExternalUrl(url);
        activity.setPoints(dto.points() == null ? 0 : dto.points());
        activity.setAvailableAt(dto.availableAt());
        activity.setDueDate(dto.dueDate());
        activity.setWeeklyReview(weekly);
        activity.setStatus(dto.status() == null ? ActivityStatus.DRAFT : dto.status());
        if (dto.orderIndex() != null) {
            activity.setOrderIndex(dto.orderIndex());
        }
    }

    static boolean isHttpUrl(String url) {
        try {
            URI uri = URI.create(url);
            return ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
