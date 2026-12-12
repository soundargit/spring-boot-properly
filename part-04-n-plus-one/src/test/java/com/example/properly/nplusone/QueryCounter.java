package com.example.properly.nplusone;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

/** Counts the SQL statements a block of code sends to the database. */
final class QueryCounter {

    private final Statistics stats;

    QueryCounter(EntityManagerFactory emf) {
        this.stats = emf.unwrap(SessionFactory.class).getStatistics();
    }

    long count(Runnable work) {
        stats.clear();
        work.run();
        return stats.getPrepareStatementCount();
    }

    void assertAtMost(long max, Runnable work) {
        long actual = count(work);
        if (actual > max) {
            throw new AssertionError("Expected at most " + max + " SQL statements, but " + actual
                    + " ran. Look for an N+1: a lazy association touched in a loop.");
        }
    }
}
