package com.example.properly.looseconfig;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** The same record with Boot's defaults: unknown keys ignored, nothing validated. */
@ConfigurationProperties(prefix = "payments")
public record LoosePaymentProperties(String apiKey, Duration timeout, @DefaultValue Retry retry) {

    public record Retry(@DefaultValue("3") int maxAttempts) { }
}
