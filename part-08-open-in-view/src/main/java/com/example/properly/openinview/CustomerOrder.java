package com.example.properly.openinview;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** An order with its lines. The lines are LAZY, the JPA default for collections. */
@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

    @Id @GeneratedValue
    private Long id;
    private String number;
    private String customer;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "order_id")
    private List<OrderLine> lines = new ArrayList<>();

    protected CustomerOrder() { }

    public CustomerOrder(String number, String customer) {
        this.number = number;
        this.customer = customer;
    }

    public CustomerOrder add(String product, int quantity) {
        lines.add(new OrderLine(product, quantity));
        return this;
    }

    public Long getId() { return id; }
    public String getNumber() { return number; }
    public String getCustomer() { return customer; }
    public List<OrderLine> getLines() { return lines; }
}
