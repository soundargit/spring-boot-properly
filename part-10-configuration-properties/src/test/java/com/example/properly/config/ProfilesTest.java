package com.example.properly.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Problem 5: application-eu.properties says 3s, application-prod.properties says 8s.
 * The same two profiles give a different timeout depending on the order they're listed in.
 */
class ProfilesTest {

    @Test
    void theLastProfileListedWins() {
        Result euProd = run("--spring.profiles.active=eu,prod");
        Result prodEu = run("--spring.profiles.active=prod,eu");
        System.out.println("=== active=eu,prod: " + euProd);
        System.out.println("=== active=prod,eu: " + prodEu);
        assertThat(euProd.timeout()).isEqualTo(Duration.ofSeconds(8));
        assertThat(prodEu.timeout()).isEqualTo(Duration.ofSeconds(3));
    }

    @Test
    void forgettingOneProfileQuietlyDropsItsSettings() {
        Result onlyEu = run("--spring.profiles.active=eu");
        System.out.println("=== active=eu: " + onlyEu);
        assertThat(onlyEu.maxAttempts()).isEqualTo(5);   // prod's 4 never applied, and nothing says so
    }

    /** The fix: one name for the set, defined once, in one order. */
    @Test
    void aProfileGroupActivatesTheSetInAFixedOrder() {
        Result production = run("--spring.profiles.active=production");
        System.out.println("=== active=production: " + production);
        assertThat(production.profiles()).containsExactly("production", "eu", "prod");
        assertThat(production.timeout()).isEqualTo(Duration.ofSeconds(8));
        assertThat(production.maxAttempts()).isEqualTo(4);
    }

    record Result(String[] profiles, Duration timeout, int maxAttempts) {
        @Override public String toString() {
            return "profiles=" + Arrays.toString(profiles) + " timeout=" + timeout + " maxAttempts=" + maxAttempts;
        }
    }

    private static Result run(String... args) {
        String[] all = Arrays.copyOf(args, args.length + 1);
        all[args.length] = "--spring.main.web-application-type=none";
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(PaymentsApplication.class).run(all)) {
            PaymentProperties p = ctx.getBean(PaymentProperties.class);
            return new Result(ctx.getEnvironment().getActiveProfiles(), p.timeout(), p.retry().maxAttempts());
        }
    }
}
