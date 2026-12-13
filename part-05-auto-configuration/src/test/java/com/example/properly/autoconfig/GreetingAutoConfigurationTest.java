package com.example.properly.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.autoconfig.greeting.Greeter;
import com.example.properly.autoconfig.greeting.GreetingAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport.ConditionAndOutcomes;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** ApplicationContextRunner: a whole context per test, in milliseconds, no @SpringBootTest. */
class GreetingAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(GreetingAutoConfiguration.class));

    @Test
    void createsAGreeterByDefault() {
        runner.run(ctx -> {
            assertThat(ctx).hasSingleBean(Greeter.class);
            assertThat(ctx.getBean(Greeter.class).greet("world")).isEqualTo("Hello, world");
        });
    }

    @Test
    void bindsItsProperties() {
        runner.withPropertyValues("greeting.prefix=Hi")
                .run(ctx -> assertThat(ctx.getBean(Greeter.class).greet("world")).isEqualTo("Hi, world"));
    }

    @Test
    void backsOffWhenYouDefineYourOwn() {
        runner.withUserConfiguration(MyGreeterConfig.class).run(ctx -> {
            assertThat(ctx).hasSingleBean(Greeter.class);
            assertThat(ctx.getBean(Greeter.class).greet("world")).isEqualTo("Custom, world");
        });
    }

    @Test
    void switchesOffWithItsProperty() {
        runner.withPropertyValues("greeting.enabled=false")
                .run(ctx -> assertThat(ctx).doesNotHaveBean(Greeter.class));
    }

    @Test
    void switchesOffWhenTheLibraryIsMissing() {
        runner.withClassLoader(new FilteredClassLoader(Greeter.class))
                .run(ctx -> assertThat(ctx).doesNotHaveBean(Greeter.class));
    }

    @Test
    void theReportSaysWhyItDidNotMatch() {
        runner.withPropertyValues("greeting.enabled=false").run(ctx -> {
            String why = outcomes(ctx, GreetingAutoConfiguration.class.getName());
            System.out.println("=== REPORT: property off ===\n" + why);
            assertThat(why).contains("greeting.enabled");
        });
    }

    @Test
    void theReportSaysWhyItBackedOff() {
        runner.withUserConfiguration(MyGreeterConfig.class).run(ctx -> {
            String why = outcomes(ctx, GreetingAutoConfiguration.class.getName() + "#greeter");
            System.out.println("=== REPORT: back-off ===\n" + why);
            assertThat(why).contains("found beans of type");
        });
    }

    static String outcomes(ConfigurableApplicationContext ctx, String source) {
        ConditionAndOutcomes found = ConditionEvaluationReport.get(ctx.getBeanFactory())
                .getConditionAndOutcomesBySource().get(source);
        StringBuilder sb = new StringBuilder();
        found.forEach(o -> sb.append(o.getOutcome().isMatch() ? "MATCH    " : "NO MATCH ")
                .append(o.getOutcome().getMessage()).append('\n'));
        return sb.toString();
    }

    @Configuration(proxyBeanMethods = false)
    static class MyGreeterConfig {
        @Bean
        Greeter myGreeter() {
            return new Greeter("Custom");
        }
    }
}
