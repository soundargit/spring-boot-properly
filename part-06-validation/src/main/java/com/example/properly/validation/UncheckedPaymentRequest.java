package com.example.properly.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** The same request without @Valid on the nested fields: nothing inside them is checked. */
public record UncheckedPaymentRequest(
        @NotBlank String reference,
        @Positive long amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotNull Address billing,
        @NotEmpty List<LineItem> items) { }
