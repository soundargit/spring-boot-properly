package com.example.properly.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** spring.mvc.problemdetails.enabled=true, still no advice. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.mvc.problemdetails.enabled=true")
class PropertyOnlyTest extends HttpSupport {

    @Test
    void anInvalidBodyBecomesProblemJsonButStillNamesNoField() {
        Reply r = show("property: invalid body", post("/payments", BAD_TOP_LEVEL));
        assertThat(r.status()).isEqualTo(400);
        assertThat(r.contentType()).startsWith("application/problem+json");
        assertThat(r.body()).doesNotContain("\"amount\"").doesNotContain("currency");
    }

    @Test
    void serviceValidationIsStillA500InTheOtherFormat() {
        Reply r = show("property: service validation", post("/payments/via-service", BAD_TOP_LEVEL));
        assertThat(r.status()).isEqualTo(500);
    }

    @Test
    void aConstrainedRequestParamBecomesProblemJson() {
        Reply r = show("property: param", get("/payments?limit=0"));
        assertThat(r.status()).isEqualTo(400);
        assertThat(r.contentType()).startsWith("application/problem+json");
    }
}
