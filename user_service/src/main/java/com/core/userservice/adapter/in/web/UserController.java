package com.core.userservice.adapter.in.web;

import com.core.userservice.application.dto.*;
import com.core.userservice.domain.port.in.GetUserUseCase;
import com.core.userservice.domain.port.in.LoginUserUseCase;
import com.core.userservice.domain.port.in.RegisterUserUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Incoming adapter (REST): delegates to primary ports.
 * NO business logic here — only HTTP marshalling.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final GetUserUseCase getUserUseCase;

    public UserController(RegisterUserUseCase registerUserUseCase,
                          LoginUserUseCase loginUserUseCase,
                          GetUserUseCase getUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase    = loginUserUseCase;
        this.getUserUseCase      = getUserUseCase;
    }

    /** POST /api/users/register */
    @PostMapping("/register")
    public ResponseEntity<RegisterUserResponse> register(
            @RequestBody RegisterUserRequest request,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {

        RegisterUserResponse response = registerUserUseCase.register(request, idempotencyKey);
        return ResponseEntity
                .created(URI.create("/api/users/" + response.getUserId()))
                .body(response);
    }

    /** POST /api/users/login */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(loginUserUseCase.login(request));
    }

    /** GET /api/users/{userId} */
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getById(@PathVariable String userId) {
        return ResponseEntity.ok(getUserUseCase.getByUserId(userId));
    }

    /** GET /api/users?username=... */
    @GetMapping
    public ResponseEntity<UserResponse> getByUsername(@RequestParam String username) {
        return ResponseEntity.ok(getUserUseCase.getByUsername(username));
    }
}
