package com.example.properly.nplusone;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authors;

    public AuthorService(AuthorRepository authors) {
        this.authors = authors;
    }

    // Looks harmless. One query for the authors, then one per author for the books.
    public List<AuthorSummary> naiveSummaries() {
        return authors.findAll().stream()
                .map(a -> new AuthorSummary(a.getName(), (long) a.getBooks().size()))
                .toList();
    }

    public List<AuthorSummary> summaries() {
        return authors.summaries();
    }
}
