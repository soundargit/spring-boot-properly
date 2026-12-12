package com.example.properly.nplusone;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
    void aPlainPageQueryLimitsInTheDatabase(CapturedOutput output) {
        seedAuthors(10, 3);
        int before = output.getOut().length();

        Page<Author> page = authors.findAll(PageRequest.of(0, 5));

        String log = output.getOut().substring(before).toLowerCase();
        System.out.println("=== PLAIN PAGE LOG ===\n" + log);
        assertThat(page.getContent()).hasSize(5);
        assertThat(log).containsAnyOf("fetch first", "limit", "offset");
    }

    @Test
    void pagingAFetchedCollectionLoadsEverythingAndPagesInMemory(CapturedOutput output) {
        seedAuthors(10, 3);
        int before = output.getOut().length();

        Page<Author> page = authors.findPageWithBooksBy(PageRequest.of(0, 5));

        String log = output.getOut().substring(before);
        System.out.println("=== FETCH PAGE LOG ===\n" + log);
        assertThat(page.getContent()).hasSize(5);
        assertThat(log).contains("HHH90003004");
        String selects = log.toLowerCase().lines().filter(l -> l.contains("join book")).reduce("", String::concat);
        assertThat(selects).doesNotContain("fetch first").doesNotContain("limit").doesNotContain("offset");
    }
}
