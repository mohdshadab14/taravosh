package learning._090_junit5_fundamentals.assignments;

import static org.junit.jupiter.api.Assertions.*;

import learning._090_junit5_fundamentals.assignments.PasswordValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ASSIGNMENT 1 - Basic assertions
 * ------------------------------------------------------------
 * Class under test: PasswordValidator (already implemented).
 * Rules: not null, length >= 8, at least 1 upper-case, 1 lower-case, 1 digit.
 *
 * Replace every fail("TODO...") with real assertions.
 * Use: assertTrue, assertFalse, assertAll (with a heading), @DisplayName.
 * Every test must follow Arrange / Act / Assert.
 */
class Assignment01_PasswordValidatorTest {

    private final PasswordValidator validator = new PasswordValidator();

    @Test
    @DisplayName("accepts a strong password")
    void acceptsStrongPassword() {
        // TODO: assertTrue(validator.isValid("Passw0rdOK")) and one more valid password
        fail("TODO");
    }

    @Test
    @DisplayName("rejects null")
    void rejectsNull() {
        // TODO
        fail("TODO");
    }

    @Test
    @DisplayName("rejects short passwords (boundary: 7 chars invalid, 8 chars valid)")
    void rejectsShortPasswords() {
        // TODO: test BOTH sides of the boundary
        fail("TODO");
    }

    @Test
    @DisplayName("rejects passwords missing a character class")
    void rejectsMissingCharacterClasses() {
        // TODO: use assertAll("missing classes", ...) with 3 assertions:
        //       no upper-case, no lower-case, no digit
        fail("TODO");
    }

    @Test
    @DisplayName("BONUS: a descriptive failure message is shown")
    void failureMessagesAreHelpful() {
        // TODO: add a message (String or Supplier<String>) to at least two of your assertions above
        fail("TODO");
    }
}
