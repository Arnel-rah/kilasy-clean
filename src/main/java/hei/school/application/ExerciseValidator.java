package hei.school.application;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import hei.school.Exercise;

@Service
public class ExerciseValidator {

    private final StudentRepository students;

    public ExerciseValidator(StudentRepository students) {
        this.students = students;
    }

    public void validateCreate(String title, String deadlineRaw, Integer durationMinutes,
                               Double maxPoints, LocalDate today) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Le titre est obligatoire");
        }
        if (deadlineRaw == null && durationMinutes == null) {
            throw new ValidationException(
                    "Il faut une échéance (format AAAA-MM-JJ), une durée en minutes, ou les deux");
        }
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new ValidationException("La durée doit être positive");
        }
        if (maxPoints != null && maxPoints <= 0) {
            throw new ValidationException("Le barème doit être positif");
        }
    }

    public LocalDate parseDeadline(String deadlineRaw, LocalDate today) {
        if (deadlineRaw == null) {
            return null;
        }
        LocalDate deadline;
        try {
            deadline = LocalDate.parse(deadlineRaw);
        } catch (Exception ex) {
            throw new ValidationException("L'échéance doit être au format AAAA-MM-JJ");
        }
        if (deadline.isBefore(today)) {
            throw new ValidationException("L'échéance doit être dans le futur");
        }
        return deadline;
    }

    public void validateStart(Exercise exercise, long studentId) {
        if (studentId <= 0) {
            throw new ValidationException("studentId est obligatoire");
        }
        if (!exercise.window().isTimed()) {
            throw new ValidationException("Cet exercice n'est pas minuté");
        }
        if (!students.exists(studentId)) {
            throw new NotFoundException("Étudiant introuvable");
        }
    }
}