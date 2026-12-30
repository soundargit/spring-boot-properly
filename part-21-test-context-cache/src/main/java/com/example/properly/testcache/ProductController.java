package com.example.properly.testcache;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {
    private final ProductService service;

    ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/products/{id}/price")
    Map<String, Long> price(@PathVariable long id) {
        return Map.of("id", id, "pricePence", service.pricePence(id));
    }
}
