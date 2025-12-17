package com.gym.ui;

import com.gym.model.User;
import com.gym.storage.FileStorage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

public class LoginPanel extends JPanel {
    private MainFrame parent;
    private JTextField txtUser = new JTextField(20);
    private JPasswordField txtPass = new JPasswordField(20);

    public LoginPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.gridx = 0; gbc.gridy = 0;

        add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; add(txtPass, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        JButton btnLogin = new JButton("Login");
        add(btnLogin, gbc);

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
    }

    public void clearFields() {
        txtUser.setText("");
        txtPass.setText("");
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        Optional<User> u = FileStorage.findUserByUsername(user);
        if (!u.isPresent()) {
            JOptionPane.showMessageDialog(this, "User not found", "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!u.get().getPassword().equals(pass)) {
            JOptionPane.showMessageDialog(this, "Wrong credentials", "Login", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Welcome " + u.get().getUsername());
        parent.showDashboard(u.get().getRole(), u.get().getUsername());
    }
}