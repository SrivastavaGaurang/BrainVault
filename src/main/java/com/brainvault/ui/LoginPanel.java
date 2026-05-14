package com.brainvault.ui;

import com.brainvault.dao.UserDAO;
import com.brainvault.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Login panel with dark theme.
 */
public class LoginPanel extends JPanel {
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;
    private final Runnable onLoginSuccess;

    public LoginPanel(Runnable onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
        setBackground(BG);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85)),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));
        card.setPreferredSize(new Dimension(460, 480));

        // Logo
        JLabel brain = new JLabel(com.brainvault.ui.components.IconFactory.logo(56, new Color(99, 102, 241)));
        brain.setAlignmentX(CENTER_ALIGNMENT);
        card.add(brain);

        JLabel title = new JLabel("BrainVault");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);

        JLabel subtitle = new JLabel("Student Record Management System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setForeground(new Color(148, 163, 184));
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(5));

        usernameField = new JTextField(20);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setBackground(new Color(51, 65, 85));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(usernameField);
        card.add(Box.createVerticalStrut(15));

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setForeground(new Color(148, 163, 184));
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(5));

        passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setBackground(new Color(51, 65, 85));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105)),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passwordField);
        card.add(Box.createVerticalStrut(8));

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(new Color(239, 68, 68));
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));

        // Login button
        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(99, 102, 241));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> attemptLogin());
        card.add(loginBtn);

        card.add(Box.createVerticalStrut(15));
        JLabel hint = new JLabel("Default:  admin / password");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(71, 85, 105));
        hint.setAlignmentX(CENTER_ALIGNMENT);
        card.add(hint);

        // Enter key triggers login
        passwordField.addActionListener(e -> attemptLogin());
        usernameField.addActionListener(e -> passwordField.requestFocus());

        add(card);
    }

    private void attemptLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        errorLabel.setText("Signing in...");
        errorLabel.setForeground(new Color(148, 163, 184));

        SwingWorker<User, Void> w = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return new UserDAO().authenticate(user, pass);
            }
            @Override
            protected void done() {
                try {
                    User u = get();
                    if (u != null) {
                        onLoginSuccess.run();
                    } else {
                        errorLabel.setText("Invalid username or password.");
                        errorLabel.setForeground(new Color(239, 68, 68));
                        passwordField.setText("");
                    }
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    errorLabel.setText("Error: " + cause.getMessage());
                    errorLabel.setForeground(new Color(239, 68, 68));
                }
            }
        };
        w.execute();
    }
}
