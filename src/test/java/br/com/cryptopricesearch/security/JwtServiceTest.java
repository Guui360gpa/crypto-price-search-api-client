package br.com.cryptopricesearch.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtServiceTest {

    private static final String TEST_SECRET = "MDEyMzQ1Njc4OUFCQ0RFRjAxMjM0NTY3ODlBQkNERUY=";

    @Test
    void generatesTokenWithEmailAsSubject() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3_600_000);

        String token = jwtService.generateToken("user@example.com");

        assertEquals("user@example.com", jwtService.extractSubject(token));
    }
}
