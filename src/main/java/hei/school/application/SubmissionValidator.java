package hei.school.application;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import hei.school.Exercise;
import hei.school.domain.SubmissionWindow;

@Service
public class SubmissionValidator {

    private final SubmissionRepository submissions;
    private final ExerciseRepository exercises;

    public SubmissionValidator(SubmissionRepository submissions, ExerciseRepository exercises) {
        this.submissions = submissions;
        this.exercises = exercises;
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

    public void validateTiming(Exercise exercise, long studentId, LocalDateTime now) {
        SubmissionWindow window = exercise.window();
        if (!window.isTimed()) {
            return;
        }
        Optional<LocalDateTime> startedAt = exercises.findStart(exercise.getId(), studentId);
        if (startedAt.isEmpty()) {
            throw new UnprocessableException(
                    "Cet exercice est minuté : démarrez-le avec POST /exercises/"
                            + exercise.getId() + "/start avant de soumettre");
        }
        if (window.isTimeOver(startedAt.get(), now)) {
            throw new UnprocessableException(
                    "Temps écoulé : l'exercice durait " + window.durationMinutes()
                            + " minutes et a été démarré à " + startedAt.get());
        }
    }
}