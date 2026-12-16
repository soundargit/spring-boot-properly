package com.example.properly.openinview;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id @GeneratedValue
    private Long id;
    private String product;
    private int quantity;

    protected OrderLine() { }

    OrderLine(String product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public String getProduct() { return product; }
    public int getQuantity() { return quantity; }
}
