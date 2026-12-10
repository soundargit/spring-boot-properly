package com.example.rollback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final JdbcTemplate jdbc;
    private final StockService stock;

    public OrderService(JdbcTemplate jdbc, StockService stock) {
        this.jdbc = jdbc;
        this.stock = stock;
    }

    /** Trap 3: catch the inner failure and carry on. The commit fails anyway. */
    @Transactional
    public void placeOrder(String item) {
        jdbc.update("insert into orders(item) values (?)", item);
        try {
            stock.reserve(item);
        } catch (OutOfStockException e) {
            log.warn("Order placed without a reservation: {}", e.getMessage());
        }
    }

    @Transactional
    public void placeOrderWithSeparateReservation(String item) {
        jdbc.update("insert into orders(item) values (?)", item);
        try {
            stock.reserveInOwnTransaction(item);
        } catch (OutOfStockException e) {
            log.warn("Order placed without a reservation: {}", e.getMessage());
        }
    }

    @Transactional
    public void placeOrderWithStockCheck(String item) {
        jdbc.update("insert into orders(item) values (?)", item);
        try {
            stock.checkAndReserve(item);
        } catch (OutOfStockException e) {
            log.warn("Order placed without a reservation: {}", e.getMessage());
        }
    }
}
