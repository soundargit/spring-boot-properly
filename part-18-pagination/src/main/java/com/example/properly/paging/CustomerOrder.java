package com.example.properly.paging;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** One of 1,000,000 orders. 20% are OPEN, the rest SHIPPED. */
@Entity
@Table(name = "orders")
public class CustomerOrder {

    @Id
    private Long id;
    private LocalDateTime createdAt;
    private String status;
    private String customer;
    private long totalPence;

    protected CustomerOrder() { }

    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
    public String getCustomer() { return customer; }
    public long getTotalPence() { return totalPence; }
}
