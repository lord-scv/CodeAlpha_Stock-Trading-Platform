# Stock Trading Platform — Java Swing GUI Application

A premium, modern desktop-based Java application built using Java Swing that simulates a live stock trading environment. The platform offers a dark-themed user interface to track market trends, execute buy/sell transactions, manage holding portfolios with average buy price tracking, and review transaction histories. 

This project was built as part of the **CodeAlpha Java Programming Internship** (Task 2). It features an MVC-inspired architecture, object-oriented design, custom Swing component rendering (rounded corners, hover animations, padded tables), and file-based persistence for storing user progress.

---

## Key Features

- **Live Market Table**: Shows stock symbols, company names, current prices, and real-time price change percentages with visual indicators (green for gains, red for losses).
- **Price Fluctuation Engine**: Simulates realistic market movements (±5% price change) with manual refresh capabilities.
- **Portfolio Tracking**: Displays holdings, share quantities, average purchase prices, current market values, and profit/loss highlights.
- **Cash & Net Worth Summary**: Dynamically calculates and displays cash balance, total portfolio value, and overall net worth.
- **Transaction History**: Keeps a complete, color-coded log of all trades (blue for BUY, orange for SELL) with precise timestamps.
- **Session Persistence (File I/O)**: Automatically saves portfolio holdings, balance, and transaction history to a file based on the username, restoring it upon relaunch.
- **Modern Dark Theme**: Customized pure Java Swing UI featuring rounded cards, hover animations, custom cell renderers, and modern typography—no third-party library dependencies.
- **Robust Validation**: Guards against negative inputs, non-numeric strings, insufficient balances, and selling more shares than currently owned.

---

## Technical Stack

- **Language**: Java 8 or higher
- **UI Framework**: Java Swing (pure JDK, no external dependencies like FlatLaf)
- **Layout Managers**: `BorderLayout`, `GridLayout`, `FlowLayout`, `BoxLayout`
- **Data Persistence**: Text-based CSV persistence with `BufferedReader` and `BufferedWriter`
- **Data Structures**: `ArrayList` for stock lists and transactions, `HashMap` for mapping stock symbols to holding accounts

---

## Project Structure

```
├── .gitignore
├── README.md
├── src/
│   ├── Main.java
│   └── com/
│       └── codealpha/
│           └── stocktrading/
│               ├── model/
│               │   ├── Stock.java
│               │   ├── Holding.java
│               │   ├── Transaction.java
│               │   └── User.java
│               ├── ui/
│               │   ├── StockTradingPlatform.java
│               │   ├── CustomButton.java
│               │   ├── CustomPanel.java
│               │   └── Theme.java
│               └── utils/
│                   └── FileHandler.java
```

---

## Compilation & Run Instructions

To compile and run the application from your command-line interface:

### 1. Compile the source code
Navigate to the project root directory (containing the `src` folder) and run:
```bash
javac -d bin src/com/codealpha/stocktrading/model/*.java src/com/codealpha/stocktrading/ui/*.java src/com/codealpha/stocktrading/utils/*.java src/Main.java
```
This compiles the classes into a `bin/` directory.

### 2. Run the application
Run the compiled byte-code with:
```bash
java -cp bin Main
```

---

## User Guide

1. **Start the Application**: Upon launching, you will be prompted to enter a username.
   - If it's a new username, you start with a balance of **₹10,000**.
   - If the username matches a saved file, your previous balance, portfolio holdings, and transaction logs are restored automatically.
2. **Market Tab**: Select a stock row from the market table, click **Buy**, and enter the quantity in the dialog box. You can manually simulate new market prices using the **Refresh Market** button.
3. **Portfolio Tab**: View your currently owned shares. Select any row and click **Sell** to cash in. The average price is tracked, highlighting profit and loss percentages for each holding.
4. **History Tab**: Review a ledger of all your trades, color-coded by transaction type (BUY is blue, SELL is orange).
5. **Persistence**: Closing the application window automatically saves all state variables back into the `data/` folder.
