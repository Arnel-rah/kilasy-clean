package hei.school.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import hei.school.Exercise;

class ExerciseValidatorTest {

    StudentRepository students = mock(StudentRepository.class);
    ExerciseValidator validator = new ExerciseValidator(students);

    @Test void rejectsBlankTitle() {
        assertThrows(ValidationException.class,
                () -> validator.validateCreate("  ", null, 30, 20.0, LocalDate.now()));
    }

    @Test void rejectsNoDeadlineNoDuration() {
        assertThrows(ValidationException.class,
                () -> validator.validateCreate("TP", null, null, 20.0, LocalDate.now()));
    }

    @Test void rejectsNegativeDuration() {
        assertThrows(ValidationException.class,
                () -> validator.validateCreate("TP", null, -5, 20.0, LocalDate.now()));
    }

    @Test void rejectsNonPositiveMaxPoints() {
        assertThrows(ValidationException.class,
                () -> validator.validateCreate("TP", null, 30, 0.0, LocalDate.now()));
    }

    @Test void parseDeadline_rejectsPast() {
        LocalDate today = LocalDate.of(2026, 1, 15);
        assertThrows(ValidationException.class,
                () -> validator.parseDeadline("2026-01-14", today));
    }

    @Test void parseDeadline_rejectsBadFormat() {
        assertThrows(ValidationException.class,
                () -> validator.parseDeadline("15/01/2026", LocalDate.now()));
    }

    @Test void parseDeadline_acceptsFuture() {
        LocalDate today = LocalDate.of(2026, 1, 15);
        LocalDate d = validator.parseDeadline("2026-01-20", today);
        assertEquals(LocalDate.of(2026, 1, 20), d);
    }

    @Test void parseDeadline_nullReturnsNull() {
        assertNull(validator.parseDeadline(null, LocalDate.now()));
    }

    @Test void validateStart_rejectsUntimedExercise() {
        Exercise e = new Exercise();
        e.setDeadline(LocalDate.now().plusDays(1));
        assertThrows(ValidationException.class,
                () -> validator.validateStart(e, 7));
    }

    @Test void validateStart_rejectsUnknownStudent() {
        Exercise e = new Exercise();
        e.setDurationMinutes(30);
        when(students.exists(999)).thenReturn(false);
        assertThrows(NotFoundException.class,
                () -> validator.validateStart(e, 999));
    }

    @Test void validateStart_acceptsTimedAndKnownStudent() {
        Exercise e = new Exercise();
        e.setDurationMinutes(30);
        when(students.exists(7)).thenReturn(true);
        assertDoesNotThrow(() -> validator.validateStart(e, 7));
    }
}