package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// The one test: pin the number of queries a use case is allowed to run.
@SpringBootTest
@Transactional
class QueryCountGuardTest extends JpaTestSupport {

    @Autowired AuthorService service;

    @BeforeEach
    void seed() {
        seedAuthors(10, 3);   // more than one parent, or the N+1 stays hidden
    }

    @Test
    void theGuardFailsTheBuildOnTheNaiveVersion() {
        assertThatThrownBy(() -> queries.assertAtMost(1, service::naiveSummaries))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("but 11 ran");
    }

    @Test
    void theGuardPassesOnTheFixedVersion() {
        queries.assertAtMost(1, service::summaries);
    }
}
