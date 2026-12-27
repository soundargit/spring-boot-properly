package com.example.properly.paging;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** A small news feed, newest first, that gets new items while someone is paging through it. */
@Entity
public class FeedItem {

    @Id
    private Long id;
    private LocalDateTime createdAt;

    protected FeedItem() { }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
