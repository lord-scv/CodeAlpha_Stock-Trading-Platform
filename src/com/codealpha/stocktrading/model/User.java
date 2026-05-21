package com.codealpha.stocktrading.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the user trading account, holding portfolio assets, transactions, and cash.
 */
public class User {
    private final String username;
    private double balance;
    private final Map<String, Holding> holdings;
    private final List<Transaction> transactions;

    public User(String username, double initialBalance) {
        this.username = username;
        this.balance = Math.round(initialBalance * 100.0) / 100.0;
        this.holdings = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    /**
     * Executes a stock purchase if balance and inputs are valid.
     */
    public void buyStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        
        double price = stock.getCurrentPrice();
        double cost = price * quantity;
        
        if (cost > this.balance) {
            throw new IllegalArgumentException(String.format(
                "Insufficient balance.\nRequired: ₹%,.2f\nAvailable: ₹%,.2f", cost, this.balance
            ));
        }

        // Deduct balance
        this.balance = Math.round((this.balance - cost) * 100.0) / 100.0;

        // Update holdings
        String symbol = stock.getSymbol();
        if (holdings.containsKey(symbol)) {
            holdings.get(symbol).addShares(quantity, price);
        } else {
            holdings.put(symbol, new Holding(symbol, quantity, price));
        }

        // Record transaction
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        transactions.add(new Transaction("BUY", symbol, quantity, price, cost, timestamp));
    }

    /**
     * Executes a stock sale if holding quantity is sufficient.
     */
    public void sellStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        String symbol = stock.getSymbol();
        Holding holding = holdings.get(symbol);
        
        if (holding == null || holding.getShares() < quantity) {
            int owned = (holding == null) ? 0 : holding.getShares();
            throw new IllegalArgumentException(String.format(
                "Insufficient shares.\nAttempted to sell: %d shares of %s\nOwned: %d shares", 
                quantity, symbol, owned
            ));
        }

        double price = stock.getCurrentPrice();
        double earnings = price * quantity;

        // Add to balance
        this.balance = Math.round((this.balance + earnings) * 100.0) / 100.0;

        // Update holdings
        holding.removeShares(quantity);
        if (holding.getShares() == 0) {
            holdings.remove(symbol);
        }

        // Record transaction
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        transactions.add(new Transaction("SELL", symbol, quantity, price, earnings, timestamp));
    }

    /**
     * Calculates the total value of all holdings based on current market prices.
     */
    public double getPortfolioValue(Map<String, Stock> market) {
        double totalValue = 0.0;
        for (Holding holding : holdings.values()) {
            Stock stock = market.get(holding.getSymbol());
            if (stock != null) {
                totalValue += holding.getShares() * stock.getCurrentPrice();
            } else {
                totalValue += holding.getShares() * holding.getAverageBuyPrice();
            }
        }
        return Math.round(totalValue * 100.0) / 100.0;
    }

    /**
     * Calculates the net worth (cash balance + current portfolio value).
     */
    public double getNetWorth(Map<String, Stock> market) {
        return Math.round((this.balance + getPortfolioValue(market)) * 100.0) / 100.0;
    }

    public String getUsername() {
        return username;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = Math.round(balance * 100.0) / 100.0;
    }

    public Map<String, Holding> getHoldings() {
        return holdings;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }
}
