package com.example.migration;

/** A plain class with fields declared in this order: reference, amount, currency, status. */
public class Payment {

    private String reference;
    private long amount;
    private String currency;
    private Status status;

    public Payment() {
    }

    public Payment(String reference, long amount, String currency, Status status) {
        this.reference = reference;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
