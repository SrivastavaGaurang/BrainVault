package com.brainvault.ui;

import com.brainvault.model.Grade;
import com.brainvault.model.Student;
import com.brainvault.service.AttendanceService;
import com.brainvault.service.GradeService;
import com.brainvault.service.ReportService;
import com.brainvault.service.StudentService;
import com.brainvault.ui.components.RoundedButton;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Report panel — generate PDF reports for students.
 */
public class ReportPanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private JComboBox<Student> studentBox;
    private JLabel statusLabel;
    private final StudentService studentService = new StudentService();

    public ReportPanel() {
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

        JLabel title = new JLabel("Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Center card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel instr = new JLabel("Generate Student Academic Report (PDF)");
        instr.setFont(new Font("Segoe UI", Font.BOLD, 18));
        instr.setForeground(Color.WHITE);
        instr.setAlignmentX(LEFT_ALIGNMENT);
        card.add(instr);
        card.add(Box.createVerticalStrut(8));

        JLabel desc = new JLabel("Select a student to generate a comprehensive PDF report including grades, attendance, and GPA.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(new Color(148, 163, 184));
        desc.setAlignmentX(LEFT_ALIGNMENT);
        card.add(desc);
        card.add(Box.createVerticalStrut(25));

        // Student selector
        JPanel selPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        selPanel.setOpaque(false);
        selPanel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel selLabel = new JLabel("Student:");
        selLabel.setForeground(new Color(148, 163, 184));
        selLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        selPanel.add(selLabel);

        studentBox = new JComboBox<>();
        studentBox.setPreferredSize(new Dimension(350, 34));
        studentBox.setBackground(new Color(51, 65, 85));
        studentBox.setForeground(Color.WHITE);
        selPanel.add(studentBox);

        card.add(selPanel);
        card.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        btnPanel.setOpaque(false);
        btnPanel.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton pdfBtn = new RoundedButton("\uD83D\uDCC4 Generate PDF");
        pdfBtn.setPreferredSize(new Dimension(180, 40));
        pdfBtn.addActionListener(e -> generatePDF());
        btnPanel.add(pdfBtn);

        RoundedButton csvBtn = new RoundedButton("\uD83D\uDCCA Export CSV",
            new Color(34, 197, 94), new Color(22, 163, 74));
        csvBtn.setPreferredSize(new Dimension(180, 40));
        csvBtn.addActionListener(e -> exportCSV());
        btnPanel.add(csvBtn);

        card.add(btnPanel);
        card.add(Box.createVerticalStrut(20));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(34, 197, 94));
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(statusLabel);

        add(card, BorderLayout.CENTER);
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

    private void generatePDF() {
        Student sel = (Student) studentBox.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Select a student."); return; }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(sel.getRollNumber() + "_report.pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        String path = fc.getSelectedFile().getAbsolutePath();
        if (!path.endsWith(".pdf")) path += ".pdf";
        final String finalPath = path;

        statusLabel.setText("Generating PDF...");
        statusLabel.setForeground(new Color(234, 179, 8));

        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                GradeService gs = new GradeService();
                AttendanceService as = new AttendanceService();
                List<Grade> grades = gs.getFullTranscript(sel.getId());
                Map<String, Double> attendance = as.getPercentage(sel.getId());
                double cgpa = gs.getCGPA(sel.getId());
                new ReportService().generateStudentReport(sel, grades, attendance, cgpa, finalPath);
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    statusLabel.setText("✅ PDF saved to: " + finalPath);
                    statusLabel.setForeground(new Color(34, 197, 94));
                } catch (Exception e) {
                    statusLabel.setText("❌ Error: " + e.getMessage());
                    statusLabel.setForeground(new Color(239, 68, 68));
                }
            }
        };
        w.execute();
    }

    private void exportCSV() {
        Student sel = (Student) studentBox.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Select a student."); return; }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(sel.getRollNumber() + "_grades.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        String path = fc.getSelectedFile().getAbsolutePath();
        if (!path.endsWith(".csv")) path += ".csv";
        final String finalPath = path;

        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                GradeService gs = new GradeService();
                List<Grade> grades = gs.getFullTranscript(sel.getId());
                StringBuilder sb = new StringBuilder();
                sb.append("Semester,Subject Code,Subject,Marks,Max Marks,Percentage,Grade\n");
                for (Grade g : grades) {
                    sb.append(g.getSemester()).append(",")
                      .append(g.getSubjectCode()).append(",")
                      .append("\"").append(g.getSubjectName()).append("\",")
                      .append(g.getMarks()).append(",")
                      .append(g.getMaxMarks()).append(",")
                      .append(String.format("%.1f", g.getPercentage())).append(",")
                      .append(g.getGradeLetter()).append("\n");
                }
                java.nio.file.Files.writeString(java.nio.file.Path.of(finalPath), sb.toString());
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    statusLabel.setText("✅ CSV saved to: " + finalPath);
                    statusLabel.setForeground(new Color(34, 197, 94));
                } catch (Exception e) {
                    statusLabel.setText("❌ Error: " + e.getMessage());
                    statusLabel.setForeground(new Color(239, 68, 68));
                }
            }
        };
        w.execute();
    }
}
