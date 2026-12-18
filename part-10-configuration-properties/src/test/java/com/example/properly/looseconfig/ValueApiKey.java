package com.example.properly.looseconfig;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** @Value with no default: a missing key does fail at startup. */
@Component
public class ValueApiKey {

    @Value("${payments.api-key}")
    public String apiKey;
}
