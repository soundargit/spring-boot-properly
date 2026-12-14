package com.example.properly.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** The fix: one advice, one format, every endpoint. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.mvc.problemdetails.enabled=true", "demo.problem-advice.enabled=true"})
class ProblemAdviceTest extends HttpSupport {

    @Autowired ApplicationContext ctx;

    @Test
    void anInvalidBodyNamesEveryField() {
        Reply r = show("advice: invalid body", post("/payments", BAD_TOP_LEVEL));
        assertProblem(r, 400);
        assertThat(r.body()).contains("\"field\":\"amount\"").contains("\"field\":\"currency\"");
    }

    @Test
    void serviceValidationIsA400InTheSameFormat() {
        Reply r = show("advice: service validation", post("/payments/via-service", BAD_TOP_LEVEL));
        assertProblem(r, 400);
        assertThat(r.body()).contains("\"field\":\"amount\"").contains("\"field\":\"currency\"");
    }

    @Test
    void aConstrainedParamIsA400InTheSameFormat() {
        Reply r = show("advice: param, plain controller", get("/payments?limit=0"));
        assertProblem(r, 400);
        assertThat(r.body()).contains("\"field\":\"limit\"");
    }

    @Test
    void theValidatedControllerIsA400InTheSameFormat() {
        Reply r = show("advice: param, @Validated controller", get("/legacy/payments?limit=0"));
        assertProblem(r, 400);
        assertThat(r.body()).contains("\"field\":\"limit\"");
    }

    @Test
    void nestedErrorsAreNamedByPath() {
        Reply r = show("advice: bad nested", post("/payments", BAD_NESTED));
        assertProblem(r, 400);
        assertThat(r.body()).contains("\"field\":\"billing.postcode\"").contains("\"field\":\"items[0].quantity\"");
    }

    @Test
    void anUnexpectedErrorIsAProblemThatLeaksNothing() {
        Reply r = show("advice: unexpected error", get("/payments/boom"));
        assertProblem(r, 500);
        assertThat(r.body()).doesNotContain("db-primary").doesNotContain("payments_rw");
    }

    @Test
    void springsOtherMappingsAreKept() {
        Reply r = show("advice: missing param", get("/payments"));
        assertProblem(r, 400);
        assertThat(r.body()).contains("limit");
    }

    @Test
    void bootsOwnProblemDetailsHandlerBacksOff() {
        Map<String, ResponseEntityExceptionHandler> handlers = ctx.getBeansOfType(ResponseEntityExceptionHandler.class);
        System.out.println("=== ResponseEntityExceptionHandler beans: " + handlers.keySet());
        assertThat(handlers.values()).singleElement().isInstanceOf(ApiProblemAdvice.class);
    }

    private static void assertProblem(Reply r, int status) {
        assertThat(r.status()).isEqualTo(status);
        assertThat(r.contentType()).startsWith("application/problem+json");
    }
}
