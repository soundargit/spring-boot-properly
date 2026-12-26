package com.example.properly.modulith;

import com.example.properly.modulith.app.ModulithApplication;
import com.example.properly.modulith.shop.Journal;
import com.example.properly.modulith.shop.OrderService;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** Runs in its own JVM so the test can kill it with SIGKILL. */
public final class CrashMain {

    public static void main(String[] args) throws Exception {
        var ctx = new SpringApplicationBuilder(ModulithApplication.class).web(WebApplicationType.NONE)
                .properties("spring.datasource.url=" + args[0], "spring.jpa.hibernate.ddl-auto=update",
                            "invoice.delay-ms=2000", "spring.main.banner-mode=off", "logging.level.root=warn")
                .run();
        Journal journal = ctx.getBean(Journal.class);
        Long id = ctx.getBean(OrderService.class).place("KETTLE", 2);
        journal.add("main: place() returned " + id + ", order committed");
        int printed = 0;
        while (true) {
            var lines = journal.lines();
            while (printed < lines.size()) System.out.println("JOURNAL " + lines.get(printed++));
            System.out.flush();
            Thread.sleep(20);
        }
    }
}
