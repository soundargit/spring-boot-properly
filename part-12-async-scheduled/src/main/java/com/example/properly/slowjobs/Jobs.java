package com.example.properly.slowjobs;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class Jobs {

    public record Run(String job, long atMillis, String thread) { }

    public final List<Run> runs = new CopyOnWriteArrayList<>();
    private final long start = System.currentTimeMillis();

    /** Meant to run every half second. */
    @Scheduled(fixedRate = 500)
    public void heartbeat() {
        runs.add(new Run("heartbeat", System.currentTimeMillis() - start, Thread.currentThread().getName()));
    }

    /** A slow export that takes 3 seconds. */
    @Scheduled(fixedDelay = 60_000, initialDelay = 100)
    public void export() throws InterruptedException {
        runs.add(new Run("export starts", System.currentTimeMillis() - start, Thread.currentThread().getName()));
        Thread.sleep(3000);
        runs.add(new Run("export ends", System.currentTimeMillis() - start, Thread.currentThread().getName()));
    }
}
