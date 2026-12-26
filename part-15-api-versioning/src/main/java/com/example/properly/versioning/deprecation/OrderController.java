package com.example.properly.versioning.deprecation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Version 1.0 keeps the old shape; version 2.0 has the new one. */
@RestController
public class OrderController {

    public record OrderV1(long id, long total) { }                      // total in pence
    public record Money(String amount, String currency) { }
    public record OrderV2(long id, Money total) { }

    @GetMapping(path = "/orders/{id}", version = "1.0")
    public OrderV1 orderV1(@PathVariable long id) {
        return new OrderV1(id, 4999);
    }

    @GetMapping(path = "/orders/{id}", version = "2.0")
    public OrderV2 orderV2(@PathVariable long id) {
        return new OrderV2(id, new Money("49.99", "GBP"));
    }
}
