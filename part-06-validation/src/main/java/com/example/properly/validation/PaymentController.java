package com.example.properly.validation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** No @Validated here: Spring MVC 6.1+ validates constrained parameters itself. */
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> create(@Valid @RequestBody PaymentRequest request) {
        return Map.of("id", UUID.randomUUID().toString());
    }

    @PostMapping("/unchecked")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> createUnchecked(@Valid @RequestBody UncheckedPaymentRequest request) {
        return Map.of("id", UUID.randomUUID().toString());
    }

    /** No @Valid: the service validates instead, by throwing ConstraintViolationException. */
    @PostMapping("/via-service")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> createViaService(@RequestBody PaymentRequest request) {
        return Map.of("id", service.pay(request));
    }

    @GetMapping
    public List<String> recent(@RequestParam @Min(1) @Max(100) int limit) {
        return service.recent(limit);
    }

    @GetMapping("/boom")
    public String boom() {
        throw new IllegalStateException("connection refused: db-primary.internal:5432 (user payments_rw)");
    }
}
