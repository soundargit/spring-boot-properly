package com.example.properly.pool;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cause 3: a remote call inside @Transactional holds a connection the whole time. */
@Service
public class PaymentService {

    private final JdbcTemplate jdbc;
    private final PaymentGateway gateway;

    PaymentService(JdbcTemplate jdbc, PaymentGateway gateway) {
        this.jdbc = jdbc;
        this.gateway = gateway;
    }

    @Transactional
    public String pay(long orderId) {
        jdbc.queryForObject("select count(*) from orders where id = ?", Integer.class, orderId);
        String result = gateway.charge(orderId);                     // 2.5 s, connection held
        jdbc.update("update orders set status = ? where id = ?", result, orderId);
        return result;
    }
}
