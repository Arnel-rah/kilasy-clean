// SubmissionController.java
package hei.school;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import hei.school.application.*;
import hei.school.Exercise;
import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class SubmissionController {

    @Autowired
    private SubmissionRepository submissions;

    @Autowired
    private StudentRepository students;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private SubmissionValidator validator;

    @Autowired
    private GradeNotifications gradeNotifications;

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<?> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            throw new ValidationException("studentId est obligatoire");
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        String content = (String) body.get("content");
        String repoUrl = (String) body.get("repoUrl");

        validator.validateInput(studentId, content, repoUrl);

        Exercise exercise = exerciseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercice introuvable"));

        if (!students.exists(studentId)) {
            throw new NotFoundException("Étudiant introuvable");
        }
        validator.ensureNotAlreadySubmitted(id, studentId);

        SubmissionWindow window = exercise.window();
        LocalDateTime now = LocalDateTime.now();
        if (window.isTimed()) {
            Optional<LocalDateTime> startedAt = exerciseRepository.findStart(id, studentId);
            if (startedAt.isEmpty()) {
                throw new UnprocessableException(
                        "Cet exercice est minuté : démarrez-le avec POST /exercises/" + id + "/start avant de soumettre");
            }
            if (window.isTimeOver(startedAt.get(), now)) {
                throw new UnprocessableException(
                        "Temps écoulé : l'exercice durait " + window.durationMinutes()
                                + " minutes et a été démarré à " + startedAt.get());
            }
        }
        boolean late = window.isLate(now);

        long submissionId = submissions.save(id, studentId, content, repoUrl, now);

        Map<String, Object> result = new HashMap<>();
        result.put("id", submissionId);
        result.put("submittedAt", now);
        result.put("late", late);
        result.put("message", late ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        SubmissionWithExercise s = submissions.findWithExercise(id)
                .orElseThrow(() -> new NotFoundException("Soumission introuvable"));

        SubmissionWindow window = new SubmissionWindow(s.deadline(), s.durationMinutes());

        Map<String, Object> result = new HashMap<>();
        result.put("id", s.id());
        result.put("exercise", s.exerciseTitle());
        result.put("studentId", s.studentId());
        result.put("content", s.content());
        result.put("repoUrl", s.repoUrl());
        result.put("submittedAt", s.submittedAt());
        result.put("late", window.isLate(s.submittedAt()));
        if (s.rawPoints() != null) {
            result.put("rawPoints", s.rawPoints().doubleValue());
            result.put("grade", GradeRules.penalizedGrade(
                    s.rawPoints(), s.maxPoints(), window, s.submittedAt()).doubleValue());
            result.put("feedback", s.feedback());
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<?> grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("points") == null) {
            throw new ValidationException("points est obligatoire");
        }
        double points = ((Number) body.get("points")).doubleValue();
        String feedback = (String) body.get("feedback");

        SubmissionForGrading row = submissions.findForGrading(id)
                .orElseThrow(() -> new NotFoundException("Soumission introuvable"));

        double max = row.maxPoints().doubleValue();
        if (points < 0 || points > max) {
            throw new ValidationException("Les points doivent être entre 0 et " + max);
        }

        submissions.grade(id, points, feedback);

        SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
        boolean late = window.isLate(row.submittedAt());
        double grade = GradeRules.penalizedGrade(
                BigDecimal.valueOf(points), row.maxPoints(), window, row.submittedAt()).doubleValue();

        gradeNotifications.publish(new GradePublished(
                row.studentFullName(), row.studentEmail(), row.studentPhone(),
                row.exerciseTitle(), grade, feedback));

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("rawPoints", points);
        result.put("maxPoints", max);
        result.put("grade", grade);
        result.put("late", late);
        result.put("feedback", feedback);
        return ResponseEntity.ok(result);
    }
}