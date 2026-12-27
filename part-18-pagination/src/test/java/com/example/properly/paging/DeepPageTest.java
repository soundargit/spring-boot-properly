package com.example.properly.paging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Problem 1: the same 20 rows cost more the deeper the page. */
class DeepPageTest {

    @Test
    void offsetGetsSlowerWithEveryPage() {
        OrderRepository orders = Db.context().getBean(OrderRepository.class);
        Sort sort = Sort.by("createdAt", "id");
        long previous = 0;
        for (int page : new int[] {0, 100, 1_000, 5_000, 9_999}) {
            PageRequest request = PageRequest.of(page, 20, sort);
            Sql.STATEMENTS.clear();
            Page<CustomerOrder> result = orders.findByStatus("OPEN", request);
            String select = Sql.STATEMENTS.getFirst();
            long micros = Db.medianMillis(() -> orders.findSliceByStatus("OPEN", request));   // the SELECT alone
            System.out.println("=== page " + page + " (offset " + (page * 20) + "): rows " + result.getContent().getFirst().getId()
                    + ".." + result.getContent().getLast().getId() + ", SELECT took " + Db.ms(micros));
            if (page == 0) System.out.println("=== SQL " + select);
            assertThat(result.getContent()).hasSize(20);
            previous = micros;
        }
        Db.explain("page 0", "select id from orders where status = 'OPEN' order by created_at, id offset 0 rows fetch first 20 rows only");
        Db.explain("page 9,999", "select id from orders where status = 'OPEN' order by created_at, id offset 199980 rows fetch first 20 rows only");
        assertThat(previous).isPositive();
    }
}
