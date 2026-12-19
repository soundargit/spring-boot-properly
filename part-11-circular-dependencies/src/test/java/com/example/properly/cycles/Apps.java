package com.example.properly.cycles;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** One small application per scenario, started the way Spring Boot starts yours. */
final class Apps {

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.ctor.OrderService.class)
    static class Constructor { }

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.field.OrderService.class)
    static class Field { }

    @Configuration @EnableAsync @ComponentScan(basePackageClasses = com.example.properly.cycles.async.OrderService.class)
    static class AsyncField { }

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.halfbuilt.OrderService.class)
    static class HalfBuilt { }

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.lazy.OrderService.class)
    static class Lazy { }

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.extracted.OrderService.class)
    static class Extracted { }

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.event.OrderService.class)
    static class Event { }

    @Configuration @ComponentScan(basePackageClasses = com.example.properly.cycles.prototype.PriceQuote.class)
    static class Prototype { }

    static ConfigurableApplicationContext start(Class<?> config, String... args) {
        return new SpringApplicationBuilder(config).web(WebApplicationType.NONE).run(args);
    }

    static void show(String label, Object value) {
        System.out.println("=== " + label + ": " + value);
    }

    static void showReport(String out) {
        int i = out.indexOf("***************************");
        if (i >= 0) {
            out.substring(i).lines().limit(24).forEach(l -> System.out.println("=== report: " + l));
        }
    }

    private Apps() { }
}
