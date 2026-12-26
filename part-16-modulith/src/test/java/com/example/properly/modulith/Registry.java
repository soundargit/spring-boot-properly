package com.example.properly.modulith;

import java.util.List;
import java.util.Map;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;

final class Registry {

    private Registry() { }

    static ConfigurableApplicationContext start(Class<?> app, String url, String... properties) {
        String[] all = new String[properties.length + 2];
        all[0] = "spring.datasource.url=" + url;
        all[1] = "spring.jpa.hibernate.ddl-auto=update";
        System.arraycopy(properties, 0, all, 2, properties.length);
        return new SpringApplicationBuilder(app).web(WebApplicationType.NONE).properties(all).run();
    }

    static long count(ConfigurableApplicationContext ctx, String table) {
        return ctx.getBean(JdbcClient.class).sql("select count(*) from " + table).query(Long.class).single();
    }

    /** Prints every row of the event publication table, without the serialized event. */
    static void print(ConfigurableApplicationContext ctx, String label) {
        List<Map<String, Object>> rows = ctx.getBean(JdbcClient.class)
                .sql("select * from event_publication order by publication_date").query().listOfRows();
        System.out.println("=== " + label + ": event_publication has " + rows.size() + " row(s)");
        for (Map<String, Object> row : rows) {
            StringBuilder b = new StringBuilder("===   ");
            row.forEach((k, v) -> {
                if (!k.equalsIgnoreCase("SERIALIZED_EVENT") && !k.equalsIgnoreCase("ID")) {
                    String s = String.valueOf(v);
                    if (k.equalsIgnoreCase("LISTENER_ID")) s = s.replaceAll(".*\\.(\\w+\\.\\w+)\\(.*", "$1(...)");
                    if (k.equalsIgnoreCase("EVENT_TYPE")) s = s.replaceAll(".*\\.", "");
                    b.append(k.toLowerCase()).append('=').append(s).append("  ");
                }
            });
            System.out.println(b.toString().stripTrailing());
        }
    }

    static void await(java.util.function.BooleanSupplier done, long maxMillis) throws InterruptedException {
        long end = System.currentTimeMillis() + maxMillis;
        while (!done.getAsBoolean() && System.currentTimeMillis() < end) Thread.sleep(20);
    }
}
