package com.example.properly.async;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ReceiptService {

    private static final Logger log = LoggerFactory.getLogger(ReceiptService.class);

    /** What each receipt saw: the thread it ran on and the trace ID in its logging context. */
    public record Seen(String thread, String traceId) { }

    private final List<Seen> seen = new CopyOnWriteArrayList<>();

    /** A method, not a field: callers hold the @Async proxy, and a proxy's fields are empty. */
    public List<Seen> seen() { return seen; }

    @Async
    public void sendReceipt(long orderId) {
        log.info("receipt sent for order {}", orderId);
        seen.add(new Seen(Thread.currentThread().getName(), MDC.get("traceId")));
    }
}
