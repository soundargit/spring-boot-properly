package com.example.properly.versioning.baseline;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Customers didn't change: mapped to the baseline "1.0+", so 1.0 and every supported version above it. */
@RestController
public class CustomerController {

    public record Customer(long id, String name) { }

    @GetMapping(path = "/customers/{id}", version = "1.0+")
    public Customer customer(@PathVariable long id) { return new Customer(id, "Ada"); }
}
