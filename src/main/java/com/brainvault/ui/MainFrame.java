package com.brainvault.ui;

import com.brainvault.ui.components.SidebarNav;

import javax.swing.*;
import java.awt.*;

/**
 * Main application frame with sidebar navigation and CardLayout content.
 */
public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private SidebarNav sidebar;
    private DashboardPanel dashboardPanel;
    private StudentListPanel studentListPanel;
    private StudentProfilePanel profilePanel;
    private GradePanel gradePanel;
    private AttendancePanel attendancePanel;
    private ReportPanel reportPanel;

    public MainFrame() {
        setTitle("BrainVault — Student Record Management System");
        setSize(1300, 800);
        setMinimumSize(new Dimension(1000, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 23, 42));

        // Start with login
        showLogin();
        setLocationRelativeTo(null);
    }

    private void showLogin() {
        getContentPane().removeAll();
        LoginPanel login = new LoginPanel(this::showMainApp);
        getContentPane().add(login, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void showMainApp() {
        getContentPane().removeAll();

        // Sidebar
        sidebar = new SidebarNav(this::showPanel);
        getContentPane().add(sidebar, BorderLayout.WEST);

        // Content area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(15, 23, 42));

        dashboardPanel = new DashboardPanel();
        studentListPanel = new StudentListPanel(this);
        profilePanel = new StudentProfilePanel(this);
        gradePanel = new GradePanel();
        attendancePanel = new AttendancePanel();
        reportPanel = new ReportPanel();

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(studentListPanel, "STUDENTS");
        contentPanel.add(profilePanel, "PROFILE");
        contentPanel.add(gradePanel, "GRADES");
        contentPanel.add(attendancePanel, "ATTENDANCE");
        contentPanel.add(reportPanel, "REPORTS");

        getContentPane().add(contentPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
        sidebar.setActivePanel(name);
        // Refresh data when switching panels
        switch (name) {
            case "DASHBOARD"   -> dashboardPanel.loadStats();
            case "STUDENTS"    -> studentListPanel.loadAllStudents();
            case "GRADES"      -> gradePanel.loadStudents();
            case "ATTENDANCE"  -> attendancePanel.loadStudents();
            case "REPORTS"     -> reportPanel.loadStudents();
        }
    }

    public void openStudentProfile(int studentId) {
        profilePanel.loadStudent(studentId);
        cardLayout.show(contentPanel, "PROFILE");
    }
}
