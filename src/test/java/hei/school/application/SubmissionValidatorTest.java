package hei.school.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionValidatorTest {
    SubmissionValidator validator = new SubmissionValidator(null);

    @Test void rejectsBlankContentAndRepo() {
        assertThrows(ValidationException.class,
                () -> validator.validateInput(1, "", ""));
    }

    @Test
    void rejectsNonGithubRepo() {
        assertThrows(ValidationException.class,
                () -> validator.validateInput(1, null, "https://gitlab.com/x/y"));
    }

    @Test void acceptsGithubRepo() {
        assertDoesNotThrow(() -> validator.validateInput(1, null, "https://github.com/x/y"));
    }

    @Test void acceptsCode() {
        assertDoesNotThrow(() -> validator.validateInput(1, "print('hi')", null));
    }
}