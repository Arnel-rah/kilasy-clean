package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SubmissionWithExercise(
        long id,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        String feedback,
        String exerciseTitle,
        LocalDate deadline,
        Integer durationMinutes,
        BigDecimal maxPoints) {
}
