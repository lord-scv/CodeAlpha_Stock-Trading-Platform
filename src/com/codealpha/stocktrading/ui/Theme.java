package com.codealpha.stocktrading.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 * Defines the design system tokens including colors, fonts, and borders.
 */
public class Theme {
    // Curated Color Palette (Dark Mode slate theme)
    public static final Color BG_PRIMARY = new Color(11, 15, 25);     // Deep dark navy
    public static final Color BG_SECONDARY = new Color(21, 30, 46);   // Card & secondary dark slate
    public static final Color BG_CARD = new Color(30, 41, 59);        // Raised panel slate
    public static final Color ACCENT = new Color(99, 102, 241);       // Indigo accent
    public static final Color ACCENT_HOVER = new Color(79, 70, 229);  // Darker indigo for hover
    
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252); // Off-white
    public static final Color TEXT_MUTED = new Color(148, 163, 184);   // Cool grey
    
    public static final Color COLOR_GAIN = new Color(16, 185, 129);    // Emerald green
    public static final Color COLOR_GAIN_MUTED = new Color(20, 83, 45, 40); // Soft green background
    
    public static final Color COLOR_LOSS = new Color(239, 68, 68);     // Rose red
    public static final Color COLOR_LOSS_MUTED = new Color(153, 27, 27, 40); // Soft red background
    
    public static final Color COLOR_BUY = new Color(59, 130, 246);     // Bright blue
    public static final Color COLOR_BUY_MUTED = new Color(30, 58, 138, 40);  // Soft blue background
    
    public static final Color COLOR_SELL = new Color(249, 115, 22);    // Orange
    public static final Color COLOR_SELL_MUTED = new Color(124, 45, 18, 40); // Soft orange background

    public static final Color BORDER_COLOR = new Color(51, 65, 85);    // Slate border
    
    // Typography
    public static final Font FONT_LARGE_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);

    // Padding & Margins
    public static final Border PADDING_SMALL = new EmptyBorder(4, 8, 4, 8);
    public static final Border PADDING_MEDIUM = new EmptyBorder(8, 16, 8, 16);
    public static final Border PADDING_LARGE = new EmptyBorder(16, 24, 16, 24);
}
