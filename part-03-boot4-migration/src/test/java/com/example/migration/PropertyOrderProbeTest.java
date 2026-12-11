package com.example.migration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tools.jackson.databind.json.JsonMapper;

/** Prints property order for each mapper and class shape (diagnostic, no assertions). */
@SpringBootTest
class PropertyOrderProbeTest {

    @Autowired JsonMapper boot;

    @Test
    void probe() {
        JsonMapper plain = JsonMapper.builder().build();
        Invoice invoice = Invoice.of("INV-7", 4200, "GBP");
        Payment payment = new Payment("PAY-1", 2500, "GBP", Status.SETTLED);
        System.out.println("PROBE boot  invoice: " + boot.writeValueAsString(invoice));
        System.out.println("PROBE plain invoice: " + plain.writeValueAsString(invoice));
        System.out.println("PROBE boot  payment: " + boot.writeValueAsString(payment));
        System.out.println("PROBE plain payment: " + plain.writeValueAsString(payment));
        System.out.println("PROBE boot  sorts? " + boot.isEnabled(tools.jackson.databind.MapperFeature.SORT_PROPERTIES_ALPHABETICALLY));
        System.out.println("PROBE plain sorts? " + plain.isEnabled(tools.jackson.databind.MapperFeature.SORT_PROPERTIES_ALPHABETICALLY));
    }
}
