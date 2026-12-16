package com.example.properly.openinview;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

/** The warning every Spring Boot web app with JPA prints, and what silences it. */
@ExtendWith(OutputCaptureExtension.class)
class StartupWarningTest {

    static final String WARNING = "spring.jpa.open-in-view is enabled by default. "
            + "Therefore, database queries may be performed during view rendering. "
            + "Explicitly configure spring.jpa.open-in-view to disable this warning";

    @Test
    void theDefaultPrintsTheWarning(CapturedOutput output) {
        start();
        assertThat(output.getOut()).contains(WARNING);
        output.getOut().lines().filter(l -> l.contains("JpaWebConfiguration")).forEach(l -> System.err.println("=== log: " + l));
    }

    @Test
    void settingItToFalseRemovesTheWarning(CapturedOutput output) {
        start("--spring.jpa.open-in-view=false");
        assertThat(output.getOut()).doesNotContain(WARNING);
    }

    /** The trap: "true" also silences it, and changes nothing else. */
    @Test
    void settingItToTrueAlsoRemovesTheWarning(CapturedOutput output) {
        start("--spring.jpa.open-in-view=true");
        assertThat(output.getOut()).doesNotContain(WARNING);
    }

    private static void start(String... args) {
        try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(OpenInViewApplication.class)
                .properties("server.port=0").run(args)) {
            // started and stopped
        }
    }
}
