package com.core.userservice.application.service;

import com.core.userservice.application.dto.RegisterUserRequest;
import com.core.userservice.application.dto.RegisterUserResponse;
import com.core.userservice.domain.exception.UserAlreadyExistsException;
import com.core.userservice.domain.model.User;
import com.core.userservice.domain.model.UserRole;
import com.core.userservice.domain.port.in.RegisterUserUseCase;
import com.core.userservice.domain.port.out.PasswordEncoderPort;
import com.core.userservice.domain.port.out.UserEventPublisherPort;
import com.core.userservice.domain.port.out.UserRepositoryPort;
import com.core.userservice.infrastructure.idempotency.IdempotencyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final UserEventPublisherPort eventPublisher;
    private final IdempotencyService idempotencyService;

    public RegisterUserService(UserRepositoryPort userRepository,
                               PasswordEncoderPort passwordEncoder,
                               UserEventPublisherPort eventPublisher,
                               IdempotencyService idempotencyService) {
        this.userRepository    = userRepository;
        this.passwordEncoder   = passwordEncoder;
        this.eventPublisher    = eventPublisher;
        this.idempotencyService = idempotencyService;
    }

    @Override
    @Transactional
    public RegisterUserResponse register(RegisterUserRequest request, String idempotencyKey) {
        return idempotencyService.process(idempotencyKey, () -> {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new UserAlreadyExistsException(
                        "Username already taken: " + request.getUsername());
            }
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new UserAlreadyExistsException(
                        "Email already registered: " + request.getEmail());
            }

            String encodedPassword = passwordEncoder.encode(request.getPassword());
            UserRole role = UserRole.valueOf(
                    request.getRole() != null ? request.getRole().toUpperCase() : "CUSTOMER");

            User user = User.create(request.getUsername(), request.getEmail(), encodedPassword, role);
            User saved = userRepository.save(user);

            // Publish via Outbox — same transaction
            eventPublisher.publishUserRegistered(saved);

            return new RegisterUserResponse(
                    saved.getUserId(),
                    saved.getUsername(),
                    saved.getEmail(),
                    saved.getStatus().name());
        });
    }
}
