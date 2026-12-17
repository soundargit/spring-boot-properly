package com.example.properly.pool;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class PoolController {

    private final ReportService reports;
    private final OrderService orders;
    private final OrderFacade facade;
    private final PaymentService payments;
    private final PaymentFlow paymentFlow;

    PoolController(ReportService reports, OrderService orders, OrderFacade facade,
                   PaymentService payments, PaymentFlow paymentFlow) {
        this.reports = reports;
        this.orders = orders;
        this.facade = facade;
        this.payments = payments;
        this.paymentFlow = paymentFlow;
    }

    @GetMapping("/report")
    String report() {
        return reports.dailyReport();
    }

    @PostMapping("/orders/{item}")
    String place(@PathVariable String item) {
        orders.place(item);
        return "placed";
    }

    @PostMapping("/orders/{item}/flat")
    String placeFlat(@PathVariable String item) {
        facade.place(item);
        return "placed";
    }

    @PostMapping("/payments/{orderId}")
    String pay(@PathVariable long orderId) {
        return payments.pay(orderId);
    }

    @PostMapping("/payments/{orderId}/split")
    String paySplit(@PathVariable long orderId) {
        return paymentFlow.pay(orderId);
    }
}
