package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.dto.auth.AuthResponse;
import br.com.cryptopricesearch.dto.auth.LoginRequest;
import br.com.cryptopricesearch.dto.auth.RegisterRequest;
import br.com.cryptopricesearch.exception.EmailAlreadyExistsException;
import br.com.cryptopricesearch.exception.InvalidCredentialsException;
import br.com.cryptopricesearch.model.User;
import br.com.cryptopricesearch.repository.UserRepository;
import br.com.cryptopricesearch.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void returnsTokenWhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest("user@example.com", "password");
        User user = new User("user@example.com", "hashed-password");

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(true);
        when(jwtService.generateToken(user.getEmail())).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("jwt-token", response.token());
    }

    @Test
    void throwsExceptionWhenPasswordDoesNotMatch() {
        LoginRequest request = new LoginRequest("user@example.com", "wrong-password");
        User user = new User("user@example.com", "hashed-password");

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.password(), user.getPasswordHash())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
    }

    @Test
    void registersUserWithHashedPassword() {
        RegisterRequest request = new RegisterRequest("user@example.com", "password123");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashed-password");

        authService.register(request);

        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void throwsEmailAlreadyExistsWhenEmailIsAlreadyRegistered() {
        RegisterRequest request = new RegisterRequest("user@example.com", "password123");

        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void throwsEmailAlreadyExistsWhenConcurrentRegistrationViolatesUniqueConstraint() {
        // Simula a corrida: existsByEmail retorna false, mas outra requisicao insere o e-mail antes
        RegisterRequest request = new RegisterRequest("user@example.com", "password123");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("hashed-password");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("uk_users_email"));

        assertThrows(EmailAlreadyExistsException.class, () -> authService.register(request));
    }
}
