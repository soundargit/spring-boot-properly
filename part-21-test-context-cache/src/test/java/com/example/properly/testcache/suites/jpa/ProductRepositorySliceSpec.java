package com.example.properly.testcache.suites.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.properly.testcache.Product;
import com.example.properly.testcache.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

/** A repository test as a JPA slice: entities, repositories and the database, nothing from the web layer. */
@DataJpaTest
class ProductRepositorySliceSpec {
    @Autowired ProductRepository products;

    @Test void savesAndCounts() { products.save(new Product("kettle")); assertThat(products.count()).isEqualTo(1); }
}
