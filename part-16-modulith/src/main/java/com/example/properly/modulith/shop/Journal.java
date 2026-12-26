package com.example.properly.modulith.shop;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/** Records, in order, what each part of the code did, with the time since the first entry. */
@Component
public class Journal {

    private final List<String> lines = new CopyOnWriteArrayList<>();
    private volatile long start;

    public void add(String line) {
        long now = System.nanoTime();
        if (lines.isEmpty()) start = now;
        lines.add(String.format("%5d ms  %s", (now - start) / 1_000_000, line));
    }

    public List<String> lines() { return lines; }
}
