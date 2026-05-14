package com.brainvault.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Factory for custom-painted Swing icons.
 * These render via Graphics2D — no font/emoji dependencies.
 */
public class IconFactory {

    /**
     * Dashboard icon — 4 small bars (bar chart shape)
     */
    public static Icon dashboard(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                int w = size / 5;
                g2.fillRoundRect(x, y + size / 2, w, size / 2, 2, 2);
                g2.fillRoundRect(x + w + 2, y + size / 4, w, size * 3 / 4, 2, 2);
                g2.fillRoundRect(x + 2 * (w + 2), y + size / 3, w, size * 2 / 3, 2, 2);
                g2.fillRoundRect(x + 3 * (w + 2), y + 2, w, size - 2, 2, 2);
                g2.dispose();
            }
        };
    }

    /**
     * Students icon — two person silhouettes
     */
    public static Icon students(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                // Front person
                int headR = size / 5;
                g2.fillOval(x + size / 3 - headR, y + 2, headR * 2, headR * 2);
                g2.fillRoundRect(x + size / 6, y + headR * 2 + 3, size / 3 + 2, size / 3, 4, 4);
                // Back person (offset right, slightly transparent)
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 160));
                g2.fillOval(x + size / 2, y + 2, headR * 2, headR * 2);
                g2.fillRoundRect(x + size / 2 - headR / 2, y + headR * 2 + 3, size / 3 + 2, size / 3, 4, 4);
                g2.dispose();
            }
        };
    }

    /**
     * Grades icon — a star
     */
    public static Icon grades(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                int cx = x + size / 2, cy = y + size / 2;
                int outer = size / 2 - 1, inner = size / 5;
                int[] xPoints = new int[10];
                int[] yPoints = new int[10];
                for (int i = 0; i < 10; i++) {
                    double angle = Math.PI / 2 + i * Math.PI / 5;
                    int r = (i % 2 == 0) ? outer : inner;
                    xPoints[i] = cx + (int) (r * Math.cos(angle));
                    yPoints[i] = cy - (int) (r * Math.sin(angle));
                }
                g2.fillPolygon(xPoints, yPoints, 10);
                g2.dispose();
            }
        };
    }

    /**
     * Attendance icon — a checkmark in a box
     */
    public static Icon attendance(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
                g2.fillRoundRect(x + 1, y + 1, size - 2, size - 2, 4, 4);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect(x + 1, y + 1, size - 2, size - 2, 4, 4);
                // Checkmark
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + size / 4, y + size / 2, x + size * 2 / 5, y + size * 3 / 4 - 1);
                g2.drawLine(x + size * 2 / 5, y + size * 3 / 4 - 1, x + size * 3 / 4, y + size / 4 + 1);
                g2.dispose();
            }
        };
    }

    /**
     * Reports icon — a document with lines
     */
    public static Icon reports(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int pad = size / 6;
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
                g2.fillRoundRect(x + pad, y, size - pad * 2, size, 3, 3);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x + pad, y, size - pad * 2, size, 3, 3);
                // Text lines
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int lx = x + pad + 3, lw = size - pad * 2 - 6;
                g2.drawLine(lx, y + size / 4, lx + lw, y + size / 4);
                g2.drawLine(lx, y + size / 2, lx + lw * 3 / 4, y + size / 2);
                g2.drawLine(lx, y + size * 3 / 4, lx + lw / 2, y + size * 3 / 4);
                g2.dispose();
            }
        };
    }

    /**
     * Colored circle icon for stat cards
     */
    public static Icon circle(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                g2.fillOval(x, y, size, size);
                g2.setColor(color);
                g2.fillOval(x + size / 4, y + size / 4, size / 2, size / 2);
                g2.dispose();
            }
        };
    }

    /**
     * BrainVault logo icon — a hexagonal brain-like shape
     */
    public static Icon logo(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Outer hexagon
                int cx = x + size / 2, cy = y + size / 2;
                int r = size / 2 - 2;
                int[] xp = new int[6], yp = new int[6];
                for (int i = 0; i < 6; i++) {
                    double angle = Math.PI / 6 + i * Math.PI / 3;
                    xp[i] = cx + (int) (r * Math.cos(angle));
                    yp[i] = cy - (int) (r * Math.sin(angle));
                }
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillPolygon(xp, yp, 6);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f));
                g2.drawPolygon(xp, yp, 6);
                // Inner brain-like curves
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(cx - r / 2, cy - r / 2 - 1, r / 2, r, 0, 180);
                g2.drawArc(cx, cy - r / 2 - 1, r / 2, r, 0, 180);
                g2.dispose();
            }
        };
    }
}
