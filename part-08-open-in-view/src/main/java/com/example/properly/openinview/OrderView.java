package com.example.properly.openinview;

import java.util.List;

/** What the API returns: plain data, nothing lazy, nothing Hibernate can load later. */
public record OrderView(String number, String customer, List<Line> lines) {

    public record Line(String product, int quantity) { }

    static OrderView of(CustomerOrder o) {
        return new OrderView(o.getNumber(), o.getCustomer(),
                o.getLines().stream().map(l -> new Line(l.getProduct(), l.getQuantity())).toList());
    }
}
