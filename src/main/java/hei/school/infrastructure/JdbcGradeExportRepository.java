package hei.school.infrastructure;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import hei.school.application.GradeExportRepository;
import hei.school.application.GradeExportRow;

@Repository
public class JdbcGradeExportRepository implements GradeExportRepository {

    private static final RowMapper<GradeExportRow> MAPPER = (rs, i) -> {
        Date deadline = rs.getDate("deadline");
        int duration = rs.getInt("duration_minutes");
        Integer durationOrNull = rs.wasNull() ? null : duration;
        Timestamp submitted = rs.getTimestamp("submitted_at");
        return new GradeExportRow(
                rs.getString("reference"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("cohort"),
                rs.getString("title"),
                deadline == null ? null : deadline.toLocalDate(),
                durationOrNull,
                submitted == null ? null : submitted.toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getBigDecimal("max_points"));
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcGradeExportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<GradeExportRow> findAll() {
        return jdbcTemplate.query(
                "SELECT st.reference, st.full_name, st.email, st.cohort, "
                        + "e.title, e.deadline, e.duration_minutes, e.max_points, "
                        + "s.submitted_at, s.raw_points "
                        + "FROM submission s "
                        + "JOIN student st ON st.id = s.student_id "
                        + "JOIN exercise e ON e.id = s.exercise_id "
                        + "ORDER BY st.full_name, e.deadline",
                MAPPER);
    }
}