package com.brainvault.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Dashboard statistic card with custom-painted icon, value, label, and accent color.
 */
public class StatCard extends JPanel {
    private String title;
    private String value;
    private Color accentColor;
    private Icon icon;
    private JLabel valueLabel;

    public StatCard(Icon icon, String title, String value, Color accentColor) {
        this.icon = icon;
        this.title = title;
        this.value = value;
        this.accentColor = accentColor;

        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(30, 41, 59));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        setOpaque(false);
        buildUI();
    }

    private void buildUI() {
        removeAll();

        // Top: icon + title
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        top.add(iconLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(148, 163, 184));
        top.add(titleLabel);

        // Center: big value
        valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(8, 4, 16, 0));

        // Bottom accent line
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        JPanel accentLine = new JPanel();
        accentLine.setBackground(accentColor);
        accentLine.setPreferredSize(new Dimension(60, 3));
        accentLine.setMaximumSize(new Dimension(60, 3));
        JPanel lineWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        lineWrap.setOpaque(false);
        lineWrap.add(accentLine);
        bottomPanel.add(lineWrap, BorderLayout.WEST);

        add(top, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void updateValue(String newValue) {
        this.value = newValue;
        if (valueLabel != null) {
            valueLabel.setText(newValue);
        } else {
            buildUI();
            revalidate();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
