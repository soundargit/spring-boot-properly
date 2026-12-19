package com.example.properly.cycles;

import static com.example.properly.cycles.Apps.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Problem 1: two services that need each other. */
@ExtendWith(OutputCaptureExtension.class)
class CycleTest {

    static final String HEADLINE = "The dependencies of some of the beans in the application context form a cycle";

    @Test
    void aConstructorCycleStopsTheStartup(CapturedOutput output) {
        Throwable t = catchThrowable(() -> start(Apps.Constructor.class).close());
        assertThat(t).isNotNull();
        String out = output.getOut() + output.getErr();
        showReport(out);
        assertThat(out).contains(HEADLINE)
                .contains("Relying upon circular references is discouraged and they are prohibited by default");
    }

    @Test
    void aFieldInjectionCycleStopsItToo(CapturedOutput output) {
        Throwable t = catchThrowable(() -> start(Apps.Field.class).close());
        assertThat(t).isNotNull();
        String out = output.getOut() + output.getErr();
        showReport(out);
        assertThat(out).contains(HEADLINE);
    }

    /** The refusal is Spring Boot's. Plain Spring resolves a field cycle and starts. */
    @Test
    void plainSpringStartsWithTheFieldCycle() {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(Apps.Field.class)) {
            show("plain Spring, field cycle", "started with " + ctx.getBeanDefinitionCount() + " beans");
        }
    }

    /** Boot's ApplicationContextRunner applies Boot's rule too, so a cycle test there is meaningful. */
    @Test
    void applicationContextRunnerRefusesItLikeBootDoes() {
        new ApplicationContextRunner().withUserConfiguration(Apps.Field.class)
                .run(ctx -> {
                    show("ApplicationContextRunner, field cycle", ctx.getStartupFailure() == null ? "started" : "failed");
                    assertThat(ctx).hasFailed();
                });
        new ApplicationContextRunner().withUserConfiguration(Apps.Field.class).withAllowCircularReferences(true)
                .run(ctx -> assertThat(ctx).hasNotFailed());
    }

    /** A constructor cycle can't be resolved by anyone: there's no half-built object to hand out. */
    @Test
    void plainSpringCannotResolveAConstructorCycle() {
        Throwable t = catchThrowable(() -> new AnnotationConfigApplicationContext(Apps.Constructor.class).close());
        Throwable root = t;
        while (root.getCause() != null) { root = root.getCause(); }
        show("plain Spring, constructor cycle", root.getClass().getSimpleName() + ": " + root.getMessage());
        assertThat(root.getMessage()).contains("Is there an unresolvable circular reference");
    }
}
