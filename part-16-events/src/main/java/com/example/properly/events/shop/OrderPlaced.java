package com.example.properly.events.shop;

/** Published when an order is saved. */
public record OrderPlaced(Long orderId, String item, int quantity) {
}
