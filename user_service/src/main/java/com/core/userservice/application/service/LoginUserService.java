package com.core.userservice.application.service;

import com.core.userservice.application.dto.LoginRequest;
import com.core.userservice.application.dto.LoginResponse;
import com.core.userservice.domain.exception.InvalidCredentialsException;
import com.core.userservice.domain.exception.UserNotFoundException;
import com.core.userservice.domain.model.User;
import com.core.userservice.domain.port.in.LoginUserUseCase;
import com.core.userservice.domain.port.out.PasswordEncoderPort;
import com.core.userservice.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LoginUserService implements LoginUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public LoginUserService(UserRepositoryPort userRepository,
                            PasswordEncoderPort passwordEncoder) {
        this.userRepository  = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found: " + request.getUsername()));

        if (!user.isActive()) {
            throw new InvalidCredentialsException("User account is not active.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials.");
        }

        // Token generation is intentionally simple here; replace with JWT adapter
        String token = "Bearer " + UUID.randomUUID().toString().replace("-", "");

        return new LoginResponse(
                user.getUserId(),
                user.getUsername(),
                user.getRole().name(),
                token);
    }
}
