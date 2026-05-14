package com.brainvault.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Custom-painted donut/pie chart using Java2D.
 */
public class DonutChart extends JPanel {
    private Map<String, Double> data = new LinkedHashMap<>();
    private String title = "";
    private String centerText = "";
    private static final Color BG = new Color(30, 41, 59);
    private static final Color TEXT_COLOR = new Color(148, 163, 184);

    private static final Color[] PALETTE = {
        new Color(99, 102, 241),   // Indigo
        new Color(34, 197, 94),    // Green
        new Color(234, 179, 8),    // Yellow
        new Color(239, 68, 68),    // Red
        new Color(168, 85, 247),   // Purple
        new Color(6, 182, 212),    // Cyan
        new Color(249, 115, 22),   // Orange
        new Color(236, 72, 153),   // Pink
    };

    public DonutChart(String title) {
        this.title = title;
        setBackground(BG);
        setPreferredSize(new Dimension(300, 250));
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    public void setCenterText(String text) {
        this.centerText = text;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int w = getWidth(), h = getHeight();

        // Title
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString(title, 15, 25);

        if (data.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(TEXT_COLOR);
            g2.drawString("No data available", w / 2 - 50, h / 2);
            g2.dispose();
            return;
        }

        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total <= 0) { g2.dispose(); return; }

        // Donut dimensions
        int chartSize = Math.min(w - 40, h - 80);
        int cx = 20, cy = 35;
        int donutThickness = chartSize / 4;

        // Draw arcs
        int startAngle = 90;
        int i = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int arcAngle = (int) Math.round(360.0 * entry.getValue() / total);
            if (i == data.size() - 1) arcAngle = 360 - (startAngle - 90); // fix rounding

            g2.setColor(PALETTE[i % PALETTE.length]);
            g2.fillArc(cx, cy, chartSize, chartSize, startAngle, -arcAngle);
            startAngle -= arcAngle;
            i++;
        }

        // Inner circle (creates donut hole)
        g2.setColor(BG);
        int innerSize = chartSize - donutThickness * 2;
        g2.fillOval(cx + donutThickness, cy + donutThickness, innerSize, innerSize);

        // Center text
        if (!centerText.isEmpty()) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            int tw = g2.getFontMetrics().stringWidth(centerText);
            g2.drawString(centerText, cx + chartSize / 2 - tw / 2, cy + chartSize / 2 + 6);
        }

        // Legend (right side if space, else below)
        int legendX = cx + chartSize + 15;
        int legendY = cy + 15;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        i = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            if (legendX + 100 > w) { // Not enough horizontal space
                legendX = 20;
                legendY = cy + chartSize + 15;
            }
            g2.setColor(PALETTE[i % PALETTE.length]);
            g2.fillRoundRect(legendX, legendY + i * 20, 10, 10, 3, 3);
            g2.setColor(TEXT_COLOR);
            String label = entry.getKey() + " (" + String.format("%.0f", entry.getValue()) + ")";
            g2.drawString(label, legendX + 15, legendY + i * 20 + 10);
            i++;
        }

        g2.dispose();
    }
}
