package com.example.properly.testcache;

import org.springframework.context.ApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;

/**
 * Registered in META-INF/spring.factories, so it runs for every Spring test class in this module. Before a class's
 * first test it asks for the context and reports whether the cache had it, and how long getting it took.
 */
public class ContextLoadReporter implements TestExecutionListener, Ordered {

    static int newContexts;
    static int reused;
    static long startupMillis;

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public void beforeTestClass(TestContext testContext) {
        int missesBefore = CacheStats.cache().getMissCount();
        long start = System.nanoTime();
        ApplicationContext ctx = testContext.getApplicationContext();
        long ms = (System.nanoTime() - start) / 1_000_000;
        boolean loaded = CacheStats.cache().getMissCount() > missesBefore;
        if (loaded) { newContexts++; startupMillis += ms; } else { reused++; }
        System.out.println("=== " + testContext.getTestClass().getSimpleName() + ": "
                + (loaded ? "NEW context, started in " + ms + " ms, " + ctx.getBeanDefinitionCount() + " beans"
                          : "context from the cache, " + ms + " ms"));
    }
}
