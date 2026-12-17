package hei.school.application;

import java.util.List;

public interface GradeExportRepository {
    List<GradeExportRow> findAll();
}