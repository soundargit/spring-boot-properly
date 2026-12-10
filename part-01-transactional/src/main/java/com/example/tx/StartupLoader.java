package com.example.tx;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Trap 3: a transactional method called from @PostConstruct. */
@Component
public class StartupLoader {

    private volatile boolean transactionActiveDuringStartup = true;

    @PostConstruct
    void init() {
        load();                                   // raw object, and the proxy doesn't exist yet
    }

    @Transactional
    public void load() {
        transactionActiveDuringStartup = TransactionSynchronizationManager.isActualTransactionActive();
    }

    public boolean transactionActiveDuringStartup() {
        return transactionActiveDuringStartup;
    }
}
