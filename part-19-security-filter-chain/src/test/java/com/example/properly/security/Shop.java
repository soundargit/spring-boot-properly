package com.example.properly.security;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

/** The shop, started on a random port with one security configuration, plus a client and a log recorder. */
final class Shop implements AutoCloseable {

    record Resp(int status, HttpHeaders headers, String body) {
        String header(String name) { return headers.getFirst(name); }
        List<String> cookies() { return headers.getOrDefault(HttpHeaders.SET_COOKIE, List.of()); }
    }

    final ConfigurableApplicationContext ctx;
    final RestClient http;
    private final ListAppender<ILoggingEvent> log = new ListAppender<>();

    private Shop(ConfigurableApplicationContext ctx) {
        this.ctx = ctx;
        this.http = RestClient.create("http://localhost:" + ctx.getEnvironment().getProperty("local.server.port"));
        log.start();
        ((Logger) LoggerFactory.getLogger("org.springframework.security")).addAppender(log);
    }

    static Shop start(Class<?> config, String... properties) {
        List<String> props = new ArrayList<>(List.of("server.port=0", "spring.main.banner-mode=off"));
        props.addAll(List.of(properties));
        return new Shop(new SpringApplicationBuilder(ShopApplication.class, config).properties(props.toArray(String[]::new)).run());
    }

    /** Sends a request; user may be null (no credentials). Never throws on 4xx or 5xx. */
    Resp send(String method, String path, String user, Map<String, String> headers, String json) {
        RestClient.RequestBodySpec spec = http.method(HttpMethod.valueOf(method)).uri(path).headers(h -> {
            if (user != null) h.setBasicAuth(user, user + "-pw");
            headers.forEach(h::add);
        });
        if (json != null) spec.contentType(MediaType.APPLICATION_JSON).body(json);
        return spec.exchange((req, res) -> new Resp(res.getStatusCode().value(), res.getHeaders(),
                new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8)));
    }

    Resp get(String path, String user) { return send("GET", path, user, Map.of(), null); }

    /** Log lines from org.springframework.security since the given mark. */
    List<String> logSince(int mark) {
        return log.list.subList(mark, log.list.size()).stream()
                .map(e -> e.getLoggerName().substring(e.getLoggerName().lastIndexOf('.') + 1) + " " + e.getLevel() + " " + e.getFormattedMessage())
                .toList();
    }

    int logMark() { return log.list.size(); }

    /** The filters of each chain, in order, as FilterChainProxy holds them. */
    Map<String, List<String>> chains() {
        Map<String, List<String>> out = new LinkedHashMap<>();
        List<SecurityFilterChain> list = ctx.getBean(FilterChainProxy.class).getFilterChains();
        for (int i = 0; i < list.size(); i++) {
            out.put("chain " + (i + 1), list.get(i).getFilters().stream().map(f -> f.getClass().getSimpleName()).toList());
        }
        return out;
    }

    @Override
    public void close() {
        ctx.close();
    }
}
