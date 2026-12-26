package com.example.properly.modulith;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.modulith.app.ModulithApplication;
import com.example.properly.modulith.shop.InvoiceClient;
import com.example.properly.modulith.shop.Journal;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** The kill -9 of Problem 4, with the registry: the restarted application sends the invoice. */
class CrashRestartTest {

    static final String DB = "jdbc:h2:file:./target/crash-modulith;WRITE_DELAY=0;FILE_LOCK=NO";

    @Test
    void anIncompletePublicationIsRepublishedOnRestart() throws Exception {
        Files.deleteIfExists(Path.of("target/crash-modulith.mv.db"));

        Process app = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), CrashMain.class.getName(), DB)
                .redirectErrorStream(true).start();
        BufferedReader out = new BufferedReader(new InputStreamReader(app.getInputStream()));
        String line;
        while ((line = out.readLine()) != null) {
            if (line.startsWith("JOURNAL ")) System.out.println("=== process 1: " + line.substring(8));
            if (line.contains("InvoiceListener: started")) break;
        }
        Thread.sleep(500);
        app.destroyForcibly().waitFor();
        System.out.println("=== test: process 1 killed with SIGKILL, exit code " + app.exitValue());

        try (var restarted = Registry.start(ModulithApplication.class, DB,
                "spring.modulith.events.republish-outstanding-events-on-restart=true")) {
            InvoiceClient invoices = restarted.getBean(InvoiceClient.class);
            Registry.await(() -> !invoices.invoiced().isEmpty(), 5000);
            Thread.sleep(200);
            restarted.getBean(Journal.class).lines().forEach(l -> System.out.println("=== process 2: " + l));
            Registry.print(restarted, "process 2, after the republished listener ran");
            System.out.println("=== process 2 (restarted): orders in database = " + Registry.count(restarted, "orders")
                    + ", invoices sent = " + invoices.invoiced());
            assertThat(invoices.invoiced()).containsExactly(1L);
        }
    }

    @Test
    void theRowIsWrittenBeforeTheListenerRuns() throws Exception {
        Files.deleteIfExists(Path.of("target/crash-modulith-2.mv.db"));
        String db = "jdbc:h2:file:./target/crash-modulith-2;WRITE_DELAY=0;FILE_LOCK=NO";
        Process app = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), CrashMain.class.getName(), db)
                .redirectErrorStream(true).start();
        BufferedReader out = new BufferedReader(new InputStreamReader(app.getInputStream()));
        String line;
        while ((line = out.readLine()) != null) {
            if (line.contains("InvoiceListener: started")) break;
        }
        Thread.sleep(500);
        app.destroyForcibly().waitFor();
        // restart WITHOUT republishing, just to look at what the killed process left behind
        try (var look = Registry.start(ModulithApplication.class, db)) {
            Registry.print(look, "what the killed process left in the database");
            assertThat(Registry.count(look, "event_publication")).isEqualTo(1);
        }
    }
}
