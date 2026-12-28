package com.example.properly.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.chains.BasicChain;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Problem 1: two 401/403 look alike from outside; the TRACE log names the filter that sent each one. */
class WhichFilterTest {

    static final String DECISIONS = "Securing|Invalid CSRF token|to authentication entry point|to access denied handler|Responding with 403";

    static List<String> decisions(List<String> log) {
        return log.stream().filter(l -> l.matches(".*(" + DECISIONS + ").*") && !l.contains("/error")).toList();
    }

    @Test
    void threeRefusals() {
        try (Shop shop = Shop.start(BasicChain.class, "logging.level.org.springframework.security=TRACE")) {
            System.out.println("=== the chain's filters, in order: " + shop.chains().get("chain 1"));

            int mark = shop.logMark();
            Shop.Resp anonymous = shop.get("/api/orders/1", null);
            List<String> log1 = shop.logSince(mark);

            mark = shop.logMark();
            Shop.Resp notAdmin = shop.get("/api/admin/stats", "alice");
            List<String> log2 = shop.logSince(mark);

            mark = shop.logMark();
            Shop.Resp post = shop.send("POST", "/api/orders", "alice", Map.of(), "{\"totalPence\":1500}");
            List<String> log3 = shop.logSince(mark);

            Out.print("1. GET /api/orders/1, no credentials", anonymous, "WWW-Authenticate");
            Out.print("2. GET /api/admin/stats as alice (ROLE_USER)", notAdmin, "WWW-Authenticate");
            Out.print("3. POST /api/orders as alice, right password", post, "WWW-Authenticate");

            Out.printLog("TRACE log, request 1", decisions(log1));
            Out.printLog("TRACE log, request 2", decisions(log2));
            Out.printLog("TRACE log, request 3", decisions(log3));
            Out.printLog("request 3, every filter it reached", log3.stream()
                    .takeWhile(l -> !l.contains("Responding with 403"))
                    .filter(l -> l.contains("Invoking") || l.contains("Invalid CSRF token") || l.contains("Securing POST")).toList());
            System.out.println("=== request 3 reached BasicAuthenticationFilter: "
                    + log3.stream().anyMatch(l -> l.contains("Found username 'alice'")));

            assertThat(anonymous.status()).isEqualTo(401);
            assertThat(notAdmin.status()).isEqualTo(403);
            assertThat(post.status()).isEqualTo(403);
            assertThat(decisions(log2)).anyMatch(l -> l.contains("to access denied handler"));
            assertThat(decisions(log3)).anyMatch(l -> l.contains("Invalid CSRF token found"));
            assertThat(log3).noneMatch(l -> l.contains("Found username 'alice'"));
        }
    }
}
