package com.reservation.ui;

import com.reservation.dao.UserDao;
import com.reservation.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;

/** Login screen: username + password. Access is denied for invalid credentials. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final UserDao userDao = new UserDao();

    public LoginFrame() {
        super("Online Reservation System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Online Reservation System", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        panel.add(title, gc);

        gc.gridwidth = 1;
        gc.gridy = 1; gc.gridx = 0; panel.add(new JLabel("Username:"), gc);
        gc.gridx = 1; panel.add(usernameField, gc);

        gc.gridy = 2; gc.gridx = 0; panel.add(new JLabel("Password:"), gc);
        gc.gridx = 1; panel.add(passwordField, gc);

        JButton loginBtn = new JButton("Login");
        gc.gridy = 3; gc.gridx = 0; gc.gridwidth = 2;
        panel.add(loginBtn, gc);

        JLabel hint = new JLabel("Demo login: admin / admin123", SwingConstants.CENTER);
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        gc.gridy = 4;
        panel.add(hint, gc);

        loginBtn.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);

        setContentPane(panel);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        char[] pw = passwordField.getPassword();
        String password = new String(pw);
        Arrays.fill(pw, '\0');

        if (Validator.isBlank(username) || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (userDao.authenticate(username, password)) {
                dispose();
                new MainFrame(username).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Access Denied: invalid username or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
