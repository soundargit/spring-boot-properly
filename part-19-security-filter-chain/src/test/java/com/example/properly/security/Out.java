package com.example.properly.security;

import java.util.List;

/** Printing helpers, so the article can quote short, exact lines. */
final class Out {

    static void print(String label, Shop.Resp r, String... headers) {
        StringBuilder s = new StringBuilder("=== " + label + " -> " + r.status());
        for (String h : headers) {
            List<String> values = r.headers().get(h);
            if (values != null) s.append(", ").append(h).append(": ").append(String.join(" | ", values));
        }
        if (!r.body().isEmpty()) s.append(", body ").append(r.body());
        System.out.println(s);
    }

    /** Security log lines with the authentication token's details cut to [...]. */
    static String brief(String line) {
        return line.replaceAll("(\\w+AuthenticationToken) \\[.*\\] to ", "$1 [...] to ")
                .replaceAll("http://localhost:\\d+", "http://localhost:PORT");
    }

    static void printLog(String label, List<String> lines) {
        System.out.println("=== " + label);
        lines.forEach(l -> System.out.println("===   " + brief(l)));
    }
}
