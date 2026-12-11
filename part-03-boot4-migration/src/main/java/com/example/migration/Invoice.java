package com.example.migration;

/** A setter-only bean (no-args constructor), fields declared: number, total, currency. */
public class Invoice {

    private String number;
    private long total;
    private String currency;

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public static Invoice of(String number, long total, String currency) {
        Invoice i = new Invoice();
        i.setNumber(number);
        i.setTotal(total);
        i.setCurrency(currency);
        return i;
    }
}
