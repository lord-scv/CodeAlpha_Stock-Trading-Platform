package com.codealpha.stocktrading.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * A custom JPanel with rounded corners, customizable background color, and borders.
 */
public class CustomPanel extends JPanel {
    private Color backgroundColor;
    private Color borderColor;
    private int borderWidth = 0;
    private int cornerRadius = 16;

    public CustomPanel() {
        this(Theme.BG_SECONDARY, 16);
    }

    public CustomPanel(Color bgColor, int cornerRadius) {
        super();
        this.backgroundColor = bgColor;
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    public CustomPanel(LayoutManager layout) {
        super(layout);
        this.backgroundColor = Theme.BG_SECONDARY;
        setOpaque(false);
    }

    public void setBackgroundColor(Color bgColor) {
        this.backgroundColor = bgColor;
        repaint();
    }

    public void setBorderColor(Color borderColor, int borderWidth) {
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
        repaint();
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill background
        if (backgroundColor != null) {
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        }

        // Draw border if specified
        if (borderColor != null && borderWidth > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new java.awt.BasicStroke(borderWidth));
            // Adjust coordinates to avoid clipping on borders
            int offset = borderWidth / 2;
            g2.drawRoundRect(offset, offset, getWidth() - borderWidth, getHeight() - borderWidth, cornerRadius, cornerRadius);
        }

        g2.dispose();
    }
}
