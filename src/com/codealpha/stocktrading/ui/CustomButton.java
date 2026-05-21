package com.codealpha.stocktrading.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 * A custom modern flat button with rounded corners, custom hover states, and smooth rendering.
 */
public class CustomButton extends JButton {
    private Color bgNormal;
    private Color bgHover;
    private Color bgPressed;
    private final Color textNormal;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 12;

    public CustomButton(String text) {
        this(text, Theme.ACCENT, Theme.ACCENT_HOVER, Theme.TEXT_PRIMARY);
    }

    public CustomButton(String text, Color bgNormal, Color bgHover, Color textNormal) {
        super(text);
        this.bgNormal = bgNormal;
        this.bgHover = bgHover;
        this.bgPressed = bgNormal.darker();
        this.textNormal = textNormal;

        // Customise base button properties
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(textNormal);
        setFont(Theme.FONT_SUBTITLE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setOpaque(false);

        // Add mouse listeners for hover and click events
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    isHovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    isHovered = false;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = false;
                    repaint();
                }
            }
        });
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public void setColors(Color normal, Color hover) {
        this.bgNormal = normal;
        this.bgHover = hover;
        this.bgPressed = normal.darker();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Determine background color based on button state
        Color backgroundColor;
        if (!isEnabled()) {
            backgroundColor = Theme.BORDER_COLOR;
            setForeground(Theme.TEXT_MUTED);
        } else {
            setForeground(textNormal);
            if (isPressed) {
                backgroundColor = bgPressed;
            } else if (isHovered) {
                backgroundColor = bgHover;
            } else {
                backgroundColor = bgNormal;
            }
        }

        // Draw rounded rectangle background
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        g2.dispose();
        
        // Let standard Swing render text & icon on top
        super.paintComponent(g);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        // Add padding
        return new Dimension(d.width + 24, d.height + 12);
    }
}
