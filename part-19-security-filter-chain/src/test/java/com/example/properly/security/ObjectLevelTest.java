package com.example.properly.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.chains.BasicChain;
import com.example.properly.chains.MethodSecurityChain;
import org.junit.jupiter.api.Test;

/** Problem 4: a URL rule can say "logged in", not "owns this order". */
class ObjectLevelTest {

    @Test
    void urlRulesAndAnUnenforcedAnnotation() {
        try (Shop shop = Shop.start(BasicChain.class)) {
            Out.print("GET /api/orders/2 (bob's) as alice", shop.get("/api/orders/2", "alice"));
            Shop.Resp checked = shop.get("/api/checked/orders/2", "alice");
            Out.print("GET /api/checked/orders/2 (@PostAuthorize, no @EnableMethodSecurity) as alice", checked);
            System.out.println("===   OrderService is a proxy: " + shop.ctx.getBean(OrderService.class).getClass().getName().contains("$$"));
            assertThat(checked.status()).isEqualTo(200);
        }
    }

    @Test
    void methodSecurityAndAnOwnerScopedLookup() {
        try (Shop shop = Shop.start(MethodSecurityChain.class)) {
            Shop.Resp bobs = shop.get("/api/checked/orders/2", "alice");
            Shop.Resp own = shop.get("/api/checked/orders/1", "alice");
            Shop.Resp admin = shop.get("/api/checked/orders/2", "admin");
            Shop.Resp scoped = shop.get("/api/my/orders/2", "alice");
            Shop.Resp scopedOwn = shop.get("/api/my/orders/1", "alice");
            Shop.Resp missing = shop.get("/api/checked/orders/99", "alice");
            System.out.println("=== with @EnableMethodSecurity, OrderService is " + shop.ctx.getBean(OrderService.class).getClass().getSimpleName());
            Out.print("GET /api/checked/orders/2 (bob's) as alice", bobs);
            Out.print("GET /api/checked/orders/1 (her own) as alice", own);
            Out.print("GET /api/checked/orders/2 as admin", admin);
            Out.print("GET /api/checked/orders/99 (doesn't exist) as alice", missing);
            Out.print("GET /api/my/orders/2 (owner-scoped lookup) as alice", scoped);
            Out.print("GET /api/my/orders/1 (owner-scoped lookup) as alice", scopedOwn);
            assertThat(bobs.status()).isEqualTo(403);
            assertThat(own.status()).isEqualTo(200);
            assertThat(admin.status()).isEqualTo(200);
            assertThat(missing.status()).isEqualTo(404);
            assertThat(scoped.status()).isEqualTo(404);
            assertThat(scopedOwn.status()).isEqualTo(200);
        }
    }
}
