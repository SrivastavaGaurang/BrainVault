package com.brainvault.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Dark navy sidebar with navigation items, custom-painted icons, and hover effects.
 */
public class SidebarNav extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color ACTIVE_BG = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(99, 102, 241);
    private static final Color TEXT = new Color(148, 163, 184);
    private static final Color TEXT_HOVER = Color.WHITE;

    private JButton activeButton = null;
    private final java.util.function.Consumer<String> navigator;
    private final Map<String, JButton> panelButtons = new HashMap<>();

    public SidebarNav(java.util.function.Consumer<String> navigator) {
        this.navigator = navigator;
        setBackground(BG);
        setPreferredSize(new Dimension(230, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(30, 41, 59)));

        // Logo area
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(24, 8, 20, 0));
        logoPanel.setMaximumSize(new Dimension(230, 70));

        JLabel logoIcon = new JLabel(IconFactory.logo(30, ACCENT));
        logoPanel.add(logoIcon);

        JLabel logo = new JLabel("BrainVault");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logoPanel.add(logo);
        add(logoPanel);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(51, 65, 85));
        sep.setMaximumSize(new Dimension(200, 2));
        add(sep);
        add(Box.createVerticalStrut(12));

        // Nav items with custom-painted icons
        addNavItem(IconFactory.dashboard(18, TEXT), IconFactory.dashboard(18, TEXT_HOVER),
                   "Dashboard", "DASHBOARD");
        addNavItem(IconFactory.students(18, TEXT), IconFactory.students(18, TEXT_HOVER),
                   "Students", "STUDENTS");
        addNavItem(IconFactory.grades(18, TEXT), IconFactory.grades(18, TEXT_HOVER),
                   "Grades", "GRADES");
        addNavItem(IconFactory.attendance(18, TEXT), IconFactory.attendance(18, TEXT_HOVER),
                   "Attendance", "ATTENDANCE");
        addNavItem(IconFactory.reports(18, TEXT), IconFactory.reports(18, TEXT_HOVER),
                   "Reports", "REPORTS");

        add(Box.createVerticalGlue());

        // Bottom section
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(51, 65, 85));
        sep2.setMaximumSize(new Dimension(200, 2));
        add(sep2);

        JLabel version = new JLabel("  v1.0.0");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        version.setForeground(new Color(71, 85, 105));
        version.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 0));
        version.setAlignmentX(LEFT_ALIGNMENT);
        add(version);

        // Set dashboard as active by default
        setActivePanel("DASHBOARD");
    }

    private void addNavItem(Icon normalIcon, Icon hoverIcon, String label, String panelName) {
        JButton btn = new JButton("  " + label);
        btn.setIcon(normalIcon);
        btn.setIconTextGap(10);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT);
        btn.setBackground(BG);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setMaximumSize(new Dimension(230, 44));
        btn.setPreferredSize(new Dimension(230, 44));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setIcon(hoverIcon);
                    btn.setForeground(TEXT_HOVER);
                    btn.setOpaque(true);
                    btn.setBackground(ACTIVE_BG);
                    btn.repaint();
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setIcon(normalIcon);
                    btn.setForeground(TEXT);
                    btn.setOpaque(false);
                    btn.repaint();
                }
            }
        });

        btn.addActionListener(e -> {
            setActive(btn, hoverIcon);
            navigator.accept(panelName);
        });

        panelButtons.put(panelName, btn);
        add(btn);
        add(Box.createVerticalStrut(4));
    }

    private void setActive(JButton btn, Icon activeIcon) {
        if (activeButton != null) {
            activeButton.setForeground(TEXT);
            activeButton.setOpaque(false);
            // Reset icon to normal
            for (var entry : panelButtons.entrySet()) {
                if (panelButtons.get(entry.getKey()) == activeButton) {
                    activeButton.setIcon(getNormalIcon(entry.getKey()));
                    break;
                }
            }
            activeButton.repaint();
        }
        activeButton = btn;
        btn.setIcon(activeIcon);
        btn.setForeground(TEXT_HOVER);
        btn.setOpaque(true);
        btn.setBackground(ACCENT);
        btn.repaint();
    }

    private Icon getNormalIcon(String panelName) {
        return switch (panelName) {
            case "DASHBOARD" -> IconFactory.dashboard(18, TEXT);
            case "STUDENTS" -> IconFactory.students(18, TEXT);
            case "GRADES" -> IconFactory.grades(18, TEXT);
            case "ATTENDANCE" -> IconFactory.attendance(18, TEXT);
            case "REPORTS" -> IconFactory.reports(18, TEXT);
            default -> null;
        };
    }

    private Icon getActiveIcon(String panelName) {
        return switch (panelName) {
            case "DASHBOARD" -> IconFactory.dashboard(18, TEXT_HOVER);
            case "STUDENTS" -> IconFactory.students(18, TEXT_HOVER);
            case "GRADES" -> IconFactory.grades(18, TEXT_HOVER);
            case "ATTENDANCE" -> IconFactory.attendance(18, TEXT_HOVER);
            case "REPORTS" -> IconFactory.reports(18, TEXT_HOVER);
            default -> null;
        };
    }

    public void setActivePanel(String panelName) {
        JButton btn = panelButtons.get(panelName);
        if (btn != null) setActive(btn, getActiveIcon(panelName));
    }
}
