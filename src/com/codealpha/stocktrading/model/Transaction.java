package com.codealpha.stocktrading.model;

/**
 * Represents a historical transaction (Buy or Sell).
 */
public class Transaction {
    private final String type; // "BUY" or "SELL"
    private final String symbol;
    private final int quantity;
    private final double price;
    private final double total;
    private final String timestamp;

    public Transaction(String type, String symbol, int quantity, double price, double total, String timestamp) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = Math.round(price * 100.0) / 100.0;
        this.total = Math.round(total * 100.0) / 100.0;
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotal() {
        return total;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
