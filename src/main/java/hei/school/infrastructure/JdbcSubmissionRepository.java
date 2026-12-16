package hei.school.infrastructure;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import hei.school.application.SubmissionForGrading;
import hei.school.application.SubmissionRepository;
import hei.school.application.SubmissionWithExercise;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    private static final RowMapper<SubmissionWithExercise> WITH_EXERCISE = (rs, i) -> {
        Date deadline = rs.getDate("deadline");
        int duration = rs.getInt("duration_minutes");
        Integer durationOrNull = rs.wasNull() ? null : duration;
        return new SubmissionWithExercise(
                rs.getLong("id"),
                rs.getLong("student_id"),
                rs.getString("content"),
                rs.getString("repo_url"),
                rs.getTimestamp("submitted_at").toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getString("feedback"),
                rs.getString("title"),
                deadline == null ? null : deadline.toLocalDate(),
                durationOrNull,
                rs.getBigDecimal("max_points"));
    };

    private static final RowMapper<SubmissionForGrading> FOR_GRADING = (rs, i) -> {
        Date deadline = rs.getDate("deadline");
        int duration = rs.getInt("duration_minutes");
        Integer durationOrNull = rs.wasNull() ? null : duration;
        return new SubmissionForGrading(
                rs.getLong("id"),
                rs.getTimestamp("submitted_at").toLocalDateTime(),
                rs.getBigDecimal("max_points"),
                rs.getString("title"),
                deadline == null ? null : deadline.toLocalDate(),
                durationOrNull,
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"));
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcSubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long save(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) "
                        + "VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class, exerciseId, studentId, content, repoUrl, Timestamp.valueOf(submittedAt));
    }

    @Override
    public boolean exists(long exerciseId, long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?",
                Integer.class, exerciseId, studentId);
        return count != null && count > 0;
    }

    @Override
    public Optional<SubmissionWithExercise> findWithExercise(long submissionId) {
        return jdbcTemplate.query(
                "SELECT s.id, s.student_id, s.content, s.repo_url, s.submitted_at, s.raw_points, s.feedback, "
                        + "e.title, e.deadline, e.duration_minutes, e.max_points "
                        + "FROM submission s JOIN exercise e ON e.id = s.exercise_id WHERE s.id = ?",
                WITH_EXERCISE, submissionId).stream().findFirst();
    }

    @Override
    public Optional<SubmissionForGrading> findForGrading(long submissionId) {
        return jdbcTemplate.query(
                "SELECT s.id, s.submitted_at, e.title, e.deadline, e.duration_minutes, e.max_points, "
                        + "st.full_name, st.email, st.phone "
                        + "FROM submission s JOIN exercise e ON e.id = s.exercise_id "
                        + "JOIN student st ON st.id = s.student_id WHERE s.id = ?",
                FOR_GRADING, submissionId).stream().findFirst();
    }

    @Override
    public void grade(long submissionId, double points, String feedback) {
        jdbcTemplate.update(
                "UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                points, feedback, submissionId);
    }
}