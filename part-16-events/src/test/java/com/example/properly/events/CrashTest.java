package com.example.properly.events;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.events.scenarios.crash.CrashApplication;
import com.example.properly.events.shop.InvoiceClient;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** Problem 4: the process is killed between the commit and the end of the listener. */
class CrashTest {

    static final String DB = "jdbc:h2:file:./target/crash-plain;WRITE_DELAY=0;FILE_LOCK=NO";

    @Test
    void killDuringTheListenerLosesTheEventForGood() throws Exception {
        Files.deleteIfExists(Path.of("target/crash-plain.mv.db"));

        // 1. Start the shop in its own JVM; it places one order and its async listener starts.
        Process app = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), CrashMain.class.getName(), DB)
                .redirectErrorStream(true).start();
        BufferedReader out = new BufferedReader(new InputStreamReader(app.getInputStream()));
        String line;
        while ((line = out.readLine()) != null) {
            if (line.startsWith("JOURNAL ")) System.out.println("=== process 1: " + line.substring(8));
            if (line.contains("InvoiceListener: started")) break;
        }

        // 2. Kill it while the listener is still waiting for the invoicing service.
        Thread.sleep(500);
        app.destroyForcibly().waitFor();
        System.out.println("=== test: process 1 killed with SIGKILL, exit code " + app.exitValue());

        // 3. Start the same application again on the same database.
        try (var restarted = Scenario.startOn(CrashApplication.class, DB)) {
            Thread.sleep(3000);                           // time for anything to be retried
            long orders = Scenario.count(restarted, "orders");
            int invoices = restarted.getBean(InvoiceClient.class).invoiced().size();
            System.out.println("=== process 2 (restarted): orders in database = " + orders + ", invoices sent = " + invoices);
            assertThat(orders).isEqualTo(1);
            assertThat(invoices).isZero();
        }
    }
}
