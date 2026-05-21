package com.codealpha.stocktrading.model;

/**
 * Tracks the owned position of a stock in the portfolio.
 */
public class Holding {
    private final String symbol;
    private int shares;
    private double averageBuyPrice;

    public Holding(String symbol, int shares, double averageBuyPrice) {
        this.symbol = symbol;
        this.shares = shares;
        this.averageBuyPrice = Math.round(averageBuyPrice * 100.0) / 100.0;
    }

    /**
     * Recalculates the average buy price and adds shares.
     */
    public void addShares(int quantity, double price) {
        double currentTotalCost = this.shares * this.averageBuyPrice;
        double newAcquisitionCost = quantity * price;
        this.shares += quantity;
        this.averageBuyPrice = (currentTotalCost + newAcquisitionCost) / this.shares;
        this.averageBuyPrice = Math.round(this.averageBuyPrice * 100.0) / 100.0;
    }

    /**
     * Reduces the number of shares. Average buy price remains unchanged.
     */
    public void removeShares(int quantity) {
        if (quantity > this.shares) {
            throw new IllegalArgumentException("Cannot remove more shares than owned.");
        }
        this.shares -= quantity;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getShares() {
        return shares;
    }

    public double getAverageBuyPrice() {
        return averageBuyPrice;
    }
}
