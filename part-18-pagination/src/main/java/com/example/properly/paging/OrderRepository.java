package com.example.properly.paging;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Window;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    /** A page of open orders, plus the total count (two queries). */
    Page<CustomerOrder> findByStatus(String status, Pageable pageable);

    /** The same page without the count: it fetches one extra row to know whether there's a next page. */
    Slice<CustomerOrder> findSliceByStatus(String status, Pageable pageable);

    /** Keyset scrolling: the next 20 open orders after a position. */
    Window<CustomerOrder> findFirst20ByStatusOrderByCreatedAtAscIdAsc(String status, ScrollPosition position);

    /**
     * The same keyset scrolling, plus a lower bound on the first sort column. The bound is redundant (the keyset
     * condition already implies it), but it gives PostgreSQL a place to start the index scan. Pass the position's
     * createdAt, or any time before the first row for the first window.
     */
    Window<CustomerOrder> findFirst20ByStatusAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
            String status, LocalDateTime from, ScrollPosition position);

    /**
     * Keyset by hand, in JPQL: a row-value comparison. Hibernate sends it to PostgreSQL as
     * (created_at, id) > (?, ?), which PostgreSQL answers straight from the index.
     */
    @Query("""
            select o from CustomerOrder o
            where o.status = :status and (o.createdAt, o.id) > (:createdAt, :id)
            order by o.createdAt, o.id""")
    List<CustomerOrder> findNextAfter(String status, LocalDateTime createdAt, long id, Limit limit);
}
