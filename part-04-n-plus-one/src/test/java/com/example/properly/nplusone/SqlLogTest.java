package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "logging.level.org.hibernate.SQL=debug")
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class SqlLogTest extends JpaTestSupport {

    @Test
    void whatAnNPlusOneLooksLikeInTheLog(CapturedOutput output) {
        seedAuthors(3, 2);
        int before = output.getOut().length();

        authors.findAll().forEach(a -> a.getBooks().size());

        String log = output.getOut().substring(before);
        System.out.println("=== N+1 LOG START ===\n" + log + "=== N+1 LOG END ===");
        assertThat(log.lines().filter(l -> l.contains("from book")).count()).isEqualTo(3);
    }

    @Test
    void entityGraphPagingLimitsInASubquery(CapturedOutput output) {
        assertPagedInTheDatabase(output, p -> authors.findPageWithBooksBy(p));
    }

    @Test
    void joinFetchPagingLimitsInASubquery(CapturedOutput output) {
        assertPagedInTheDatabase(output, p -> authors.findPageJoinFetch(p));
    }

    private void assertPagedInTheDatabase(CapturedOutput output, Function<Pageable, Page<Author>> query) {
        seedAuthors(10, 3);
        int before = output.getOut().length();

        Page<Author> first = query.apply(PageRequest.of(0, 5, Sort.by("name")));
        Page<Author> second = query.apply(PageRequest.of(1, 5, Sort.by("name")));

        String log = output.getOut().substring(before);
        System.out.println("=== FETCH PAGE LOG ===\n" + log + "=== FETCH PAGE LOG END ===");

        // Right authors on each page, each with all of its books: nothing truncated.
        assertThat(first.getContent()).extracting(Author::getName)
                .containsExactly("Author 0", "Author 1", "Author 2", "Author 3", "Author 4");
        assertThat(second.getContent()).extracting(Author::getName)
                .containsExactly("Author 5", "Author 6", "Author 7", "Author 8", "Author 9");
        assertThat(first.getContent()).allSatisfy(a -> assertThat(a.getBooks()).hasSize(3));
        assertThat(first.getTotalElements()).isEqualTo(10);

        // The limit is applied to authors in a subquery, not to joined rows and not in memory.
        assertThat(log).doesNotContain("HHH90003004");
        String fetchSelect = log.lines().filter(l -> l.contains("join book")).findFirst().orElseThrow();
        assertThat(fetchSelect).contains("from (select").contains("fetch first");
    }
}
