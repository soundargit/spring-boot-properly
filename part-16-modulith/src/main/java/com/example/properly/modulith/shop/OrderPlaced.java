package com.example.properly.modulith.shop;

/** Published when an order is saved. */
public record OrderPlaced(Long orderId, String item, int quantity) {
}
