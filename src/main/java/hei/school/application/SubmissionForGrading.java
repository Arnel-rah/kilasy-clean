package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SubmissionForGrading(
        long id,
        LocalDateTime submittedAt,
        BigDecimal maxPoints,
        String exerciseTitle,
        LocalDate deadline,
        Integer durationMinutes,
        String studentFullName,
        String studentEmail,
        String studentPhone) {
}