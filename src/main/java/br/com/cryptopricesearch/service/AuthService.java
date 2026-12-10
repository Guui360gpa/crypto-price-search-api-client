package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.dto.auth.AuthResponse;
import br.com.cryptopricesearch.dto.auth.LoginRequest;
import br.com.cryptopricesearch.dto.auth.RegisterRequest;
import br.com.cryptopricesearch.exception.EmailAlreadyExistsException;
import br.com.cryptopricesearch.exception.InvalidCredentialsException;
import br.com.cryptopricesearch.model.User;
import br.com.cryptopricesearch.repository.UserRepository;
import br.com.cryptopricesearch.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User(request.email(), passwordEncoder.encode(request.password()));

        try {
            // saveAndFlush garante que o INSERT (e a checagem da constraint unica) ocorra aqui
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // Duas requisicoes simultaneas com o mesmo e-mail podem passar pelo existsByEmail;
            // a constraint uk_users_email do banco barra a segunda.
            throw new EmailAlreadyExistsException();
        }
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
