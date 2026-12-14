package com.example.properly.validation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/** Real HTTP calls against the running server, so tests see exactly what a client sees. */
abstract class HttpSupport {

    static final String VALID = """
        {"reference":"PAY-1","amount":2500,"currency":"GBP",
         "billing":{"line1":"1 High St","postcode":"SL6 1AA"},
         "items":[{"sku":"A1","quantity":1}]}""";

    static final String BAD_TOP_LEVEL = """
        {"reference":"PAY-1","amount":-5,"currency":"POUNDS",
         "billing":{"line1":"1 High St","postcode":"SL6 1AA"},
         "items":[{"sku":"A1","quantity":1}]}""";

    static final String BAD_NESTED = """
        {"reference":"PAY-1","amount":2500,"currency":"GBP",
         "billing":{"line1":"1 High St","postcode":"nope"},
         "items":[{"sku":"A1","quantity":0}]}""";

    @Value("${local.server.port}") int port;

    record Reply(int status, String contentType, String body) { }

    Reply post(String path, String json) {
        return toReply(client().post().uri(path).contentType(MediaType.APPLICATION_JSON).body(json)
                .retrieve().toEntity(String.class));
    }

    Reply get(String path) {
        return toReply(client().get().uri(path).retrieve().toEntity(String.class));
    }

    private RestClient client() {
        return RestClient.builder().baseUrl("http://localhost:" + port)
                .defaultStatusHandler(s -> true, (req, res) -> { }).build();
    }

    private static Reply toReply(ResponseEntity<String> e) {
        String type = e.getHeaders().getFirst(HttpHeaders.CONTENT_TYPE);
        return new Reply(e.getStatusCode().value(), type, e.getBody() == null ? "" : e.getBody());
    }

    static Reply show(String label, Reply r) {
        System.out.println("=== " + label + " -> " + r.status() + " " + r.contentType() + "\n" + r.body());
        return r;
    }
}
