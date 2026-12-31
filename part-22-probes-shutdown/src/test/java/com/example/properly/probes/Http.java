package com.example.properly.probes;

import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

/** A tiny client that turns every outcome into a short label: "200", "503", "connection refused", "reset". */
final class Http {

    static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(500)).build();

    record Result(String outcome, String body) {
        boolean ok() { return outcome.equals("200"); }
    }

    static Result get(String url, Duration timeout) {
        try {
            HttpResponse<String> r = CLIENT.send(HttpRequest.newBuilder(URI.create(url)).timeout(timeout).build(),
                    HttpResponse.BodyHandlers.ofString());
            return new Result(String.valueOf(r.statusCode()), r.body());
        } catch (ConnectException e) {
            return new Result("connection refused", "");
        } catch (HttpTimeoutException e) {
            return new Result("timed out", "");
        } catch (java.io.IOException e) {
            return new Result("connection reset", "");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Result("interrupted", "");
        }
    }

    static Result get(String url) {
        return get(url, Duration.ofSeconds(2));
    }
}
