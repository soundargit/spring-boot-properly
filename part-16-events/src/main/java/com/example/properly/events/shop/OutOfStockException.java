package com.example.properly.events.shop;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String message) { super(message); }
}
