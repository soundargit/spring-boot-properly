package com.example.properly.openinview;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Ten orders with three lines each, in both mappings. */
@Component
class SampleData implements ApplicationRunner {

    private final OrderRepository orders;
    private final EagerOrderRepository eagerOrders;

    SampleData(OrderRepository orders, EagerOrderRepository eagerOrders) {
        this.orders = orders;
        this.eagerOrders = eagerOrders;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (int i = 1; i <= 10; i++) {
            orders.save(new CustomerOrder("ORD-" + i, "Customer " + i)
                    .add("Kettle", 1).add("Mug", 4).add("Tea", 2));
            eagerOrders.save(new EagerOrder("ORD-" + i).add("Kettle").add("Mug").add("Tea"));
        }
    }
}
