package hei.school.application;

import org.springframework.stereotype.Service;

@Service
public class SubmissionValidator {

    private final SubmissionRepository submissions;

    public SubmissionValidator(SubmissionRepository submissions) {
        this.submissions = submissions;
    }

    public void validateInput(long studentId, String content, String repoUrl) {
        if (studentId <= 0) {
            throw new ValidationException("studentId est obligatoire");
        }
        boolean noContent = content == null || content.isBlank();
        boolean noRepo = repoUrl == null || repoUrl.isBlank();
        if (noContent && noRepo) {
            throw new ValidationException("Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (!noRepo && !repoUrl.startsWith("https://github.com/")) {
            throw new ValidationException("Le lien doit pointer vers GitHub");
        }
    }

    public void ensureNotAlreadySubmitted(long exerciseId, long studentId) {
        if (submissions.exists(exerciseId, studentId)) {
            throw new ConflictException("Cet étudiant a déjà soumis cet exercice");
        }
    }
}