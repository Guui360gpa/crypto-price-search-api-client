package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.dto.auth.RegisterRequest;
import br.com.cryptopricesearch.exception.EmailAlreadyExistsException;
import br.com.cryptopricesearch.model.User;
import br.com.cryptopricesearch.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User(request.email(), passwordEncoder.encode(request.password()));
        userRepository.save(user);
    }
}
