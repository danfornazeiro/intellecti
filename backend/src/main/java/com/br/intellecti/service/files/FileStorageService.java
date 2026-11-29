package com.br.intellecti.service.files;

import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.files.StoredFile;
import com.br.intellecti.models.files.StoredFileInfo;
import com.br.intellecti.repository.StoredFileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Valida e guarda arquivos. Aceita documentos, imagens, áudio e vídeo curtos usados nas aulas.
 */
@Service
public class FileStorageService {

    /** Extensão permitida -> tipo MIME usado no download. */
    static final Map<String, String> ALLOWED_TYPES = Map.ofEntries(
            Map.entry("pdf", "application/pdf"),
            Map.entry("txt", "text/plain"),
            Map.entry("csv", "text/csv"),
            Map.entry("doc", "application/msword"),
            Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry("ppt", "application/vnd.ms-powerpoint"),
            Map.entry("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation"),
            Map.entry("xls", "application/vnd.ms-excel"),
            Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            Map.entry("odt", "application/vnd.oasis.opendocument.text"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("gif", "image/gif"),
            Map.entry("webp", "image/webp"),
            Map.entry("heic", "image/heic"),
            Map.entry("mp3", "audio/mpeg"),
            Map.entry("wav", "audio/wav"),
            Map.entry("m4a", "audio/mp4"),
            Map.entry("ogg", "audio/ogg"),
            Map.entry("mp4", "video/mp4"),
            Map.entry("webm", "video/webm"),
            Map.entry("mov", "video/quicktime")
    );

    private static final Set<String> INLINE_PREFIXES = Set.of("image/", "audio/", "video/", "application/pdf", "text/plain");

    private final StoredFileRepository repository;
    private final long maxBytes;

    public FileStorageService(StoredFileRepository repository,
                              @Value("${spring.servlet.multipart.max-file-size}") DataSize maxFileSize) {
        this.repository = repository;
        this.maxBytes = maxFileSize.toBytes();
    }

    /**
     * Valida e salva o arquivo. {@code owner} define a qual recurso ele pertence (ex.: f -> f.setContentId(id)).
     */
    @Transactional
    public AttachmentDTO store(MultipartFile file, UUID uploadedBy, Consumer<StoredFile> owner) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Selecione um arquivo.");
        }
        if (file.getSize() > maxBytes) {
            throw new BadRequestException("Arquivo maior que o limite de " + DataSize.ofBytes(maxBytes).toMegabytes() + " MB.");
        }
        String name = sanitizeName(file.getOriginalFilename());
        String extension = extensionOf(name);
        String contentType = ALLOWED_TYPES.get(extension);
        if (contentType == null) {
            throw new BadRequestException("Tipo de arquivo não permitido: ." + extension);
        }

        StoredFile stored = new StoredFile();
        stored.setOriginalName(name);
        stored.setContentType(contentType);
        stored.setSizeBytes(file.getSize());
        stored.setUploadedBy(uploadedBy);
        try {
            stored.setData(file.getBytes());
        } catch (IOException e) {
            throw new BadRequestException("Não foi possível ler o arquivo enviado.");
        }
        owner.accept(stored);
        StoredFile saved = repository.save(stored);
        return AttachmentDTO.from(repository.findInfoById(saved.getId()).orElseThrow());
    }

    @Transactional(readOnly = true)
    public StoredFileInfo getInfo(UUID fileId) {
        return repository.findInfoById(fileId)
                .orElseThrow(() -> new NotFoundException("Arquivo não encontrado."));
    }

    @Transactional(readOnly = true)
    public StoredFile load(UUID fileId) {
        return repository.findById(fileId)
                .orElseThrow(() -> new NotFoundException("Arquivo não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<AttachmentDTO> listByContents(Collection<UUID> contentIds) {
        if (contentIds.isEmpty()) {
            return List.of();
        }
        return repository.findByContentIdInOrderByCreatedAtAsc(contentIds).stream().map(AttachmentDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<UUID, List<AttachmentDTO>> groupByContent(Collection<UUID> contentIds) {
        if (contentIds.isEmpty()) {
            return Map.of();
        }
        return repository.findByContentIdInOrderByCreatedAtAsc(contentIds).stream()
                .collect(java.util.stream.Collectors.groupingBy(StoredFileInfo::getContentId,
                        java.util.stream.Collectors.mapping(AttachmentDTO::from, java.util.stream.Collectors.toList())));
    }

    @Transactional(readOnly = true)
    public Map<UUID, List<AttachmentDTO>> groupByActivity(Collection<UUID> activityIds) {
        if (activityIds.isEmpty()) {
            return Map.of();
        }
        return repository.findByActivityIdInOrderByCreatedAtAsc(activityIds).stream()
                .collect(java.util.stream.Collectors.groupingBy(StoredFileInfo::getActivityId,
                        java.util.stream.Collectors.mapping(AttachmentDTO::from, java.util.stream.Collectors.toList())));
    }

    @Transactional(readOnly = true)
    public Map<UUID, List<AttachmentDTO>> groupBySubmission(Collection<UUID> submissionIds) {
        if (submissionIds.isEmpty()) {
            return Map.of();
        }
        return repository.findBySubmissionIdInOrderByCreatedAtAsc(submissionIds).stream()
                .collect(java.util.stream.Collectors.groupingBy(StoredFileInfo::getSubmissionId,
                        java.util.stream.Collectors.mapping(AttachmentDTO::from, java.util.stream.Collectors.toList())));
    }

    @Transactional
    public void delete(UUID fileId) {
        repository.deleteById(fileId);
    }

    public static boolean isInline(String contentType) {
        return INLINE_PREFIXES.stream().anyMatch(contentType::startsWith);
    }

    static String sanitizeName(String original) {
        String name = original == null ? "" : original.replace("\\", "/");
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[\\r\\n\"<>|:*?]", "_").trim();
        if (name.isEmpty()) {
            name = "arquivo";
        }
        return name.length() > 200 ? name.substring(name.length() - 200) : name;
    }

    static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
