package com.example.properly.events;

import com.example.properly.events.shop.Journal;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Starts one scenario application on a fresh in-memory database. */
final class Scenario {

    private Scenario() { }

    static ConfigurableApplicationContext start(Class<?> app, String database, String... properties) {
        String[] all = new String[properties.length + 2];
        all[0] = "spring.datasource.url=jdbc:h2:mem:" + database + ";DB_CLOSE_DELAY=-1";
        all[1] = "spring.jpa.hibernate.ddl-auto=update";
        System.arraycopy(properties, 0, all, 2, properties.length);
        return new SpringApplicationBuilder(app).web(WebApplicationType.NONE).properties(all).run();
    }

    /** Starts an application on the given database URL (used to restart on a file database). */
    static ConfigurableApplicationContext startOn(Class<?> app, String url, String... properties) {
        String[] all = new String[properties.length + 2];
        all[0] = "spring.datasource.url=" + url;
        all[1] = "spring.jpa.hibernate.ddl-auto=update";
        System.arraycopy(properties, 0, all, 2, properties.length);
        return new SpringApplicationBuilder(app).web(WebApplicationType.NONE).properties(all).run();
    }

    static long count(ConfigurableApplicationContext ctx, String table) {
        return ctx.getBean(JdbcClient.class).sql("select count(*) from " + table).query(Long.class).single();
    }

    static void printJournal(ConfigurableApplicationContext ctx) {
        ctx.getBean(Journal.class).lines().forEach(l -> System.out.println("=== " + l));
    }
}
