package com.example.properly.paging;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** 1,000 orders loaded by one batch import: they all have the same created_at. */
@Entity
public class ImportedOrder {

    @Id
    private Long id;
    private LocalDateTime createdAt;

    protected ImportedOrder() { }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
