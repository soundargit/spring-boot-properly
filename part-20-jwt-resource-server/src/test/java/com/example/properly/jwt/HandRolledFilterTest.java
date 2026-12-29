package com.example.properly.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.jwtchains.HandRolledFilterChain;
import com.example.properly.jwtchains.ResourceServerChain;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Problem 1: a hand-rolled JWT filter believes whatever the token says. */
class HandRolledFilterTest {

    @Test
    void theFilterTrustsAForgedToken() throws Exception {
        try (Issuer issuer = new Issuer()) {
            String forged = issuer.unsignedToken(c -> c.subject("mallory").claim("roles", List.of("ADMIN")));
            String otherKey = issuer.token(Issuer.newKey("key-1"), c -> c.subject("mallory").claim("roles", List.of("ADMIN")));
            String expired = issuer.token(issuer.key1, c -> c.issueTime(Date.from(Instant.now().minusSeconds(90_000)))
                    .expirationTime(Date.from(Instant.now().minusSeconds(86_400))));
            System.out.println("=== the forged token: " + forged);

            try (Api api = Api.start(HandRolledFilterChain.class)) {
                Api.Resp a = api.get("/api/admin/stats", forged);
                Out.print("hand-rolled filter: GET /api/me, unsigned token (alg none), sub mallory, roles [ADMIN]", api.get("/api/me", forged));
                Out.print("hand-rolled filter: GET /api/admin/stats, same token", a);
                Api.Resp b = api.get("/api/admin/stats", otherKey);
                Out.print("hand-rolled filter: GET /api/admin/stats, signed with a key the issuer never had", b);
                Api.Resp c = api.get("/api/me", expired);
                Out.print("hand-rolled filter: GET /api/me, expired a day ago", c);
                assertThat(a.status()).isEqualTo(200);
                assertThat(b.status()).isEqualTo(200);
                assertThat(c.status()).isEqualTo(200);
            }
            try (Api api = Api.start(ResourceServerChain.class, "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=" + issuer.url + "/jwks")) {
                Api.Resp a = api.get("/api/admin/stats", forged);
                Api.Resp b = api.get("/api/admin/stats", otherKey);
                Api.Resp c = api.get("/api/me", expired);
                Out.print("resource server: unsigned token", a);
                Out.print("resource server: signed with a key the issuer never had", b);
                Out.print("resource server: expired a day ago", c);
                assertThat(List.of(a.status(), b.status(), c.status())).containsOnly(401);
            }
        }
    }
}
