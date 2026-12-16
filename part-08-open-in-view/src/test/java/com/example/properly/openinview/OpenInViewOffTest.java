package com.example.properly.openinview;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.util.List;

import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** open-in-view off: the pool is safe, and the lazy loading problems come into the open. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.jpa.open-in-view=false")
@ExtendWith(OutputCaptureExtension.class)
class OpenInViewOffTest extends HttpSupport {

    @Autowired OrderService service;
    @Autowired OrderRepository repository;

    @Test
    void theSlowCallNoLongerHoldsAConnection() throws Exception {
        List<Reply> replies = together("/orders/1/delivery", "/orders/2/delivery", "/orders/3/delivery");
        replies.forEach(r -> show("off: delivery", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).allMatch(r -> r.status() == 200);
    }

    @Test
    void returningTheEntityNowFailsWithLazyInitializationException(CapturedOutput output) {
        Reply r = get("/orders/1/entity");
        show("off: GET /orders/1/entity", r.status() + " " + r.body());
        assertThat(r.status()).isEqualTo(500);
        String log = output.getOut() + output.getErr();
        assertThat(log).contains("Cannot lazily initialize collection of role "
                + "'com.example.properly.openinview.CustomerOrder.lines' with key '1' (no session)");
        log.lines().filter(l -> l.contains("(no session)")).limit(1).forEach(l -> System.err.println("=== log: " + l.trim()));
    }

    /** What is actually thrown, and the two messages Hibernate 7.4 uses. */
    @Test
    void theExceptionAndItsMessagesOnHibernate74() {
        CustomerOrder order = service.find(1);
        Throwable collection = catchThrowable(() -> order.getLines().size());
        show("off: collection", collection.getClass().getName() + ": " + collection.getMessage());
        assertThat(collection).isInstanceOf(LazyInitializationException.class)
                .hasMessage("Cannot lazily initialize collection of role "
                        + "'com.example.properly.openinview.CustomerOrder.lines' with key '1' (no session)");

        CustomerOrder proxy = repository.getReferenceById(2L);
        Throwable single = catchThrowable(proxy::getNumber);
        show("off: proxy", single.getClass().getName() + ": " + single.getMessage());
        assertThat(single).isInstanceOf(LazyInitializationException.class)
                .hasMessage("Could not initialize proxy [com.example.properly.openinview.CustomerOrder#2] - no session");
    }

    @Test
    void theFixIsOneQueryAndAPlainDto() {
        stats().clear();
        Reply one = get("/orders/1");
        long oneStatements = stats().getPrepareStatementCount();
        stats().clear();
        Reply all = get("/orders");
        long allStatements = stats().getPrepareStatementCount();
        show("off: GET /orders/1", one.status() + " " + one.body() + " statements=" + oneStatements);
        show("off: GET /orders statements", allStatements);
        assertThat(one.status()).isEqualTo(200);
        assertThat(one.body()).contains("Mug");
        assertThat(oneStatements).isEqualTo(1);
        assertThat(all.status()).isEqualTo(200);
        assertThat(allStatements).isEqualTo(1);
    }

    @Test
    void eagerLoadsLinesNobodyAskedFor() {
        stats().clear();
        List<String> numbers = service.eagerNumbers();
        long statements = stats().getPrepareStatementCount();
        show("off: EAGER, 10 order numbers, statements", statements);
        assertThat(numbers).hasSize(10);
        assertThat(statements).isEqualTo(11);
    }
}
