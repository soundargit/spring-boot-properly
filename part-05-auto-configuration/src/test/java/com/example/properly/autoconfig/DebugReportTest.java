package com.example.properly.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.autoconfig.app.AutoConfigApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

@ExtendWith(OutputCaptureExtension.class)
class DebugReportTest {

    @Test
    void theDebugFlagPrintsTheConditionsEvaluationReport(CapturedOutput output) {
        try (ConfigurableApplicationContext ignored = new SpringApplicationBuilder(AutoConfigApplication.class)
                .web(WebApplicationType.NONE)
                .run("--debug", "--greeting.enabled=false")) {
            String out = output.getOut();
            System.out.println("=== REPORT EXCERPT ===");
            out.lines().filter(l -> l.contains("REPORT") || l.contains("matches:") || l.contains("Greeting")
                    || l.contains("greeting.enabled") || l.contains("ClockAutoConfiguration")
                    || l.contains("Exclusions:") || l.contains("Unconditional classes:"))
                    .forEach(System.out::println);

            assertThat(out).contains("CONDITIONS EVALUATION REPORT")
                    .contains("Positive matches:")
                    .contains("Negative matches:")
                    .contains("GreetingAutoConfiguration");

            // A failed condition shows up under Negative matches. A missing module doesn't show up
            // at all: flyway-core is on the classpath, but no Flyway auto-configuration was a candidate.
            String report = out.substring(out.indexOf("CONDITIONS EVALUATION REPORT"));
            assertThat(report).doesNotContainIgnoringCase("flyway");
        }
    }
}
