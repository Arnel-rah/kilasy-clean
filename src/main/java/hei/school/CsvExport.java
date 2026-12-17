package hei.school;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.CsvFormatter;
import hei.school.application.ExportLine;
import hei.school.application.GradeExportRepository;
import hei.school.application.GradeExportRow;
import hei.school.domain.GradeRules;
import hei.school.domain.SubmissionWindow;

@RestController
public class CsvExport {

    @Autowired
    private GradeExportRepository exportRepository;

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        List<GradeExportRow> rows = exportRepository.findAll();
        List<ExportLine> lines = rows.stream().map(row -> {
            SubmissionWindow window = new SubmissionWindow(row.deadline(), row.durationMinutes());
            boolean late = row.submittedAt() != null && window.isLate(row.submittedAt());
            BigDecimal note = null;
            if (row.rawPoints() != null && row.submittedAt() != null) {
                note = GradeRules.penalizedGrade(
                        row.rawPoints(), row.maxPoints(), window, row.submittedAt());
            }
            return new ExportLine(
                    row.reference(), row.fullName(), row.email(), row.cohort(),
                    row.exerciseTitle(), row.deadline(), row.submittedAt(), late, note);
        }).toList();

        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(CsvFormatter.format(lines));
    }
}