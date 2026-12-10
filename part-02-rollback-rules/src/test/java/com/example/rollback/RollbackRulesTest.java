package com.example.rollback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.UnexpectedRollbackException;

@SpringBootTest
class RollbackRulesTest {

    @Autowired AccountService accounts;
    @Autowired OrderService orders;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        jdbc.update("delete from account");
        jdbc.update("delete from orders");
        jdbc.update("delete from reservation");
        jdbc.update("insert into account values ('alice', 10000)");
    }

    @Test
    void trap1_checkedExceptionCommitsTheDebit() {
        assertThatThrownBy(() -> accounts.debit("alice", 5_000))
                .isInstanceOf(LimitExceededException.class);
        assertThat(balance()).isEqualTo(5_000);              // committed
    }

    @Test
    void fix1_rollbackForRollsBackTheCheckedException() {
        assertThatThrownBy(() -> accounts.debitWithRollbackRule("alice", 5_000))
                .isInstanceOf(LimitExceededException.class);
        assertThat(balance()).isEqualTo(10_000);             // rolled back
    }

    @Test
    void trap2_caughtExceptionCommitsTheDebit() {
        assertThat(accounts.debitAndReport("alice", 5_000)).isFalse();
        assertThat(balance()).isEqualTo(5_000);              // committed
    }

    @Test
    void fix2_setRollbackOnlyRollsBackWithoutThrowing() {
        assertThat(accounts.debitAndReportWithRollbackOnly("alice", 5_000)).isFalse();
        assertThat(balance()).isEqualTo(10_000);             // rolled back
    }

    @Test
    void spring61_failedFutureRollsBack() {
        CompletableFuture<Void> result = accounts.debitReturningFuture("alice", 5_000);
        assertThat(result).isCompletedExceptionally();
        assertThat(balance()).isEqualTo(10_000);             // rolled back
    }

    @Test
    void trap3_caughtInnerFailurePoisonsTheOuterTransaction() {
        assertThatThrownBy(() -> orders.placeOrder("kettle"))
                .isInstanceOf(UnexpectedRollbackException.class)
                .hasMessageContaining("rollback-only");
        assertThat(count("orders")).isZero();                // the order is gone too
        assertThat(count("reservation")).isZero();
    }

    @Test
    void fix3a_requiresNewKeepsTheFailureInItsOwnTransaction() {
        orders.placeOrderWithSeparateReservation("kettle");
        assertThat(count("orders")).isEqualTo(1);            // order committed
        assertThat(count("reservation")).isZero();           // reservation rolled back alone
    }

    @Test
    void fix3b_noRollbackForTreatsTheExceptionAsAnAnswer() {
        orders.placeOrderWithStockCheck("kettle");
        assertThat(count("orders")).isEqualTo(1);            // order committed
    }

    private long balance() {
        return jdbc.queryForObject("select balance from account where id = 'alice'", Long.class);
    }

    private int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }
}
