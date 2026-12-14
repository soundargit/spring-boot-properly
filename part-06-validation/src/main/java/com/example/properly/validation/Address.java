package com.example.properly.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record Address(
        @NotBlank String line1,
        @NotBlank @Pattern(regexp = "[A-Z]{1,2}\\d[A-Z\\d]? ?\\d[A-Z]{2}", message = "must be a UK postcode")
        String postcode) { }
