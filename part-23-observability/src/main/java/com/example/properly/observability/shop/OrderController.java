package com.example.properly.observability.shop;

import java.util.Map;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final RestClient fromBuilder;   // built from Boot's auto-configured RestClient.Builder
    private final RestClient created;       // RestClient.create(): no observation, no trace header
    private final RestClient staticBuilder; // RestClient.builder(): Spring's own builder, not Boot's
    private final ObservationRegistry observations;

    OrderController(RestClient.Builder builder, ObservationRegistry observations,
                    @Value("${pricing.url}") String pricingUrl) {
        this.fromBuilder = builder.baseUrl(pricingUrl).build();
        this.created = RestClient.create(pricingUrl);
        this.staticBuilder = RestClient.builder().baseUrl(pricingUrl).build();
        this.observations = observations;
    }

    /** Logs one line, then asks the pricing service for a price with the chosen client. */
    @GetMapping("/orders/{id}")
    Map<String, Object> order(@PathVariable long id, @RequestParam(defaultValue = "builder") String client) {
        log.info("loading order {}", id);
        RestClient pricing = switch (client) {
            case "create" -> created;
            case "static-builder" -> staticBuilder;
            default -> fromBuilder;
        };
        String price = pricing.get().uri("/prices/{id}", id).retrieve().body(String.class);
        return Map.of("id", id, "price", price);
    }

    /** The same call, with the URI built by string concatenation or as a template. */
    @GetMapping("/products/{sku}")
    String product(@PathVariable String sku, @RequestParam(defaultValue = "template") String uri) {
        if (uri.equals("concat")) {
            return fromBuilder.get().uri("/prices/" + sku).retrieve().body(String.class);
        }
        return fromBuilder.get().uri("/prices/{sku}", sku).retrieve().body(String.class);
    }

    /** A business observation, with the customer ID as a low- or high-cardinality key value. */
    @PostMapping("/checkout/{customer}")
    String checkout(@PathVariable String customer, @RequestParam(defaultValue = "low") String key) {
        Observation observation = Observation.createNotStarted("checkout", observations);
        if (key.equals("low")) {
            observation.lowCardinalityKeyValue("customer.id", customer);
        } else {
            observation.highCardinalityKeyValue("customer.id", customer);
        }
        return observation.observe(() -> "paid");
    }
}
