package com.example.properly.locking;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Problem 2: two people edit the same product in a form, minutes apart. */
class FormEditTest {

    static String url(ConfigurableApplicationContext ctx) {
        return "http://localhost:" + ctx.getEnvironment().getProperty("local.server.port");
    }

    static String exchange(RestClient c, String method, String path, String body, String ifMatch) {
        var spec = c.method(org.springframework.http.HttpMethod.valueOf(method)).uri(path)
                .headers(h -> { if (ifMatch != null) h.set("If-Match", ifMatch); });
        if (body != null) spec = spec.contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body);
        ResponseEntity<String> r = spec.exchange((req, res) -> ResponseEntity.status(res.getStatusCode())
                .headers(res.getHeaders()).body(new String(res.getBody().readAllBytes())));
        String etag = r.getHeaders().getETag();
        return r.getStatusCode().value() + (etag != null ? " ETag: " + etag : "") + (r.getBody().isEmpty() ? "" : " " + r.getBody());
    }

    @Test
    void theVersionIsNeverCheckedBecauseTheFormDoesNotSendIt() {
        try (var ctx = Apps.start(com.example.properly.locking.webnaive.WebNaiveApplication.class, "fe1", true)) {
            Apps.seed(ctx, true);
            RestClient c = RestClient.create(url(ctx));
            System.out.println("=== 1. Alice opens the form:  GET /products/1 -> " + exchange(c, "GET", "/products/1", null, null));
            System.out.println("=== 2. Bob opens the form:    GET /products/1 -> " + exchange(c, "GET", "/products/1", null, null));
            System.out.println("=== 3. Alice saves price 3999: PUT /products/1 -> "
                    + exchange(c, "PUT", "/products/1", "{\"name\":\"Kettle\",\"pricePence\":3999}", null));
            System.out.println("=== 4. Bob saves new name:    PUT /products/1 -> "
                    + exchange(c, "PUT", "/products/1", "{\"name\":\"Steel Kettle\",\"pricePence\":4999}", null));
            String after = exchange(c, "GET", "/products/1", null, null);
            System.out.println("=== 5. Anyone looks:          GET /products/1 -> " + after);
            assertThat(after).contains("\"pricePence\":4999");
        }
    }

    @Test
    void ifMatchTurnsTheSecondSaveIntoA412() {
        try (var ctx = Apps.start(com.example.properly.locking.websafe.WebSafeApplication.class, "fe2", true)) {
            Apps.seed(ctx, true);
            RestClient c = RestClient.create(url(ctx));
            System.out.println("=== 1. Alice opens the form:  GET /products/1 -> " + exchange(c, "GET", "/products/1", null, null));
            System.out.println("=== 2. Bob opens the form:    GET /products/1 -> " + exchange(c, "GET", "/products/1", null, null));
            System.out.println("=== 3. Alice saves price 3999, If-Match \"0\": PUT -> "
                    + exchange(c, "PUT", "/products/1", "{\"name\":\"Kettle\",\"pricePence\":3999}", "\"0\""));
            String bob = exchange(c, "PUT", "/products/1", "{\"name\":\"Steel Kettle\",\"pricePence\":4999}", "\"0\"");
            System.out.println("=== 4. Bob saves new name, If-Match \"0\":     PUT -> " + bob);
            System.out.println("=== 5. A client with no If-Match:            PUT -> "
                    + exchange(c, "PUT", "/products/1", "{\"name\":\"Steel Kettle\",\"pricePence\":4999}", null));
            String after = exchange(c, "GET", "/products/1", null, null);
            System.out.println("=== 6. Anyone looks:          GET /products/1 -> " + after);
            assertThat(bob).startsWith("412");
            assertThat(after).contains("\"pricePence\":3999");
        }
    }
}
