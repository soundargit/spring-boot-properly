package com.example.properly;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import com.example.properly.jobs.JobsApplication;

/**
 * Problem 2: two instances of the same application ("pod-a" and "pod-b") share one database,
 * as two pods of one deployment would. The job runs every 2 seconds; we watch one run.
 */
class RunOnceTest {

    @Test
    void withoutALockEveryInstanceRunsTheJob() throws Exception {
        List<Map<String, Object>> runs = oneRun("plain");
        System.out.println("=== @Scheduled only, rows for one scheduled time: " + runs);
        assertThat(runs).hasSize(2);
    }

    @Test
    void withShedLockOneInstanceRunsIt() throws Exception {
        List<Map<String, Object>> runs = oneRun("locked");
        System.out.println("=== @Scheduled + @SchedulerLock, rows for one scheduled time: " + runs);
        assertThat(runs).hasSize(1);
    }

    private static List<Map<String, Object>> oneRun(String job) throws Exception {
        String db = "jdbc:h2:mem:jobs-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        try (ConfigurableApplicationContext podA = pod(job, db, "pod-a");
             ConfigurableApplicationContext podB = pod(job, db, "pod-b")) {
            JdbcTemplate jdbc = podA.getBean(JdbcTemplate.class);
            long deadline = System.currentTimeMillis() + 5000;
            while (count(jdbc) == 0 && System.currentTimeMillis() < deadline) {
                Thread.sleep(50);
            }
            Thread.sleep(700);                       // let both instances finish this run, well before the next one
            return jdbc.queryForList("select instance, ran_at from report_runs order by id");
        }
    }

    private static ConfigurableApplicationContext pod(String job, String db, String name) {
        return new SpringApplicationBuilder(JobsApplication.class).web(WebApplicationType.NONE).run(
                "--spring.datasource.url=" + db, "--demo.job=" + job, "--demo.instance=" + name,
                "--demo.cron=*/2 * * * * *");
    }

    private static int count(JdbcTemplate jdbc) {
        return jdbc.queryForObject("select count(*) from report_runs", Integer.class);
    }
}
