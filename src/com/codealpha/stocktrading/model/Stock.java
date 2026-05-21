package com.codealpha.stocktrading.model;

import java.util.Random;

/**
 * Represents a stock in the market.
 */
public class Stock {
    private final String symbol;
    private final String name;
    private double currentPrice;
    private double prevPrice;
    private double changePercent;
    
    private static final Random random = new Random();

    public Stock(String symbol, String name, double initialPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = initialPrice;
        this.prevPrice = initialPrice;
        this.changePercent = 0.0;
    }

    /**
     * Simulates a price change between -5% and +5%.
     */
    public void updatePrice() {
        this.prevPrice = this.currentPrice;
        
        // Random percentage between -5.0% and +5.0%
        double changePercentVal = -5.0 + (10.0 * random.nextDouble());
        
        // Calculate new price
        double newPrice = this.currentPrice * (1.0 + (changePercentVal / 100.0));
        
        // Ensure price doesn't drop below ₹1.00 or $1.00
        if (newPrice < 1.00) {
            newPrice = 1.00 + (random.nextDouble() * 0.5); // Reset slightly above 1.00
        }
        
        this.currentPrice = Math.round(newPrice * 100.0) / 100.0; // Round to 2 decimal places
        this.changePercent = ((this.currentPrice - this.prevPrice) / this.prevPrice) * 100.0;
        this.changePercent = Math.round(this.changePercent * 100.0) / 100.0; // Round to 2 decimal places
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.prevPrice = this.currentPrice;
        this.currentPrice = currentPrice;
        this.changePercent = ((this.currentPrice - this.prevPrice) / this.prevPrice) * 100.0;
        this.changePercent = Math.round(this.changePercent * 100.0) / 100.0;
    }

    public double getPrevPrice() {
        return prevPrice;
    }

    public double getChangePercent() {
        return changePercent;
    }
}
