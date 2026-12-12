package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class FixesTest extends JpaTestSupport {

    @BeforeEach
    void seed() {
        seedAuthors(10, 3);
    }

    @Test
    void joinFetchIsOneQueryAndReturnsNoDuplicates() {
        List<Author> result = new ArrayList<>();

        long sql = queries.count(() -> {
            result.addAll(authors.findAllWithBooksJoinFetch());
            result.forEach(a -> a.getBooks().size());
        });

        assertThat(sql).isEqualTo(1);
        assertThat(result).hasSize(10);   // 30 joined rows, 10 authors back
        assertThat(result).allSatisfy(a -> assertThat(a.getBooks()).hasSize(3));
    }

    @Test
    void anEntityGraphIsOneQuery() {
        List<Author> result = new ArrayList<>();

        long sql = queries.count(() -> {
            result.addAll(authors.findWithBooksBy());
            result.forEach(a -> a.getBooks().size());
        });

        assertThat(sql).isEqualTo(1);
        assertThat(result).hasSize(10);
    }

    @Test
    void aDtoProjectionIsOneQuery() {
        List<AuthorSummary> result = new ArrayList<>();

        long sql = queries.count(() -> result.addAll(authors.summaries()));

        assertThat(sql).isEqualTo(1);
        assertThat(result).hasSize(10).allSatisfy(s -> assertThat(s.books()).isEqualTo(3L));
    }

    @Test
    void anEntityGraphFixesManyToOnesToo() {
        long sql = queries.count(() -> books.findWithAuthorAndPublisherBy()
                .forEach(b -> b.getPublisher().getName()));

        assertThat(sql).isEqualTo(1);
    }
}
