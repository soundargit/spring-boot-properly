package com.example.tx;

import java.util.concurrent.CompletableFuture;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class TransferService {

    private final JdbcTemplate jdbc;

    public TransferService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** The real thing: debit, check, credit, all or nothing. */
    @Transactional
    public void transfer(String from, String to, long amount) {
        jdbc.update("update account set balance = balance - ? where id = ?", amount, from);
        if (amount > 1_000) {
            throw new IllegalStateException("limit exceeded");
        }
        jdbc.update("update account set balance = balance + ? where id = ?", amount, to);
    }

    /** Trap 1: a public entry point that calls the transactional method on this. */
    public void transferFromApi(String from, String to, long amount) {
        transfer(from, to, amount);               // self-call: the proxy never sees it
    }

    /** Trap 2a: final, so the CGLIB subclass cannot override it. */
    @Transactional
    public final void transferFinal(String from, String to, long amount) {
        // Runs on the proxy instance itself, whose fields were never injected: jdbc is null here
        jdbc.update("update account set balance = balance - ? where id = ?", amount, from);
        jdbc.update("update account set balance = balance + ? where id = ?", amount, to);
    }

    /** Spring 6.0+: package-private methods are advised with class-based proxies. */
    @Transactional
    void transferPackagePrivate(String from, String to, long amount) {
        jdbc.update("update account set balance = balance - ? where id = ?", amount, from);
        if (amount > 1_000) {
            throw new IllegalStateException("limit exceeded");
        }
        jdbc.update("update account set balance = balance + ? where id = ?", amount, to);
    }

    /** Trap 4: work handed to another thread runs outside the transaction. */
    @Transactional
    public boolean auditThenFail(String note) {
        jdbc.update("insert into audit(note) values (?)", note + " (caller thread)");
        boolean activeOnOtherThread = CompletableFuture.supplyAsync(() -> {
            jdbc.update("insert into audit(note) values (?)", note + " (async thread)");
            return TransactionSynchronizationManager.isActualTransactionActive();
        }).join();
        if (note.startsWith("fail")) {
            throw new IllegalStateException("rolling back the caller's work");
        }
        return activeOnOtherThread;
    }
}
