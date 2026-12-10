package br.com.cryptopricesearch.dto.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password
) {

    private static final int BCRYPT_MAX_BYTES = 72;

    /**
     * O BCrypt aceita no maximo 72 bytes. Caracteres acentuados ocupam 2 bytes em UTF-8,
     * entao uma senha com ate 72 caracteres ainda pode ultrapassar o limite.
     */
    @AssertTrue(message = "password must not exceed 72 bytes")
    public boolean isPasswordWithinByteLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
    }
}
