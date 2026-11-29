package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.models.files.StoredFile;
import com.br.intellecti.models.files.StoredFileInfo;
import com.br.intellecti.service.files.FileAccessService;
import com.br.intellecti.service.files.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@Tag(name = "Arquivos", description = "Download e remoção de anexos")
public class FileController {

    private final FileStorageService storageService;
    private final FileAccessService accessService;

    public FileController(FileStorageService storageService, FileAccessService accessService) {
        this.storageService = storageService;
        this.accessService = accessService;
    }

    @GetMapping("/{fileId}")
    @Operation(summary = "Baixa um anexo (respeitando quem tem acesso a ele)")
    public ResponseEntity<byte[]> download(@PathVariable UUID fileId,
                                           @RequestParam(defaultValue = "false") boolean download,
                                           @AuthenticationPrincipal JWTUserData user) {
        StoredFileInfo info = storageService.getInfo(fileId);
        accessService.checkCanRead(info, user.username());
        StoredFile file = storageService.load(fileId);

        boolean inline = !download && FileStorageService.isInline(file.getContentType());
        ContentDisposition disposition = (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(file.getOriginalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.getContentType()))
                .contentLength(file.getSizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.getData());
    }

    @DeleteMapping("/{fileId}")
    @Operation(summary = "Remove um anexo (somente quem enviou)")
    public ResponseEntity<Void> delete(@PathVariable UUID fileId, @AuthenticationPrincipal JWTUserData user) {
        StoredFileInfo info = storageService.getInfo(fileId);
        accessService.checkCanDelete(info, user.username());
        storageService.delete(fileId);
        return ResponseEntity.noContent().build();
    }
}
