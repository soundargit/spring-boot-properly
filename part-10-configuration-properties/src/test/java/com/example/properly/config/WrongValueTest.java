package com.example.properly.config;

import static com.example.properly.config.Contexts.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import com.example.properly.looseconfig.LoosePaymentProperties;
import com.example.properly.looseconfig.ValueApiKey;
import com.example.properly.looseconfig.ValueSettings;

/** Problem 2: a missing or wrong value that the application happily starts with. */
class WrongValueTest {

    @Test
    void aMissingKeyBindsAsNullAndTheAppStarts() {
        runner(WithLoose.class).withPropertyValues("payments.timeout=5s").run(ctx -> {
            assertThat(ctx).hasNotFailed();
            show("loose, no api-key", ctx.getBean(LoosePaymentProperties.class).apiKey());
            assertThat(ctx.getBean(LoosePaymentProperties.class).apiKey()).isNull();
        });
    }

    @Test
    void anEmptyKeyBindsAsAnEmptyString() {
        runner(WithLoose.class).withPropertyValues("payments.api-key=", "payments.timeout=5s").run(ctx -> {
            assertThat(ctx).hasNotFailed();
            show("loose, api-key=", "'" + ctx.getBean(LoosePaymentProperties.class).apiKey() + "'");
            assertThat(ctx.getBean(LoosePaymentProperties.class).apiKey()).isEmpty();
        });
    }

    /** Fair to @Value: with no default, a missing key does stop the startup. */
    @Test
    void valueWithoutADefaultFailsAtStartup() {
        runner(WithValueNoDefault.class).run(ctx -> {
            assertThat(ctx).hasFailed();
            String msg = root(ctx.getStartupFailure()).getMessage();
            show("@Value, no default, missing", msg);
            assertThat(msg).contains("Could not resolve placeholder 'payments.api-key'");
        });
        runner(WithValueNoDefault.class).withPropertyValues("payments.api-key=").run(ctx -> {
            assertThat(ctx).hasNotFailed();
            show("@Value, no default, empty value", "'" + ctx.getBean(ValueApiKey.class).apiKey + "'");
            assertThat(ctx.getBean(ValueApiKey.class).apiKey).isEmpty();
        });
    }

    /** "5" with no unit is five milliseconds, both ways. */
    @Test
    void aTimeoutWithoutAUnitIsMilliseconds() {
        runner(WithLoose.class).withPropertyValues("payments.timeout=5").run(ctx -> {
            Duration t = ctx.getBean(LoosePaymentProperties.class).timeout();
            show("loose, payments.timeout=5", t);
            assertThat(t).isEqualTo(Duration.ofMillis(5));
        });
        runner(WithValue.class).withPropertyValues("payments.timeout=5").run(ctx -> {
            Duration t = ctx.getBean(ValueSettings.class).timeout;
            show("@Value, payments.timeout=5", t);
            assertThat(t).isEqualTo(Duration.ofMillis(5));
        });
    }

    @Test
    void validationStopsBothAtStartup() {
        runner(WithStrict.class).withPropertyValues("payments.api-key=", "payments.timeout=5").run(ctx -> {
            assertThat(ctx).hasFailed();
            String msg = root(ctx.getStartupFailure()).getMessage();
            show("strict, empty key and timeout=5", msg);
            assertThat(msg).contains("apiKey").contains("must not be blank")
                    .contains("timeout").contains("must be longer than or equal to 1 second");
        });
    }
}
