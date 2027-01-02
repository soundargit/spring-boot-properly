package com.example.properly.observability;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads fields out of ECS JSON log lines. */
final class Logs {

    private static final Pattern TRACE_ID = Pattern.compile("\"traceId\":\"([0-9a-f]{32})\"");
    private static final Pattern TRACEPARENT = Pattern.compile("traceparent: (00-[0-9a-f]{32}-[0-9a-f]{16}-[0-9a-f]{2}|null)");

    private Logs() {
    }

    static List<String> containing(List<String> lines, String text) {
        return lines.stream().filter(l -> l.contains(text)).toList();
    }

    static String traceId(String line) {
        Matcher m = TRACE_ID.matcher(line);
        return m.find() ? m.group(1) : null;
    }

    static String traceparent(String line) {
        Matcher m = TRACEPARENT.matcher(line);
        return m.find() ? m.group(1) : null;
    }

    /** The last two hex digits of a traceparent are its flags; bit 1 means "sampled". */
    static boolean sampledFlag(String traceparent) {
        return (Integer.parseInt(traceparent.substring(traceparent.length() - 2), 16) & 1) == 1;
    }
}
