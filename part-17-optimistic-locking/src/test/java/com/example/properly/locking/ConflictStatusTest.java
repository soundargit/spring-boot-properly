package com.example.properly.locking;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.locking.common.Gate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestClient;

/** Problem 3: what the losing request gets over HTTP. */
class ConflictStatusTest {

    static List<String> twoBuys(ConfigurableApplicationContext ctx) throws Exception {
        Apps.seed(ctx, true);
        RestClient c = RestClient.create(FormEditTest.url(ctx));
        ctx.getBean(Gate.class).open(2);
        List<String> results = new CopyOnWriteArrayList<>();
        Runnable buy = () -> results.add(FormEditTest.exchange(c, "POST", "/products/1/buy", null, null));
        Thread a = Apps.buyer("buyer-A", buy);
        Thread b = Apps.buyer("buyer-B", buy);
        a.join(); b.join();
        return results.stream().sorted().toList();
    }

    @Test
    void byDefaultTheLoserGetsA500() throws Exception {
        try (var ctx = Apps.start(com.example.properly.locking.webnaive.WebNaiveApplication.class, "cs1", true)) {
            twoBuys(ctx).forEach(r -> System.out.println("=== no handler: POST /products/1/buy -> " + r));
        }
    }

    @Test
    void withTheAdviceTheLoserGetsA409() throws Exception {
        try (var ctx = Apps.start(com.example.properly.locking.websafe.WebSafeApplication.class, "cs2", true)) {
            List<String> results = twoBuys(ctx);
            results.forEach(r -> System.out.println("=== with advice: POST /products/1/buy -> " + r));
            assertThat(results.getLast()).startsWith("409");
        }
    }
}
