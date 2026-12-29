package com.example.properly.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.jwtchains.ResourceServerChain;
import com.example.properly.jwtchains.RolesAndScopes;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Problem 4: the token says ADMIN, and the API gives a 403. */
class AuthoritiesTest {

    static void run(String label, Api api, String token, int adminStatus, int ordersStatus) {
        Api.Resp me = api.get("/api/me", token);
        Api.Resp admin = api.get("/api/admin/stats", token);
        Api.Resp orders = api.get("/api/orders", token);
        System.out.println("=== " + label);
        System.out.println("===   GET /api/me -> " + Out.result(me));
        System.out.println("===   GET /api/admin/stats (hasRole ADMIN) -> " + Out.result(admin));
        System.out.println("===   GET /api/orders (SCOPE_orders.read) -> " + Out.result(orders));
        assertThat(admin.status()).isEqualTo(adminStatus);
        assertThat(orders.status()).isEqualTo(ordersStatus);
    }

    @Test
    void fourWaysToMapAuthorities() throws Exception {
        try (Issuer issuer = new Issuer()) {
            String ada = issuer.token(issuer.key1, c -> c.subject("ada").claim("roles", List.of("ADMIN")).claim("scope", "orders.read"));
            System.out.println("=== the token's claims: sub ada, roles [ADMIN], scope \"orders.read\"");
            String jwks = "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=" + issuer.url + "/jwks";
            try (Api api = Api.start(ResourceServerChain.class, jwks)) {
                run("Boot's default", api, ada, 403, 200);
            }
            try (Api api = Api.start(ResourceServerChain.class, jwks,
                    "spring.security.oauth2.resourceserver.jwt.authorities-claim-name=roles",
                    "spring.security.oauth2.resourceserver.jwt.authority-prefix=ROLE_")) {
                run("authorities-claim-name=roles, authority-prefix=ROLE_", api, ada, 200, 403);
            }
            try (Api api = Api.start(ResourceServerChain.class, jwks,
                    "spring.security.oauth2.resourceserver.jwt.authorities-claim-expressions=[roles],[scope]")) {
                run("authorities-claim-expressions=[roles],[scope]", api, ada, 403, 200);
            }
            try (Api api = Api.start(RolesAndScopes.class, jwks)) {
                run("a JwtAuthenticationConverter bean (scopes kept, roles added)", api, ada, 200, 200);
            }
        }
    }
}
