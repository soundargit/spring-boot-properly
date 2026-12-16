package com.example.properly.openinview;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

    private final OrderService service;
    private final SlowPartner partner;

    OrderController(OrderService service, SlowPartner partner) {
        this.service = service;
        this.partner = partner;
    }

    /** Returns the entity itself. Jackson touches the lazy lines after this method returns. */
    @GetMapping("/orders/{id}/entity")
    CustomerOrder entity(@PathVariable long id) {
        CustomerOrder order = service.find(id);
        SqlRecorder.mark("controller returned");
        return order;
    }

    @GetMapping("/orders/entities")
    List<CustomerOrder> entities() {
        return service.findAll();
    }

    /** One quick query, then a slow call. The database isn't needed during the slow call. */
    @GetMapping("/orders/{id}/delivery")
    String delivery(@PathVariable long id) {
        CustomerOrder order = service.find(id);
        return order.getNumber() + ": " + partner.deliveryEstimate(order.getNumber());
    }

    /** The fix. */
    @GetMapping("/orders/{id}")
    OrderView view(@PathVariable long id) {
        return service.view(id);
    }

    @GetMapping("/orders")
    List<OrderView> views() {
        return service.views();
    }
}
