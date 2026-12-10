package com.example.rollback;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final String DEBIT = "update account set balance = balance - ? where id = ?";

    private final JdbcTemplate jdbc;

    public AccountService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Trap 1: a checked exception, and the default rules commit the debit. */
    @Transactional
    public void debit(String id, long amount) throws LimitExceededException {
        jdbc.update(DEBIT, amount, id);
        if (amount > 1_000) {
            throw new LimitExceededException("limit exceeded");
        }
    }

    /** Fix 1a: name the checked exception in a rollback rule. */
    @Transactional(rollbackFor = Exception.class)
    public void debitWithRollbackRule(String id, long amount) throws LimitExceededException {
        jdbc.update(DEBIT, amount, id);
        if (amount > 1_000) {
            throw new LimitExceededException("limit exceeded");
        }
    }

    /** Trap 2: the exception is caught inside the method, so the proxy never sees it. */
    @Transactional
    public boolean debitAndReport(String id, long amount) {
        jdbc.update(DEBIT, amount, id);
        try {
            checkLimit(amount);
            return true;
        } catch (IllegalStateException e) {
            log.warn("Debit refused: {}", e.getMessage());
            return false;                                   // returns normally: commit
        }
    }

    /** Fix 2: keep the friendly return value, but tell Spring to roll back. */
    @Transactional
    public boolean debitAndReportWithRollbackOnly(String id, long amount) {
        jdbc.update(DEBIT, amount, id);
        try {
            checkLimit(amount);
            return true;
        } catch (IllegalStateException e) {
            log.warn("Debit refused: {}", e.getMessage());
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }
    }

    /** Spring 6.1+: a future that has already failed when returned triggers a rollback. */
    @Transactional
    public CompletableFuture<Void> debitReturningFuture(String id, long amount) {
        jdbc.update(DEBIT, amount, id);
        if (amount > 1_000) {
            return CompletableFuture.failedFuture(new IllegalStateException("limit exceeded"));
        }
        return CompletableFuture.completedFuture(null);
    }

    private static void checkLimit(long amount) {
        if (amount > 1_000) {
            throw new IllegalStateException("limit exceeded");
        }
    }
}
