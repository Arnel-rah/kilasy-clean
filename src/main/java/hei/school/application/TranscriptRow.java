package hei.school.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TranscriptRow(
        String exerciseTitle,
        LocalDate deadline,
        Integer durationMinutes,
        BigDecimal maxPoints,
        Long submissionId,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        String feedback,
        LocalDateTime startedAt) {

    public boolean hasSubmission() {
        return submissionId != null;
    }

    public boolean isGraded() {
        return rawPoints != null;
    }
}