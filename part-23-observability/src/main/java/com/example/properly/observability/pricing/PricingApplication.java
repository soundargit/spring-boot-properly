package com.example.properly.observability.pricing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** The downstream service. Its logs show which trace each request arrived in. */
@SpringBootApplication
public class PricingApplication {

    public static void main(String[] args) {
        SpringApplication.run(PricingApplication.class, args);
    }

    @RestController
    static class PriceController {

        private static final Logger log = LoggerFactory.getLogger(PriceController.class);

        @GetMapping("/prices/{id}")
        String price(@PathVariable String id,
                     @RequestHeader(name = "traceparent", required = false) String traceparent) {
            log.info("pricing {} (traceparent: {})", id, traceparent);
            return "49.99";
        }
    }
}
