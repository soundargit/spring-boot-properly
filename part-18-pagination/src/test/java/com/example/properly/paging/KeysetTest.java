package com.example.properly.paging;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.hibernate.Session;
import org.hibernate.query.KeyedPage;
import org.hibernate.query.KeyedResultList;
import org.hibernate.query.Order;
import org.hibernate.query.Page;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.jdbc.core.simple.JdbcClient;

/** The fix for Problem 1: keyset scrolling, four ways, at different depths. */
class KeysetTest {

    static final LocalDateTime BEFORE_ALL = LocalDateTime.of(2000, 1, 1, 0, 0);

    OrderRepository orders = Db.context().getBean(OrderRepository.class);
    JdbcClient jdbc = Db.context().getBean(JdbcClient.class);
    EntityManagerFactory emf = Db.context().getBean(EntityManagerFactory.class);

    /** The last row a reader has seen after `page` pages of 20 open orders. */
    Map<String, Object> lastRowBefore(int page) {
        return jdbc.sql("select created_at, id from orders where status = 'OPEN' order by created_at, id offset ? limit 1")
                .param(page * 20 - 1).query().singleRow();
    }

    static List<Long> ids(List<CustomerOrder> rows) { return rows.stream().map(CustomerOrder::getId).toList(); }

    static String range(List<Long> ids) { return ids.getFirst() + ".." + ids.getLast(); }

    /** Hibernate's own keyset API: a page keyed by createdAt, then id. */
    static KeyedPage<CustomerOrder> keyedPage() {
        return Page.first(20).keyedBy(List.of(Order.asc(CustomerOrder.class, "createdAt"), Order.asc(CustomerOrder.class, "id")));
    }

    static KeyedResultList<CustomerOrder> keyed(Session session, KeyedPage<CustomerOrder> page) {
        return session.createSelectionQuery("from CustomerOrder where status = :status", CustomerOrder.class)
                .setParameter("status", "OPEN").getKeyedResultList(page);
    }

    @Test
    void theWindowApiAndItsSql() {
        Sql.STATEMENTS.clear();
        Window<CustomerOrder> first = orders.findFirst20ByStatusOrderByCreatedAtAscIdAsc("OPEN", ScrollPosition.keyset());
        Window<CustomerOrder> second = orders.findFirst20ByStatusOrderByCreatedAtAscIdAsc("OPEN", first.positionAt(first.size() - 1));
        System.out.println("=== window 1: rows " + first.getContent().getFirst().getId() + ".." + first.getContent().getLast().getId()
                + ", hasNext = " + first.hasNext());
        System.out.println("=== window 2: rows " + second.getContent().getFirst().getId() + ".." + second.getContent().getLast().getId());
        System.out.println("=== SQL " + Sql.STATEMENTS.getLast());
        assertThat(second.getContent().getFirst().getId()).isEqualTo(105);
    }

    @Test
    void theRowValueQueryAndItsSql() {
        Sql.STATEMENTS.clear();
        List<CustomerOrder> first = orders.findNextAfter("OPEN", BEFORE_ALL, 0, Limit.of(20));
        CustomerOrder last = first.getLast();
        List<CustomerOrder> second = orders.findNextAfter("OPEN", last.getCreatedAt(), last.getId(), Limit.of(20));
        System.out.println("=== row value page 1: rows " + range(ids(first)) + ", last row: createdAt " + last.getCreatedAt() + ", id " + last.getId());
        System.out.println("=== row value page 2: rows " + range(ids(second)));
        System.out.println("=== row value SQL " + Sql.STATEMENTS.getLast());
        assertThat(second.getFirst().getId()).isEqualTo(105);
    }

    @Test
    void hibernatesKeyedPageAndItsSql() {
        try (EntityManager em = emf.createEntityManager()) {
            Session session = em.unwrap(Session.class);
            KeyedResultList<CustomerOrder> first = keyed(session, keyedPage());
            Sql.STATEMENTS.clear();
            KeyedResultList<CustomerOrder> second = keyed(session, first.getNextPage());
            System.out.println("=== KeyedPage page 1: rows " + range(ids(first.getResultList())));
            System.out.println("=== KeyedPage page 2: rows " + range(ids(second.getResultList())));
            System.out.println("=== KeyedPage SQL " + Sql.STATEMENTS.getLast());
            assertThat(second.getResultList().getFirst().getId()).isEqualTo(105);
        }
    }

    @Test
    void costAtEachDepth() {
        Sort sort = Sort.by("createdAt", "id");
        try (EntityManager em = emf.createEntityManager()) {
            Session session = em.unwrap(Session.class);
            Map<String, Supplier<List<CustomerOrder>>> queries = new java.util.LinkedHashMap<>();
            for (int round = 0; round < 2; round++) {
                for (int page : round == 0 ? new int[] {500} : new int[] {1_000, 5_000, 9_999}) {
                    Map<String, Object> row = lastRowBefore(page);
                    LocalDateTime ts = ((java.sql.Timestamp) row.get("created_at")).toLocalDateTime();
                    long id = (Long) row.get("id");
                    ScrollPosition position = ScrollPosition.forward(Map.of("createdAt", ts, "id", id));
                    KeyedPage<CustomerOrder> kp = keyedPage().withKey(List.of(ts, id), KeyedPage.KeyInterpretation.KEY_OF_LAST_ON_PREVIOUS_PAGE);
                    queries.clear();
                    queries.put("OFFSET", () -> orders.findSliceByStatus("OPEN", PageRequest.of(page, 20, sort)).getContent());
                    queries.put("Window API", () -> orders.findFirst20ByStatusOrderByCreatedAtAscIdAsc("OPEN", position).getContent());
                    queries.put("Window API + lower bound", () -> orders.findFirst20ByStatusAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc("OPEN", ts, position).getContent());
                    queries.put("JPQL row value", () -> orders.findNextAfter("OPEN", ts, id, Limit.of(20)));
                    queries.put("Hibernate KeyedPage", () -> { em.clear(); return keyed(session, kp).getResultList(); });

                    List<Long> expected = ids(queries.get("OFFSET").get());
                    StringBuilder line = new StringBuilder("=== depth of page " + page + " (rows " + range(expected) + "):");
                    boolean same = true;
                    for (var q : queries.entrySet()) {
                        same &= ids(q.getValue().get()).equals(expected);
                        long t = Db.medianMillis(() -> q.getValue().get());
                        line.append(q.getKey().equals("OFFSET") ? " " : ", ").append(q.getKey()).append(" ").append(Db.ms(t));
                    }
                    if (round == 1) System.out.println(line.append(", same rows: ").append(same));
                    assertThat(same).isTrue();
                }
            }
        }
        Map<String, Object> mid = lastRowBefore(5_000);
        String ts = mid.get("created_at").toString();
        long id = (Long) mid.get("id");
        Db.explain("Window API, depth of page 5,000",
                "select id from orders where (status = 'OPEN') and (created_at > '" + ts + "' or created_at = '" + ts + "' and id > " + id
                        + ") order by created_at, id fetch first 21 rows only");
        Db.explain("Window API + lower bound, depth of page 5,000",
                "select id from orders where (status = 'OPEN' and created_at >= '" + ts + "') and (created_at > '" + ts
                        + "' or created_at = '" + ts + "' and id > " + id + ") order by created_at, id fetch first 21 rows only");
        Db.explain("JPQL row value, depth of page 5,000",
                "select id from orders where status = 'OPEN' and (created_at, id) > ('" + ts + "', " + id
                        + ") order by created_at, id fetch first 20 rows only");
    }
}
