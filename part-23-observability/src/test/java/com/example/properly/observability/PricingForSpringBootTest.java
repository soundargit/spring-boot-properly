package com.example.properly.observability;

/** One pricing JVM shared by the two @SpringBootTest classes. */
final class PricingForSpringBootTest {

    static final Pricing PRICING;

    static {
        try {
            PRICING = Pricing.start();
            Runtime.getRuntime().addShutdownHook(new Thread(PRICING::close));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private PricingForSpringBootTest() {
    }
}
