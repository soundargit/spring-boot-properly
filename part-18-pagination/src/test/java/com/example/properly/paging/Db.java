package com.example.properly.paging;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * The PostgreSQL the tests use: PART18_JDBC_URL if set (a local server),
 * otherwise a postgres:16 container started once for all tests (needs Docker).
 */
final class Db {

    private static ConfigurableApplicationContext context;

    private Db() { }

    static synchronized ConfigurableApplicationContext context() {
        if (context != null) return context;
        String url = System.getenv("PART18_JDBC_URL");
        String user = System.getenv().getOrDefault("PART18_JDBC_USER", "postgres");
        String password = System.getenv().getOrDefault("PART18_JDBC_PASSWORD", "");
        if (url == null) {
            PostgreSQLContainer pg = new PostgreSQLContainer("postgres:16");
            pg.start();
            url = pg.getJdbcUrl(); user = pg.getUsername(); password = pg.getPassword();
        }
        context = new SpringApplicationBuilder(PagingApplication.class).web(WebApplicationType.NONE)
                .properties("spring.datasource.url=" + url, "spring.datasource.username=" + user,
                        "spring.datasource.password=" + password,
                        "spring.jpa.hibernate.ddl-auto=none", "spring.jpa.open-in-view=false",
                        "spring.jpa.properties.hibernate.session_factory.statement_inspector=" + Sql.class.getName())
                .run();
        seed(context.getBean(JdbcClient.class));
        return context;
    }

    /** 1,000,000 orders, one every 30 seconds from 1 January 2026; every fifth one is OPEN. */
    private static void seed(JdbcClient jdbc) {
        jdbc.sql("""
                create table if not exists orders (
                    id bigint primary key, created_at timestamp not null, status varchar(10) not null,
                    customer varchar(40) not null, total_pence bigint not null)""").update();
        long rows = jdbc.sql("select count(*) from orders").query(Long.class).single();
        if (rows != 1_000_000) {
            jdbc.sql("truncate orders").update();
            jdbc.sql("""
                    insert into orders
                    select i, timestamp '2026-01-01' + i * interval '30 seconds',
                           case when i % 5 = 0 then 'OPEN' else 'SHIPPED' end,
                           'customer-' || (i % 9973), (i * 37) % 20000
                    from generate_series(1, 1000000) as i""").update();
        }
        jdbc.sql("create index if not exists orders_created_id on orders (created_at, id)").update();
        jdbc.sql("create index if not exists orders_status_created_id on orders (status, created_at, id)").update();
        jdbc.sql("vacuum analyze orders").update();               // what autovacuum would do

        jdbc.sql("create table if not exists feed_item (id bigint primary key, created_at timestamp not null)").update();
        jdbc.sql("create table if not exists imported_order (id bigint primary key, created_at timestamp not null)").update();
        jdbc.sql("truncate imported_order").update();
        jdbc.sql("""
                insert into imported_order
                select i, timestamp '2026-06-01 02:00:00' from generate_series(1, 1000) as i""").update();
        jdbc.sql("vacuum analyze imported_order").update();
    }

    static long medianMillis(Runnable query) {
        query.run();                                   // warm up: plan cache, pages in memory
        long[] times = new long[5];
        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            query.run();
            times[i] = (System.nanoTime() - start) / 1_000;
        }
        java.util.Arrays.sort(times);
        return times[2];                               // microseconds
    }

    static String ms(long micros) {
        return String.format("%.1f ms", micros / 1000.0);
    }

    static void explain(String label, String sql) {
        System.out.println("=== EXPLAIN " + label);
        context().getBean(JdbcClient.class).sql("explain (analyze, costs off, timing off, buffers off, summary off) " + sql)
                .query(String.class).list().forEach(line -> System.out.println("===   " + line));
    }
}
