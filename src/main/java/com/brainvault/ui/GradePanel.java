package com.brainvault.ui;

import com.brainvault.dao.SubjectDAO;
import com.brainvault.model.Grade;
import com.brainvault.model.Student;
import com.brainvault.model.Subject;
import com.brainvault.service.GradeService;
import com.brainvault.service.StudentService;
import com.brainvault.ui.components.RoundedButton;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Grades panel — view and update student grades.
 */
public class GradePanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private JComboBox<Student> studentBox;
    private JTable gradeTable;
    private DefaultTableModel tableModel;
    private JLabel cgpaLabel, semGpaLabel;
    private final GradeService gradeService = new GradeService();
    private final StudentService studentService = new StudentService();

    public GradePanel() {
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

        JLabel title = new JLabel("Grades Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Controls
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controls.setOpaque(false);
        controls.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel selLabel = new JLabel("Student:");
        selLabel.setForeground(new Color(148, 163, 184));
        selLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        controls.add(selLabel);

        studentBox = new JComboBox<>();
        studentBox.setPreferredSize(new Dimension(300, 34));
        studentBox.setBackground(CARD_BG);
        studentBox.setForeground(Color.WHITE);
        studentBox.addActionListener(e -> loadGrades());
        controls.add(studentBox);

        RoundedButton addGradeBtn = new RoundedButton("+ Add Grade");
        addGradeBtn.addActionListener(e -> showAddGradeDialog());
        controls.add(addGradeBtn);

        // GPA labels
        cgpaLabel = new JLabel("CGPA: —");
        cgpaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cgpaLabel.setForeground(new Color(234, 179, 8));
        controls.add(Box.createHorizontalStrut(20));
        controls.add(cgpaLabel);

        // Center: Table
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(controls, BorderLayout.NORTH);

        String[] cols = {"ID", "Semester", "Subject Code", "Subject", "Marks", "Max Marks", "Grade", "Exam Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        gradeTable = new JTable(tableModel);
        gradeTable.setRowHeight(36);
        gradeTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gradeTable.setForeground(Color.WHITE);
        gradeTable.setBackground(CARD_BG);
        gradeTable.setSelectionBackground(new Color(99, 102, 241));
        gradeTable.setGridColor(new Color(51, 65, 85));
        gradeTable.setShowHorizontalLines(true);
        gradeTable.setShowVerticalLines(false);

        // Hide ID column
        gradeTable.getColumnModel().getColumn(0).setMinWidth(0);
        gradeTable.getColumnModel().getColumn(0).setMaxWidth(0);

        JTableHeader th = gradeTable.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));
        th.setBackground(new Color(51, 65, 85));
        th.setForeground(Color.WHITE);
        th.setPreferredSize(new Dimension(0, 38));

        // Right-click delete
        JPopupMenu popup = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("Delete Grade");
        deleteItem.addActionListener(e -> deleteSelectedGrade());
        popup.add(deleteItem);
        gradeTable.setComponentPopupMenu(popup);

        JScrollPane scroll = new JScrollPane(gradeTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        scroll.getViewport().setBackground(CARD_BG);
        center.add(scroll, BorderLayout.CENTER);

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
                    for (Student s : get()) {
                        studentBox.addItem(s);
                    }
                    // Custom renderer to show name + roll
                    studentBox.setRenderer(new DefaultListCellRenderer() {
                        @Override
                        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                            super.getListCellRendererComponent(list, value, index, sel, focus);
                            if (value instanceof Student st) {
                                setText(st.getName() + " (" + st.getRollNumber() + ")");
                            }
                            return this;
                        }
                    });
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void loadGrades() {
        Student sel = (Student) studentBox.getSelectedItem();
        if (sel == null) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            List<Grade> grades;
            double cgpa;
            @Override
            protected Void doInBackground() throws Exception {
                grades = gradeService.getFullTranscript(sel.getId());
                cgpa = gradeService.getCGPA(sel.getId());
                return null;
            }
            @Override
            protected void done() {
                tableModel.setRowCount(0);
                for (Grade g : grades) {
                    tableModel.addRow(new Object[]{
                        g.getId(), g.getSemester(), g.getSubjectCode(),
                        g.getSubjectName(), String.format("%.1f", g.getMarks()),
                        String.format("%.1f", g.getMaxMarks()), g.getGradeLetter(),
                        g.getExamDate() != null ? g.getExamDate().toString() : "—"
                    });
                }
                cgpaLabel.setText("CGPA: " + (cgpa > 0 ? String.format("%.2f", cgpa) : "—"));
            }
        };
        w.execute();
    }

    private void showAddGradeDialog() {
        Student sel = (Student) studentBox.getSelectedItem();
        if (sel == null) { JOptionPane.showMessageDialog(this, "Select a student first."); return; }

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBackground(CARD_BG);

        JComboBox<Subject> subjectBox = new JComboBox<>();
        JTextField semField = new JTextField("1");
        JTextField marksField = new JTextField();
        JTextField maxField = new JTextField("100");
        JTextField dateField = new JTextField(LocalDate.now().toString());

        try {
            for (Subject s : new SubjectDAO().getAllSubjects()) subjectBox.addItem(s);
        } catch (Exception ignored) {}

        form.add(makeLabel("Subject:")); form.add(subjectBox);
        form.add(makeLabel("Semester:")); form.add(semField);
        form.add(makeLabel("Marks:")); form.add(marksField);
        form.add(makeLabel("Max Marks:")); form.add(maxField);
        form.add(makeLabel("Exam Date:")); form.add(dateField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Grade for " + sel.getName(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Subject sub = (Subject) subjectBox.getSelectedItem();
                Grade g = new Grade();
                g.setStudentId(sel.getId());
                g.setSubjectId(sub.getId());
                g.setSemester(Integer.parseInt(semField.getText().trim()));
                g.setMarks(Double.parseDouble(marksField.getText().trim()));
                g.setMaxMarks(Double.parseDouble(maxField.getText().trim()));
                g.setExamDate(LocalDate.parse(dateField.getText().trim()));
                gradeService.addGrade(g);
                loadGrades();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void deleteSelectedGrade() {
        int row = gradeTable.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this grade?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try { gradeService.deleteGrade(id); loadGrades(); } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(148, 163, 184));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }
}
