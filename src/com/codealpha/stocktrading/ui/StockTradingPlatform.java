package com.codealpha.stocktrading.ui;

import com.codealpha.stocktrading.model.Stock;
import com.codealpha.stocktrading.model.Holding;
import com.codealpha.stocktrading.model.Transaction;
import com.codealpha.stocktrading.model.User;
import com.codealpha.stocktrading.utils.FileHandler;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Main application frame containing the trading interface, cards, tables, and dialog controller.
 */
public class StockTradingPlatform extends JFrame {
    private final User currentUser;
    private final List<Stock> marketStocks;
    private final Map<String, Stock> stockMap;

    // UI Elements
    private JLabel lblCashValue;
    private JLabel lblPortfolioValue;
    private JLabel lblNetWorthValue;
    
    private JTable marketTable;
    private DefaultTableModel marketTableModel;
    private JTable portfolioTable;
    private DefaultTableModel portfolioTableModel;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;
    
    private JLabel lblStatus;

    public StockTradingPlatform(User user) {
        super("Stock Trading Platform");
        this.currentUser = user;
        this.marketStocks = new ArrayList<>();
        this.stockMap = new HashMap<>();

        // Initialize market stocks
        initMarketStocks();

        // Setup Frame basic details
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Save data on window close listener
        setSize(1000, 700);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(16, 16));

