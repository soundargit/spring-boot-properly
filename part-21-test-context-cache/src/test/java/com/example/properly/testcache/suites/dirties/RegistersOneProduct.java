package com.example.properly.testcache.suites.dirties;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.testcache.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

/** Throws the context away after each class, so every class gets a fresh, empty database. */
@SpringBootTest
@DirtiesContext
abstract class RegistersOneProduct {
    @Autowired ProductService service;

    @Test
    void addsExactlyOneProduct() {
        service.add(getClass().getSimpleName());
        assertThat(service.count()).as("products in the database").isEqualTo(1);
    }
}
