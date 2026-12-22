package com.example.properly.resilience;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Events from the client and the fake provider on one clock, printed in time order. */
final class Timeline {

    private record Event(long ms, String text) { }

    private final long start = System.nanoTime();
    private final List<Event> events = new ArrayList<>();

    synchronized void add(String text) {
        events.add(new Event((System.nanoTime() - start) / 1_000_000, text));
    }

    /** Prints the events in time order, measured from the first one. */
    synchronized void print() {
        long first = events.stream().mapToLong(Event::ms).min().orElse(0);
        events.stream().sorted(Comparator.comparingLong(Event::ms))
                .forEach(e -> System.out.printf("=== %5d ms  %s%n", e.ms() - first, e.text()));
    }
}
