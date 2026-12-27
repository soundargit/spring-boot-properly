package com.example.properly.paging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Problem 3: new rows arrive between page 1 and page 2. */
class MovingDataTest {

    JdbcClient jdbc = Db.context().getBean(JdbcClient.class);
    FeedRepository feed = Db.context().getBean(FeedRepository.class);

    @BeforeEach
    void thirtyItems() {
        jdbc.sql("truncate feed_item").update();
        jdbc.sql("insert into feed_item select i, timestamp '2026-12-01' + i * interval '1 minute' from generate_series(1, 30) i").update();
    }

    void fiveNewItems() {
        jdbc.sql("insert into feed_item select i, timestamp '2026-12-01' + i * interval '1 minute' from generate_series(31, 35) i").update();
    }

    @Test
    void offsetShowsSomeItemsTwice() {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        List<Long> page1 = feed.findAll(PageRequest.of(0, 10, newestFirst)).map(FeedItem::getId).getContent();
        fiveNewItems();
        List<Long> page2 = feed.findAll(PageRequest.of(1, 10, newestFirst)).map(FeedItem::getId).getContent();

        List<Long> twice = new ArrayList<>(page2);
        twice.retainAll(new HashSet<>(page1));
        System.out.println("=== OFFSET page 1: " + page1);
        System.out.println("=== (5 new items: 31..35)");
        System.out.println("=== OFFSET page 2: " + page2 + "  -> shown twice: " + twice);
        assertThat(twice).hasSize(5);
    }

    @Test
    void keysetContinuesAfterTheLastItemSeen() {
        Window<FeedItem> window1 = feed.findFirst10ByOrderByCreatedAtDescIdDesc(ScrollPosition.keyset());
        List<Long> page1 = window1.map(FeedItem::getId).getContent();
        fiveNewItems();
        Window<FeedItem> window2 = feed.findFirst10ByOrderByCreatedAtDescIdDesc(window1.positionAt(window1.size() - 1));
        List<Long> page2 = window2.map(FeedItem::getId).getContent();

        List<Long> twice = new ArrayList<>(page2);
        twice.retainAll(new HashSet<>(page1));
        System.out.println("=== keyset page 1: " + page1);
        System.out.println("=== (5 new items: 31..35)");
        System.out.println("=== keyset page 2: " + page2 + "  -> shown twice: " + twice);
        assertThat(twice).isEmpty();
    }
}
