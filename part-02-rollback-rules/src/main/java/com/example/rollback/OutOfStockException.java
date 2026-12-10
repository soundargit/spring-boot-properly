package com.example.rollback;

/** An unchecked exception: by default, Spring rolls back when it's thrown. */
public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String message) {
        super(message);
    }
}
