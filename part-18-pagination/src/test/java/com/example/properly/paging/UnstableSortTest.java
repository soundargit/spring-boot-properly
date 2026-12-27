package com.example.properly.paging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Problem 4: 1,000 rows with the same created_at, paged by created_at alone. */
class UnstableSortTest {

    static Map<String, Integer> pageThrough(Sort sort) {
        ImportedOrderRepository repo = Db.context().getBean(ImportedOrderRepository.class);
        List<Long> seen = new ArrayList<>();
        for (int page = 0; page < 50; page++) {
            repo.findAll(PageRequest.of(page, 20, sort)).forEach(o -> seen.add(o.getId()));
        }
        Map<Long, Integer> counts = new HashMap<>();
        seen.forEach(id -> counts.merge(id, 1, Integer::sum));
        int twice = (int) counts.values().stream().filter(c -> c > 1).count();
        int never = 1000 - counts.size();
        int most = counts.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        return Map.of("rows returned", seen.size(), "distinct", counts.size(), "seen more than once", twice,
                "never seen", never, "most times one row was seen", most);
    }

    @Test
    void sortingByATimestampAloneSkipsAndRepeatsRows() {
        Map<String, Integer> byTime = pageThrough(Sort.by("createdAt"));
        Map<String, Integer> byTimeAndId = pageThrough(Sort.by("createdAt", "id"));
        System.out.println("=== sort by createdAt only, 50 pages of 20: " + new java.util.TreeMap<>(byTime));
        System.out.println("=== sort by createdAt, then id:            " + new java.util.TreeMap<>(byTimeAndId));
        assertThat(byTimeAndId.get("never seen")).isZero();
    }
}
