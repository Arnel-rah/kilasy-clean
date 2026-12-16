package hei.school.application;

import java.time.LocalDateTime;
import java.util.Optional;
import hei.school.domain.Submission;

public interface SubmissionRepository {

    long save(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt);

    boolean exists(long exerciseId, long studentId);

    Optional<SubmissionWithExercise> findWithExercise(long submissionId);

    Optional<SubmissionForGrading> findForGrading(long submissionId);

    void grade(long submissionId, double points, String feedback);
}
