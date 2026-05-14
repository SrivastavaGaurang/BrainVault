package com.brainvault.ui;

import com.brainvault.model.Grade;
import com.brainvault.model.Student;
import com.brainvault.service.AttendanceService;
import com.brainvault.service.GradeService;
import com.brainvault.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Student profile panel showing detailed student info, grades, and attendance.
 */
public class StudentProfilePanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private final MainFrame frame;

    public StudentProfilePanel(MainFrame frame) {
        this.frame = frame;
        setBackground(BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
    }

    public void loadStudent(int studentId) {
        removeAll();
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            Student student;
            List<Grade> grades;
            Map<String, Double> attendance;
            double cgpa;

            @Override
            protected Void doInBackground() throws Exception {
                student = new StudentService().getById(studentId);
                grades = new GradeService().getFullTranscript(studentId);
                attendance = new AttendanceService().getPercentage(studentId);
                cgpa = new GradeService().getCGPA(studentId);
                return null;
            }

            @Override
            protected void done() {
                if (student == null) return;
                buildProfileUI(student, grades, attendance, cgpa);
                revalidate();
                repaint();
            }
        };
        w.execute();
    }

    private void buildProfileUI(Student s, List<Grade> grades, Map<String, Double> attendance, double cgpa) {
        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        
        JButton backBtn = new JButton("← Back to Students");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        backBtn.setForeground(new Color(99, 102, 241));
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> frame.showPanel("STUDENTS"));
        
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backPanel.setOpaque(false);
        backPanel.add(backBtn);
        topBar.add(backPanel, BorderLayout.WEST);

        // Export ID Card Button
        JButton exportBtn = new JButton("🪪 Export ID Card");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportBtn.setBackground(new Color(99, 102, 241));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setFocusPainted(false);
        exportBtn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        exportBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        exportBtn.addActionListener(e -> exportIdCard(s));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(exportBtn);
        topBar.add(actionPanel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Main content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Header card with student info
        JPanel headerCard = new JPanel(new BorderLayout());
        headerCard.setBackground(CARD_BG);
        headerCard.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        // Left: Name + details
        JPanel infoLeft = new JPanel();
        infoLeft.setLayout(new BoxLayout(infoLeft, BoxLayout.Y_AXIS));
        infoLeft.setOpaque(false);

        JLabel nameLabel = new JLabel(s.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(Color.WHITE);
        infoLeft.add(nameLabel);

        JLabel rollLabel = new JLabel(s.getRollNumber() + "  •  " + s.getDepartment() + "  •  Batch " + s.getBatchYear());
        rollLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rollLabel.setForeground(new Color(148, 163, 184));
        infoLeft.add(rollLabel);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        badges.setOpaque(false);
        badges.add(createBadge(s.getStatus(), "ACTIVE".equals(s.getStatus()) ? new Color(34, 197, 94) : new Color(239, 68, 68)));
        badges.add(createBadge(String.format("CGPA: %.2f", cgpa), new Color(99, 102, 241)));
        if (s.getEmail() != null) badges.add(createBadge(s.getEmail(), new Color(71, 85, 105)));
        infoLeft.add(badges);

        headerCard.add(infoLeft, BorderLayout.CENTER);
        content.add(headerCard);
        content.add(Box.createVerticalStrut(15));

        // Tabbed pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(Color.WHITE);

        // Tab 1: Grades
        JPanel gradesTab = buildGradesTab(grades);
        tabs.addTab("📝 Academic Records", gradesTab);

        // Tab 2: Attendance
        JPanel attendTab = buildAttendanceTab(attendance);
        tabs.addTab("📅 Attendance", attendTab);

        // Tab 3: Personal Info
        JPanel personalTab = buildPersonalTab(s);
        tabs.addTab("👤 Personal Info", personalTab);

        content.add(tabs);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildGradesTab(List<Grade> grades) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] cols = {"Semester", "Subject", "Marks", "Max", "Percentage", "Grade"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        for (Grade g : grades) {
            model.addRow(new Object[]{
                g.getSemester(), g.getSubjectName(),
                String.format("%.1f", g.getMarks()), String.format("%.1f", g.getMaxMarks()),
                String.format("%.1f%%", g.getPercentage()), g.getGradeLetter()
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.WHITE);
        table.setBackground(CARD_BG);
        table.setGridColor(new Color(51, 65, 85));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(new Color(51, 65, 85));
        th.setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CARD_BG);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAttendanceTab(Map<String, Double> attendance) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        if (attendance.isEmpty()) {
            JLabel noData = new JLabel("No attendance data available.");
            noData.setForeground(new Color(148, 163, 184));
            panel.add(noData);
        } else {
            for (Map.Entry<String, Double> entry : attendance.entrySet()) {
                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

                JLabel name = new JLabel(entry.getKey());
                name.setForeground(Color.WHITE);
                name.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                name.setPreferredSize(new Dimension(200, 25));

                JProgressBar bar = new JProgressBar(0, 100);
                bar.setValue(entry.getValue().intValue());
                bar.setStringPainted(true);
                bar.setString(String.format("%.1f%%", entry.getValue()));
                bar.setFont(new Font("Segoe UI", Font.BOLD, 11));
                bar.setBackground(new Color(51, 65, 85));
                bar.setForeground(entry.getValue() >= 75 ? new Color(34, 197, 94) : new Color(239, 68, 68));

                row.add(name, BorderLayout.WEST);
                row.add(bar, BorderLayout.CENTER);
                panel.add(row);
                panel.add(Box.createVerticalStrut(8));
            }
        }
        return panel;
    }

    private JPanel buildPersonalTab(Student s) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 15);

        int row = 0;
        addInfoRow(panel, gbc, row++, "Full Name", s.getName());
        addInfoRow(panel, gbc, row++, "Roll Number", s.getRollNumber());
        addInfoRow(panel, gbc, row++, "Email", s.getEmail() != null ? s.getEmail() : "N/A");
        addInfoRow(panel, gbc, row++, "Phone", s.getPhone() != null ? s.getPhone() : "N/A");
        addInfoRow(panel, gbc, row++, "Date of Birth", s.getDob() != null ? s.getDob().toString() : "N/A");
        addInfoRow(panel, gbc, row++, "Gender", s.getGender() != null ? s.getGender() : "N/A");
        addInfoRow(panel, gbc, row++, "Department", s.getDepartment());
        addInfoRow(panel, gbc, row++, "Batch Year", String.valueOf(s.getBatchYear()));
        addInfoRow(panel, gbc, row++, "Address", s.getAddress() != null ? s.getAddress() : "N/A");
        addInfoRow(panel, gbc, row, "Status", s.getStatus());

        return panel;
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel l = new JLabel(label + ":");
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(148, 163, 184));
        panel.add(l, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        v.setForeground(Color.WHITE);
        panel.add(v, gbc);
    }

    private JLabel createBadge(String text, Color bg) {
        JLabel badge = new JLabel(" " + text + " ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(bg);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return badge;
    }

    private void exportIdCard(Student student) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save ID Card");
        chooser.setSelectedFile(new File(student.getRollNumber() + "_ID_Card.png"));
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Images", "png"));
        
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getParentFile(), file.getName() + ".png");
            }
            try {
                com.brainvault.util.IdCardGenerator.generate(student, file);
                JOptionPane.showMessageDialog(this, "ID Card exported successfully to:\n" + file.getAbsolutePath(), 
                                              "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error generating ID Card: " + ex.getMessage(), 
                                              "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
