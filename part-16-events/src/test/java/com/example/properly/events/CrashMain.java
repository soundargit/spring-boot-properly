package com.example.properly.events;

import com.example.properly.events.scenarios.crash.CrashApplication;
import com.example.properly.events.shop.Journal;
import com.example.properly.events.shop.OrderService;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** Runs in its own JVM so the test can kill it with SIGKILL, like a pod that is OOM-killed. */
public final class CrashMain {

    public static void main(String[] args) throws Exception {
        var ctx = new SpringApplicationBuilder(CrashApplication.class).web(WebApplicationType.NONE)
                .properties("spring.datasource.url=" + args[0], "spring.jpa.hibernate.ddl-auto=update",
                            "spring.main.banner-mode=off", "logging.level.root=warn")
                .run();
        Journal journal = ctx.getBean(Journal.class);
        Long id = ctx.getBean(OrderService.class).place("KETTLE", 2);
        journal.add("main: place() returned " + id + ", order committed");
        int printed = 0;
        while (true) {                                    // print the journal as it grows, until killed
            var lines = journal.lines();
            while (printed < lines.size()) System.out.println("JOURNAL " + lines.get(printed++));
            System.out.flush();
            Thread.sleep(20);
        }
    }
}
