package hei.school.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CsvFormatter {

    private static final String HEADER =
            "reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20";

    public static String format(List<ExportLine> lines) {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (ExportLine line : lines) {
            sb.append(escape(line.reference())).append(';')
                    .append(escape(line.student())).append(';')
                    .append(escape(line.email())).append(';')
                    .append(escape(line.cohort())).append(';')
                    .append(escape(line.exercise())).append(';')
                    .append(line.deadline() == null ? "" : line.deadline()).append(';')
                    .append(line.submittedAt() == null ? "" : line.submittedAt()).append(';')
                    .append(line.late() ? "oui" : "non").append(';')
                    .append(line.note() == null ? "" : line.note().toPlainString().replace('.', ','))
                    .append('\n');
        }
        return sb.toString();
    }

    /** Échappe ; et " pour éviter de casser le CSV. */
    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(";") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}