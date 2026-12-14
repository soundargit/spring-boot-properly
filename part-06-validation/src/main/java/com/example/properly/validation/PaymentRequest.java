package com.example.properly.validation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** @Valid on the nested fields makes validation cascade into them. */
public record PaymentRequest(
        @NotBlank String reference,
        @Positive long amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotNull @Valid Address billing,
        @NotEmpty List<@Valid LineItem> items) { }
