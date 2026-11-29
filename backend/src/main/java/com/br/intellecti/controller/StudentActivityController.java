package com.br.intellecti.controller;

import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.service.activities.StudentActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student/activities")
@Tag(name = "Atividades (aluno)")
public class StudentActivityController {

    private final StudentActivityService service;

    public StudentActivityController(StudentActivityService service) {
        this.service = service;
    }

    @GetMapping("/topics")
    @Operation(summary = "Pastas com atividades publicadas (opcionalmente por aba)")
    public List<TopicDTO> listTopics(@RequestParam(required = false) ActivityCategory category) {
        return service.listTopics(category);
    }

    @GetMapping("/topics/{topicId}")
    @Operation(summary = "Pasta com as atividades publicadas")
    public TopicDTO getTopic(@PathVariable UUID topicId) {
        return service.getTopic(topicId);
    }

    @GetMapping("/{activityId}")
    @Operation(summary = "Detalhe de uma atividade publicada")
    public ActivityDTO getActivity(@PathVariable UUID activityId) {
        return service.getActivity(activityId);
    }
}
