package com.example.properly.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.jwtchains.AccessTokenProfile;
import com.nimbusds.jose.JOSEObjectType;
import org.junit.jupiter.api.Test;

/** For issuers that send RFC 9068 tokens: Spring Security's createAtJwtValidator accepts typ at+jwt and requires the profile's claims. */
class AccessTokenProfileTest {

    @Test
    void rfc9068Tokens() throws Exception {
        try (Issuer issuer = new Issuer();
             Api api = Api.start(AccessTokenProfile.class, "orders.jwt.jwk-set-uri=" + issuer.url + "/jwks", "orders.jwt.issuer=" + issuer.url)) {
            JOSEObjectType at = new JOSEObjectType("at+jwt");
            Api.Resp full = api.get("/api/orders", issuer.token(issuer.key1, c -> c.jwtID("t-1").claim("client_id", "shop-web"), h -> h.type(at)));
            Api.Resp noClient = api.get("/api/orders", issuer.token(issuer.key1, c -> c.jwtID("t-2"), h -> h.type(at)));
            Api.Resp plainJwt = api.get("/api/orders", issuer.token(issuer.key1, c -> c.jwtID("t-3").claim("client_id", "shop-web")));
            System.out.println("=== createAtJwtValidator, GET /api/orders:");
            System.out.println("===   typ at+jwt with jti and client_id -> " + Out.result(full));
            System.out.println("===   typ at+jwt without client_id -> " + Out.result(noClient));
            System.out.println("===   typ JWT -> " + Out.result(plainJwt));
            assertThat(full.status()).isEqualTo(200);
            assertThat(noClient.status()).isEqualTo(401);
            assertThat(plainJwt.status()).isEqualTo(401);
        }
    }
}
