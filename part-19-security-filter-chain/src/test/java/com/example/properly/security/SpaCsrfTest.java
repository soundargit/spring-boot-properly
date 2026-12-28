package com.example.properly.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.chains.SpaCsrfChain;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Problem 3, part 2: csrf.spa() puts the token in a cookie the app can read; the app sends it back in a header. */
class SpaCsrfTest {

    static final String BODY = "{\"totalPence\":1500}";

    @Test
    void theTokenGoesOutInACookieAndComesBackInAHeader() {
        try (Shop shop = Shop.start(SpaCsrfChain.class)) {
            Shop.Resp me = shop.get("/api/me", "alice");
            String cookie = me.cookies().getFirst();
            String token = cookie.substring("XSRF-TOKEN=".length(), cookie.indexOf(';'));
            Out.print("GET /api/me as alice", me, "Set-Cookie");

            Shop.Resp both = shop.send("POST", "/api/orders", "alice", Map.of("Cookie", "XSRF-TOKEN=" + token, "X-XSRF-TOKEN", token), BODY);
            Shop.Resp cookieOnly = shop.send("POST", "/api/orders", "alice", Map.of("Cookie", "XSRF-TOKEN=" + token), BODY);
            Shop.Resp headerOnly = shop.send("POST", "/api/orders", "alice", Map.of("X-XSRF-TOKEN", token), BODY);
            Shop.Resp wrong = shop.send("POST", "/api/orders", "alice", Map.of("Cookie", "XSRF-TOKEN=" + token, "X-XSRF-TOKEN", "guessed"), BODY);
            System.out.println("=== POST /api/orders as alice:");
            System.out.println("===   cookie and matching X-XSRF-TOKEN header -> " + both.status() + ", body " + both.body());
            System.out.println("===   cookie only (what a cross-site form gets the browser to send) -> " + cookieOnly.status());
            System.out.println("===   header only, no cookie -> " + headerOnly.status());
            System.out.println("===   cookie and a different header value -> " + wrong.status());
            System.out.println("===   XSRF-TOKEN cookie is HttpOnly: " + cookie.contains("HttpOnly"));

            assertThat(both.status()).isEqualTo(201);
            assertThat(cookieOnly.status()).isEqualTo(403);
            assertThat(headerOnly.status()).isEqualTo(403);
            assertThat(wrong.status()).isEqualTo(403);
            assertThat(cookie).doesNotContain("HttpOnly");
        }
    }
}
