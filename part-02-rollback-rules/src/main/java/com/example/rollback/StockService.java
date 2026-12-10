package com.example.rollback;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final JdbcTemplate jdbc;

    public StockService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Joins the caller's transaction (REQUIRED), writes, then fails. */
    @Transactional
    public void reserve(String item) {
        jdbc.update("insert into reservation(item) values (?)", item);
        throw new OutOfStockException(item + " is out of stock");
    }

    /** Fix 3a: its own transaction, so its failure can't poison the caller's. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reserveInOwnTransaction(String item) {
        jdbc.update("insert into reservation(item) values (?)", item);
        throw new OutOfStockException(item + " is out of stock");
    }

    /** Fix 3b: "out of stock" is an answer, not a failure, and nothing was written. */
    @Transactional(noRollbackFor = OutOfStockException.class)
    public void checkAndReserve(String item) {
        if (stockLevel(item) == 0) {
            throw new OutOfStockException(item + " is out of stock");
        }
        jdbc.update("insert into reservation(item) values (?)", item);
    }

    private int stockLevel(String item) {
        return 0;                                       // every item is out of stock in this demo
    }
}
