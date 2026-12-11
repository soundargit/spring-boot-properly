package com.example.migration;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/** Boot 4 moved auto-configuration classes to per-technology packages. */
class AutoConfigurationExcludeTest {

    @Test
    void theClassMoved() {
        assertThat(isPresent("org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration")).isFalse();
        assertThat(isPresent("org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration")).isTrue();
    }

    @Nested
    @SpringBootTest(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration")
    class Boot3NameIsIgnored {
        @Autowired ApplicationContext context;

        @Test
        void dataSourceIsStillConfigured() {
            assertThat(context.getBeanNamesForType(DataSource.class)).isNotEmpty();
        }
    }

    @Nested
    @SpringBootTest(properties = "spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration")
    class Boot4NameWorks {
        @Autowired ApplicationContext context;

        @Test
        void dataSourceIsGone() {
            assertThat(context.getBeanNamesForType(DataSource.class)).isEmpty();
        }
    }

    private static boolean isPresent(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
