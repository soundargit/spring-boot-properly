package com.example.properly.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.chains.CorsChain;
import com.example.properly.chains.CorsDefaultsWithMvc;
import com.example.properly.chains.CorsInChain;
import com.example.properly.chains.CorsMvcOnly;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Problem 3, part 1: the browser's CORS preflight carries no credentials, so it must be answered before authorization. */
class CorsTest {

    static Map<String, String> preflight(String origin) {
        return Map.of("Origin", origin, "Access-Control-Request-Method", "POST", "Access-Control-Request-Headers", "authorization,content-type");
    }

    static final String[] CORS_HEADERS = {"WWW-Authenticate", "Access-Control-Allow-Origin", "Access-Control-Allow-Methods",
            "Access-Control-Allow-Headers", "Access-Control-Allow-Credentials"};

    @Test
    void corsOutsideTheChain() {
        try (Shop shop = Shop.start(CorsMvcOnly.class)) {
            Shop.Resp r = shop.send("OPTIONS", "/api/orders", null, preflight("http://localhost:3000"), null);
            Out.print("CORS in Spring MVC only: preflight from http://localhost:3000", r, CORS_HEADERS);
            System.out.println("===   CorsFilter in the chain: " + shop.chains().get("chain 1").contains("CorsFilter"));
            assertThat(r.status()).isEqualTo(401);
        }
        try (Shop shop = Shop.start(CorsInChain.class)) {
            Shop.Resp r = shop.send("OPTIONS", "/api/orders", null, preflight("http://localhost:3000"), null);
            Out.print("corsConfigurationSource bean, no http.cors(): preflight from http://localhost:3000", r, CORS_HEADERS);
            System.out.println("===   CorsFilter in the chain: " + shop.chains().get("chain 1").contains("CorsFilter"));
            assertThat(r.status()).isEqualTo(401);
        }
    }

    @Test
    void corsInTheChain() {
        try (Shop shop = Shop.start(CorsChain.class)) {
            Shop.Resp ok = shop.send("OPTIONS", "/api/orders", null, preflight("http://localhost:3000"), null);
            Shop.Resp evil = shop.send("OPTIONS", "/api/orders", null, preflight("http://evil.example"), null);
            Out.print("http.cors() + corsConfigurationSource: preflight from http://localhost:3000", ok, CORS_HEADERS);
            Out.print("http.cors() + corsConfigurationSource: preflight from http://evil.example", evil, CORS_HEADERS);
            System.out.println("===   the chain's filters: " + shop.chains().get("chain 1"));
            assertThat(ok.status()).isEqualTo(200);
            assertThat(ok.header("Access-Control-Allow-Origin")).isEqualTo("http://localhost:3000");
            assertThat(evil.status()).isEqualTo(403);
        }
        try (Shop shop = Shop.start(CorsDefaultsWithMvc.class)) {
            Shop.Resp ok = shop.send("OPTIONS", "/api/orders", null, preflight("http://localhost:3000"), null);
            Out.print("http.cors() + rules in Spring MVC: preflight from http://localhost:3000", ok, CORS_HEADERS);
            System.out.println("===   filter added for CORS: " + shop.chains().get("chain 1").stream()
                    .filter(f -> f.contains("Cors") || f.contains("PreFlight")).toList());
            assertThat(ok.status()).isEqualTo(200);
        }
    }
}
