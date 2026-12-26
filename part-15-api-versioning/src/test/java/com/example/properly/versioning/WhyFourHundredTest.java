package com.example.properly.versioning;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.versioning.halfway.HalfwayApplication;
import com.example.properly.versioning.versioned.VersionedApplication;
import org.junit.jupiter.api.Test;

/** The same 400s with spring.mvc.problemdetails.enabled=true, so the body says why. */
class WhyFourHundredTest {

    @Test
    void problemDetailsNameTheReason() {
        try (var ctx = Apps.start(VersionedApplication.class, "spring.mvc.apiversion.use.header=API-Version",
                                  "spring.mvc.problemdetails.enabled=true")) {
            String missing = Apps.get(ctx, "/orders/7", null);
            String unsupported = Apps.get(ctx, "/orders/7", "3.0");
            String invalid = Apps.get(ctx, "/orders/7", "abc");
            System.out.println("=== problem details, no header -> " + missing);
            System.out.println("=== problem details, API-Version: 3.0 -> " + unsupported);
            System.out.println("=== problem details, API-Version: abc -> " + invalid);
            assertThat(missing).startsWith("400");
        }
        try (var ctx = Apps.start(HalfwayApplication.class, "spring.mvc.apiversion.use.header=API-Version",
                                  "spring.mvc.problemdetails.enabled=true")) {
            String notAcceptable = Apps.get(ctx, "/customers/42", "1.1");
            System.out.println("=== problem details, fixed \"1.0\", GET /customers/42, API-Version: 1.1 -> " + notAcceptable);
            assertThat(notAcceptable).startsWith("400");
        }
    }
}
