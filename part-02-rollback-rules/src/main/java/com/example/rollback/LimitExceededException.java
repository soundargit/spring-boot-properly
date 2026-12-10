package com.example.rollback;

/** A checked exception: by default, Spring commits when it's thrown. */
public class LimitExceededException extends Exception {
    public LimitExceededException(String message) {
        super(message);
    }
}
