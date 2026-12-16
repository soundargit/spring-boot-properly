package com.example.properly.openinview;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    /** The fix: load exactly what the view needs, in one query. */
    @Query("select o from CustomerOrder o left join fetch o.lines where o.id = :id")
    Optional<CustomerOrder> findWithLines(Long id);

    @Query("select distinct o from CustomerOrder o left join fetch o.lines order by o.id")
    List<CustomerOrder> findAllWithLines();
}
