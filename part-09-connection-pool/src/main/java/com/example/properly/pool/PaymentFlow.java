package com.example.properly.pool;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/** The fix for cause 3: read, call, write. The remote call happens with no connection held. */
@Service
public class PaymentFlow {

    private final JdbcTemplate jdbc;
    private final PaymentGateway gateway;
    private final TransactionTemplate tx;

    PaymentFlow(JdbcTemplate jdbc, PaymentGateway gateway, TransactionTemplate tx) {
        this.jdbc = jdbc;
        this.gateway = gateway;
        this.tx = tx;
    }

    public String pay(long orderId) {
        tx.executeWithoutResult(s ->
                jdbc.queryForObject("select count(*) from orders where id = ?", Integer.class, orderId));
        String result = gateway.charge(orderId);                     // no connection held
        tx.executeWithoutResult(s ->
                jdbc.update("update orders set status = ? where id = ?", result, orderId));
        return result;
    }
}
