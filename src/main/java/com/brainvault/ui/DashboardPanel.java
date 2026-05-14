package com.brainvault.ui;

import com.brainvault.dao.StudentDAO;
import com.brainvault.service.AttendanceService;
import com.brainvault.service.GradeService;
import com.brainvault.service.StudentService;
import com.brainvault.ui.components.BarChart;
import com.brainvault.ui.components.DonutChart;
import com.brainvault.ui.components.IconFactory;
import com.brainvault.ui.components.StatCard;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dashboard panel showing summary statistics and charts.
 */
public class DashboardPanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private StatCard totalCard, activeCard, gpaCard, attendCard;
    private BarChart gpaChart;
    private DonutChart deptChart;

    public DashboardPanel() {
        setBackground(BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Overview of your institution");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        header.add(subtitle, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        // Main scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Stats cards row
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsPanel.setPreferredSize(new Dimension(0, 110));

        Color indigo = new Color(99, 102, 241);
        Color green = new Color(34, 197, 94);
        Color yellow = new Color(234, 179, 8);
        Color red = new Color(239, 68, 68);

        totalCard = new StatCard(IconFactory.students(24, indigo), "Total Students", "...", indigo);
        activeCard = new StatCard(IconFactory.attendance(24, green), "Active Students", "...", green);
        gpaCard = new StatCard(IconFactory.grades(24, yellow), "Class Avg GPA", "...", yellow);
        attendCard = new StatCard(IconFactory.dashboard(24, red), "Avg Attendance", "...", red);

        statsPanel.add(totalCard);
        statsPanel.add(activeCard);
        statsPanel.add(gpaCard);
        statsPanel.add(attendCard);
        content.add(statsPanel);

        // Charts row
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        chartsPanel.setOpaque(false);
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        chartsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        chartsPanel.setPreferredSize(new Dimension(0, 280));

        gpaChart = new BarChart("Semester-wise GPA");
        gpaChart.setBarColor(indigo);
        gpaChart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85)),
            BorderFactory.createEmptyBorder(8, 5, 8, 5)
        ));

        deptChart = new DonutChart("Students by Department");
        deptChart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        chartsPanel.add(gpaChart);
        chartsPanel.add(deptChart);
        content.add(chartsPanel);

        // Quick info card
        JPanel quickCard = new JPanel(new BorderLayout());
        quickCard.setBackground(CARD_BG);
        quickCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        quickCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JLabel qTitle = new JLabel("Quick Guide");
        qTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        qTitle.setForeground(Color.WHITE);

        JTextArea qText = new JTextArea(
            "Students  \u2192  Add, edit, and manage student records\n" +
            "Grades      \u2192  Record marks, track GPA & CGPA per semester\n" +
            "Attendance  \u2192  Mark daily attendance, view percentage breakdowns\n" +
            "Reports     \u2192  Generate professional PDF transcripts & CSV exports"
        );
        qText.setEditable(false);
        qText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        qText.setForeground(new Color(148, 163, 184));
        qText.setBackground(CARD_BG);
        qText.setLineWrap(true);
        qText.setWrapStyleWord(true);
        qText.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        quickCard.add(qTitle, BorderLayout.NORTH);
        quickCard.add(qText, BorderLayout.CENTER);
        content.add(quickCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        loadStats();
    }

    public void loadStats() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int total, active;
            double gpa, attend;
            Map<Integer, Double> semGpas = new LinkedHashMap<>();
            Map<String, Double> deptCounts = new LinkedHashMap<>();

            @Override
            protected Void doInBackground() {
                try {
                    StudentService ss = new StudentService();
                    total = ss.getTotalCount();
                    active = ss.getActiveCount();
                    gpa = new GradeService().getClassAverage();
                    attend = new AttendanceService().getClassAverage();
                    // Department distribution
                    for (String dept : ss.getDepartments()) {
                        deptCounts.put(dept, deptCounts.getOrDefault(dept, 0.0) + 1);
                    }
                    // Count students per department via search
                    deptCounts.clear();
                    var allStudents = ss.getAll();
                    for (var s : allStudents) {
                        String d = s.getDepartment() != null ? s.getDepartment() : "Unknown";
                        deptCounts.merge(d, 1.0, Double::sum);
                    }
                    // Get semester GPAs (using first student with grades as sample)
                    GradeService gs = new GradeService();
                    for (var s : allStudents) {
                        var gpas = gs.getGPABySemester(s.getId());
                        if (!gpas.isEmpty()) {
                            for (var e : gpas.entrySet()) {
                                semGpas.put(e.getKey(), e.getValue());
                            }
                            break; // Use first student with data
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                totalCard.updateValue(String.valueOf(total));
                activeCard.updateValue(String.valueOf(active));
                gpaCard.updateValue(gpa > 0 ? String.format("%.2f", gpa) : "N/A");
                attendCard.updateValue(attend > 0 ? String.format("%.1f%%", attend) : "N/A");

                // Update charts
                if (!semGpas.isEmpty()) {
                    Map<String, Double> chartData = new LinkedHashMap<>();
                    for (var e : semGpas.entrySet()) {
                        chartData.put("Sem " + e.getKey(), e.getValue());
                    }
                    gpaChart.setData(chartData);
                }

                if (!deptCounts.isEmpty()) {
                    deptChart.setData(deptCounts);
                    deptChart.setCenterText(total + " total");
                }
            }
        };
        worker.execute();
    }
}
