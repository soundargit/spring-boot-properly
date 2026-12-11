package com.example.migration;

/** An enum whose toString() is meant for display, not for the wire format. */
public enum Status {
    SETTLED("Settled"),
    PENDING("Pending");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
