package com.example.properly.pool;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cause 2: a REQUIRES_NEW call inside a transaction needs a second connection. */
@Service
public class OrderService {

    private final JdbcTemplate jdbc;
    private final AuditService audit;

    OrderService(JdbcTemplate jdbc, AuditService audit) {
        this.jdbc = jdbc;
        this.audit = audit;
    }

    @Transactional
    public void place(String item) {
        jdbc.update("insert into orders (item, status) values (?, 'NEW')", item);
        jdbc.execute("CALL SLEEP(200)");                 // stock check, pricing: some real work
        audit.record("order placed: " + item);           // needs a SECOND connection
    }

    /** Only the order insert: one transaction, one connection. */
    @Transactional
    public void insert(String item) {
        jdbc.update("insert into orders (item, status) values (?, 'NEW')", item);
        jdbc.execute("CALL SLEEP(200)");
    }
}
