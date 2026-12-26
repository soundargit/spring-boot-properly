package com.example.properly.modulith.shop;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String item;
    private int quantity;

    protected CustomerOrder() { }

    public CustomerOrder(String item, int quantity) { this.item = item; this.quantity = quantity; }

    public Long getId() { return id; }
    public String getItem() { return item; }
    public int getQuantity() { return quantity; }
}
