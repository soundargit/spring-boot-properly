package com.example.properly.paging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;

/** Problem 2: every Page runs a count query you didn't ask for. */
class CountQueryTest {

    @Test
    void pageRunsTwoQueriesSliceRunsOne() {
        OrderRepository orders = Db.context().getBean(OrderRepository.class);
        PageRequest first = PageRequest.of(0, 20, Sort.by("createdAt", "id"));

        Sql.STATEMENTS.clear();
        Page<CustomerOrder> page = orders.findByStatus("OPEN", first);
        System.out.println("=== Page: " + Sql.STATEMENTS.size() + " queries, totalElements = " + page.getTotalElements()
                + ", totalPages = " + page.getTotalPages());
        Sql.STATEMENTS.forEach(s -> System.out.println("===   SQL " + s));

        Sql.STATEMENTS.clear();
        Slice<CustomerOrder> slice = orders.findSliceByStatus("OPEN", first);
        System.out.println("=== Slice: " + Sql.STATEMENTS.size() + " query, hasNext = " + slice.hasNext());
        Sql.STATEMENTS.forEach(s -> System.out.println("===   SQL " + s));

        long pageMicros = Db.medianMillis(() -> orders.findByStatus("OPEN", first));
        long sliceMicros = Db.medianMillis(() -> orders.findSliceByStatus("OPEN", first));
        System.out.println("=== first page of OPEN orders: Page " + Db.ms(pageMicros) + ", Slice " + Db.ms(sliceMicros));
        Db.explain("the count", "select count(id) from orders where status = 'OPEN'");

        assertThat(page.getTotalElements()).isEqualTo(200_000);
        assertThat(sliceMicros).isLessThan(pageMicros);
    }
}
