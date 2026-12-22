package com.example.properly.resilience.jitter;

import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

/** The same call with a fixed delay, and with jitter added. */
@Component
public class Callers {

    public final RecoveringApi fixedApi = new RecoveringApi();
    public final RecoveringApi jitteredApi = new RecoveringApi();

    @Retryable(maxRetries = 1, delay = 500)
    public String fixedDelay(String caller) { return fixedApi.call(caller); }

    @Retryable(maxRetries = 1, delay = 500, jitter = 250)
    public String withJitter(String caller) { return jitteredApi.call(caller); }

    public RecoveringApi fixedApi() { return fixedApi; }
    public RecoveringApi jitteredApi() { return jitteredApi; }
}
