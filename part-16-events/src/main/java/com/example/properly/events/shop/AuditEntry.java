package com.example.properly.events.shop;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** One row per placed order, written by a listener. */
@Entity
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long orderId;

    protected AuditEntry() { }

    public AuditEntry(Long orderId) { this.orderId = orderId; }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
}
