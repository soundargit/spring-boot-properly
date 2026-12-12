package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class NPlusOneTest extends JpaTestSupport {

    @ParameterizedTest(name = "{0} authors -> {0} + 1 queries")
    @ValueSource(ints = {1, 10, 100})
    void aLazyCollectionInALoopCostsOneQueryPerParent(int n) {
        seedAuthors(n, 3);

        long sql = queries.count(() -> authors.findAll().forEach(a -> a.getBooks().size()));

        // With the one author most test data has, that's 2 queries: nobody notices.
        assertThat(sql).isEqualTo(n + 1);
    }

    @Test
    void anEagerManyToOneFiresEvenIfYouNeverTouchIt() {
        seedBooks(10, 10);

        long sql = queries.count(() -> books.findAll());

        assertThat(sql).isEqualTo(11);
    }

    @Test
    void nIsDistinctParentsNotRows() {
        seedBooks(10, 1);   // ten books, all by the same author

        long sql = queries.count(() -> books.findAll());

        // The persistence context already holds the author after the first load.
        assertThat(sql).isEqualTo(2);
    }

    @Test
    void aLazyManyToOneMovesTheQueriesToWhereYouTouchIt() {
        seedBooks(10, 10);

        long sql = queries.count(() -> books.findAll().forEach(b -> b.getPublisher().getName()));

        // 1 for the books, 10 for the eager authors, 10 for the lazy publishers.
        assertThat(sql).isEqualTo(21);
    }
}
