package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import hei.school.application.TranscriptRepository;
import hei.school.application.TranscriptRow;
import hei.school.application.TranscriptStudent;
import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;

/**
 * Grade transcript of a student.
 */
@Component
public class GradeReport {

    private final TranscriptRepository transcripts;
    private final Clock clock;

    public GradeReport(TranscriptRepository transcripts, Clock clock) {
        this.transcripts = transcripts;
        this.clock = clock;
    }

    public Map<String, Object> build(long studentId) {
        TranscriptStudent student = transcripts.findStudent(studentId).orElse(null);
        if (student == null) {
            return null;
        }

        List<TranscriptRow> rows = transcripts.findRows(studentId);
        List<Map<String, Object>> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;
        LocalDate today = LocalDate.now(clock);

        for (TranscriptRow row : rows) {
            Map<String, Object> line = new LinkedHashMap<>();
            SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
            line.put("exercise", row.exerciseTitle());
            line.put("deadline", window.deadline());
            if (window.isTimed()) {
                line.put("durationMinutes", window.durationMinutes());
            }

            if (!row.hasSubmission()) {
                line.put("status", window.hasDeadline() && window.deadline().isBefore(today)
                        ? "NON RENDU" : "À RENDRE");
                line.put("grade", null);
            } else {
                line.put("submittedAt", row.submittedAt());
                line.put("late", window.isLate(row.submittedAt()));
                if (window.isTimed() && row.startedAt() != null) {
                    line.put("timeUsedMinutes",
                            Duration.between(row.startedAt(), row.submittedAt()).toMinutes());
                }
                if (!row.isGraded()) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal grade = GradeRules.penalizedGrade(
                            row.rawPoints(), row.maxPoints(), window, row.submittedAt());
                    line.put("status", "CORRIGÉ");
                    line.put("grade", grade);
                    line.put("feedback", row.feedback());
                    total = total.add(grade);
                    graded++;
                }
            }
            lines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.reference());
        report.put("student", student.fullName());
        report.put("email", student.email());
        report.put("cohort", student.cohort());
        report.put("exercises", lines);
        report.put("average", graded == 0 ? null
                : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
        return report;
    }
}