package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExportLine(
        String reference,
        String student,
        String email,
        String cohort,
        String exercise,
        LocalDate deadline,
        LocalDateTime submittedAt,
        boolean late,
        BigDecimal note) {
}