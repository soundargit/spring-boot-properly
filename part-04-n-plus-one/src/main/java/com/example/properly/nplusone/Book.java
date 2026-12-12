package com.example.properly.nplusone;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Book {

    @Id @GeneratedValue
    private Long id;

    private String title;

    // @ManyToOne is EAGER by default. That does not mean "joined": after a query,
    // Hibernate loads each missing author with its own SELECT.
    @ManyToOne
    private Author author;

    @ManyToOne(fetch = FetchType.LAZY)
    private Publisher publisher;

    protected Book() { }

    public Book(String title, Author author, Publisher publisher) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Author getAuthor() { return author; }
    public Publisher getPublisher() { return publisher; }
}
