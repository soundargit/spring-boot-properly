package com.example.properly.validation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** Out of the box: no advice, no properties. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DefaultBehaviourTest extends HttpSupport {

    @Test
    void anInvalidBodyIsA400ThatNamesNoField() {
        Reply r = show("default: invalid body", post("/payments", BAD_TOP_LEVEL));
        assertThat(r.status()).isEqualTo(400);
        assertThat(r.body()).doesNotContain("amount").doesNotContain("currency");
    }

    @Test
    void validationInAServiceIsA500() {
        Reply r = show("default: service validation", post("/payments/via-service", BAD_TOP_LEVEL));
        assertThat(r.status()).isEqualTo(500);
    }

    @Test
    void aConstrainedRequestParamIsA400() {
        Reply r = show("default: param, plain controller", get("/payments?limit=0"));
        assertThat(r.status()).isEqualTo(400);
    }

    @Test
    void theSameParamOnAValidatedControllerIsA500() {
        Reply r = show("default: param, @Validated controller", get("/legacy/payments?limit=0"));
        assertThat(r.status()).isEqualTo(500);
    }

    @Test
    void nestedObjectsWithoutValidAreNotChecked() {
        Reply r = show("default: bad nested, no @Valid", post("/payments/unchecked", BAD_NESTED));
        assertThat(r.status()).isEqualTo(201);
    }

    @Test
    void nestedObjectsWithValidAreChecked() {
        Reply r = show("default: bad nested, @Valid", post("/payments", BAD_NESTED));
        assertThat(r.status()).isEqualTo(400);
    }

    @Test
    void anUnexpectedErrorDoesNotLeakItsMessageByDefault() {
        Reply r = show("default: unexpected error", get("/payments/boom"));
        assertThat(r.status()).isEqualTo(500);
        assertThat(r.body()).doesNotContain("db-primary");
    }
}
