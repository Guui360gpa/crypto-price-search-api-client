package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.dto.auth.AuthResponse;
import br.com.cryptopricesearch.dto.auth.LoginRequest;
import br.com.cryptopricesearch.dto.auth.RegisterRequest;
import br.com.cryptopricesearch.exception.EmailAlreadyExistsException;
import br.com.cryptopricesearch.exception.InvalidCredentialsException;
import br.com.cryptopricesearch.model.User;
import br.com.cryptopricesearch.repository.UserRepository;
import br.com.cryptopricesearch.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User(request.email(), passwordEncoder.encode(request.password()));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResponse(jwtService.generateToken(user.getEmail()));
    }
}
