package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Fix 3: batch fetching. No query changes at all: Hibernate loads the lazy collections
// of up to 16 parents per SELECT instead of one at a time.
@SpringBootTest(properties = "spring.jpa.properties.hibernate.default_batch_fetch_size=16")
@Transactional
class BatchFetchTest extends JpaTestSupport {

    @ParameterizedTest(name = "{0} authors -> {1} queries")
    @CsvSource({"1, 2", "10, 2", "100, 8"})
    void theSameLoopCostsOnePlusNOverBatchSize(int n, long expected) {
        seedAuthors(n, 3);

        long sql = queries.count(() -> authors.findAll().forEach(a -> a.getBooks().size()));

        assertThat(sql).isEqualTo(expected);
    }

    @Test
    void itBatchesEagerManyToOnesToo() {
        seedBooks(10, 10);

        long sql = queries.count(() -> books.findAll());

        assertThat(sql).isEqualTo(2);
    }
}
