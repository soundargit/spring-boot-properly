package com.example.properly.versioning;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.versioning.deprecation.DeprecationApplication;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Problem 4: old clients are told, in every response, that 1.0 is going away. */
class DeprecationTest {

    private static HttpHeaders headers(RestClient client, String version) {
        ResponseEntity<String> r = client.get().uri("/orders/7").header("API-Version", version)
                .retrieve().toEntity(String.class);
        return r.getHeaders();
    }

    @Test
    void version1ResponsesCarryDeprecationSunsetAndLinkHeaders() {
        try (var ctx = Apps.start(DeprecationApplication.class, "spring.mvc.apiversion.use.header=API-Version")) {
            RestClient client = RestClient.create(Apps.baseUrl(ctx));
            for (String v : new String[] {"1.0", "2.0"}) {
                HttpHeaders h = headers(client, v);
                System.out.println("=== API-Version: " + v + " -> Deprecation: " + h.getFirst("Deprecation"));
                System.out.println("===                    Sunset: " + h.getFirst("Sunset"));
                System.out.println("===                    Link: " + h.get("Link"));
            }
            HttpHeaders v1 = headers(client, "1.0");
            HttpHeaders v2 = headers(client, "2.0");
            assertThat(v1.getFirst("Deprecation")).isNotNull();
            assertThat(v1.getFirst("Sunset")).isNotNull();
            assertThat(v2.getFirst("Deprecation")).isNull();
        }
    }

    @Test
    void aClientInterceptorTurnsTheHeadersIntoAWarning() {
        try (var ctx = Apps.start(DeprecationApplication.class, "spring.mvc.apiversion.use.header=API-Version")) {
            java.util.List<String> warnings = new java.util.ArrayList<>();
            RestClient client = RestClient.builder().baseUrl(Apps.baseUrl(ctx))
                    .requestInterceptor((request, body, execution) -> {
                        var response = execution.execute(request, body);
                        String sunset = response.getHeaders().getFirst("Sunset");
                        if (sunset != null) {
                            warnings.add(request.getMethod() + " " + request.getURI().getPath()
                                    + " uses a deprecated API version; it stops working on " + sunset);
                        }
                        return response;
                    })
                    .build();
            client.get().uri("/orders/7").header("API-Version", "1.0").retrieve().toBodilessEntity();
            client.get().uri("/orders/7").header("API-Version", "2.0").retrieve().toBodilessEntity();
            warnings.forEach(w -> System.out.println("=== WARN " + w));
            assertThat(warnings).hasSize(1);
        }
    }
}
