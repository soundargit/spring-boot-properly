package com.example.properly.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.jwtchains.ResourceServerChain;
import com.example.properly.jwtchains.StrictDecoder;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;

/** Problem 3: a token without exp never expires, and "expired" means expired more than 60 seconds ago. */
class ExpiryTest {

    @Test
    void expiry() throws Exception {
        try (Issuer issuer = new Issuer()) {
            String noExp = issuer.token(issuer.key1, c -> c.expirationTime(null));
            String expired30 = issuer.token(issuer.key1, c -> c.issueTime(Date.from(Instant.now().minusSeconds(600)))
                    .expirationTime(Date.from(Instant.now().minusSeconds(30))));
            String expired90 = issuer.token(issuer.key1, c -> c.issueTime(Date.from(Instant.now().minusSeconds(600)))
                    .expirationTime(Date.from(Instant.now().minusSeconds(90))));

            try (Api api = Api.start(ResourceServerChain.class,
                    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=" + issuer.url + "/jwks",
                    "spring.security.oauth2.resourceserver.jwt.issuer-uri=" + issuer.url,
                    "spring.security.oauth2.resourceserver.jwt.audiences=orders-api")) {
                Api.Resp a = api.get("/api/orders", noExp);
                Api.Resp b = api.get("/api/orders", expired30);
                Api.Resp c = api.get("/api/orders", expired90);
                System.out.println("=== Boot's decoder (issuer-uri + audiences), GET /api/orders:");
                System.out.println("===   no exp claim at all -> " + Out.result(a));
                System.out.println("===   expired 30 seconds ago -> " + Out.result(b));
                System.out.println("===   expired 90 seconds ago -> " + Out.result(c));
                assertThat(a.status()).isEqualTo(200);
                assertThat(b.status()).isEqualTo(200);
                assertThat(c.status()).isEqualTo(401);
            }
            try (Api api = Api.start(StrictDecoder.class, "orders.jwt.jwk-set-uri=" + issuer.url + "/jwks", "orders.jwt.issuer=" + issuer.url)) {
                Api.Resp a = api.get("/api/orders", noExp);
                Api.Resp b = api.get("/api/orders", expired30);
                System.out.println("=== StrictDecoder (exp required), GET /api/orders:");
                System.out.println("===   no exp claim at all -> " + Out.result(a));
                System.out.println("===   expired 30 seconds ago -> " + Out.result(b));
                assertThat(a.status()).isEqualTo(401);
            }
        }
    }
}
