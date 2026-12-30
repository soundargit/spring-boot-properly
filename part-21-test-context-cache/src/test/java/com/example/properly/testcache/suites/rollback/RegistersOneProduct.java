package com.example.properly.testcache.suites.rollback;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.testcache.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Shares one context; each test runs in a transaction that is rolled back at the end. */
@SpringBootTest
@Transactional
abstract class RegistersOneProduct {
    @Autowired ProductService service;

    @Test
    void addsExactlyOneProduct() {
        service.add(getClass().getSimpleName());
        assertThat(service.count()).as("products in the database").isEqualTo(1);
    }
}
