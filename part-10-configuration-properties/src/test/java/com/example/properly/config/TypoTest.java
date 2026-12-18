package com.example.properly.config;

import static com.example.properly.config.Contexts.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.example.properly.looseconfig.LoosePaymentProperties;
import com.example.properly.looseconfig.ValueSettings;

/** Problem 1: payments.retry.max-attemps=5 (one letter missing). */
class TypoTest {

    static final String TYPO = "payments.retry.max-attemps=5";

    @Test
    void valueWithADefaultUsesTheDefault() {
        runner(WithValue.class).withPropertyValues(TYPO).run(ctx -> {
            assertThat(ctx).hasNotFailed();
            int attempts = ctx.getBean(ValueSettings.class).maxAttempts;
            show("@Value with typo, max attempts", attempts);
            assertThat(attempts).isEqualTo(3);
        });
    }

    @Test
    void configurationPropertiesWithBootsDefaultsAlsoIgnoreIt() {
        runner(WithLoose.class).withPropertyValues(TYPO).run(ctx -> {
            assertThat(ctx).hasNotFailed();
            int attempts = ctx.getBean(LoosePaymentProperties.class).retry().maxAttempts();
            show("loose @ConfigurationProperties with typo, max attempts", attempts);
            assertThat(attempts).isEqualTo(3);
        });
    }

    @Test
    void ignoreUnknownFieldsFalseStopsTheStartup() {
        runner(WithStrict.class).withPropertyValues("payments.api-key=k", "payments.timeout=5s", TYPO).run(ctx -> {
            assertThat(ctx).hasFailed();
            String msg = root(ctx.getStartupFailure()).getMessage();
            show("strict with typo", msg);
            assertThat(msg).isEqualTo("The elements [payments.retry.max-attemps] were left unbound.");
        });
    }

    /** A typo in the prefix isn't "under payments.", so ignoreUnknownFields can't see it. Validation can. */
    @Test
    void aTypoInThePrefixIsCaughtByValidationInstead() {
        runner(WithStrict.class).withPropertyValues("paymnets.api-key=k", "payments.timeout=5s").run(ctx -> {
            assertThat(ctx).hasFailed();
            String msg = ctx.getStartupFailure().getMessage();
            show("strict with prefix typo", root(ctx.getStartupFailure()).getMessage());
            assertThat(root(ctx.getStartupFailure()).getMessage()).contains("apiKey").contains("must not be blank");
        });
    }

    @Test
    void spelledCorrectlyItBinds() {
        runner(WithStrict.class).withPropertyValues("payments.api-key=k", "payments.timeout=5s",
                "payments.retry.max-attempts=5").run(ctx -> {
            assertThat(ctx).hasNotFailed();
            assertThat(ctx.getBean(PaymentProperties.class).retry().maxAttempts()).isEqualTo(5);
        });
    }
}
