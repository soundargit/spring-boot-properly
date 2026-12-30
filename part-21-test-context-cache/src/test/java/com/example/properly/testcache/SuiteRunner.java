package com.example.properly.testcache;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

import java.util.Comparator;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/** Runs every test class in one package, in this JVM only, and prints what the context cache did. */
public final class SuiteRunner {

    public static void main(String[] args) {
        String pkg = args[0];
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request().selectors(selectPackage(pkg)).build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener summary = new SummaryGeneratingListener();
        long start = System.nanoTime();
        launcher.execute(request, summary);
        long ms = (System.nanoTime() - start) / 1_000_000;
        TestExecutionSummary s = summary.getSummary();
        s.getFailures().stream()
                .sorted(Comparator.comparing(f -> f.getTestIdentifier().getLegacyReportingName()))
                .forEach(f -> System.out.println("=== FAILED " + f.getTestIdentifier().getUniqueId().replaceAll(".*class:[\\w.]*\\.(\\w+)\\].*", "$1") + ": "
                        + f.getException().getMessage().replaceAll("\\s+", " ").trim()));
        System.gc();
        Runtime rt = Runtime.getRuntime();
        long pools = Thread.getAllStackTraces().keySet().stream().map(Thread::getName)
                .filter(n -> n.startsWith("HikariPool-")).map(n -> n.replaceAll("(HikariPool-\\d+).*", "$1")).distinct().count();
        System.out.println("=== suite " + pkg.substring(pkg.lastIndexOf('.') + 1) + ": " + s.getTestsFoundCount() + " tests, "
                + s.getTestsFailedCount() + " failed; " + ContextLoadReporter.newContexts + " context(s) started ("
                + ContextLoadReporter.startupMillis + " ms starting them), " + ContextLoadReporter.reused
                + " test class(es) reused one; " + ms + " ms in all");
        System.out.println("=== suite " + pkg.substring(pkg.lastIndexOf('.') + 1) + " at the end: " + CacheStats.cache().size()
                + " context(s) still in the cache, " + pools + " connection pool(s) open, "
                + Thread.getAllStackTraces().size() + " live threads, " + (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024) + " MB of heap in use after GC");
        System.exit(0);
    }
}
