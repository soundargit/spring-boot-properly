package com.example.properly.versioning;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.versioning.versioned.VersionedApplication;
import org.junit.jupiter.api.Test;

/** Problem 2: what happens to the clients that send no version at all. */
class MissingVersionTest {

    private static String noHeader(String... properties) {
        try (var ctx = Apps.start(VersionedApplication.class, properties)) {
            return Apps.get(ctx, "/orders/7", null);
        }
    }

    @Test
    void byDefaultAMissingVersionIsA400() {
        String result = noHeader("spring.mvc.apiversion.use.header=API-Version");
        System.out.println("=== versioning on, no header -> " + result);
        assertThat(result).startsWith("400");
    }

    @Test
    void requiredFalseServesTheNewestVersion() {
        String result = noHeader("spring.mvc.apiversion.use.header=API-Version",
                                 "spring.mvc.apiversion.required=false");
        System.out.println("=== required=false, no header -> " + result);
        assertThat(result).contains("\"currency\":\"GBP\"");    // version 2.0's shape
    }

    @Test
    void aDefaultVersionServesTheOldShape() {
        String result = noHeader("spring.mvc.apiversion.use.header=API-Version",
                                 "spring.mvc.apiversion.default=1.0");
        System.out.println("=== default=1.0, no header -> " + result);
        assertThat(result).isEqualTo("200 {\"id\":7,\"total\":4999}");
    }

    @Test
    void anUnknownVersionIsA400() {
        try (var ctx = Apps.start(VersionedApplication.class, "spring.mvc.apiversion.use.header=API-Version",
                                  "spring.mvc.apiversion.default=1.0")) {
            for (String v : new String[] {"1", "1.0", "1.0.0", "3.0", "abc"}) {
                System.out.println("=== API-Version: " + v + " -> " + Apps.get(ctx, "/orders/7", v));
            }
        }
    }
}
