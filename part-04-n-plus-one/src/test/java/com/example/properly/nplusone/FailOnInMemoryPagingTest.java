package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

// The old safety switch: turn in-memory paging into an exception. On Hibernate 7.4 these
// queries no longer page in memory, so it has nothing to stop. Keep it on as a net.
@SpringBootTest(properties =
        "spring.jpa.properties.hibernate.query.fail_on_pagination_over_collection_fetch=true")
@Transactional
class FailOnInMemoryPagingTest extends JpaTestSupport {

    @Test
    void theSwitchStaysQuietBecauseNothingIsPagedInMemory() {
        seedAuthors(10, 3);

        assertThat(authors.findPageWithBooksBy(PageRequest.of(0, 5)).getContent()).hasSize(5);
        assertThat(authors.findPageJoinFetch(PageRequest.of(0, 5)).getContent()).hasSize(5);
    }
}
