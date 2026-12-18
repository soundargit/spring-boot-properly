package com.example.properly.config;

import java.time.Duration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * The fixed version: one typed object, checked at startup.
 * ignoreUnknownFields = false turns a misspelled key under "payments." into a startup failure.
 */
@ConfigurationProperties(prefix = "payments", ignoreUnknownFields = false)
@Validated
public record PaymentProperties(
        @NotBlank String apiKey,
        @NotNull @DurationMin(seconds = 1) Duration timeout,
        @Valid @DefaultValue Retry retry) {

    public record Retry(@DefaultValue("3") @Min(1) @Max(10) int maxAttempts) { }
}
