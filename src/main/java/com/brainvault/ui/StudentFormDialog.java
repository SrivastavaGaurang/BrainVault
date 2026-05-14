package com.brainvault.ui;

import com.brainvault.model.Student;
import com.brainvault.service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Dialog for adding or editing a student record.
 */
public class StudentFormDialog extends JDialog {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private JTextField rollField, nameField, emailField, phoneField, dobField, deptField, batchField, addressField;
    private JComboBox<String> genderBox, statusBox;
    private boolean saved = false;
    private final Student existing;

    public StudentFormDialog(JFrame parent, Student existing) {
        super(parent, existing == null ? "Add Student" : "Edit Student", true);
        this.existing = existing;
        setSize(500, 600);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(BG);
        buildUI();
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        rollField = addField(form, gbc, "Roll Number *", 0);
        nameField = addField(form, gbc, "Full Name *", 1);
        emailField = addField(form, gbc, "Email", 2);
        phoneField = addField(form, gbc, "Phone", 3);
        dobField = addField(form, gbc, "DOB (YYYY-MM-DD)", 4);
        deptField = addField(form, gbc, "Department", 5);
        batchField = addField(form, gbc, "Batch Year", 6);
        addressField = addField(form, gbc, "Address", 7);

        // Gender dropdown
        gbc.gridx = 0; gbc.gridy = 8;
        JLabel genderLabel = new JLabel("Gender");
        genderLabel.setForeground(new Color(148, 163, 184));
        genderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        form.add(genderLabel, gbc);

        gbc.gridx = 1;
        genderBox = new JComboBox<>(new String[]{"M", "F", "Other"});
        genderBox.setBackground(new Color(51, 65, 85));
        genderBox.setForeground(Color.WHITE);
        form.add(genderBox, gbc);

        // Status dropdown
        gbc.gridx = 0; gbc.gridy = 9;
        JLabel statusLabel = new JLabel("Status");
        statusLabel.setForeground(new Color(148, 163, 184));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        form.add(statusLabel, gbc);

        gbc.gridx = 1;
        statusBox = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        statusBox.setBackground(new Color(51, 65, 85));
        statusBox.setForeground(Color.WHITE);
        form.add(statusBox, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setOpaque(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelBtn.addActionListener(e -> dispose());

        JButton saveBtn = new JButton(existing == null ? "Add Student" : "Save Changes");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveBtn.setBackground(new Color(99, 102, 241));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> saveStudent());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
        form.add(btnPanel, gbc);

        // Pre-fill if editing
        if (existing != null) {
            rollField.setText(existing.getRollNumber());
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            dobField.setText(existing.getDob() != null ? existing.getDob().toString() : "");
            deptField.setText(existing.getDepartment());
            batchField.setText(String.valueOf(existing.getBatchYear()));
            addressField.setText(existing.getAddress());
            if (existing.getGender() != null) genderBox.setSelectedItem(existing.getGender());
            if (existing.getStatus() != null) statusBox.setSelectedItem(existing.getStatus());
        }

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CARD_BG);
        add(scroll);
    }

    private JTextField addField(JPanel form, GridBagConstraints gbc, String label, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(148, 163, 184));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        form.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField tf = new JTextField(20);
        tf.setBackground(new Color(51, 65, 85));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        form.add(tf, gbc);
        return tf;
    }

    private void saveStudent() {
        String roll = rollField.getText().trim();
        String name = nameField.getText().trim();
        if (roll.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Roll Number and Name are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Student s = existing != null ? existing : new Student();
            s.setRollNumber(roll);
            s.setName(name);
            s.setEmail(emptyToNull(emailField.getText().trim()));
            s.setPhone(emptyToNull(phoneField.getText().trim()));
            s.setDepartment(emptyToNull(deptField.getText().trim()));
            s.setAddress(emptyToNull(addressField.getText().trim()));
            s.setGender((String) genderBox.getSelectedItem());
            s.setStatus((String) statusBox.getSelectedItem());

            String dobText = dobField.getText().trim();
            if (!dobText.isEmpty()) {
                try { s.setDob(LocalDate.parse(dobText)); }
                catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid DOB format. Use YYYY-MM-DD");
                    return;
                }
            }

            String batchText = batchField.getText().trim();
            if (!batchText.isEmpty()) {
                s.setBatchYear(Integer.parseInt(batchText));
            }

            StudentService service = new StudentService();
            if (existing == null) {
                service.addStudent(s);
            } else {
                service.update(s);
            }

            saved = true;
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String emptyToNull(String s) {
        return (s == null || s.isEmpty()) ? null : s;
    }

    public boolean isSaved() { return saved; }
}
