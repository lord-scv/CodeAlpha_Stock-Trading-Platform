import com.codealpha.stocktrading.model.User;
import com.codealpha.stocktrading.ui.StockTradingPlatform;
import com.codealpha.stocktrading.utils.FileHandler;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Stock Trading Platform application.
 */
public class Main {
    public static void main(String[] args) {
        // Set System Look & Feel for native OS styling on standard components (e.g. Scrollbars, Dialogs)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to cross-platform Look and Feel silently
        }

        // Run GUI startup routines
        SwingUtilities.invokeLater(() -> {
            String username = promptForUsername();
            if (username == null) {
                // User cancelled the login prompt
                System.exit(0);
            }

            User user = null;
            try {
                // Attempt to load existing user portfolio from file I/O
                user = FileHandler.loadUser(username);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                    "Warning: Failed to load portfolio file.\nCreating a new session instead.\nError: " + e.getMessage(),
                    "Load Warning",
                    JOptionPane.WARNING_MESSAGE);
            }

            if (user == null) {
                // Create a new portfolio session with standard starting capital of ₹10,000
                user = new User(username, 10000.00);
                JOptionPane.showMessageDialog(null,
                    String.format("Welcome, %s!\nA new trading account has been created with a starting balance of ₹10,000.00.", username),
                    "Account Created",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Notify that historical session was recovered
                JOptionPane.showMessageDialog(null,
                    String.format("Welcome back, %s!\nYour portfolio has been recovered successfully.\nCash Balance: ₹%,.2f", username, user.getBalance()),
                    "Session Restored",
                    JOptionPane.INFORMATION_MESSAGE);
            }

            // Launch main application frame
            StockTradingPlatform platform = new StockTradingPlatform(user);
            platform.setVisible(true);
        });
    }

    /**
     * Prompts for username via a simple input dialog. Loops until valid input is received or user cancels.
     */
    private static String promptForUsername() {
        while (true) {
            String input = JOptionPane.showInputDialog(null,
                "Enter your username to load or create a trading portfolio:",
                "Stock Trading Platform Login",
                JOptionPane.QUESTION_MESSAGE);

            if (input == null) {
                // Clicked cancel or closed dialog
                return null;
            }

            String username = input.trim();
            if (!username.isEmpty()) {
                // Strip invalid characters for filename compatibility (keep alphanumeric, space, underscore, dash)
                username = username.replaceAll("[^a-zA-Z0-9_ \\-]", "");
                username = username.trim();
                if (!username.isEmpty()) {
                    return username;
                }
            }

            // Show error if invalid or empty
            JOptionPane.showMessageDialog(null,
                "Please enter a valid, non-empty username.",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
