package com.example.properly.pool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** Cause 1: a correct 600 ms query, a pool of 2, and bursts of callers. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class BurstTest extends HttpSupport {

    @Autowired MeterRegistry meters;

    @Test
    void fourCallersWaitButFitInsideTheTimeout() {
        List<Reply> replies = burst(4, "GET", "/report").await();
        replies.forEach(r -> show("pool 2, burst 4", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.status() == 200);
    }

    @Test
    void sixCallersAndTheLastTwoTimeOut(CapturedOutput output) {
        double timeoutsBefore = timeouts();
        Burst burst = burst(6, "GET", "/report");
        sleep(300);
        int active = pool().getActiveConnections();
        int waiting = pool().getThreadsAwaitingConnection();
        double pendingGauge = meters.get("hikaricp.connections.pending").gauge().value();
        List<Reply> replies = burst.await();

        replies.forEach(r -> show("pool 2, burst 6", r.status() + " in " + r.millis() + " ms"));
        show("mid-burst", "active=" + active + " waiting=" + waiting + " hikaricp.connections.pending=" + pendingGauge);
        show("hikaricp.connections.timeout", timeouts() - timeoutsBefore);
        showLog(output.getOut() + output.getErr(), "Connection is not available", 1);

        assertThat(replies).filteredOn(r -> r.status() == 200).hasSize(4);
        assertThat(replies).filteredOn(r -> r.status() == 500).hasSize(2);
        assertThat(active).isEqualTo(2);
        assertThat(waiting).isEqualTo(4);
        assertThat(pendingGauge).isEqualTo(4.0);
        assertThat(timeouts() - timeoutsBefore).isEqualTo(2.0);
        assertThat(output.getOut() + output.getErr())
                .contains("orders-pool - Connection is not available, request timed out after 1000ms");
    }

    private double timeouts() {
        return meters.get("hikaricp.connections.timeout").counter().count();
    }
}
