package com.example.properly.versioning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import com.example.properly.versioning.unversioned.UnversionedApplication;
import com.example.properly.versioning.versioned.VersionedApplication;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

/** Problem 1: a changed response shape breaks a client that was never told. */
class BreakingChangeTest {

    /** What the old client (written against the old API) expects. */
    record OldClientOrder(long id, long total) { }

    @Test
    void theOldClientCrashesOnTheNewShape() {
        try (var ctx = Apps.start(UnversionedApplication.class)) {
            System.out.println("=== GET /orders/7 -> " + Apps.get(ctx, "/orders/7", null));

            Throwable thrown = catchThrowable(() ->
                    RestClient.create(Apps.baseUrl(ctx)).get().uri("/orders/7").retrieve().body(OldClientOrder.class));

            System.out.println("=== old client: " + thrown.getClass().getSimpleName() + ": " + thrown.getMessage());
            System.out.println("=== caused by: " + thrown.getCause().getClass().getName() + ": "
                    + thrown.getCause().getMessage().lines().findFirst().orElse(""));
            assertThat(thrown).isNotNull();
        }
    }

    @Test
    void withVersionsEachClientGetsTheShapeItAsksFor() {
        try (var ctx = Apps.start(VersionedApplication.class, "spring.mvc.apiversion.use.header=API-Version")) {
            String v1 = Apps.get(ctx, "/orders/7", "1.0");
            String v2 = Apps.get(ctx, "/orders/7", "2.0");
            System.out.println("=== GET /orders/7, API-Version: 1.0 -> " + v1);
            System.out.println("=== GET /orders/7, API-Version: 2.0 -> " + v2);

            OldClientOrder order = RestClient.builder().baseUrl(Apps.baseUrl(ctx)).defaultApiVersion("1.0")
                    .apiVersionInserter(org.springframework.web.client.ApiVersionInserter.useHeader("API-Version"))
                    .build().get().uri("/orders/7").retrieve().body(OldClientOrder.class);
            System.out.println("=== old client sending 1.0: " + order);

            assertThat(v1).isEqualTo("200 {\"id\":7,\"total\":4999}");
            assertThat(v2).isEqualTo("200 {\"id\":7,\"total\":{\"amount\":\"49.99\",\"currency\":\"GBP\"}}");
            assertThat(order).isEqualTo(new OldClientOrder(7, 4999));
        }
    }
}
