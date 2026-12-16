package com.example.properly.openinview;

import org.springframework.stereotype.Component;

/** Stands in for a slow remote call: a pricing service, a PDF render, anything. */
@Component
public class SlowPartner {

    public String deliveryEstimate(String orderNumber) {
        try {
            Thread.sleep(2000);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "3 days";
    }
}
