package com.example.properly.openinview;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

/** Boot's default: open-in-view on. Everything "works". */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class OpenInViewOnTest extends HttpSupport {

    @Test
    void returningTheEntityWorksBecauseJacksonRunsTheQuery() {
        SqlRecorder.clear();
        Reply r = get("/orders/1/entity");
        show("on: GET /orders/1/entity", r.status() + " " + r.body());
        assertThat(r.status()).isEqualTo(200);
        assertThat(r.body()).contains("Mug");

        List<SqlRecorder.Event> events = SqlRecorder.events();
        events.forEach(e -> show("on: event", (e.insideJackson() ? "[inside Jackson] " : "") + e.text()));
        int returned = events.indexOf(new SqlRecorder.Event("-- controller returned", false));
        assertThat(returned).isPositive();
        assertThat(events.subList(returned + 1, events.size()))
                .anyMatch(e -> e.insideJackson() && e.text().contains("order_lines"));
    }

    @Test
    void aListOfEntitiesIsAnNPlusOneHiddenInTheJson() {
        stats().clear();
        Reply r = get("/orders/entities");
        long statements = stats().getPrepareStatementCount();
        show("on: GET /orders/entities statements", statements);
        assertThat(r.status()).isEqualTo(200);
        assertThat(statements).isEqualTo(11);
    }

    @Test
    void aSlowCallHoldsAConnectionSoTheThirdRequestFails(CapturedOutput output) throws Exception {
        List<Reply> replies = together("/orders/1/delivery", "/orders/2/delivery", "/orders/3/delivery");
        replies.forEach(r -> show("on: delivery", r.status() + " in " + r.millis() + " ms"));
        assertThat(replies).filteredOn(r -> r.status() == 200).hasSize(2);
        assertThat(replies).filteredOn(r -> r.status() == 500).hasSize(1);
        assertThat(output.getOut() + output.getErr()).contains("Connection is not available, request timed out after 1000ms");
        (output.getOut() + output.getErr()).lines().filter(l -> l.contains("Connection is not available"))
                .limit(2).forEach(l -> System.err.println("=== log: " + l.trim()));
    }
}
