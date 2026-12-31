package com.example.properly.probes;

import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShopController {
    private final JdbcClient jdbc;

    ShopController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/orders/{id}")
    Map<String, Object> order(@PathVariable long id) {
        return Map.of("id", id, "checkedAt", jdbc.sql("select current_timestamp").query(String.class).single());
    }

    /** A request that takes three seconds, such as a report or a slow downstream call. */
    @GetMapping("/slow")
    Map<String, String> slow() throws InterruptedException {
        Thread.sleep(3000);
        return Map.of("status", "done");
    }
}
