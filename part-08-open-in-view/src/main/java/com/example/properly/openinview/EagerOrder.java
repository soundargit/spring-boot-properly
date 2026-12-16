package com.example.properly.openinview;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** The same order with the popular "fix": FetchType.EAGER on the lines. */
@Entity
@Table(name = "eager_orders")
public class EagerOrder {

    @Id @GeneratedValue
    private Long id;
    private String number;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<EagerOrderLine> lines = new ArrayList<>();

    protected EagerOrder() { }

    public EagerOrder(String number) {
        this.number = number;
    }

    public EagerOrder add(String product) {
        lines.add(new EagerOrderLine(product));
        return this;
    }

    public String getNumber() { return number; }
    public List<EagerOrderLine> getLines() { return lines; }
}
