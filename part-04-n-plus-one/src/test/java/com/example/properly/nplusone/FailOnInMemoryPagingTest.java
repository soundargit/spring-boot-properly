package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

// Turn the warning into an error, so in-memory paging can't reach production.
@SpringBootTest(properties =
        "spring.jpa.properties.hibernate.query.fail_on_pagination_over_collection_fetch=true")
@Transactional
class FailOnInMemoryPagingTest extends JpaTestSupport {

    @Test
    void inMemoryPagingBecomesAnError() {
        seedAuthors(10, 3);

        assertThatThrownBy(() -> authors.findPageWithBooksBy(PageRequest.of(0, 5)))
                .satisfies(e -> System.out.println("=== FAIL-FAST EXCEPTION === " + e))
                .hasStackTraceContaining("collection fetch");
    }
}
