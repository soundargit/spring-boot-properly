package com.example.properly.versioning.unversioned;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** The order API after a "small" change: total used to be pence (4999); now it's an object. No version. */
@RestController
public class OrderController {

    public record Money(String amount, String currency) { }
    public record Order(long id, Money total) { }

    @GetMapping("/orders/{id}")
    public Order order(@PathVariable long id) {
        return new Order(id, new Money("49.99", "GBP"));
    }
}
