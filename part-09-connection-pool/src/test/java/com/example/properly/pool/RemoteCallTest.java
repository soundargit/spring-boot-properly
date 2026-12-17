package com.example.properly.pool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** Cause 3: a 2.5-second remote call inside @Transactional, and leak detection naming the culprit. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.hikari.leak-detection-threshold=2000")
@ExtendWith(OutputCaptureExtension.class)
class RemoteCallTest extends HttpSupport {

    @Test
    void theRemoteCallHoldsAConnectionAndLeakDetectionSaysWhere(CapturedOutput output) {
        List<Reply> replies = burst(3, "POST", "/payments/1").await();
        replies.forEach(r -> show("remote call in tx, pool 2, 3 requests", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).filteredOn(r -> r.status() == 200).hasSize(2);
        assertThat(replies).filteredOn(r -> r.status() == 500).hasSize(1);

        sleep(300);
        String log = output.getOut() + output.getErr();
        showLog(log, "Connection leak detection triggered", 1);
        showLog(log, "Apparent connection leak detected", 1);
        showLog(log, "PaymentService", 2);
        showLog(log, "unleaked", 1);
        assertThat(log).contains("Connection leak detection triggered for")
                .contains("java.lang.Exception: Apparent connection leak detected")
                .contains("com.example.properly.pool.PaymentService")
                .contains("was returned to the pool (unleaked)");
    }

    @Test
    void readCallWriteServesAllThree(CapturedOutput output) {
        List<Reply> replies = burst(3, "POST", "/payments/2/split").await();
        replies.forEach(r -> show("read, call, write; pool 2, 3 requests", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.status() == 200);
        assertThat(output.getOut() + output.getErr()).doesNotContain("Apparent connection leak detected");
    }
}
