package com.core.accountservice.adapter.in.web;

import com.core.accountservice.application.dto.AccountResponse;
import com.core.accountservice.application.dto.OpenAccountRequest;
import com.core.accountservice.domain.port.in.CloseAccountUseCase;
import com.core.accountservice.domain.port.in.FreezeAccountUseCase;
import com.core.accountservice.domain.port.in.GetAccountUseCase;
import com.core.accountservice.domain.port.in.OpenAccountUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final OpenAccountUseCase openAccountUseCase;
    private final CloseAccountUseCase closeAccountUseCase;
    private final FreezeAccountUseCase freezeAccountUseCase;
    private final GetAccountUseCase getAccountUseCase;

    public AccountController(OpenAccountUseCase openAccountUseCase,
                             CloseAccountUseCase closeAccountUseCase,
                             FreezeAccountUseCase freezeAccountUseCase,
                             GetAccountUseCase getAccountUseCase) {
        this.openAccountUseCase = openAccountUseCase;
        this.closeAccountUseCase = closeAccountUseCase;
        this.freezeAccountUseCase = freezeAccountUseCase;
        this.getAccountUseCase = getAccountUseCase;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> open(
            @RequestBody OpenAccountRequest request,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {

        AccountResponse response = openAccountUseCase.open(request, idempotencyKey);
        return ResponseEntity
                .created(URI.create("/api/accounts/" + response.getAccountId()))
                .body(response);
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<AccountResponse> close(
            @PathVariable String accountId,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {
        return ResponseEntity.ok(closeAccountUseCase.close(accountId, idempotencyKey));
    }

    @PostMapping("/{accountId}/freeze")
    public ResponseEntity<AccountResponse> freeze(
            @PathVariable String accountId,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {
        return ResponseEntity.ok(freezeAccountUseCase.freeze(accountId, idempotencyKey));
    }

    @PostMapping("/{accountId}/unfreeze")
    public ResponseEntity<AccountResponse> unfreeze(
            @PathVariable String accountId,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {
        return ResponseEntity.ok(freezeAccountUseCase.unfreeze(accountId, idempotencyKey));
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getById(@PathVariable String accountId) {
        return ResponseEntity.ok(getAccountUseCase.getByAccountId(accountId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponse>> getByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(getAccountUseCase.getByUserId(userId));
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountResponse> getByAccountNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(getAccountUseCase.getByAccountNumber(accountNumber));
    }
}
