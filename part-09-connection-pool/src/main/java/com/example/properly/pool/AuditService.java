package com.example.properly.pool;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** The audit entry must survive even if the order rolls back, hence REQUIRES_NEW. */
@Service
public class AuditService {

    private final JdbcTemplate jdbc;

    AuditService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String message) {
        jdbc.update("insert into audit_log (message) values (?)", message);
    }
}
