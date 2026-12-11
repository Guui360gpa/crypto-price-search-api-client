package br.com.cryptopricesearch.service;

import br.com.cryptopricesearch.dto.user.UserResponse;
import br.com.cryptopricesearch.exception.UserNotFoundException;
import br.com.cryptopricesearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(user -> new UserResponse(user.getId(), user.getEmail(), user.getCreatedAt()))
                .orElseThrow(UserNotFoundException::new);
    }
}
