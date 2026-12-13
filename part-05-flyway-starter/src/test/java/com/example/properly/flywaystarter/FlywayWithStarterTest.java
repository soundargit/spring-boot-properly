package com.example.properly.flywaystarter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

/** The same migration as part-05-auto-configuration, with spring-boot-starter-flyway added. */
@SpringBootTest
class FlywayWithStarterTest {

    @Autowired ApplicationContext ctx;
    @Autowired JdbcTemplate jdbc;

    @Test
    void theStarterBringsTheAutoConfigurationAndTheMigrationRuns() {
        List<String> all = ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader())
                .getCandidates();
        List<String> flyway = all.stream().filter(n -> n.toLowerCase().contains("flyway")).toList();
        System.out.println("=== FLYWAY AUTO-CONFIGURATIONS: " + flyway);

        assertThat(flyway).isNotEmpty();
        assertThat(ctx.getBeanNamesForType(Flyway.class)).hasSize(1);
        Integer tables = jdbc.queryForObject(
                "select count(*) from information_schema.tables where table_name = 'PAYMENT'", Integer.class);
        assertThat(tables).isEqualTo(1);   // V1__create_payment.sql ran
    }
}
