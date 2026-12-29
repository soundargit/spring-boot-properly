package com.example.properly.jwt;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestClient;

/** The order API on a random port with one security configuration, plus a client that never throws on 4xx. */
final class Api implements AutoCloseable {

    record Resp(int status, HttpHeaders headers, String body) {
        String wwwAuthenticate() { return headers.getFirst(HttpHeaders.WWW_AUTHENTICATE); }
    }

    final ConfigurableApplicationContext ctx;
    final RestClient http;

    private Api(ConfigurableApplicationContext ctx) {
        this.ctx = ctx;
        this.http = RestClient.create("http://localhost:" + ctx.getEnvironment().getProperty("local.server.port"));
    }

    static Api start(Class<?> config, String... properties) {
        List<String> props = new ArrayList<>(List.of("server.port=0", "spring.main.banner-mode=off"));
        props.addAll(List.of(properties));
        return new Api(new SpringApplicationBuilder(OrdersApiApplication.class, config).properties(props.toArray(String[]::new)).run());
    }

    Resp send(String method, String path, String token) {
        return http.method(HttpMethod.valueOf(method)).uri(path)
                .headers(h -> { if (token != null) h.setBearerAuth(token); })
                .exchange((req, res) -> new Resp(res.getStatusCode().value(), res.getHeaders(),
                        new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8)));
    }

    Resp get(String path, String token) { return send("GET", path, token); }

    @Override
    public void close() {
        ctx.close();
    }
}
