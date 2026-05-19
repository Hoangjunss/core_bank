
---

###  `.agent/skills/create-rest-adapter.md`

```markdown
---
name: create-rest-adapter
description: Create a REST controller as an incoming adapter
version: 1.0
---

# Skill: Create REST Adapter (Incoming)

## Steps
1. Create class in `adapter/in/web/` annotated with `@RestController` and `@RequestMapping`.
2. Inject the use case (primary port) via constructor.
3. Controller method receives DTO request, calls use case, returns DTO response.
4. **NO** business logic in controller.
5. Extract `Idempotency-Key` from request header.

## Example
```java
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final InitiatePaymentUseCase initiatePaymentUseCase;

    public PaymentController(InitiatePaymentUseCase initiatePaymentUseCase) {
        this.initiatePaymentUseCase = initiatePaymentUseCase;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> initiate(
            @RequestBody PaymentRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey) {
        PaymentResponse response = initiatePaymentUseCase.initiate(request, idempotencyKey);
        return ResponseEntity.ok(response);
    }
}