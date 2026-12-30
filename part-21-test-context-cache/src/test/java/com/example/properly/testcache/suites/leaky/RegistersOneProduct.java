package com.example.properly.testcache.suites.leaky;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.testcache.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Shares one context, and so one database, with no clean-up. */
@SpringBootTest
abstract class RegistersOneProduct {
    @Autowired ProductService service;

    @Test
    void addsExactlyOneProduct() {
        service.add(getClass().getSimpleName());
        assertThat(service.count()).as("products in the database").isEqualTo(1);
    }
}
