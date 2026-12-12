package com.example.properly.nplusone;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

abstract class JpaTestSupport {

    @PersistenceContext EntityManager em;
    @Autowired EntityManagerFactory emf;
    @Autowired AuthorRepository authors;
    @Autowired BookRepository books;

    QueryCounter queries;

    @BeforeEach
    void counter() {
        queries = new QueryCounter(emf);
    }

    /** n authors with booksEach books each; the persistence context is cleared afterwards. */
    void seedAuthors(int n, int booksEach) {
        for (int i = 0; i < n; i++) {
            Author a = new Author("Author " + i);
            em.persist(a);
            for (int j = 0; j < booksEach; j++) {
                Publisher p = new Publisher("Publisher " + i + "-" + j);
                em.persist(p);
                em.persist(new Book("Book " + i + "-" + j, a, p));
            }
        }
        em.flush();
        em.clear();
    }

    /** n books spread over the given number of authors, each with its own publisher. */
    void seedBooks(int n, int distinctAuthors) {
        List<Author> list = new ArrayList<>();
        for (int i = 0; i < distinctAuthors; i++) {
            Author a = new Author("Author " + i);
            em.persist(a);
            list.add(a);
        }
        for (int i = 0; i < n; i++) {
            Publisher p = new Publisher("Publisher " + i);
            em.persist(p);
            em.persist(new Book("Book " + i, list.get(i % distinctAuthors), p));
        }
        em.flush();
        em.clear();
    }
}
