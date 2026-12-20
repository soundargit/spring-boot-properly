package com.example.properly.jobs;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** The fix: the first instance to take the lock runs it; the others skip that run. */
@Component
@ConditionalOnProperty(name = "demo.job", havingValue = "locked")
public class LockedReportJob {

    private final JdbcTemplate jdbc;
    private final String instance;

    LockedReportJob(JdbcTemplate jdbc, @Value("${demo.instance}") String instance) {
        this.jdbc = jdbc;
        this.instance = instance;
    }

    @Scheduled(cron = "${demo.cron}")
    @SchedulerLock(name = "dailyReport", lockAtLeastFor = "PT5S")
    public void sendDailyReport() {
        jdbc.update("insert into report_runs (instance) values (?)", instance);
    }
}
