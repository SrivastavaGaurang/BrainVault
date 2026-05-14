package com.brainvault;

import com.brainvault.config.DBConnection;
import com.brainvault.ui.MainFrame;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.awt.*;

/**
 * BrainVault — Student Record Management System
 * Application entry point.
 */
public class Main {
    public static void main(String[] args) {
        // Set FlatLaf dark theme
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 6);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("TabbedPane.selectedBackground", new Color(30, 41, 59));
            UIManager.put("TabbedPane.selectedForeground", Color.WHITE);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
        } catch (Exception e) {
            System.err.println("Failed to set FlatLaf theme: " + e.getMessage());
        }

        // Ensure DB pool is shut down on exit
        Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::shutdown));

        // Launch on EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
