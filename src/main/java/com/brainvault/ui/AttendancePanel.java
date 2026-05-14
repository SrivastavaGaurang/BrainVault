package com.brainvault.ui;

import com.brainvault.dao.SubjectDAO;
import com.brainvault.model.Attendance;
import com.brainvault.model.Student;
import com.brainvault.model.Subject;
import com.brainvault.service.AttendanceService;
import com.brainvault.service.StudentService;
import com.brainvault.ui.components.RoundedButton;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Attendance panel — mark attendance and view history.
 */
public class AttendancePanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private JComboBox<Student> studentBox;
    private JTable historyTable;
    private DefaultTableModel historyModel;
    private JLabel overallLabel;
    private JPanel percentagePanel;
    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentService studentService = new StudentService();

    public AttendancePanel() {
        setBackground(BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Attendance Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controls.setOpaque(false);
        controls.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        controls.add(makeLabel("Student:"));
        studentBox = new JComboBox<>();
        studentBox.setPreferredSize(new Dimension(300, 34));
        studentBox.setBackground(CARD_BG);
        studentBox.setForeground(Color.WHITE);
        studentBox.addActionListener(e -> loadAttendance());
        controls.add(studentBox);

        RoundedButton markBtn = new RoundedButton("Mark / Rectify");
        markBtn.addActionListener(e -> showMarkDialog());
        controls.add(markBtn);

        overallLabel = new JLabel("Overall: —");
        overallLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        overallLabel.setForeground(new Color(34, 197, 94));
        controls.add(Box.createHorizontalStrut(20));
        controls.add(overallLabel);

        // Center with split: percentage bars (top) + history table (bottom)
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(controls, BorderLayout.NORTH);

        // Percentage panel
        percentagePanel = new JPanel();
        percentagePanel.setLayout(new BoxLayout(percentagePanel, BoxLayout.Y_AXIS));
        percentagePanel.setBackground(CARD_BG);
        percentagePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane pctScroll = new JScrollPane(percentagePanel);
        pctScroll.setPreferredSize(new Dimension(0, 180));
        pctScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        pctScroll.getViewport().setBackground(CARD_BG);

        // History table
        String[] cols = {"Date", "Subject", "Status"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(34);
        historyTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyTable.setForeground(Color.WHITE);
        historyTable.setBackground(CARD_BG);
        historyTable.setSelectionBackground(new Color(99, 102, 241));
        historyTable.setGridColor(new Color(51, 65, 85));
        historyTable.setShowHorizontalLines(true);
        historyTable.setShowVerticalLines(false);

        JTableHeader th = historyTable.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(new Color(51, 65, 85));
        th.setForeground(Color.WHITE);

        // Status color renderer
        historyTable.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (!sel) {
                    if ("PRESENT".equals(v)) setForeground(new Color(34, 197, 94));
                    else if ("ABSENT".equals(v)) setForeground(new Color(239, 68, 68));
                    else setForeground(new Color(234, 179, 8));
                }
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        JScrollPane tableScroll = new JScrollPane(historyTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        tableScroll.getViewport().setBackground(CARD_BG);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pctScroll, tableScroll);
        split.setDividerLocation(180);
        split.setBackground(BG);
        split.setBorder(null);

        center.add(split, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadStudents();
    }

    public void loadStudents() {
        SwingWorker<List<Student>, Void> w = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return studentService.getAll();
            }
            @Override
            protected void done() {
                try {
                    studentBox.removeAllItems();
                    for (Student s : get()) studentBox.addItem(s);
                    studentBox.setRenderer(new DefaultListCellRenderer() {
                        @Override
                        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                            super.getListCellRendererComponent(list, value, index, sel, focus);
                            if (value instanceof Student st) setText(st.getName() + " (" + st.getRollNumber() + ")");
                            return this;
                        }
                    });
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void loadAttendance() {
        Student sel = (Student) studentBox.getSelectedItem();
        if (sel == null) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            List<Attendance> history;
            Map<String, Double> pctMap;
            double overall;
            @Override
            protected Void doInBackground() throws Exception {
                history = attendanceService.getStudentHistory(sel.getId());
                pctMap = attendanceService.getPercentage(sel.getId());
                overall = attendanceService.getOverallPercentage(sel.getId());
                return null;
            }
            @Override
            protected void done() {
                // Update percentage bars
                percentagePanel.removeAll();
                if (pctMap.isEmpty()) {
                    JLabel noData = new JLabel("No attendance records");
                    noData.setForeground(new Color(148, 163, 184));
                    percentagePanel.add(noData);
                } else {
                    for (Map.Entry<String, Double> entry : pctMap.entrySet()) {
                        percentagePanel.add(createProgressBar(entry.getKey(), entry.getValue()));
                        percentagePanel.add(Box.createVerticalStrut(8));
                    }
                }
                percentagePanel.revalidate();
                percentagePanel.repaint();

                // Update history table
                historyModel.setRowCount(0);
                for (Attendance a : history) {
                    historyModel.addRow(new Object[]{
                        a.getDate().toString(), a.getSubjectName(), a.getStatus()
                    });
                }

                // Update overall label
                if (overall > 0) {
                    overallLabel.setText(String.format("Overall: %.1f%%", overall));
                    overallLabel.setForeground(overall >= 75 ? new Color(34, 197, 94) : new Color(239, 68, 68));
                } else {
                    overallLabel.setText("Overall: —");
                }
            }
        };
        w.execute();
    }

    private JPanel createProgressBar(String subject, double percentage) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel name = new JLabel(subject);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        name.setPreferredSize(new Dimension(180, 20));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) percentage);
        bar.setStringPainted(true);
        bar.setString(String.format("%.1f%%", percentage));
        bar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        bar.setBackground(new Color(51, 65, 85));
        bar.setForeground(percentage >= 75 ? new Color(34, 197, 94) : new Color(239, 68, 68));
        bar.setPreferredSize(new Dimension(0, 22));

        row.add(name, BorderLayout.WEST);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private void showMarkDialog() {
        Student sel = (Student) studentBox.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBackground(CARD_BG);

        JComboBox<Subject> subjectBox = new JComboBox<>();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LATE"});

        try {
            for (Subject s : new SubjectDAO().getAllSubjects()) subjectBox.addItem(s);
        } catch (Exception ignored) {}

        form.add(makeLabel("Subject:")); form.add(subjectBox);
        form.add(makeLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(makeLabel("Status:")); form.add(statusBox);

        int result = JOptionPane.showConfirmDialog(this, form, "Mark/Rectify Attendance for " + sel.getName(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Subject sub = (Subject) subjectBox.getSelectedItem();
                Attendance a = new Attendance();
                a.setStudentId(sel.getId());
                a.setSubjectId(sub.getId());
                a.setDate(LocalDate.parse(dateField.getText().trim()));
                a.setStatus((String) statusBox.getSelectedItem());
                attendanceService.markAttendance(a);
                loadAttendance();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(148, 163, 184));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }
}
