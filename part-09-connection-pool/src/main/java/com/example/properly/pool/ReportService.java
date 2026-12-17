package com.example.properly.pool;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cause 1: nothing wrong with the code. A 600 ms query, and more callers than connections. */
@Service
public class ReportService {

    private final JdbcTemplate jdbc;

    ReportService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public String dailyReport() {
        jdbc.execute("CALL SLEEP(600)");
        return "report";
    }
}
