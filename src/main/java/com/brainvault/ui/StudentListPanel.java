package com.brainvault.ui;

import com.brainvault.model.Student;
import com.brainvault.service.GradeService;
import com.brainvault.service.StudentService;
import com.brainvault.ui.components.RoundedButton;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Student list panel with live search and CRUD actions.
 */
public class StudentListPanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color TEXT = new Color(148, 163, 184);

    private JTextField searchField;
    private JTable table;
    private DefaultTableModel model;
    private final StudentService studentService = new StudentService();
    private final GradeService gradeService = new GradeService();
    private final MainFrame frame;

    public StudentListPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(BG);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        buildUI();
        loadAllStudents();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Students");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // Search + Add button
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(250, 36));
        searchField.setBackground(CARD_BG);
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85)),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        searchField.putClientProperty("JTextField.placeholderText", "Search students...");

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterTable(); }
            public void removeUpdate(DocumentEvent e) { filterTable(); }
            public void changedUpdate(DocumentEvent e) { filterTable(); }
        });
        actions.add(searchField);

        RoundedButton addBtn = new RoundedButton("+ Add Student");
        addBtn.addActionListener(e -> showAddStudentDialog());
        actions.add(addBtn);

        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Roll No", "Name", "Department", "Batch", "Status", "CGPA"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.WHITE);
        table.setBackground(CARD_BG);
        table.setSelectionBackground(new Color(99, 102, 241));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(51, 65, 85));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Hide ID column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);

        // Header styling
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(new Color(51, 65, 85));
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(0, 40));

        // Center align some columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        // Status column renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    if ("ACTIVE".equals(value)) setForeground(new Color(34, 197, 94));
                    else setForeground(new Color(239, 68, 68));
                }
                return c;
            }
        });

        // Double-click to view details
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        int studentId = (int) model.getValueAt(row, 0);
                        showStudentDetails(studentId);
                    }
                }
            }
        });

        // Right-click context menu
        JPopupMenu popup = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Edit Student");
        JMenuItem deleteItem = new JMenuItem("Delete Student");
        editItem.addActionListener(e -> editSelectedStudent());
        deleteItem.addActionListener(e -> deleteSelectedStudent());
        popup.add(editItem);
        popup.add(deleteItem);
        table.setComponentPopupMenu(popup);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        scroll.getViewport().setBackground(CARD_BG);
        add(scroll, BorderLayout.CENTER);
    }

    public void loadAllStudents() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<Student> students;
            java.util.Map<Integer, Double> cgpaMap = new java.util.HashMap<>();
            @Override
            protected Void doInBackground() throws Exception {
                students = studentService.getAll();
                for (Student s : students) {
                    try { cgpaMap.put(s.getId(), gradeService.getCGPA(s.getId())); }
                    catch (Exception ignored) {}
                }
                return null;
            }
            @Override
            protected void done() {
                try {
                    get(); // re-throw any exception from doInBackground
                    populateTable(students, cgpaMap);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void filterTable() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { loadAllStudents(); return; }
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            List<Student> students;
            java.util.Map<Integer, Double> cgpaMap = new java.util.HashMap<>();
            @Override
            protected Void doInBackground() throws Exception {
                students = studentService.search(kw);
                for (Student s : students) {
                    try { cgpaMap.put(s.getId(), gradeService.getCGPA(s.getId())); }
                    catch (Exception ignored) {}
                }
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    populateTable(students, cgpaMap);
                } catch (Exception e) { e.printStackTrace(); }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Student> students, java.util.Map<Integer, Double> cgpaMap) {
        model.setRowCount(0);
        for (Student s : students) {
            double cgpa = cgpaMap.getOrDefault(s.getId(), 0.0);
            model.addRow(new Object[]{
                s.getId(), s.getRollNumber(), s.getName(),
                s.getDepartment(), s.getBatchYear(), s.getStatus(),
                cgpa > 0 ? String.format("%.2f", cgpa) : "—"
            });
        }
    }

    private void showAddStudentDialog() {
        StudentFormDialog dialog = new StudentFormDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) loadAllStudents();
    }

    private void editSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int studentId = (int) model.getValueAt(row, 0);
        try {
            Student s = studentService.getById(studentId);
            StudentFormDialog dialog = new StudentFormDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this), s);
            dialog.setVisible(true);
            if (dialog.isSaved()) loadAllStudents();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int studentId = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete student \"" + name + "\"? This will also remove their grades and attendance.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                studentService.delete(studentId);
                loadAllStudents();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void showStudentDetails(int studentId) {
        frame.openStudentProfile(studentId);
    }
}
