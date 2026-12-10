package com.example.rollback;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.interceptor.MethodRollbackEvent;

/** Spring 7.0.3+: every proxy-triggered rollback publishes a MethodRollbackEvent. */
@SpringBootTest
class RollbackEventTest {

    @TestConfiguration
    static class RollbackRecorder {
        final List<String> rolledBack = new CopyOnWriteArrayList<>();

        @EventListener
        void on(MethodRollbackEvent event) {
            rolledBack.add(event.getMethod().getName() + ": " + event.getFailure().getClass().getSimpleName());
        }
    }

    @Autowired RollbackRecorder recorder;
    @Autowired AccountService accounts;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        recorder.rolledBack.clear();
        jdbc.update("delete from account");
        jdbc.update("insert into account values ('alice', 10000)");
    }

    @Test
    void publishedForARollback() {
        assertThatThrownBy(() -> accounts.debitWithRollbackRule("alice", 5_000));
        assertThat(recorder.rolledBack).containsExactly("debitWithRollbackRule: LimitExceededException");
    }

    @Test
    void notPublishedWhenACheckedExceptionCommits() {
        assertThatThrownBy(() -> accounts.debit("alice", 5_000));
        assertThat(recorder.rolledBack).isEmpty();
    }
}
