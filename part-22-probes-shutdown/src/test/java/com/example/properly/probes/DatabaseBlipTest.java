package com.example.properly.probes;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** Problem 1: three pods share one database; it is unreachable for two seconds. What do the probes do? */
class DatabaseBlipTest {

    @AfterEach
    void databaseBack() {
        FlakyDatabase.down = false;
    }

    static List<ConfigurableApplicationContext> startPods(int n, String... props) {
        List<ConfigurableApplicationContext> pods = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            List<String> all = new ArrayList<>(List.of("server.port=0"));
            all.addAll(List.of(props));
            pods.add(new SpringApplicationBuilder(ShopApplication.class).properties(all.toArray(String[]::new)).run());
        }
        return pods;
    }

    static String base(ConfigurableApplicationContext pod) {
        return "http://localhost:" + pod.getEnvironment().getProperty("local.server.port");
    }

    static void show(String label, String url) {
        Http.Result r = Http.get(url);
        System.out.println("===   " + label + " -> " + r.outcome() + " " + r.body());
    }

    /** Runs the blip against all pods while a kubelet stand-in watches each pod's liveness and readiness paths. */
    static int[] blip(List<ConfigurableApplicationContext> pods, String livenessPath, String readinessPath) throws Exception {
        long t0 = System.currentTimeMillis();
        try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Kubelet.Outcome>> live = new ArrayList<>(), ready = new ArrayList<>();
            for (var pod : pods) {
                live.add(exec.submit(() -> Kubelet.watch(base(pod) + livenessPath, Duration.ofMillis(200), 3, Duration.ofSeconds(4), t0)));
                ready.add(exec.submit(() -> Kubelet.watch(base(pod) + readinessPath, Duration.ofMillis(200), 3, Duration.ofSeconds(4), t0)));
            }
            Thread.sleep(500);
            FlakyDatabase.down = true;
            Thread.sleep(2000);
            FlakyDatabase.down = false;
            int restarted = 0, removed = 0;
            for (var f : live) if (f.get().actions() > 0) restarted++;
            for (var f : ready) if (f.get().actions() > 0) removed++;
            return new int[] {restarted, removed};
        }
    }

    @Test
    void whatEachHealthPathSaysWhileTheDatabaseIsDown() {
        for (String[] cfg : new String[][] {{"Boot's defaults"},
                {"readiness group includes db", "management.endpoint.health.group.readiness.include=readinessState,db"}}) {
            List<ConfigurableApplicationContext> pods = startPods(1, java.util.Arrays.copyOfRange(cfg, 1, cfg.length));
            try {
                String b = base(pods.getFirst());
                FlakyDatabase.down = true;
                System.out.println("=== " + cfg[0] + ", database unreachable:");
                show("GET /actuator/health", b + "/actuator/health");
                show("GET /actuator/health/liveness", b + "/actuator/health/liveness");
                show("GET /actuator/health/readiness", b + "/actuator/health/readiness");
                show("GET /orders/1", b + "/orders/1");
            } finally {
                FlakyDatabase.down = false;
                pods.forEach(ConfigurableApplicationContext::close);
            }
        }
    }

    @Test
    void livenessOnTheAggregateHealthEndpoint() throws Exception {
        List<ConfigurableApplicationContext> pods = startPods(3);
        try {
            int[] r = blip(pods, "/actuator/health", "/actuator/health/readiness");
            System.out.println("=== liveness probe on /actuator/health, database down for 2 s: " + r[0] + " of 3 pods restarted, "
                    + r[1] + " of 3 removed from the Service");
            assertThat(r[0]).isEqualTo(3);
        } finally {
            pods.forEach(ConfigurableApplicationContext::close);
        }
    }

    @Test
    void livenessOnTheLivenessGroup() throws Exception {
        List<ConfigurableApplicationContext> pods = startPods(3);
        try {
            int[] r = blip(pods, "/actuator/health/liveness", "/actuator/health/readiness");
            System.out.println("=== liveness probe on /actuator/health/liveness, database down for 2 s: " + r[0] + " of 3 pods restarted, "
                    + r[1] + " of 3 removed from the Service");
            assertThat(r[0]).isZero();
        } finally {
            pods.forEach(ConfigurableApplicationContext::close);
        }
    }

    @Test
    void readinessIncludingTheDatabase() throws Exception {
        List<ConfigurableApplicationContext> pods = startPods(3, "management.endpoint.health.group.readiness.include=readinessState,db");
        try {
            int[] r = blip(pods, "/actuator/health/liveness", "/actuator/health/readiness");
            System.out.println("=== liveness on /liveness, readiness including db, database down for 2 s: " + r[0] + " of 3 pods restarted, "
                    + r[1] + " of 3 removed from the Service");
            assertThat(r[0]).isZero();
            assertThat(r[1]).isEqualTo(3);
        } finally {
            pods.forEach(ConfigurableApplicationContext::close);
        }
    }
}
