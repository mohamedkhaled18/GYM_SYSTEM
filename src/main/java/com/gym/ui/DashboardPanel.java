package com.gym.ui;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private JLabel lblWelcome = new JLabel();

    public DashboardPanel(MainFrame parent) {
        setLayout(new BorderLayout());
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        lblWelcome.setFont(lblWelcome.getFont().deriveFont(18f));
        add(lblWelcome, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setText("Placeholder dashboard. Admin, Coach and Member modules will be implemented per project spec.");
        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    public void setWelcome(String role, String username) {
        lblWelcome.setText("Logged in as " + role + " - " + username);
    }
}