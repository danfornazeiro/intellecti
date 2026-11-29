package com.br.intellecti.service.files;

import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.files.StoredFileInfo;
import com.br.intellecti.models.lessons.Contents;
import com.br.intellecti.models.users.User;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.enums.Role;
import com.br.intellecti.models.activities.ActivitySubmission;
import com.br.intellecti.repository.ActivityRepository;
import com.br.intellecti.repository.ActivitySubmissionRepository;
import com.br.intellecti.repository.AssignmentStudentRepository;
import com.br.intellecti.repository.ContentRepository;
import com.br.intellecti.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Regras de quem pode baixar/remover cada arquivo, conforme o recurso ao qual ele pertence.
 */
@Service
public class FileAccessService {

    private final UserRepository userRepository;
    private final ContentRepository contentRepository;
    private final AssignmentStudentRepository assignmentStudentRepository;
    private final ActivityRepository activityRepository;
    private final ActivitySubmissionRepository submissionRepository;

    public FileAccessService(UserRepository userRepository, ContentRepository contentRepository,
                             AssignmentStudentRepository assignmentStudentRepository,
                             ActivityRepository activityRepository,
                             ActivitySubmissionRepository submissionRepository) {
        this.userRepository = userRepository;
        this.contentRepository = contentRepository;
        this.assignmentStudentRepository = assignmentStudentRepository;
        this.activityRepository = activityRepository;
        this.submissionRepository = submissionRepository;
    }

    public User currentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public void checkCanRead(StoredFileInfo file, String username) {
        if (!canRead(file, username)) {
            throw new ForbiddenException("Você não tem acesso a este arquivo.");
        }
    }

    @Transactional(readOnly = true)
    public void checkCanDelete(StoredFileInfo file, String username) {
        if (!file.getUploadedBy().equals(currentUser(username).getId())) {
            throw new ForbiddenException("Só quem enviou o arquivo pode removê-lo.");
        }
    }

    protected boolean canRead(StoredFileInfo file, String username) {
        User user = currentUser(username);
        if (file.getUploadedBy().equals(user.getId())) {
            return true;
        }
        if (file.getContentId() != null) {
            return canReadContent(file.getContentId(), username);
        }
        if (file.getActivityId() != null) {
            return canReadActivity(file.getActivityId(), user);
        }
        if (file.getSubmissionId() != null) {
            return canReadSubmission(file.getSubmissionId(), user);
        }
        return false;
    }

    /** Entrega: o aluno que enviou ou o professor dono da atividade. */
    private boolean canReadSubmission(UUID submissionId, User user) {
        ActivitySubmission submission = submissionRepository.findById(submissionId).orElse(null);
        if (submission == null) {
            return false;
        }
        return submission.getStudent().getUser().getId().equals(user.getId())
                || submission.getActivity().getTopic().getTeacher().getUser().getId().equals(user.getId());
    }

    /** Material de atividade: o professor dono ou qualquer aluno, se a atividade estiver publicada. */
    private boolean canReadActivity(UUID activityId, User user) {
        Activity activity = activityRepository.findById(activityId).orElse(null);
        if (activity == null) {
            return false;
        }
        if (activity.getTopic().getTeacher().getUser().getId().equals(user.getId())) {
            return true;
        }
        return user.getRole() == Role.ROLE_STUDENT && activity.isPublished();
    }

    private boolean canReadContent(UUID contentId, String username) {
        Contents content = contentRepository.findById(contentId).orElse(null);
        if (content == null) {
            return false;
        }
        var plan = content.getDay().getStudyPlan();
        if (plan.getTeacher().getUser().getUsername().equals(username)) {
            return true;
        }
        return assignmentStudentRepository.existsByStudentUserUsernameAndAssignmentStudyPlanId(username, plan.getId());
    }
}
