package com.example.properly.versioning;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.versioning.pathstyle.PathStyleApplication;
import com.example.properly.versioning.versioned.VersionedApplication;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** The same two versions, chosen four different ways. */
class StylesTest {

    private static String call(String baseUrl, java.util.function.Function<RestClient, RestClient.RequestHeadersSpec<?>> request) {
        ResponseEntity<String> r = request.apply(RestClient.create(baseUrl)).retrieve().toEntity(String.class);
        return r.getStatusCode().value() + " " + r.getBody();
    }

    @Test
    void headerQueryMediaTypeAndPath() {
        try (var ctx = Apps.start(VersionedApplication.class, "spring.mvc.apiversion.use.header=API-Version")) {
            String r = call(Apps.baseUrl(ctx), c -> c.get().uri("/orders/7").header("API-Version", "2.0"));
            System.out.println("=== header      GET /orders/7 + API-Version: 2.0 -> " + r);
            assertThat(r).contains("GBP");
        }
        try (var ctx = Apps.start(VersionedApplication.class, "spring.mvc.apiversion.use.query-parameter=version")) {
            String r = call(Apps.baseUrl(ctx), c -> c.get().uri("/orders/7?version=2.0"));
            System.out.println("=== query       GET /orders/7?version=2.0 -> " + r);
            assertThat(r).contains("GBP");
        }
        try (var ctx = Apps.start(VersionedApplication.class,
                "spring.mvc.apiversion.use.media-type-parameter[application/json]=v")) {
            String r = call(Apps.baseUrl(ctx), c -> c.get().uri("/orders/7").header("Accept", "application/json;v=2.0"));
            System.out.println("=== media type  GET /orders/7 + Accept: application/json;v=2.0 -> " + r);
            assertThat(r).contains("GBP");
        }
        try (var ctx = Apps.start(PathStyleApplication.class, "spring.mvc.apiversion.use.path-segment=1")) {
            String r = call(Apps.baseUrl(ctx), c -> c.get().uri("/api/2.0/orders/7"));
            System.out.println("=== path        GET /api/2.0/orders/7 -> " + r);
            assertThat(r).contains("GBP");
        }
    }
}
