package com.br.intellecti.dto.activities;

import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivityTopic;
import com.br.intellecti.models.enums.ActivityType;
import com.br.intellecti.service.files.FileStorageService;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ActivityMapper {

    private static final Pattern YOUTUBE = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|embed/|shorts/|live/)|youtu\\.be/)([A-Za-z0-9_-]{6,})");
    private static final Pattern VIMEO = Pattern.compile("vimeo\\.com/(?:video/)?(\\d+)");

    private final FileStorageService fileStorageService;
    private final Clock clock;

    public ActivityMapper(FileStorageService fileStorageService, Clock clock) {
        this.fileStorageService = fileStorageService;
        this.clock = clock;
    }

    public TopicDTO toSummary(ActivityTopic topic, Predicate<Activity> visible) {
        List<Activity> activities = topic.getActivities().stream().filter(visible).toList();
        return new TopicDTO(topic.getId(), topic.getCategory(), topic.getTitle(), topic.getDescription(),
                topic.getAudience(), topic.getTeacher().getUser().getUsername(), activities.size(),
                countByType(activities), topic.getUpdatedAt(), null);
    }

    public TopicDTO toDetail(ActivityTopic topic, Predicate<Activity> visible) {
        List<Activity> activities = topic.getActivities().stream().filter(visible).toList();
        Map<UUID, List<AttachmentDTO>> files = fileStorageService.groupByActivity(
                activities.stream().map(Activity::getId).toList());
        return new TopicDTO(topic.getId(), topic.getCategory(), topic.getTitle(), topic.getDescription(),
                topic.getAudience(), topic.getTeacher().getUser().getUsername(), activities.size(),
                countByType(activities), topic.getUpdatedAt(),
                activities.stream().map(a -> toDTO(a, files.getOrDefault(a.getId(), List.of()))).toList());
    }

    public ActivityDTO toDTO(Activity activity) {
        return toDTO(activity, fileStorageService.groupByActivity(List.of(activity.getId()))
                .getOrDefault(activity.getId(), List.of()));
    }

    public ActivityDTO toDTO(Activity activity, List<AttachmentDTO> attachments) {
        LocalDate today = LocalDate.now(clock);
        boolean locked = activity.getAvailableAt() != null && activity.getAvailableAt().isAfter(today);
        boolean closed = activity.getDueDate() != null && activity.getDueDate().isBefore(today);
        ActivityTopic topic = activity.getTopic();
        return new ActivityDTO(activity.getId(), topic.getId(), topic.getTitle(), topic.getCategory(),
                activity.getType(), activity.getTitle(), activity.getInstructions(), activity.getContent(),
                activity.getExternalUrl(), embedUrl(activity.getExternalUrl()), activity.getPoints(),
                activity.getAvailableAt(), activity.getDueDate(), Boolean.TRUE.equals(activity.getWeeklyReview()),
                activity.getStatus(), activity.getOrderIndex(), locked, closed, attachments,
                activity.getCreatedAt(), activity.getUpdatedAt());
    }

    private static Map<ActivityType, Long> countByType(List<Activity> activities) {
        Map<ActivityType, Long> counts = new EnumMap<>(ActivityType.class);
        activities.forEach(a -> counts.merge(a.getType(), 1L, Long::sum));
        return counts;
    }

    /** Converte links conhecidos em endereço de incorporação (iframe). */
    public static String embedUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        Matcher youtube = YOUTUBE.matcher(url);
        if (youtube.find()) {
            return "https://www.youtube.com/embed/" + youtube.group(1);
        }
        Matcher vimeo = VIMEO.matcher(url);
        if (vimeo.find()) {
            return "https://player.vimeo.com/video/" + vimeo.group(1);
        }
        if (url.contains("wordwall.net/") && url.contains("/embed/")) {
            return url;
        }
        return null;
    }
}
