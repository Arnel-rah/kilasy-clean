package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record GradeExportRow(
        String reference,
        String fullName,
        String email,
        String cohort,
        String exerciseTitle,
        LocalDate deadline,
        Integer durationMinutes,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        BigDecimal maxPoints) {
}