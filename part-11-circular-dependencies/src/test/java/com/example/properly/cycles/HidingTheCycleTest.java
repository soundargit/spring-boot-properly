package com.example.properly.cycles;

import static com.example.properly.cycles.Apps.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

/** Problem 2: the two quick fixes make the error go away and keep the cycle. */
@ExtendWith(OutputCaptureExtension.class)
class HidingTheCycleTest {

    static final String ALLOW = "--spring.main.allow-circular-references=true";

    @Test
    void allowCircularReferencesLetsTheFieldCycleStart() {
        try (ConfigurableApplicationContext ctx = start(Apps.Field.class, ALLOW)) {
            ctx.getBean(com.example.properly.cycles.field.OrderService.class).checkout(1);
            show("allow=true, field cycle", "started, checkout works");
        }
    }

    @Test
    void itDoesNothingForAConstructorCycle(CapturedOutput output) {
        Throwable t = catchThrowable(() -> start(Apps.Constructor.class, ALLOW).close());
        assertThat(t).isNotNull();
        String out = output.getOut() + output.getErr();
        showReport(out);
        assertThat(out).contains("form a cycle");
    }

    /**
     * The danger: PaymentService gets OrderService before OrderService's @PostConstruct has run.
     * Its own @PostConstruct reads a value that isn't set yet, and keeps the null. No error anywhere.
     */
    @Test
    void theSecondBeanSeesAHalfBuiltFirstBean() {
        try (ConfigurableApplicationContext ctx = start(Apps.HalfBuilt.class, ALLOW)) {
            var orders = ctx.getBean(com.example.properly.cycles.halfbuilt.OrderService.class);
            var payments = ctx.getBean(com.example.properly.cycles.halfbuilt.PaymentService.class);
            show("allow=true, OrderService currency", orders.currency());
            show("allow=true, PaymentService currency (copied at startup)", payments.currency());
            assertThat(orders.currency()).isEqualTo("GBP");
            assertThat(payments.currency()).isNull();
        }
    }

    /**
     * Older advice says an @Async bean in a cycle fails with "injected ... in its raw version ...
     * but has eventually been wrapped". On Spring Framework 7.1 the proxy is handed out early instead.
     */
    @Test
    void anAsyncBeanInACycleIsNoLongerTheProblemItWas() {
        try (ConfigurableApplicationContext ctx = start(Apps.AsyncField.class, ALLOW)) {
            var orders = ctx.getBean(com.example.properly.cycles.async.OrderService.class);
            var payments = ctx.getBean(com.example.properly.cycles.async.PaymentService.class);
            Object injected = org.springframework.test.util.ReflectionTestUtils.getField(payments, "orders");
            show("allow=true, @Async bean injected into PaymentService", injected.getClass().getSimpleName()
                    + ", same as the context's: " + (injected == orders));
            assertThat(AopUtils.isAopProxy(injected)).isTrue();
            assertThat(injected).isSameAs(orders);
        }
    }

    @Test
    void lazyStartsWithAProxyStandingInForTheOtherBean() {
        try (ConfigurableApplicationContext ctx = start(Apps.Lazy.class)) {
            var orders = ctx.getBean(com.example.properly.cycles.lazy.OrderService.class);
            Object injected = orders.payments();
            show("@Lazy, injected class", injected.getClass().getName());
            show("@Lazy, is a proxy", AopUtils.isAopProxy(injected));
            assertThat(AopUtils.isAopProxy(injected)).isTrue();
            assertThat(injected).isNotSameAs(ctx.getBean(com.example.properly.cycles.lazy.PaymentService.class));
            orders.checkout(1);   // works: the proxy finds the real bean on first use
        }
    }
}
