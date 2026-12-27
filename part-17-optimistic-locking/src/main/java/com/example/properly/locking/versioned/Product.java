package com.example.properly.locking.versioned;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class Product {

    @Id
    private Long id;
    private String name;
    private long pricePence;
    private int stock;

    @Version
    private Long version;

    protected Product() { }

    public Product(Long id, String name, long pricePence, int stock) {
        this.id = id; this.name = name; this.pricePence = pricePence; this.stock = stock;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public long getPricePence() { return pricePence; }
    public int getStock() { return stock; }
    public Long getVersion() { return version; }

    public void setName(String name) { this.name = name; }
    public void setPricePence(long pricePence) { this.pricePence = pricePence; }
    public void setStock(int stock) { this.stock = stock; }
}
