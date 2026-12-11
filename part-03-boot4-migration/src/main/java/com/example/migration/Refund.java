package com.example.migration;

/** A record: its components are constructor (creator) properties. */
public record Refund(String reference, long amount, String currency) {
}
