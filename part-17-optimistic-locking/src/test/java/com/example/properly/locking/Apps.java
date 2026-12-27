package com.example.properly.locking;

import com.example.properly.locking.common.Journal;
import com.example.properly.locking.common.Sql;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;

final class Apps {

    private Apps() { }

    static ConfigurableApplicationContext start(Class<?> app, String db, boolean web) {
        Sql.STATEMENTS.clear();
        return new SpringApplicationBuilder(app).web(web ? WebApplicationType.SERVLET : WebApplicationType.NONE)
                .properties("spring.datasource.url=jdbc:h2:mem:" + db + ";DB_CLOSE_DELAY=-1",
                        "spring.jpa.hibernate.ddl-auto=create-drop",
                        "spring.jpa.open-in-view=false",
                        "server.port=0",
                        "spring.jpa.properties.hibernate.session_factory.statement_inspector=" + Sql.class.getName())
                .run();
    }

    /** 10 kettles at £49.99 */
    static void seed(ConfigurableApplicationContext ctx, boolean versioned) {
        JdbcClient jdbc = ctx.getBean(JdbcClient.class);
        jdbc.sql(versioned
                ? "insert into product (id, name, price_pence, stock, version) values (1, 'Kettle', 4999, 10, 0)"
                : "insert into product (id, name, price_pence, stock) values (1, 'Kettle', 4999, 10)").update();
    }

    static int stock(ConfigurableApplicationContext ctx) {
        return ctx.getBean(JdbcClient.class).sql("select stock from product where id = 1").query(Integer.class).single();
    }

    static void printJournal(ConfigurableApplicationContext ctx) {
        ctx.getBean(Journal.class).lines().forEach(l -> System.out.println("=== " + l));
    }

    static void printUpdates() {
        Sql.STATEMENTS.stream().filter(s -> s.contains("update product"))
                .forEach(s -> System.out.println("=== SQL " + s));
    }

    static Thread buyer(String name, Runnable r) {
        Thread t = new Thread(r, name);
        t.start();
        return t;
    }
}
