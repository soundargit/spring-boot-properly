package com.example.properly.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.jwtchains.ResourceServerChain;
import com.nimbusds.jose.JOSEObjectType;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Problem 2: with only jwk-set-uri, Boot checks the signature and the dates, not who the token is from or for. */
class AudienceAndIssuerTest {

    static Map<String, String> tokens(Issuer issuer) {
        Map<String, String> t = new LinkedHashMap<>();
        t.put("good token (iss = our issuer, aud = orders-api)", issuer.token(issuer.key1, c -> {}));
        t.put("aud = billing-api (issued for another API)", issuer.token(issuer.key1, c -> c.audience("billing-api")));
        t.put("iss = https://other.example (another issuer)", issuer.token(issuer.key1, c -> c.issuer("https://other.example")));
        t.put("signed with another key, same kid", issuer.token(Issuer.newKey("key-1"), c -> {}));
        t.put("alg none (no signature)", issuer.unsignedToken(c -> {}));
        t.put("HS256 with the public key as the secret", issuer.hmacWithPublicKey());
        t.put("typ at+jwt (an RFC 9068 access token)", issuer.token(issuer.key1, c -> {}, h -> h.type(new JOSEObjectType("at+jwt"))));
        return t;
    }

    @Test
    void jwkSetUriOnly() throws Exception {
        try (Issuer issuer = new Issuer();
             Api api = Api.start(ResourceServerChain.class, "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=" + issuer.url + "/jwks")) {
            System.out.println("=== jwk-set-uri only, GET /api/orders:");
            Map<String, Integer> status = new LinkedHashMap<>();
            tokens(issuer).forEach((label, token) -> {
                Api.Resp r = api.get("/api/orders", token);
                status.put(label, r.status());
                System.out.println("===   " + label + " -> " + Out.result(r));
            });
            assertThat(status.get("aud = billing-api (issued for another API)")).isEqualTo(200);
            assertThat(status.get("iss = https://other.example (another issuer)")).isEqualTo(200);
        }
    }

    @Test
    void withIssuerAndAudiences() throws Exception {
        try (Issuer issuer = new Issuer();
             Api api = Api.start(ResourceServerChain.class,
                     "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=" + issuer.url + "/jwks",
                     "spring.security.oauth2.resourceserver.jwt.issuer-uri=" + issuer.url,
                     "spring.security.oauth2.resourceserver.jwt.audiences=orders-api")) {
            System.out.println("=== jwk-set-uri + issuer-uri + audiences, GET /api/orders:");
            Map<String, Integer> status = new LinkedHashMap<>();
            tokens(issuer).forEach((label, token) -> {
                Api.Resp r = api.get("/api/orders", token);
                status.put(label, r.status());
                System.out.println("===   " + label + " -> " + Out.result(r));
            });
            assertThat(status.values().stream().skip(1)).containsOnly(401);
            assertThat(status.get("good token (iss = our issuer, aud = orders-api)")).isEqualTo(200);

            Api.Resp none = api.get("/api/orders", null);
            System.out.println("=== no token -> " + none.status() + ", WWW-Authenticate: " + none.wwwAuthenticate().replaceAll("localhost:\\d+", "localhost:PORT"));
            Api.Resp post = api.send("POST", "/api/orders", tokens(issuer).values().iterator().next());
            Out.print("POST /api/orders with a good token and no CSRF token", post);
            assertThat(post.status()).isEqualTo(201);
        }
    }
}
