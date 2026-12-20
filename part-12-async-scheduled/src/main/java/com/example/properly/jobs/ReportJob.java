package com.example.properly.jobs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** The problem: every instance of the application runs this. */
@Component
@ConditionalOnProperty(name = "demo.job", havingValue = "plain")
public class ReportJob {

    private final JdbcTemplate jdbc;
    private final String instance;

    ReportJob(JdbcTemplate jdbc, @Value("${demo.instance}") String instance) {
        this.jdbc = jdbc;
        this.instance = instance;
    }

    @Scheduled(cron = "${demo.cron}")
    public void sendDailyReport() {
        jdbc.update("insert into report_runs (instance) values (?)", instance);   // stands in for "email the report"
    }
}
