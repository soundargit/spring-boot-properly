package com.example.properly.openinview;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "eager_order_lines")
public class EagerOrderLine {

    @Id @GeneratedValue
    private Long id;
    private String product;

    protected EagerOrderLine() { }

    EagerOrderLine(String product) {
        this.product = product;
    }

    public String getProduct() { return product; }
}
