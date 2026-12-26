package com.example.properly.versioning.halfway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Customers didn't change, and are still mapped to the fixed version "1.0". */
@RestController
public class CustomerController {

    public record Customer(long id, String name) { }

    @GetMapping(path = "/customers/{id}", version = "1.0")
    public Customer customer(@PathVariable long id) { return new Customer(id, "Ada"); }
}
