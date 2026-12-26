package com.example.properly.versioning.pathstyle;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** The version in the URL: /api/1.0/orders/7. Segment 1 (counting from 0) is the version. */
@RestController
public class OrderController {

    public record OrderV1(long id, long total) { }
    public record Money(String amount, String currency) { }
    public record OrderV2(long id, Money total) { }

    @GetMapping(path = "/api/{version}/orders/{id}", version = "1.0")
    public OrderV1 orderV1(@PathVariable long id) { return new OrderV1(id, 4999); }

    @GetMapping(path = "/api/{version}/orders/{id}", version = "2.0")
    public OrderV2 orderV2(@PathVariable long id) { return new OrderV2(id, new Money("49.99", "GBP")); }
}
