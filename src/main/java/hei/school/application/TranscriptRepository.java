package hei.school.application;

import java.util.List;
import java.util.Optional;

public interface TranscriptRepository {

    Optional<TranscriptStudent> findStudent(long studentId);

    List<TranscriptRow> findRows(long studentId);
}