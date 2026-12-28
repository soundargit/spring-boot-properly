package com.example.properly.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.chains.AnyRequestFirst;
import com.example.properly.chains.OverlappingChains;
import com.example.properly.chains.OverlappingChainsFixed;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.web.UnreachableFilterChainException;

/** Problem 2: with several chains, the first one whose securityMatcher matches handles the request. */
class ChainOrderTest {

    /** The chains FilterChainProxy tried for the request itself (before its "Securing" line, so not the /error dispatch). */
    static String matched(List<String> log) {
        List<String> tries = log.stream().takeWhile(l -> !l.contains("Securing "))
                .filter(l -> l.contains("Trying to match request against"))
                .map(l -> l.replaceAll(".*defined as '(\\w+)'.*matching \\[(.*?)\\] and having.*", "'$1' [$2]")).toList();
        return "chains tried: " + String.join(", then ", tries) + "; the last one handled it";
    }

    @Test
    void overlappingChainsInTheWrongOrder() {
        try (Shop shop = Shop.start(OverlappingChains.class, "logging.level.org.springframework.security=TRACE")) {
            int mark = shop.logMark();
            Shop.Resp r = shop.get("/api/admin/stats", "alice");
            Out.print("wrong order (/api/** first): GET /api/admin/stats as alice", r);
            System.out.println("===   " + matched(shop.logSince(mark)));
            assertThat(r.status()).isEqualTo(200);
        }
        try (Shop shop = Shop.start(OverlappingChainsFixed.class, "logging.level.org.springframework.security=TRACE")) {
            int mark = shop.logMark();
            Shop.Resp alice = shop.get("/api/admin/stats", "alice");
            List<String> log = shop.logSince(mark);
            Shop.Resp admin = shop.get("/api/admin/stats", "admin");
            Shop.Resp order = shop.get("/api/orders/1", "alice");
            Out.print("narrowest first: GET /api/admin/stats as alice", alice);
            System.out.println("===   " + matched(log));
            Out.print("narrowest first: GET /api/admin/stats as admin", admin);
            Out.print("narrowest first: GET /api/orders/1 as alice", order);
            assertThat(alice.status()).isEqualTo(403);
            assertThat(admin.status()).isEqualTo(200);
            assertThat(order.status()).isEqualTo(200);
        }
    }

    @Test
    void aCatchAllChainFirstFailsAtStartup() {
        Throwable failure = catchThrowable(() -> Shop.start(AnyRequestFirst.class).close());
        Throwable root = failure;
        while (root.getCause() != null) root = root.getCause();
        System.out.println("=== catch-all chain first: " + failure.getClass().getSimpleName() + ", caused by " + root.getClass().getSimpleName());
        System.out.println("===   " + root.getMessage().replaceAll(" and having filters \\[[^\\]]*\\]", " and having filters [...]"));
        assertThat(root).isInstanceOf(UnreachableFilterChainException.class);
    }
}
