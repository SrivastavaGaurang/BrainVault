package com.brainvault.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Custom rounded button with hover effects.
 */
public class RoundedButton extends JButton {
    private Color bgColor;
    private Color hoverColor;
    private Color pressColor;
    private Color currentBg;
    private int radius;

    public RoundedButton(String text, Color bg, Color hover) {
        super(text);
        this.bgColor = bg;
        this.hoverColor = hover;
        this.pressColor = hover.darker();
        this.currentBg = bg;
        this.radius = 10;

        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(140, 38));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                currentBg = hoverColor;
                repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                currentBg = bgColor;
                repaint();
            }
            @Override
            public void mousePressed(MouseEvent e) {
                currentBg = pressColor;
                repaint();
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                currentBg = hoverColor;
                repaint();
            }
        });
    }

    public RoundedButton(String text) {
        this(text, new Color(99, 102, 241), new Color(79, 70, 229));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(currentBg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
