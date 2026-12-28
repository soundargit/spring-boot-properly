package com.example.properly.security;

import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final OrderService orders;

    OrderController(OrderService orders) {
        this.orders = orders;
    }

    @GetMapping("/api/me")
    Map<String, String> me(Principal principal) {
        return Map.of("name", principal.getName());
    }

    @GetMapping("/api/orders/{id}")
    ResponseEntity<CustomerOrder> order(@PathVariable long id) {
        return ResponseEntity.of(orders.find(id));
    }

    @GetMapping("/api/checked/orders/{id}")
    ResponseEntity<CustomerOrder> checkedOrder(@PathVariable long id) {
        return ResponseEntity.of(orders.findChecked(id));
    }

    @GetMapping("/api/my/orders/{id}")
    ResponseEntity<CustomerOrder> myOrder(@PathVariable long id, Principal principal) {
        return ResponseEntity.of(orders.findOwned(id, principal.getName()));
    }

    record NewOrder(long totalPence) {}

    @PostMapping("/api/orders")
    ResponseEntity<CustomerOrder> create(@RequestBody NewOrder body, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orders.create(principal.getName(), body.totalPence()));
    }

    @GetMapping("/api/admin/stats")
    Map<String, Integer> stats() {
        return Map.of("orders", orders.count());
    }
}
