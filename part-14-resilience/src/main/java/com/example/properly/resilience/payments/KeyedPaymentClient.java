package com.example.properly.resilience.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Fix 1: the same retry, plus an idempotency key the provider uses to spot a repeat. */
@Component
public class KeyedPaymentClient {

    private final RestClient rest;

    public KeyedPaymentClient(RestClient.Builder builder, @Value("${payments.url}") String url) {
        this.rest = builder.baseUrl(url).build();
    }

    @Retryable
    public String charge(String orderId, long pence) {
        return rest.post().uri("/charges")
                .header("Idempotency-Key", "charge-" + orderId)   // same key on every attempt
                .contentType(MediaType.TEXT_PLAIN)
                .body("order=" + orderId + "&pence=" + pence)
                .retrieve()
                .body(String.class);
    }
}
