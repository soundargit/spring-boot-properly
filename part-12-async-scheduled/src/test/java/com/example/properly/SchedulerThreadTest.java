package com.example.properly;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.example.properly.slowjobs.Jobs;
import com.example.properly.slowjobs.SlowJobsApplication;

/** Problem 3: a heartbeat every 0.5 s and a 3-second export, on Boot's default scheduler. */
class SchedulerThreadTest {

    @Test
    void oneSchedulerThreadTheHeartbeatWaitsForTheExport() throws Exception {
        List<Jobs.Run> runs = watch();
        long beats = runs.stream().filter(r -> r.job().equals("heartbeat") && r.atMillis() < 3000).count();
        System.out.println("=== default scheduler, heartbeats in the first 3 s: " + beats);
        runs.forEach(r -> System.out.println("=== default: " + r));
        assertThat(beats).isLessThanOrEqualTo(2);
        assertThat(runs).allMatch(r -> r.thread().equals("scheduling-1"));
    }

    @Test
    void twoSchedulerThreadsTheHeartbeatKeepsTime() throws Exception {
        List<Jobs.Run> runs = watch("--spring.task.scheduling.pool.size=2");
        long beats = runs.stream().filter(r -> r.job().equals("heartbeat") && r.atMillis() < 3000).count();
        System.out.println("=== pool.size=2, heartbeats in the first 3 s: " + beats);
        runs.forEach(r -> System.out.println("=== pool 2: " + r));
        assertThat(beats).isGreaterThanOrEqualTo(4);
    }

    /** With virtual threads on, Boot's scheduler starts each run on its own virtual thread. */
    @Test
    void withVirtualThreadsTheHeartbeatKeepsTimeToo() throws Exception {
        List<Jobs.Run> runs = watch("--spring.threads.virtual.enabled=true");
        long beats = runs.stream().filter(r -> r.job().equals("heartbeat") && r.atMillis() < 3000).count();
        System.out.println("=== virtual threads, heartbeats in the first 3 s: " + beats);
        runs.stream().limit(4).forEach(r -> System.out.println("=== virtual: " + r));
        assertThat(beats).isGreaterThanOrEqualTo(4);
    }

    private static List<Jobs.Run> watch(String... args) throws Exception {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(SlowJobsApplication.class)
                .web(WebApplicationType.NONE).run(args)) {
            Thread.sleep(3500);
            return List.copyOf(ctx.getBean(Jobs.class).runs);
        }
    }
}
