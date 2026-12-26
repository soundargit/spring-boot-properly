package com.example.properly.versioning.baseline;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Orders: 1.0, plus a new 1.1 that adds a status field. */
@RestController
public class OrderController {

    public record OrderV1(long id, long total) { }
    public record OrderV11(long id, long total, String status) { }

    @GetMapping(path = "/orders/{id}", version = "1.0")
    public OrderV1 orderV1(@PathVariable long id) { return new OrderV1(id, 4999); }

    @GetMapping(path = "/orders/{id}", version = "1.1")
    public OrderV11 orderV11(@PathVariable long id) { return new OrderV11(id, 4999, "PAID"); }
}
