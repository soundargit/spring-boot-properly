package com.example.properly.versioning;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Starts an application on a random port and makes raw HTTP calls to it. */
final class Apps {

    private Apps() { }

    static ConfigurableApplicationContext start(Class<?> app, String... properties) {
        String[] all = new String[properties.length + 1];
        all[0] = "server.port=0";
        System.arraycopy(properties, 0, all, 1, properties.length);
        return new SpringApplicationBuilder(app).properties(all).run();
    }

    static String baseUrl(ConfigurableApplicationContext ctx) {
        return "http://localhost:" + ctx.getEnvironment().getProperty("local.server.port");
    }

    /** GET with an optional API-Version header; returns "status body", never throws on 4xx. */
    static String get(ConfigurableApplicationContext ctx, String path, String version) {
        RestClient client = RestClient.create(baseUrl(ctx));
        ResponseEntity<String> response = client.get().uri(path)
                .headers(h -> { if (version != null) h.set("API-Version", version); })
                .exchange((req, res) -> ResponseEntity.status(res.getStatusCode())
                        .headers(res.getHeaders())
                        .body(new String(res.getBody().readAllBytes())));
        return response.getStatusCode().value() + " " + response.getBody();
    }
}
