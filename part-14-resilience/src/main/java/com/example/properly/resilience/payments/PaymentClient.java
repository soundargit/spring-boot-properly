package com.example.properly.resilience.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Charges a card through the payment provider. Retried on any exception: the default. */
@Component
public class PaymentClient {

    private final RestClient rest;

    public PaymentClient(RestClient.Builder builder, @Value("${payments.url}") String url) {
        this.rest = builder.baseUrl(url).build();
    }

    @Retryable
    public String charge(String orderId, long pence) {
        return rest.post().uri("/charges")
                .contentType(MediaType.TEXT_PLAIN)
                .body("order=" + orderId + "&pence=" + pence)
                .retrieve()
                .body(String.class);
    }
}
