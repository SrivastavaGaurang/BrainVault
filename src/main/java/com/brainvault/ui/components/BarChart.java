package com.brainvault.ui.components;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Custom-painted bar chart component using Java2D.
 */
public class BarChart extends JPanel {
    private Map<String, Double> data = new LinkedHashMap<>();
    private String title = "";
    private double maxValue = 10;
    private Color barColor = new Color(99, 102, 241);
    private static final Color BG = new Color(30, 41, 59);
    private static final Color GRID = new Color(51, 65, 85);
    private static final Color TEXT_COLOR = new Color(148, 163, 184);

    public BarChart(String title) {
        this.title = title;
        setBackground(BG);
        setPreferredSize(new Dimension(400, 250));
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        this.maxValue = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(10);
        if (maxValue <= 0) maxValue = 10;
        repaint();
    }

    public void setBarColor(Color c) { this.barColor = c; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        int w = getWidth(), h = getHeight();
        int padLeft = 40, padRight = 20, padTop = 45, padBottom = 30;
        int chartW = w - padLeft - padRight;
        int chartH = h - padTop - padBottom;

        // Title
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString(title, padLeft, 20);

        if (data.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(TEXT_COLOR);
            g2.drawString("No data available", w / 2 - 50, h / 2);
            g2.dispose();
            return;
        }

        // Grid lines
        g2.setColor(GRID);
        g2.setStroke(new BasicStroke(1f));
        int gridLines = 5;
        for (int i = 0; i <= gridLines; i++) {
            int y = padTop + (chartH * i / gridLines);
            g2.drawLine(padLeft, y, padLeft + chartW, y);
            // Y-axis labels
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(TEXT_COLOR);
            double val = maxValue * (gridLines - i) / gridLines;
            g2.drawString(String.format("%.1f", val), 5, y + 4);
            g2.setColor(GRID);
        }

        // Bars
        int barCount = data.size();
        int barWidth = Math.min(chartW / barCount - 10, 40); // sleeker bars
        int gap = (chartW - barWidth * barCount) / (barCount + 1);
        int i = 0;

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int x = padLeft + gap + i * (barWidth + gap);
            double ratio = entry.getValue() / maxValue;
            int barH = (int) (chartH * ratio);
            int y = padTop + chartH - barH;

            // Bar gradient
            GradientPaint gp = new GradientPaint(x, y, barColor, x, padTop + chartH,
                    new Color(barColor.getRed(), barColor.getGreen(), barColor.getBlue(), 120));
            g2.setPaint(gp);
            g2.fillRoundRect(x, y, barWidth, barH, 4, 4);

            // Value on top
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            String valStr = String.format("%.1f", entry.getValue());
            int tw = g2.getFontMetrics().stringWidth(valStr);
            g2.drawString(valStr, x + barWidth / 2 - tw / 2, y - 5);

            // X-axis label
            g2.setColor(TEXT_COLOR);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String label = entry.getKey().length() > 8 ? entry.getKey().substring(0, 7) + ".." : entry.getKey();
            tw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, x + barWidth / 2 - tw / 2, padTop + chartH + 18);

            i++;
        }

        g2.dispose();
    }
}
