package br.com.cryptopricesearch.dto.auth;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestValidationTest {

    private static final String VALID_EMAIL = "user@example.com";

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void acceptsPasswordWithinLimits() {
        assertTrue(invalidFields(new RegisterRequest(VALID_EMAIL, "12345678")).isEmpty());
        assertTrue(invalidFields(new RegisterRequest(VALID_EMAIL, "a".repeat(72))).isEmpty());
    }

    @Test
    void rejectsPasswordShorterThanEightCharacters() {
        assertEquals(Set.of("password"), invalidFields(new RegisterRequest(VALID_EMAIL, "1234567")));
    }

    @Test
    void rejectsPasswordLongerThanSeventyTwoCharacters() {
        assertTrue(invalidFields(new RegisterRequest(VALID_EMAIL, "a".repeat(73))).contains("password"));
    }

    @Test
    void acceptsAccentedPasswordUpToSeventyTwoBytes() {
        // 36 x "ç" = 72 bytes em UTF-8
        assertTrue(invalidFields(new RegisterRequest(VALID_EMAIL, "ç".repeat(36))).isEmpty());
    }

    @Test
    void rejectsAccentedPasswordAboveSeventyTwoBytes() {
        // 37 x "ç" = 37 caracteres (passa no @Size), mas 74 bytes (excede o limite do BCrypt)
        assertEquals(
                Set.of("passwordWithinByteLimit"),
                invalidFields(new RegisterRequest(VALID_EMAIL, "ç".repeat(37)))
        );
    }

    @Test
    void rejectsEmailLongerThanColumnSize() {
        String longEmail = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(63) + ".com";

        assertTrue(longEmail.length() > 255);
        assertTrue(invalidFields(new RegisterRequest(longEmail, "12345678")).contains("email"));
    }

    private Set<String> invalidFields(RegisterRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }
}
