package com.example.properly.validation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/** @Validated on a bean turns on method validation: violations throw ConstraintViolationException. */
@Service
@Validated
public class PaymentService {

    public String pay(@Valid PaymentRequest request) {
        return UUID.randomUUID().toString();
    }

    public List<String> recent(@Min(1) @Max(100) int limit) {
        return List.of();
    }
}
