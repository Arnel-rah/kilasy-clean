package hei.school;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import hei.school.application.*;
import hei.school.Exercise;

@RestController
public class ExerciseController {

    @Autowired
    private ExerciseRepository exercises;

    @Autowired
    private ExerciseValidator validator;

    @Autowired
    private Clock clock;

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return exercises.findAll();
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        Exercise found = exercises.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercice introuvable"));
        return ResponseEntity.ok(found);
    }

    @PostMapping("/exercises")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String deadlineRaw = (String) body.get("deadline");
        Integer durationMinutes = body.get("durationMinutes") == null
                ? null : ((Number) body.get("durationMinutes")).intValue();
        Double maxPoints = body.get("maxPoints") == null
                ? null : ((Number) body.get("maxPoints")).doubleValue();

        LocalDate today = LocalDate.now(clock);
        validator.validateCreate(title, deadlineRaw, durationMinutes, maxPoints, today);
        LocalDate deadline = validator.parseDeadline(deadlineRaw, today);
        double effectiveMaxPoints = maxPoints == null ? 20 : maxPoints;

        // TODO: get the logged-in teacher once authentication exists
        long teacherId = 1;
        if (body.get("teacherId") != null) {
            teacherId = ((Number) body.get("teacherId")).longValue();
        }

        long id = exercises.create(teacherId, title, (String) body.get("description"),
                effectiveMaxPoints, deadline, durationMinutes);

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", title);
        result.put("maxPoints", effectiveMaxPoints);
        result.put("deadline", deadline);
        result.put("durationMinutes", durationMinutes);
        return ResponseEntity.status(201).body(result);
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<?> start(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            throw new ValidationException("studentId est obligatoire");
        }
        long studentId = ((Number) body.get("studentId")).longValue();

        Exercise exercise = exercises.findById(id)
                .orElseThrow(() -> new NotFoundException("Exercice introuvable"));
        validator.validateStart(exercise, studentId);

        LocalDateTime now = LocalDateTime.now(clock);
        Optional<LocalDateTime> alreadyStarted = exercises.findStart(id, studentId);
        LocalDateTime startedAt = alreadyStarted.orElse(now);
        if (alreadyStarted.isEmpty()) {
            exercises.start(id, studentId, startedAt);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", id);
        result.put("studentId", studentId);
        result.put("startedAt", startedAt);
        result.put("durationMinutes", exercise.getDurationMinutes());
        result.put("endsAt", exercise.window().endsAt(startedAt));
        return ResponseEntity.status(alreadyStarted.isEmpty() ? 201 : 200).body(result);
    }
}