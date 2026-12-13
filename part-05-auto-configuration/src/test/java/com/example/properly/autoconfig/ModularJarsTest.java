package com.example.properly.autoconfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.example.properly.autoconfig.app.AutoConfigApplication;
import com.example.properly.autoconfig.greeting.Greeter;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(classes = AutoConfigApplication.class)
class ModularJarsTest {

    @Autowired ApplicationContext ctx;
    @Autowired JdbcTemplate jdbc;

    @Test
    void autoConfigurationsComeFromImportsFilesNotComponentScanning() {
        List<String> all = ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader())
                .getCandidates();
        System.out.println("=== AUTO-CONFIGURATIONS ON THIS CLASSPATH: " + all.size());
        all.stream().filter(n -> n.contains("DataSource") || n.contains("example")).forEach(System.out::println);

        assertThat(all).contains("com.example.properly.autoconfig.greeting.GreetingAutoConfiguration");
        assertThat(ctx.getBeanNamesForType(Greeter.class)).hasSize(1);
    }

    @Test
    void flywayIsOnTheClasspathButNothingConfiguresIt() {
        assertThatCode(() -> Class.forName("org.flywaydb.core.Flyway")).doesNotThrowAnyException();

        List<String> all = ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader())
                .getCandidates();
        assertThat(all).noneMatch(n -> n.toLowerCase().contains("flyway"));

        Integer tables = jdbc.queryForObject(
                "select count(*) from information_schema.tables where table_name = 'PAYMENT'", Integer.class);
        assertThat(tables).isZero();   // V1__create_payment.sql never ran
    }
}
