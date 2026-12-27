package com.example.properly.paging;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;

/** Keeping Spring Data's Window API, but adding a redundant lower bound so PostgreSQL can seek instead of scan. */
class KeysetLowerBoundTest {

    static final LocalDateTime BEFORE_ALL = LocalDateTime.of(2000, 1, 1, 0, 0);

    OrderRepository orders = Db.context().getBean(OrderRepository.class);

    static List<Long> ids(Window<CustomerOrder> w) { return w.getContent().stream().map(CustomerOrder::getId).toList(); }

    /** The next window: the lower bound is the createdAt of the position we resume from. */
    Window<CustomerOrder> next(Window<CustomerOrder> previous) {
        KeysetScrollPosition position = (KeysetScrollPosition) previous.positionAt(previous.size() - 1);
        LocalDateTime from = (LocalDateTime) position.getKeys().get("createdAt");
        return orders.findFirst20ByStatusAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc("OPEN", from, position);
    }

    @Test
    void theLowerBoundAndItsSql() {
        Sql.STATEMENTS.clear();
        Window<CustomerOrder> first = orders.findFirst20ByStatusAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
                "OPEN", BEFORE_ALL, ScrollPosition.keyset());
        Window<CustomerOrder> second = next(first);
        System.out.println("=== bounded window 1: rows " + ids(first).getFirst() + ".." + ids(first).getLast() + ", hasNext = " + first.hasNext());
        System.out.println("=== bounded window 2: rows " + ids(second).getFirst() + ".." + ids(second).getLast());
        System.out.println("=== bounded SQL " + Sql.STATEMENTS.getLast());
        assertThat(ids(first).getFirst()).isEqualTo(5);
        assertThat(ids(second).getFirst()).isEqualTo(105);
    }
}
