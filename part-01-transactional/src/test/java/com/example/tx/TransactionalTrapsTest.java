package com.example.tx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class TransactionalTrapsTest {

    @Autowired TransferService transfers;
    @Autowired StartupLoader startupLoader;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void reset() {
        jdbc.update("delete from account");
        jdbc.update("delete from audit");
        jdbc.update("insert into account values ('alice', 10000), ('bob', 0)");
    }

    @Test
    void theBeanIsAClassBasedProxy() {
        assertThat(AopUtils.isCglibProxy(transfers)).isTrue();
    }

    @Test
    void callThroughTheProxyRollsBack() {
        assertThatThrownBy(() -> transfers.transfer("alice", "bob", 5_000))
                .hasMessage("limit exceeded");
        assertThat(balance("alice")).isEqualTo(10_000);      // debit undone
    }

    @Test
    void trap1_selfInvocationCommitsTheDebit() {
        assertThatThrownBy(() -> transfers.transferFromApi("alice", "bob", 5_000))
                .hasMessage("limit exceeded");
        assertThat(balance("alice")).isEqualTo(5_000);       // debit committed
        assertThat(balance("bob")).isEqualTo(0);             // 5,000 has vanished
    }

    @Test
    void trap2_finalMethodRunsOnTheUninitialisedProxy() {
        assertThatThrownBy(() -> transfers.transferFinal("alice", "bob", 100))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void spring6_packagePrivateMethodIsTransactional() {
        assertThatThrownBy(() -> transfers.transferPackagePrivate("alice", "bob", 5_000))
                .hasMessage("limit exceeded");
        assertThat(balance("alice")).isEqualTo(10_000);      // rolled back
    }

    @Test
    void trap3_postConstructRanWithoutATransaction() {
        assertThat(startupLoader.transactionActiveDuringStartup()).isFalse();
    }

    @Test
    void trap4_otherThreadIsOutsideTheTransaction() {
        assertThat(transfers.auditThenFail("ok")).isFalse();  // no transaction on the async thread

        jdbc.update("delete from audit");
        assertThatThrownBy(() -> transfers.auditThenFail("fail"));
        assertThat(jdbc.queryForList("select note from audit", String.class))
                .containsExactly("fail (async thread)");     // only the async insert survived
    }

    @Test
    void trap5_objectCreatedWithNewHasNoProxy() {
        TransferService plain = new TransferService(jdbc);
        assertThatThrownBy(() -> plain.transfer("alice", "bob", 5_000));
        assertThat(balance("alice")).isEqualTo(5_000);       // debit committed
    }

    private long balance(String id) {
        return jdbc.queryForObject("select balance from account where id = ?", Long.class, id);
    }
}
