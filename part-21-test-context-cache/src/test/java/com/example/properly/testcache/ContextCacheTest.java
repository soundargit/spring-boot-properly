package com.example.properly.testcache;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Each suite runs in a fresh JVM (Suites.run), so every count below starts from an empty context cache. */
class ContextCacheTest {

    @Test
    void differentMocksMeanDifferentContexts() throws Exception {
        List<String> mocks = Suites.run("mocks");
        List<String> shared = Suites.run("shared");
        assertThat(Suites.contextsStarted(mocks)).isEqualTo(6);
        assertThat(Suites.contextsStarted(shared)).isEqualTo(1);
        assertThat(Suites.failed(mocks)).isZero();
        assertThat(Suites.failed(shared)).isZero();
    }

    @Test
    void dirtiesContextVersusRollback() throws Exception {
        List<String> dirties = Suites.run("dirties");
        List<String> leaky = Suites.run("leaky");
        List<String> rollback = Suites.run("rollback");
        assertThat(Suites.contextsStarted(dirties)).isEqualTo(6);
        assertThat(Suites.failed(dirties)).isZero();
        assertThat(Suites.contextsStarted(leaky)).isEqualTo(1);
        assertThat(Suites.failed(leaky)).isEqualTo(5);
        assertThat(Suites.contextsStarted(rollback)).isEqualTo(1);
        assertThat(Suites.failed(rollback)).isZero();
    }

    @Test
    void fullContextVersusSlices() throws Exception {
        List<String> full = Suites.run("full");
        List<String> web = Suites.run("web");
        List<String> jpa = Suites.run("jpa");
        assertThat(Suites.failed(full)).isZero();
        assertThat(Suites.failed(web)).isZero();
        assertThat(Suites.failed(jpa)).isZero();
    }
}
