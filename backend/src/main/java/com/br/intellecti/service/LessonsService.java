package com.br.intellecti.service;

import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.dto.lessons.mapper.StudyPlanMapper;
import com.br.intellecti.dto.lessons.request.ContentRequestDTO;
import com.br.intellecti.dto.lessons.request.DayRequestDTO;
import com.br.intellecti.dto.lessons.request.QuestionRequestDTO;
import com.br.intellecti.dto.lessons.request.StudyPlanRequestDTO;
import com.br.intellecti.dto.lessons.response.QuestionResponseDTO;
import com.br.intellecti.dto.lessons.response.StudyPlanResponseDTO;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.enums.StudyPlanStatus;
import com.br.intellecti.models.lessons.Contents;
import com.br.intellecti.models.lessons.Days;
import com.br.intellecti.models.lessons.Question;
import com.br.intellecti.models.lessons.StudyPlans;
import com.br.intellecti.models.users.Teacher;
import com.br.intellecti.repository.AssignmentRepository;
import com.br.intellecti.repository.ContentRepository;
import com.br.intellecti.repository.DaysRepository;
import com.br.intellecti.repository.QuestionRepository;
import com.br.intellecti.repository.StudyPlanRepository;
import com.br.intellecti.repository.TeacherRepository;
import com.br.intellecti.service.files.FileStorageService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LessonsService {

    private final TeacherRepository teacherRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final DaysRepository daysRepository;
    private final ContentRepository contentRepository;
    private final StudyPlanMapper studyPlanMapper;
    private final AssignmentRepository assignmentRepository;
    private final QuestionRepository questionRepository;
    private final FileStorageService fileStorageService;

    public LessonsService(TeacherRepository teacherRepository, StudyPlanRepository studyPlanRepository,
                          ContentRepository contentRepository, DaysRepository daysRepository,
                          StudyPlanMapper studyPlanMapper, AssignmentRepository assignmentRepository,
                          QuestionRepository questionRepository, FileStorageService fileStorageService) {
        this.teacherRepository = teacherRepository;
        this.studyPlanRepository = studyPlanRepository;
        this.contentRepository = contentRepository;
        this.daysRepository = daysRepository;
        this.studyPlanMapper = studyPlanMapper;
        this.assignmentRepository = assignmentRepository;
        this.questionRepository = questionRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public AttachmentDTO attachFile(UUID contentId, MultipartFile file, String username) {
        Contents content = findOwnedContent(contentId, username);
        UUID uploader = content.getDay().getStudyPlan().getTeacher().getUser().getId();
        return fileStorageService.store(file, uploader, stored -> stored.setContentId(content.getId()));
    }

    @Transactional(readOnly = true)
    public List<AttachmentDTO> listFiles(UUID contentId, String username) {
        Contents content = findOwnedContent(contentId, username);
        return fileStorageService.listByContents(List.of(content.getId()));
    }

    @Transactional
    public UUID createStudyPlan(StudyPlanRequestDTO dto, String username) {
        Teacher teacher = teacherRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado."));
        StudyPlans studyPlan = new StudyPlans();
        studyPlan.setTitle(dto.title().trim());
        studyPlan.setDescription(dto.description().trim());
        studyPlan.setStudyPlanStatus(dto.studyPlanStatus());
        studyPlan.setTeacher(teacher);
        return studyPlanRepository.save(studyPlan).getId();
    }

    @Transactional
    public UUID addDay(UUID studyPlanId, DayRequestDTO dto, String username) {
        StudyPlans studyPlan = findOwnedStudyPlan(studyPlanId, username);
        Days day = new Days();
        day.setNumber(dto.number());
        day.setTitle(dto.title().trim());
        day.setDescription(dto.description().trim());
        day.setCompleted(false);
        day.setStudyPlan(studyPlan);
        return daysRepository.save(day).getId();
    }

    @Transactional
    public UUID addContent(UUID dayId, ContentRequestDTO dto, String username) {
        Days day = findOwnedDay(dayId, username);
        Contents contents = new Contents();
        contents.setTitle(dto.title().trim());
        contents.setContent(dto.content());
        contents.setOrderIndex(dto.orderIndex());
        contents.setDay(day);
        return contentRepository.save(contents).getId();
    }

    @Transactional
    public UUID publishStudyPlan(UUID studyPlanId, String username) {
        StudyPlans studyPlan = findOwnedStudyPlan(studyPlanId, username);
        if (studyPlan.getStudyPlanStatus() != StudyPlanStatus.PUBLISHED) {
            studyPlan.setStudyPlanStatus(StudyPlanStatus.PUBLISHED);
        }
        return studyPlan.getId();
    }

    @Transactional
    public StudyPlanResponseDTO updateStudyPlan(UUID studyPlanId, StudyPlanRequestDTO dto, String username) {
        StudyPlans studyPlan = findOwnedStudyPlan(studyPlanId, username);
        studyPlan.setTitle(dto.title().trim());
        studyPlan.setDescription(dto.description().trim());
        studyPlan.setStudyPlanStatus(dto.studyPlanStatus());
        return studyPlanMapper.toDTO(studyPlanRepository.saveAndFlush(studyPlan));
    }

    @Transactional
    public void updateDay(UUID dayId, DayRequestDTO dto, String username) {
        Days day = findOwnedDay(dayId, username);
        day.setNumber(dto.number());
        day.setTitle(dto.title().trim());
        day.setDescription(dto.description().trim());
    }

    @Transactional
    public void deleteDay(UUID dayId, String username) {
        Days day = findOwnedDay(dayId, username);
        day.getStudyPlan().getDays().remove(day);
        daysRepository.delete(day);
    }

    @Transactional
    public void updateContent(UUID contentId, ContentRequestDTO dto, String username) {
        Contents content = findOwnedContent(contentId, username);
        content.setTitle(dto.title().trim());
        content.setContent(dto.content());
        content.setOrderIndex(dto.orderIndex());
    }

    @Transactional
    public void deleteContent(UUID contentId, String username) {
        Contents content = findOwnedContent(contentId, username);
        content.getDay().getContents().remove(content);
        contentRepository.delete(content);
    }

    /** Cria ou substitui a questão de fixação do conteúdo (uma por conteúdo). */
    @Transactional
    public QuestionResponseDTO saveQuestion(UUID contentId, QuestionRequestDTO dto, String username) {
        Contents content = findOwnedContent(contentId, username);
        Question question = content.getQuestion();
        if (question == null) {
            question = new Question();
            question.setContents(content);
            content.setQuestion(question);
        }
        question.setStatement(dto.statement().trim());
        question.setCorrectAnswer(dto.correctAnswer().trim());
        question.setExplanation(dto.explanation() == null ? null : dto.explanation().trim());
        question.setPoints(dto.points());
        return studyPlanMapper.toQuestionDTO(questionRepository.save(question), true);
    }

    @Transactional
    public void deleteQuestion(UUID contentId, String username) {
        Contents content = findOwnedContent(contentId, username);
        if (content.getQuestion() != null) {
            questionRepository.delete(content.getQuestion());
            content.setQuestion(null);
        }
    }

    /** Lista os planos do professor logado (um professor não enxerga os planos de outro). */
    @Transactional(readOnly = true)
    public List<StudyPlanResponseDTO> getAllMyStudyPlans(String username) {
        return studyPlanRepository.findByTeacherUserUsernameOrderByCreatedAtDesc(username)
                .stream()
                .map(studyPlanMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudyPlanResponseDTO getStudyPlanById(UUID studyPlanId, String username) {
        return studyPlanMapper.toDTO(findOwnedStudyPlan(studyPlanId, username));
    }

    @Transactional(readOnly = true)
    public long countStudyPlans(String username) {
        return studyPlanRepository.countByTeacherUserUsername(username);
    }

    /**
     * Remove o plano e tudo que depende dele: dias, conteúdos, questões e atribuições
     * já feitas aos alunos (com o progresso de cada um).
     */
    @Transactional
    public void deleteStudyPlan(UUID studyPlanId, String username) {
        StudyPlans studyPlan = findOwnedStudyPlan(studyPlanId, username);
        assignmentRepository.deleteAll(assignmentRepository.findByStudyPlanId(studyPlan.getId()));
        studyPlanRepository.delete(studyPlan);
    }

    StudyPlans findOwnedStudyPlan(UUID studyPlanId, String username) {
        StudyPlans studyPlan = studyPlanRepository.findById(studyPlanId)
                .orElseThrow(() -> new NotFoundException("Plano de estudo não encontrado."));
        ensureOwner(studyPlan, username);
        return studyPlan;
    }

    Days findOwnedDay(UUID dayId, String username) {
        Days day = daysRepository.findById(dayId)
                .orElseThrow(() -> new NotFoundException("Dia não encontrado."));
        ensureOwner(day.getStudyPlan(), username);
        return day;
    }

    Contents findOwnedContent(UUID contentId, String username) {
        Contents content = contentRepository.findById(contentId)
                .orElseThrow(() -> new NotFoundException("Conteúdo não encontrado."));
        ensureOwner(content.getDay().getStudyPlan(), username);
        return content;
    }

    private static void ensureOwner(StudyPlans studyPlan, String username) {
        if (!studyPlan.getTeacher().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Este plano de estudo pertence a outro professor.");
        }
    }
}
