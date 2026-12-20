package com.example.properly.async;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final ReceiptService receipts;

    OrderController(ReceiptService receipts) { this.receipts = receipts; }

    @PostMapping("/orders/{id}")
    String place(@PathVariable long id) {
        log.info("order {} received", id);
        receipts.sendReceipt(id);                       // runs on another thread
        return Thread.currentThread().getName() + " " + MDC.get("traceId");
    }
}
