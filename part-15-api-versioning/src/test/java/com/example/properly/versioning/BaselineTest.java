package com.example.properly.versioning;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.versioning.baseline.BaselineApplication;
import com.example.properly.versioning.halfway.HalfwayApplication;
import org.junit.jupiter.api.Test;

/** Problem 3: a client moves to 1.1 for one endpoint and sends 1.1 everywhere. */
class BaselineTest {

    private static void table(String label, Class<?> app) {
        try (var ctx = Apps.start(app, "spring.mvc.apiversion.use.header=API-Version")) {
            for (String path : new String[] {"/orders/7", "/customers/42"}) {
                for (String v : new String[] {"1.0", "1.1"}) {
                    System.out.println("=== " + label + ": GET " + path + ", API-Version: " + v + " -> " + Apps.get(ctx, path, v));
                }
            }
        }
    }

    @Test
    void fixedVersionsBreakTheEndpointsThatDidNotChange() {
        table("fixed \"1.0\"", HalfwayApplication.class);
        try (var ctx = Apps.start(HalfwayApplication.class, "spring.mvc.apiversion.use.header=API-Version")) {
            assertThat(Apps.get(ctx, "/customers/42", "1.1")).startsWith("400");
        }
    }

    @Test
    void aBaselineCoversEveryVersionFromThereUp() {
        table("baseline \"1.0+\"", BaselineApplication.class);
        try (var ctx = Apps.start(BaselineApplication.class, "spring.mvc.apiversion.use.header=API-Version")) {
            assertThat(Apps.get(ctx, "/customers/42", "1.1")).isEqualTo("200 {\"id\":42,\"name\":\"Ada\"}");
        }
    }

    @Test
    void popQuiz_version2SupportedButNotMapped() {
        try (var ctx = Apps.start(BaselineApplication.class, "spring.mvc.apiversion.use.header=API-Version",
                                  "spring.mvc.apiversion.supported=2.0")) {
            String customers = Apps.get(ctx, "/customers/42", "2.0");
            String orders = Apps.get(ctx, "/orders/7", "2.0");
            System.out.println("=== quiz: GET /customers/42, API-Version: 2.0 -> " + customers);
            System.out.println("=== quiz: GET /orders/7, API-Version: 2.0 -> " + orders);
            assertThat(customers).isEqualTo("200 {\"id\":42,\"name\":\"Ada\"}");
            assertThat(orders).startsWith("400");
        }
    }
}