        // Create Main panels
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createTabbedPane(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        // Window listener to auto-save on close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    FileHandler.saveUser(currentUser);
                    dispose();
                    System.exit(0);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(StockTradingPlatform.this,
                        "Error saving portfolio data:\n" + ex.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
                    dispose();
                    System.exit(1);
                }
            }
        });

        // Initial table loads
        refreshMarketTable();
        refreshPortfolioTable();
        refreshHistoryTable();
        updateSummaryPanel();
    }

    /**
     * Initializes the static simulated market stocks (22 popular assets).
     */
    private void initMarketStocks() {
        marketStocks.add(new Stock("AAPL", "Apple Inc.", 182.50));
        marketStocks.add(new Stock("MSFT", "Microsoft Corp.", 421.90));
        marketStocks.add(new Stock("GOOGL", "Alphabet Inc.", 173.60));
        marketStocks.add(new Stock("AMZN", "Amazon.com Inc.", 184.25));
        marketStocks.add(new Stock("TSLA", "Tesla Inc.", 171.05));
        marketStocks.add(new Stock("NVDA", "NVIDIA Corp.", 898.78));
        marketStocks.add(new Stock("META", "Meta Platforms Inc.", 475.20));
        marketStocks.add(new Stock("NFLX", "Netflix Inc.", 610.50));
        marketStocks.add(new Stock("AMD", "Advanced Micro Devices", 154.30));
        marketStocks.add(new Stock("INTC", "Intel Corp.", 31.80));
        marketStocks.add(new Stock("KO", "The Coca-Cola Co.", 61.20));
        marketStocks.add(new Stock("PEP", "PepsiCo Inc.", 168.45));
        marketStocks.add(new Stock("SBUX", "Starbucks Corp.", 79.15));
        marketStocks.add(new Stock("DIS", "The Walt Disney Co.", 102.40));
        marketStocks.add(new Stock("NKE", "Nike Inc.", 92.80));
        marketStocks.add(new Stock("WMT", "Walmart Inc.", 60.15));
        marketStocks.add(new Stock("JPM", "JPMorgan Chase & Co.", 195.60));
        marketStocks.add(new Stock("V", "Visa Inc.", 272.30));
        marketStocks.add(new Stock("MA", "Mastercard Inc.", 452.10));
        marketStocks.add(new Stock("COST", "Costco Wholesale", 725.50));
        marketStocks.add(new Stock("ORCL", "Oracle Corp.", 118.90));
        marketStocks.add(new Stock("HD", "Home Depot Inc.", 345.20));

        for (Stock s : marketStocks) {
            stockMap.put(s.getSymbol(), s);
        }
    }

    /**
     * Creates the top summary header panel containing user details and stats cards.
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(12, 12));
        headerPanel.setBackground(Theme.BG_PRIMARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 0, 20));

        // Welcome Username greeting
        JLabel lblWelcome = new JLabel("Welcome back, " + currentUser.getUsername());
        lblWelcome.setFont(Theme.FONT_LARGE_TITLE);
        lblWelcome.setForeground(Theme.TEXT_PRIMARY);
        headerPanel.add(lblWelcome, BorderLayout.WEST);

        // Stats summary cards (Cash, Portfolio Value, Net Worth)
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        statsPanel.setBackground(Theme.BG_PRIMARY);

        // Cash Balance Card
        CustomPanel pnlCash = new CustomPanel(Theme.BG_SECONDARY, 16);
        pnlCash.setLayout(new BorderLayout());
        pnlCash.setBorder(Theme.PADDING_MEDIUM);
        JLabel lblCashTitle = new JLabel("AVAILABLE CASH", SwingConstants.LEFT);
        lblCashTitle.setFont(Theme.FONT_SMALL_BOLD);
        lblCashTitle.setForeground(Theme.TEXT_MUTED);
        lblCashValue = new JLabel("₹0.00", SwingConstants.LEFT);
        lblCashValue.setFont(Theme.FONT_TITLE);
        lblCashValue.setForeground(Theme.TEXT_PRIMARY);
        pnlCash.add(lblCashTitle, BorderLayout.NORTH);
        pnlCash.add(lblCashValue, BorderLayout.CENTER);

        // Portfolio Assets Card
        CustomPanel pnlPortfolio = new CustomPanel(Theme.BG_SECONDARY, 16);
        pnlPortfolio.setLayout(new BorderLayout());
        pnlPortfolio.setBorder(Theme.PADDING_MEDIUM);
        JLabel lblPortTitle = new JLabel("PORTFOLIO VALUE", SwingConstants.LEFT);
        lblPortTitle.setFont(Theme.FONT_SMALL_BOLD);
        lblPortTitle.setForeground(Theme.TEXT_MUTED);
        lblPortfolioValue = new JLabel("₹0.00", SwingConstants.LEFT);
        lblPortfolioValue.setFont(Theme.FONT_TITLE);
        lblPortfolioValue.setForeground(Theme.TEXT_PRIMARY);
        pnlPortfolio.add(lblPortTitle, BorderLayout.NORTH);
        pnlPortfolio.add(lblPortfolioValue, BorderLayout.CENTER);

        // Net Worth Card
        CustomPanel pnlNetWorth = new CustomPanel(Theme.BG_SECONDARY, 16);
        pnlNetWorth.setLayout(new BorderLayout());
        pnlNetWorth.setBorder(Theme.PADDING_MEDIUM);
        JLabel lblNetTitle = new JLabel("NET WORTH", SwingConstants.LEFT);
        lblNetTitle.setFont(Theme.FONT_SMALL_BOLD);
        lblNetTitle.setForeground(Theme.TEXT_MUTED);
        lblNetWorthValue = new JLabel("₹0.00", SwingConstants.LEFT);
        lblNetWorthValue.setFont(Theme.FONT_TITLE);
        lblNetWorthValue.setForeground(Theme.ACCENT);
        pnlNetWorth.add(lblNetTitle, BorderLayout.NORTH);
        pnlNetWorth.add(lblNetWorthValue, BorderLayout.CENTER);

        statsPanel.add(pnlCash);
        statsPanel.add(pnlPortfolio);
        statsPanel.add(pnlNetWorth);

        headerPanel.add(statsPanel, BorderLayout.EAST);
        return headerPanel;
    }

    /**
     * Creates and styles the JTabbedPane holding the Market, Portfolio, and History.
     */
    private JTabbedPane createTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_SUBTITLE);
        tabbedPane.setBackground(Theme.BG_PRIMARY);
        tabbedPane.setForeground(Theme.TEXT_MUTED);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        // 1. Market Tab
        tabbedPane.addTab("Live Market", createMarketTab());
        // 2. Portfolio Tab
        tabbedPane.addTab("Your Portfolio", createPortfolioTab());
        // 3. Transaction History Tab
        tabbedPane.addTab("History Ledger", createHistoryTab());

        return tabbedPane;
    }

    /**
     * Creates the Market Panel (Table of stocks + Buy/Refresh buttons).
     */
    private JPanel createMarketTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Create table
        String[] columns = {"Symbol", "Company Name", "Current Price", "Change %"};
        marketTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        marketTable = new JTable(marketTableModel);
        styleTable(marketTable, "MARKET");

        JScrollPane scrollPane = new JScrollPane(marketTable);
        scrollPane.getViewport().setBackground(Theme.BG_SECONDARY);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Control Panel
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        controls.setBackground(Theme.BG_PRIMARY);

        CustomButton btnRefresh = new CustomButton("Refresh Prices", Theme.BG_CARD, Theme.BORDER_COLOR, Theme.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> {
            simulateMarketRefresh();
            lblStatus.setText("Market refreshed at " + getFormattedTime());
        });

        CustomButton btnBuy = new CustomButton("Buy Shares", Theme.ACCENT, Theme.ACCENT_HOVER, Theme.TEXT_PRIMARY);
        btnBuy.addActionListener(e -> {
            int selectedRow = marketTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this,
                    "Please select a stock from the market table first.",
                    "Select Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String symbol = marketTable.getValueAt(selectedRow, 0).toString();
            Stock selectedStock = stockMap.get(symbol);
            if (selectedStock != null) {
                showTradeDialog(selectedStock, true);
            }
        });

        controls.add(btnRefresh);
        controls.add(btnBuy);
        panel.add(controls, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the Portfolio Panel (Table of holdings + Sell button).
     */
    private JPanel createPortfolioTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Create table
        String[] columns = {"Symbol", "Shares Owned", "Avg Buy Price", "Current Price", "Market Value", "Profit/Loss %"};
        portfolioTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        portfolioTable = new JTable(portfolioTableModel);
        styleTable(portfolioTable, "PORTFOLIO");

        JScrollPane scrollPane = new JScrollPane(portfolioTable);
        scrollPane.getViewport().setBackground(Theme.BG_SECONDARY);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Control Panel
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        controls.setBackground(Theme.BG_PRIMARY);

        CustomButton btnSell = new CustomButton("Sell Shares", Theme.COLOR_SELL, Theme.COLOR_SELL.darker(), Theme.TEXT_PRIMARY);
        btnSell.addActionListener(e -> {
            int selectedRow = portfolioTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this,
                    "Please select an asset from your portfolio table first.",
                    "Select Asset", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String symbol = portfolioTable.getValueAt(selectedRow, 0).toString();
            Stock selectedStock = stockMap.get(symbol);
            if (selectedStock != null) {
                showTradeDialog(selectedStock, false);
            } else {
                JOptionPane.showMessageDialog(this,
                    "This stock cannot be traded currently.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        controls.add(btnSell);
        panel.add(controls, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the History Log Panel (Table of logs).
     */
    private JPanel createHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Create table
        String[] columns = {"Timestamp", "Type", "Symbol", "Quantity", "Price Paid/Sold", "Total Sum"};
        historyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyTableModel);
        styleTable(historyTable, "HISTORY");

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.getViewport().setBackground(Theme.BG_SECONDARY);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Creates the bottom status bar displaying last action logs.
     */
    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));

        lblStatus = new JLabel("System initialised. Market simulation operational.");
        lblStatus.setFont(Theme.FONT_SMALL);
        lblStatus.setForeground(Theme.TEXT_MUTED);

        JLabel lblTime = new JLabel("Current Session: " + getFormattedTime());
        lblTime.setFont(Theme.FONT_SMALL);
        lblTime.setForeground(Theme.TEXT_MUTED);

        panel.add(lblStatus, BorderLayout.WEST);
        panel.add(lblTime, BorderLayout.EAST);
        return panel;
    }

    /**
     * Universal styles applied to our lists of data (JTables) to yield a modern theme.
     */
    private void styleTable(JTable table, String tableType) {
        table.setBackground(Theme.BG_SECONDARY);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setGridColor(Theme.BORDER_COLOR);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(38);
        table.setSelectionBackground(new Color(99, 102, 241, 60)); // Transparent Indigo
        table.setSelectionForeground(Theme.TEXT_PRIMARY);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.BG_PRIMARY);
        header.setForeground(Theme.TEXT_MUTED);
        header.setFont(Theme.FONT_SUBTITLE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        
        // Remove header border details
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));

        // Header Renderer to override 3D gray borders
        header.setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSel, boolean hasFoc, int row, int col) {
                JLabel lbl = new JLabel(value.toString());
                lbl.setBackground(Theme.BG_PRIMARY);
                lbl.setForeground(Theme.TEXT_MUTED);
                lbl.setFont(Theme.FONT_SUBTITLE);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
                ));
                
                // Alignments matching cell alignment
                if (tableType.equals("MARKET")) {
                    if (col >= 2) lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    else lbl.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (tableType.equals("PORTFOLIO")) {
                    if (col >= 1) lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    else lbl.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (tableType.equals("HISTORY")) {
                    if (col >= 3) lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    else lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return lbl;
            }
        });

        // Set cell renderers
        ModernTableCellRenderer cellRenderer = new ModernTableCellRenderer(tableType);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    /**
     * Triggers market price fluctuations.
     */
    private void simulateMarketRefresh() {
        for (Stock stock : marketStocks) {
            stock.updatePrice();
        }
        refreshMarketTable();
        refreshPortfolioTable();
        updateSummaryPanel();
    }

    /**
     * Updates top cards cash value, portfolio value, net worth.
     */
    private void updateSummaryPanel() {
        double cash = currentUser.getBalance();
        double pValue = currentUser.getPortfolioValue(stockMap);
        double netWorth = currentUser.getNetWorth(stockMap);

        lblCashValue.setText(String.format("₹%,.2f", cash));
        lblPortfolioValue.setText(String.format("₹%,.2f", pValue));
        lblNetWorthValue.setText(String.format("₹%,.2f", netWorth));
    }

    /**
     * Reloads market JTable from data list.
     */
    private void refreshMarketTable() {
        marketTableModel.setRowCount(0);
        for (Stock stock : marketStocks) {
            String changeStr = String.format("%s%.2f%%", (stock.getChangePercent() >= 0 ? "+" : ""), stock.getChangePercent());
            marketTableModel.addRow(new Object[]{
                stock.getSymbol(),
                stock.getName(),
                String.format("₹%,.2f", stock.getCurrentPrice()),
                changeStr
            });
        }
    }

    /**
     * Reloads portfolio JTable from user holdings map.
     */
    private void refreshPortfolioTable() {
        portfolioTableModel.setRowCount(0);
        for (Holding holding : currentUser.getHoldings().values()) {
            Stock stock = stockMap.get(holding.getSymbol());
            double currentPrice = (stock != null) ? stock.getCurrentPrice() : holding.getAverageBuyPrice();
            double totalValue = holding.getShares() * currentPrice;
            
            // Calculate Profit/Loss Percentage
            double pnl = ((currentPrice - holding.getAverageBuyPrice()) / holding.getAverageBuyPrice()) * 100.0;
            String pnlStr = String.format("%s%.2f%%", (pnl >= 0 ? "+" : ""), pnl);

            portfolioTableModel.addRow(new Object[]{
                holding.getSymbol(),
                holding.getShares(),
                String.format("₹%,.2f", holding.getAverageBuyPrice()),
                String.format("₹%,.2f", currentPrice),
                String.format("₹%,.2f", totalValue),
                pnlStr
            });
        }
    }

    /**
     * Reloads transaction table from user history ledger.
     */
    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        // Load in reverse chronological order (newest on top)
        List<Transaction> txs = currentUser.getTransactions();
        for (int i = txs.size() - 1; i >= 0; i--) {
            Transaction tx = txs.get(i);
            historyTableModel.addRow(new Object[]{
                tx.getTimestamp(),
                tx.getType(),
                tx.getSymbol(),
                tx.getQuantity(),
                String.format("₹%,.2f", tx.getPrice()),
                String.format("₹%,.2f", tx.getTotal())
            });
        }
    }

    /**
     * Shows modal Trade Dialog.
     */
    private void showTradeDialog(Stock stock, boolean isBuy) {
        TradeDialog dialog = new TradeDialog(this, stock, isBuy);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try {
                if (isBuy) {
                    currentUser.buyStock(stock, dialog.getQuantity());
                    lblStatus.setText(String.format("Successfully bought %d shares of %s.", dialog.getQuantity(), stock.getSymbol()));
                } else {
                    currentUser.sellStock(stock, dialog.getQuantity());
                    lblStatus.setText(String.format("Successfully sold %d shares of %s.", dialog.getQuantity(), stock.getSymbol()));
                }
                
                // Refresh all UI elements
                updateSummaryPanel();
                refreshPortfolioTable();
                refreshHistoryTable();
                
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Trade Warning", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private String getFormattedTime() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    // ==========================================
    // INNER CLASSES: Custom Cell Renderer & Trade Dialog
    // ==========================================

    /**
     * Custom renderer that styles columns, cell backgrounds, and colors gains (green) / losses (red).
     */
    private static class ModernTableCellRenderer extends DefaultTableCellRenderer {
        private final String tableType;

        public ModernTableCellRenderer(String tableType) {
            this.tableType = tableType;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

            // Row highlighting configuration
            if (isSelected) {
                c.setBackground(new Color(99, 102, 241, 100)); // Indigo selection highlight
                c.setForeground(Theme.TEXT_PRIMARY);
            } else {
                c.setBackground(row % 2 == 0 ? Theme.BG_SECONDARY : Theme.BG_CARD);
                c.setForeground(Theme.TEXT_PRIMARY);
            }

            setFont(Theme.FONT_BODY);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

            // Alignments & special font styles
            if (tableType.equals("MARKET")) {
                if (col == 0) {
                    setFont(Theme.FONT_BODY_BOLD);
                    setHorizontalAlignment(SwingConstants.LEFT);
                } else if (col == 1) {
                    setHorizontalAlignment(SwingConstants.LEFT);
                } else {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                }

                // Price change highlighting
                if (col == 3) {
                    String strVal = value.toString().replace("%", "").trim();
                    try {
                        double val = Double.parseDouble(strVal);
                        if (val > 0) {
                            c.setForeground(isSelected ? Theme.TEXT_PRIMARY : Theme.COLOR_GAIN);
                        } else if (val < 0) {
                            c.setForeground(isSelected ? Theme.TEXT_PRIMARY : Theme.COLOR_LOSS);
                        }
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            } else if (tableType.equals("PORTFOLIO")) {
                if (col == 0) {
                    setFont(Theme.FONT_BODY_BOLD);
                    setHorizontalAlignment(SwingConstants.LEFT);
                } else if (col >= 1) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                }

                // Profit/Loss highlighting
                if (col == 5) {
                    String strVal = value.toString().replace("%", "").trim();
                    try {
                        double val = Double.parseDouble(strVal);
                        if (val > 0) {
                            c.setForeground(isSelected ? Theme.TEXT_PRIMARY : Theme.COLOR_GAIN);
                        } else if (val < 0) {
                            c.setForeground(isSelected ? Theme.TEXT_PRIMARY : Theme.COLOR_LOSS);
                        }
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            } else if (tableType.equals("HISTORY")) {
                if (col == 1) {
                    setFont(Theme.FONT_BODY_BOLD);
                    String type = value.toString();
                    if (type.equals("BUY")) {
                        c.setForeground(isSelected ? Theme.TEXT_PRIMARY : Theme.COLOR_BUY);
                    } else {
                        c.setForeground(isSelected ? Theme.TEXT_PRIMARY : Theme.COLOR_SELL);
                    }
                }
                
                if (col >= 3) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
            }

            return c;
        }
    }

    /**
     * Dialog window that handles input quantities and dynamic total calculations.
     */
    private class TradeDialog extends JDialog {
        private final Stock stock;
        private final boolean isBuy;
        private final JTextField txtQuantity;
        private final JLabel lblTotalVal;
        private final JLabel lblInfoValue;
        private final JLabel lblError;
        private final CustomButton btnConfirm;
        private boolean confirmed = false;
        private int qtyResult = 0;

        public TradeDialog(JFrame parent, Stock stock, boolean isBuy) {
            super(parent, (isBuy ? "Buy " : "Sell ") + stock.getSymbol(), true);
            this.stock = stock;
            this.isBuy = isBuy;

            setSize(420, 360);
            setLocationRelativeTo(parent);
            setResizable(false);
            getContentPane().setBackground(Theme.BG_SECONDARY);
            setLayout(new GridBagLayout());
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 20, 10, 20);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // 1. Title Label
            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            JLabel lblTitle = new JLabel((isBuy ? "BUY" : "SELL") + " ORDER", SwingConstants.CENTER);
            lblTitle.setFont(Theme.FONT_TITLE);
            lblTitle.setForeground(isBuy ? Theme.COLOR_BUY : Theme.COLOR_SELL);
            add(lblTitle, gbc);

            // 2. Stock Name label
            gbc.gridy = 1;
            JLabel lblStock = new JLabel(stock.getSymbol() + " - " + stock.getName(), SwingConstants.CENTER);
            lblStock.setFont(Theme.FONT_SUBTITLE);
            lblStock.setForeground(Theme.TEXT_PRIMARY);
            add(lblStock, gbc);

            // Reset width for field grids
            gbc.gridwidth = 1;
            
            // 3. Price row
            gbc.gridy = 2; gbc.gridx = 0;
            JLabel lblPriceTitle = new JLabel("Current Price:", SwingConstants.LEFT);
            lblPriceTitle.setFont(Theme.FONT_BODY);
            lblPriceTitle.setForeground(Theme.TEXT_MUTED);
            add(lblPriceTitle, gbc);

            gbc.gridx = 1;
            JLabel lblPriceVal = new JLabel(String.format("₹%,.2f", stock.getCurrentPrice()), SwingConstants.RIGHT);
            lblPriceVal.setFont(Theme.FONT_BODY_BOLD);
            lblPriceVal.setForeground(Theme.TEXT_PRIMARY);
            add(lblPriceVal, gbc);

            // 4. Balance/Owned row
            gbc.gridy = 3; gbc.gridx = 0;
            JLabel lblInfoTitle = new JLabel(isBuy ? "Available Cash:" : "Owned Shares:", SwingConstants.LEFT);
            lblInfoTitle.setFont(Theme.FONT_BODY);
            lblInfoTitle.setForeground(Theme.TEXT_MUTED);
            add(lblInfoTitle, gbc);

            gbc.gridx = 1;
            String infoText;
            if (isBuy) {
                infoText = String.format("₹%,.2f", currentUser.getBalance());
            } else {
                Holding h = currentUser.getHoldings().get(stock.getSymbol());
                infoText = String.format("%d shares", (h != null) ? h.getShares() : 0);
            }
            lblInfoValue = new JLabel(infoText, SwingConstants.RIGHT);
            lblInfoValue.setFont(Theme.FONT_BODY_BOLD);
            lblInfoValue.setForeground(Theme.TEXT_PRIMARY);
            add(lblInfoValue, gbc);

            // 5. Quantity field row
            gbc.gridy = 4; gbc.gridx = 0;
            JLabel lblQty = new JLabel("Order Quantity:", SwingConstants.LEFT);
            lblQty.setFont(Theme.FONT_BODY);
            lblQty.setForeground(Theme.TEXT_PRIMARY);
            add(lblQty, gbc);

            gbc.gridx = 1;
            txtQuantity = new JTextField();
            txtQuantity.setFont(Theme.FONT_BODY_BOLD);
            txtQuantity.setBackground(Theme.BG_PRIMARY);
            txtQuantity.setForeground(Theme.TEXT_PRIMARY);
            txtQuantity.setCaretColor(Theme.TEXT_PRIMARY);
            txtQuantity.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            ));
            add(txtQuantity, gbc);

            // 6. Dynamic Total Cost row
            gbc.gridy = 5; gbc.gridx = 0;
            JLabel lblTotalTitle = new JLabel(isBuy ? "Est. Total Cost:" : "Est. Total Proceeds:", SwingConstants.LEFT);
            lblTotalTitle.setFont(Theme.FONT_BODY);
            lblTotalTitle.setForeground(Theme.TEXT_MUTED);
            add(lblTotalTitle, gbc);

            gbc.gridx = 1;
            lblTotalVal = new JLabel("₹0.00", SwingConstants.RIGHT);
            lblTotalVal.setFont(Theme.FONT_TITLE);
            lblTotalVal.setForeground(Theme.TEXT_PRIMARY);
            add(lblTotalVal, gbc);

            // 7. Error warning message label
            gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2;
            lblError = new JLabel(" ", SwingConstants.CENTER);
            lblError.setFont(Theme.FONT_SMALL);
            lblError.setForeground(Theme.COLOR_LOSS);
            add(lblError, gbc);

            // 8. Bottom Buttons (Confirm / Cancel)
            gbc.gridy = 7; gbc.gridwidth = 1;
            CustomButton btnCancel = new CustomButton("Cancel", Theme.BG_CARD, Theme.BORDER_COLOR, Theme.TEXT_PRIMARY);
            btnCancel.addActionListener(e -> dispose());
            add(btnCancel, gbc);

            gbc.gridx = 1;
            btnConfirm = new CustomButton("Confirm Order", 
                isBuy ? Theme.ACCENT : Theme.COLOR_SELL, 
                isBuy ? Theme.ACCENT_HOVER : Theme.COLOR_SELL.darker(), 
                Theme.TEXT_PRIMARY);
            btnConfirm.setEnabled(false);
            btnConfirm.addActionListener(e -> {
                try {
                    qtyResult = Integer.parseInt(txtQuantity.getText().trim());
                    confirmed = true;
                    dispose();
                } catch (NumberFormatException ex) {
                    lblError.setText("Please enter a valid whole number.");
                }
            });
            add(btnConfirm, gbc);

            // Real-time Text Listener for validation
            txtQuantity.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) { validateQuantity(); }
                @Override
                public void removeUpdate(DocumentEvent e) { validateQuantity(); }
                @Override
                public void changedUpdate(DocumentEvent e) { validateQuantity(); }
            });
        }

        private void validateQuantity() {
            String rawText = txtQuantity.getText().trim();
            if (rawText.isEmpty()) {
                lblTotalVal.setText("₹0.00");
                lblError.setText(" ");
                btnConfirm.setEnabled(false);
                return;
            }

            try {
                int qty = Integer.parseInt(rawText);
                if (qty <= 0) {
                    lblTotalVal.setText("₹0.00");
                    lblError.setText("Quantity must be greater than zero.");
                    btnConfirm.setEnabled(false);
                    return;
                }

                double total = qty * stock.getCurrentPrice();
                lblTotalVal.setText(String.format("₹%,.2f", total));

                if (isBuy) {
                    if (total > currentUser.getBalance()) {
                        lblError.setText("Insufficient cash available.");
                        btnConfirm.setEnabled(false);
                    } else {
                        lblError.setText(" ");
                        btnConfirm.setEnabled(true);
                    }
                } else {
                    Holding h = currentUser.getHoldings().get(stock.getSymbol());
                    int owned = (h != null) ? h.getShares() : 0;
                    if (qty > owned) {
                        lblError.setText("Cannot sell more shares than owned.");
                        btnConfirm.setEnabled(false);
                    } else {
                        lblError.setText(" ");
                        btnConfirm.setEnabled(true);
                    }
                }

            } catch (NumberFormatException ex) {
                lblTotalVal.setText("₹0.00");
                lblError.setText("Invalid format. Enter numbers only.");
                btnConfirm.setEnabled(false);
            }
        }

        public boolean isConfirmed() { return confirmed; }
        public int getQuantity() { return qtyResult; }
    }
}
