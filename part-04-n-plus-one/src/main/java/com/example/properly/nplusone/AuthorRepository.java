package com.example.properly.nplusone;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Fix 1: JOIN FETCH. Hibernate 6+ removes the duplicate parents itself; no DISTINCT needed.
    @Query("select a from Author a left join fetch a.books")
    List<Author> findAllWithBooksJoinFetch();

    // Fix 2: an entity graph on a derived query. Same SQL, no JPQL to maintain.
    @EntityGraph(attributePaths = "books")
    List<Author> findWithBooksBy();

    // Fix 4: ask for the shape you need. No entities, no lazy loading, one query.
    @Query("""
           select new com.example.properly.nplusone.AuthorSummary(a.name, count(b))
           from Author a left join a.books b
           group by a.id, a.name
           order by a.name""")
    List<AuthorSummary> summaries();

    // Paging plus a fetched collection. Before Hibernate 7.4 this loaded every row and
    // paged in memory (HHH90003004). Hibernate 7.4 pages the authors in a subquery instead.
    @EntityGraph(attributePaths = "books")
    Page<Author> findPageWithBooksBy(Pageable pageable);

    @Query(value = "select a from Author a left join fetch a.books",
           countQuery = "select count(a) from Author a")
    Page<Author> findPageJoinFetch(Pageable pageable);
}
