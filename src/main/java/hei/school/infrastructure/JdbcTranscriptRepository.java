package hei.school.infrastructure;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import hei.school.application.TranscriptRepository;
import hei.school.application.TranscriptRow;
import hei.school.application.TranscriptStudent;

@Repository
public class JdbcTranscriptRepository implements TranscriptRepository {

    private static final RowMapper<TranscriptStudent> STUDENT = (rs, i) -> new TranscriptStudent(
            rs.getLong("id"),
            rs.getString("reference"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("cohort"));

    private static final RowMapper<TranscriptRow> ROW = (rs, i) -> {
        Date deadline = rs.getDate("deadline");
        int duration = rs.getInt("duration_minutes");
        Integer durationOrNull = rs.wasNull() ? null : duration;
        Timestamp submitted = rs.getTimestamp("submitted_at");
        Timestamp started = rs.getTimestamp("started_at");
        long submissionId = rs.getLong("submission_id");
        Long submissionIdOrNull = rs.wasNull() ? null : submissionId;
        return new TranscriptRow(
                rs.getString("title"),
                deadline == null ? null : deadline.toLocalDate(),
                durationOrNull,
                rs.getBigDecimal("max_points"),
                submissionIdOrNull,
                submitted == null ? null : submitted.toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getString("feedback"),
                started == null ? null : started.toLocalDateTime());
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcTranscriptRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<TranscriptStudent> findStudent(long studentId) {
        return jdbcTemplate.query(
                "SELECT id, reference, full_name, email, cohort FROM student WHERE id = ?",
                STUDENT, studentId).stream().findFirst();
    }

    @Override
    public List<TranscriptRow> findRows(long studentId) {
        return jdbcTemplate.query(
                "SELECT e.title, e.deadline, e.duration_minutes, e.max_points, "
                        + "s.id AS submission_id, s.submitted_at, s.raw_points, s.feedback, es.started_at "
                        + "FROM exercise e "
                        + "LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                        + "ORDER BY e.deadline",
                ROW, studentId, studentId);
    }
}