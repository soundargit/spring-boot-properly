package com.example.properly.resilience.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Fix 2, for a provider without idempotency keys: never retry a request that may have been processed. */
@Component
public class CarefulPaymentClient {

    private final RestClient rest;

    public CarefulPaymentClient(RestClient.Builder builder, @Value("${payments.url}") String url) {
        this.rest = builder.baseUrl(url).build();
    }

    @Retryable(predicate = NotSentPredicate.class)
    public String charge(String orderId, long pence) {
        return rest.post().uri("/charges")
                .contentType(MediaType.TEXT_PLAIN)
                .body("order=" + orderId + "&pence=" + pence)
                .retrieve()
                .body(String.class);
    }
}
