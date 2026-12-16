package com.example.properly.openinview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.hibernate.resource.jdbc.spi.StatementInspector;

/**
 * Records every SQL statement Hibernate runs, and whether Jackson was on the call stack
 * when it ran. Controllers add markers, so tests can print the order things happened in.
 */
public class SqlRecorder implements StatementInspector {

    public record Event(String text, boolean insideJackson) { }

    private static final List<Event> EVENTS = new ArrayList<>();

    @Override
    public String inspect(String sql) {
        boolean jackson = Arrays.stream(Thread.currentThread().getStackTrace())
                .anyMatch(f -> f.getClassName().startsWith("tools.jackson.databind"));
        synchronized (EVENTS) {
            EVENTS.add(new Event(sql, jackson));
        }
        return sql;
    }

    public static void mark(String text) {
        synchronized (EVENTS) {
            EVENTS.add(new Event("-- " + text, false));
        }
    }

    public static List<Event> events() {
        synchronized (EVENTS) {
            return List.copyOf(EVENTS);
        }
    }

    public static void clear() {
        synchronized (EVENTS) {
            EVENTS.clear();
        }
    }
}
