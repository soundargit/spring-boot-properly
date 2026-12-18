package com.example.properly.looseconfig;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** The @Value way: each setting read where it's used, each with its own default. */
@Component
public class ValueSettings {

    @Value("${payments.retry.max-attempts:3}")
    public int maxAttempts;

    @Value("${payments.timeout:2s}")
    public Duration timeout;
}
