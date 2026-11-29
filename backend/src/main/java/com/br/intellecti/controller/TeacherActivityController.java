package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.ActivityRequestDTO;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.dto.activities.TopicRequestDTO;
import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.service.activities.ActivityLibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/activities")
@Tag(name = "Atividades (professor)", description = "Abas, pastas de tema e atividades")
public class TeacherActivityController {

    private final ActivityLibraryService service;

    public TeacherActivityController(ActivityLibraryService service) {
        this.service = service;
    }

    @GetMapping("/topics")
    @Operation(summary = "Lista as pastas do professor (opcionalmente por aba: GRAMMAR, VOCABULARY, SKILLS)")
    public List<TopicDTO> listTopics(@RequestParam(required = false) ActivityCategory category,
                                     @AuthenticationPrincipal JWTUserData user) {
        return service.listTopics(user.username(), category);
    }

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma pasta de tema")
    public TopicDTO createTopic(@Valid @RequestBody TopicRequestDTO dto, @AuthenticationPrincipal JWTUserData user) {
        return service.createTopic(dto, user.username());
    }

    @GetMapping("/topics/{topicId}")
    @Operation(summary = "Detalhe da pasta com todas as atividades")
    public TopicDTO getTopic(@PathVariable UUID topicId, @AuthenticationPrincipal JWTUserData user) {
        return service.getTopic(topicId, user.username());
    }

    @PutMapping("/topics/{topicId}")
    @Operation(summary = "Edita a pasta")
    public TopicDTO updateTopic(@PathVariable UUID topicId, @Valid @RequestBody TopicRequestDTO dto,
                                @AuthenticationPrincipal JWTUserData user) {
        return service.updateTopic(topicId, dto, user.username());
    }

    @DeleteMapping("/topics/{topicId}")
    @Operation(summary = "Exclui a pasta e todas as suas atividades")
    public ResponseEntity<Void> deleteTopic(@PathVariable UUID topicId, @AuthenticationPrincipal JWTUserData user) {
        service.deleteTopic(topicId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/topics/{topicId}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma atividade na pasta")
    public ActivityDTO createActivity(@PathVariable UUID topicId, @Valid @RequestBody ActivityRequestDTO dto,
                                      @AuthenticationPrincipal JWTUserData user) {
        return service.createActivity(topicId, dto, user.username());
    }

    @GetMapping("/{activityId}")
    @Operation(summary = "Detalhe da atividade")
    public ActivityDTO getActivity(@PathVariable UUID activityId, @AuthenticationPrincipal JWTUserData user) {
        return service.getActivity(activityId, user.username());
    }

    @PutMapping("/{activityId}")
    @Operation(summary = "Edita a atividade (inclui publicar/despublicar)")
    public ActivityDTO updateActivity(@PathVariable UUID activityId, @Valid @RequestBody ActivityRequestDTO dto,
                                      @AuthenticationPrincipal JWTUserData user) {
        return service.updateActivity(activityId, dto, user.username());
    }

    @DeleteMapping("/{activityId}")
    @Operation(summary = "Exclui a atividade")
    public ResponseEntity<Void> deleteActivity(@PathVariable UUID activityId, @AuthenticationPrincipal JWTUserData user) {
        service.deleteActivity(activityId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{activityId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Anexa um arquivo à atividade")
    public AttachmentDTO uploadFile(@PathVariable UUID activityId, @RequestParam("file") MultipartFile file,
                                    @AuthenticationPrincipal JWTUserData user) {
        return service.attachFile(activityId, file, user.username());
    }
}
