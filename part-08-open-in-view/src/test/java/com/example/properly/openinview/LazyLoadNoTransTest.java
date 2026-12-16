package com.example.properly.openinview;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** The other popular "fix": let Hibernate open a new session for every lazy load. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = { "spring.jpa.open-in-view=false",
                "spring.jpa.properties.hibernate.enable_lazy_load_no_trans=true" })
class LazyLoadNoTransTest extends HttpSupport {

    @Test
    void theExceptionGoesAwayAndEveryLazyLoadGetsItsOwnSessionAndConnection() {
        stats().clear();
        Reply r = get("/orders/entities");
        long statements = stats().getPrepareStatementCount();
        long sessions = stats().getSessionOpenCount();
        long connections = stats().getConnectCount();
        show("no_trans: GET /orders/entities", r.status() + " statements=" + statements
                + " sessions=" + sessions + " connections=" + connections);
        assertThat(r.status()).isEqualTo(200);
        assertThat(r.body()).contains("Mug");
        assertThat(statements).isEqualTo(11);
        assertThat(sessions).isEqualTo(11);
    }
}
