package com.codealpha.stocktrading.utils;

import com.codealpha.stocktrading.model.User;
import com.codealpha.stocktrading.model.Holding;
import com.codealpha.stocktrading.model.Transaction;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Handles file I/O operations for saving and loading user portfolios and transactions.
 */
public class FileHandler {
    private static final String DATA_DIR = "data";
    private static final String FILE_SUFFIX = "_portfolio.txt";

    /**
     * Saves user portfolio details, cash, and transactions to a text file.
     */
    public static void saveUser(User user) throws IOException {
        // Ensure data directory exists
        File directory = new File(DATA_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        File file = new File(directory, user.getUsername().toLowerCase() + FILE_SUFFIX);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // Write User Profile: USER,username,balance
            writer.write(String.format("USER,%s,%.2f\n", user.getUsername(), user.getBalance()));

            // Write Holdings: HOLDING,symbol,shares,averageBuyPrice
            for (Holding holding : user.getHoldings().values()) {
                writer.write(String.format("HOLDING,%s,%d,%.2f\n",
                    holding.getSymbol(), holding.getShares(), holding.getAverageBuyPrice()));
            }

            // Write Transactions: TRANSACTION,type,symbol,quantity,price,total,timestamp
            for (Transaction tx : user.getTransactions()) {
                writer.write(String.format("TRANSACTION,%s,%s,%d,%.2f,%.2f,%s\n",
                    tx.getType(), tx.getSymbol(), tx.getQuantity(), tx.getPrice(), tx.getTotal(), tx.getTimestamp()));
            }
        }
    }

    /**
     * Loads a user's portfolio and transaction history from file.
     * Returns null if the file doesn't exist.
     */
    public static User loadUser(String username) throws IOException {
        File file = new File(DATA_DIR, username.toLowerCase() + FILE_SUFFIX);
        if (!file.exists()) {
            return null;
        }

        User user = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                String[] parts = line.split(",", -1);
                String recordType = parts[0];

                switch (recordType) {
                    case "USER":
                        if (parts.length >= 3) {
                            String loadedUsername = parts[1];
                            double balance = Double.parseDouble(parts[2]);
                            user = new User(loadedUsername, balance);
                        }
                        break;

                    case "HOLDING":
                        if (user != null && parts.length >= 4) {
                            String symbol = parts[1];
                            int shares = Integer.parseInt(parts[2]);
                            double avgPrice = Double.parseDouble(parts[3]);
                            user.getHoldings().put(symbol, new Holding(symbol, shares, avgPrice));
                        }
                        break;

                    case "TRANSACTION":
                        if (user != null && parts.length >= 7) {
                            String type = parts[1];
                            String symbol = parts[2];
                            int qty = Integer.parseInt(parts[3]);
                            double price = Double.parseDouble(parts[4]);
                            double total = Double.parseDouble(parts[5]);
                            String timestamp = parts[6];
                            // Rebuild timestamp if it contained commas (e.g. splitting side-effects)
                            if (parts.length > 7) {
                                StringBuilder sb = new StringBuilder(timestamp);
                                for (int i = 7; i < parts.length; i++) {
                                    sb.append(",").append(parts[i]);
                                }
                                timestamp = sb.toString();
                            }
                            user.getTransactions().add(new Transaction(type, symbol, qty, price, total, timestamp));
                        }
                        break;
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("Failed to parse numeric data from portfolio file.", e);
        }

        return user;
    }
}
