package com.example.rollback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.RollbackOn;

/** Spring 6.2+: one switch makes every exception roll back, checked ones included. */
@SpringBootTest
class GlobalRollbackOnTest {

    @TestConfiguration
    @EnableTransactionManagement(rollbackOn = RollbackOn.ALL_EXCEPTIONS)
    static class RollBackOnAllExceptions {
    }

    @Autowired AccountService accounts;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        jdbc.update("delete from account");
        jdbc.update("insert into account values ('alice', 10000)");
    }

    @Test
    void checkedExceptionRollsBackWithAllExceptions() {
        assertThatThrownBy(() -> accounts.debit("alice", 5_000))
                .isInstanceOf(LimitExceededException.class);
        assertThat(jdbc.queryForObject("select balance from account where id = 'alice'", Long.class))
                .isEqualTo(10_000);                          // rolled back
    }

    @Test
    void stillAClassBasedProxy() {
        assertThat(AopUtils.isCglibProxy(accounts)).isTrue();
    }
}
