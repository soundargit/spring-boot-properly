package com.example.properly;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;

import com.example.properly.async.AsyncApplication;
import com.example.properly.async.ReceiptService;

/** Problem 1: the trace ID is on the request thread, and the @Async method runs on another one. */
@ExtendWith(OutputCaptureExtension.class)
class AsyncContextTest {

    // Print the trace ID on every log line, so the logs show what the code sees.
    static final String PATTERN = "--logging.pattern.level=%5p [traceId=%X{traceId:-none}]";

    @Test
    void withoutTheDecoratorTheAsyncThreadHasNoTraceId(CapturedOutput output) throws Exception {
        try (ConfigurableApplicationContext ctx = start()) {
            String reply = post(ctx, 7, "abc-123");
            ReceiptService.Seen seen = awaitReceipt(ctx);
            System.out.println("=== request thread and trace ID: " + reply);
            System.out.println("=== @Async thread saw: " + seen);
            printLogLines(output);
            assertThat(reply).endsWith("abc-123");
            assertThat(seen.thread()).startsWith("task-");
            assertThat(seen.traceId()).isNull();
            assertThat(output.getOut()).contains("[traceId=abc-123]").contains("[traceId=none]");
        }
    }

    @Test
    void withTheDecoratorTheTraceIdFollowsTheTask(CapturedOutput output) throws Exception {
        try (ConfigurableApplicationContext ctx = start("--demo.propagate-mdc=true")) {
            post(ctx, 8, "def-456");
            ReceiptService.Seen seen = awaitReceipt(ctx);
            System.out.println("=== with decorator, @Async thread saw: " + seen);
            printLogLines(output);
            assertThat(seen.thread()).startsWith("task-");
            assertThat(seen.traceId()).isEqualTo("def-456");
        }
    }

    /** What "the executor you didn't configure" is on Spring Boot 4.2. */
    @Test
    void theDefaultExecutor() {
        try (ConfigurableApplicationContext ctx = start()) {
            TaskExecutor executor = ctx.getBean("applicationTaskExecutor", TaskExecutor.class);
            System.out.println("=== applicationTaskExecutor: " + executor.getClass().getSimpleName());
            ThreadPoolTaskExecutor pool = (ThreadPoolTaskExecutor) executor;
            System.out.println("=== core=" + pool.getCorePoolSize() + " max=" + pool.getMaxPoolSize()
                    + " queueCapacity=" + pool.getQueueCapacity() + " prefix=" + pool.getThreadNamePrefix());
            assertThat(pool.getCorePoolSize()).isEqualTo(8);
            assertThat(pool.getQueueCapacity()).isEqualTo(Integer.MAX_VALUE);
        }
    }

    @Test
    void withVirtualThreadsTheDefaultExecutorChanges() {
        try (ConfigurableApplicationContext ctx = start("--spring.threads.virtual.enabled=true")) {
            TaskExecutor executor = ctx.getBean("applicationTaskExecutor", TaskExecutor.class);
            System.out.println("=== virtual threads, applicationTaskExecutor: " + executor.getClass().getSimpleName());
            assertThat(executor.getClass().getSimpleName()).isEqualTo("SimpleAsyncTaskExecutor");
        }
    }

    private static ConfigurableApplicationContext start(String... extra) {
        String[] args = new String[extra.length + 2];
        args[0] = "--server.port=0";
        args[1] = PATTERN;
        System.arraycopy(extra, 0, args, 2, extra.length);
        return new SpringApplicationBuilder(AsyncApplication.class).run(args);
    }

    private static String post(ConfigurableApplicationContext ctx, long id, String traceId) {
        String port = ctx.getEnvironment().getProperty("local.server.port");
        return RestClient.create("http://localhost:" + port).post().uri("/orders/" + id)
                .header("X-Trace-Id", traceId).retrieve().body(String.class);
    }

    private static ReceiptService.Seen awaitReceipt(ConfigurableApplicationContext ctx) throws InterruptedException {
        ReceiptService receipts = ctx.getBean(ReceiptService.class);
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (receipts.seen().isEmpty() && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        return receipts.seen().get(0);
    }

    private static void printLogLines(CapturedOutput output) {
        output.getOut().lines().filter(l -> l.contains("received") || l.contains("receipt sent"))
                .forEach(l -> System.out.println("=== log: " + l));
    }
}
