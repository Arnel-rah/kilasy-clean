package hei.school.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Submission(
        long id,
        long exerciseId,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        String feedback) {
}
