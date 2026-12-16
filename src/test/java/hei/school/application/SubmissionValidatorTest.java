package hei.school.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubmissionValidatorTest {

    SubmissionRepository submissions = mock(SubmissionRepository.class);
    SubmissionValidator validator = new SubmissionValidator(submissions);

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
}