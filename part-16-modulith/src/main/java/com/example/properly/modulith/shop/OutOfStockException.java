package com.example.properly.modulith.shop;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String message) { super(message); }
}
