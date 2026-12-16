package hei.school.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import hei.school.Exercise;

class SubmissionValidatorTest {

    SubmissionRepository submissions = mock(SubmissionRepository.class);
    ExerciseRepository exercises = mock(ExerciseRepository.class);
    SubmissionValidator validator = new SubmissionValidator(submissions, exercises);

    @Test void rejectsBlankContentAndRepo() {
        assertThrows(ValidationException.class,
                () -> validator.validateInput(1, "", ""));
    }

    @Test void rejectsNonGithubRepo() {
        assertThrows(ValidationException.class,
                () -> validator.validateInput(1, null, "https://gitlab.com/x/y"));
    }

    @Test void acceptsGithubRepo() {
        assertDoesNotThrow(() -> validator.validateInput(1, null, "https://github.com/x/y"));
    }

    @Test void acceptsCode() {
        assertDoesNotThrow(() -> validator.validateInput(1, "print('hi')", null));
    }

    @Test void rejectsAlreadySubmitted() {
        when(submissions.exists(42, 7)).thenReturn(true);
        assertThrows(ConflictException.class,
                () -> validator.ensureNotAlreadySubmitted(42, 7));
    }

    @Test void allowsFreshSubmission() {
        when(submissions.exists(42, 7)).thenReturn(false);
        assertDoesNotThrow(() -> validator.ensureNotAlreadySubmitted(42, 7));
    }

    private Exercise timedExercise() {
        Exercise e = new Exercise();
        e.setId(42L);
        e.setDeadline(LocalDate.now().plusDays(1));
        e.setDurationMinutes(30);
        return e;
    }

    private Exercise untimedExercise() {
        Exercise e = new Exercise();
        e.setId(42L);
        e.setDeadline(LocalDate.now().plusDays(1));
        return e;
    }

    @Test void untimedExercise_alwaysValid() {
        LocalDateTime now = LocalDateTime.now();
        assertDoesNotThrow(() -> validator.validateTiming(untimedExercise(), 7, now));
    }

    @Test void timedExercise_notStarted_throws422() {
        when(exercises.findStart(42, 7)).thenReturn(Optional.empty());
        assertThrows(UnprocessableException.class,
                () -> validator.validateTiming(timedExercise(), 7, LocalDateTime.now()));
    }

    @Test void timedExercise_timeOver_throws422() {
        LocalDateTime startedAt = LocalDateTime.now().minusMinutes(60);
        when(exercises.findStart(42, 7)).thenReturn(Optional.of(startedAt));
        assertThrows(UnprocessableException.class,
                () -> validator.validateTiming(timedExercise(), 7, LocalDateTime.now()));
    }

    @Test void timedExercise_withinTime_ok() {
        LocalDateTime startedAt = LocalDateTime.now().minusMinutes(10);
        when(exercises.findStart(42, 7)).thenReturn(Optional.of(startedAt));
        assertDoesNotThrow(() -> validator.validateTiming(timedExercise(), 7, LocalDateTime.now()));
    }
}