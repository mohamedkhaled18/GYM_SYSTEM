package com.gym.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel cardPanel = new JPanel(cards);

    public MainFrame() {
        setTitle("Health Club Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardPanel.add(new LoginPanel(this), "login");
        cardPanel.add(new DashboardPanel(this), "dashboard");
        cardPanel.add(new AdminPanel(this), "admin");
        cardPanel.add(new CoachPanel(this), "coach");
        cardPanel.add(new MemberPanel(this), "member");

        add(cardPanel);
        pack();
        setLocationRelativeTo(null);
    }

    public void showDashboard(String role, String username) {

        switch (role == null ? "" : role) {
            case "ADMIN":
                ((AdminPanel) getPanel("admin")).setWelcome(username);
                cards.show(cardPanel, "admin");
                break;
            case "COACH":
                ((CoachPanel) getPanel("coach")).setWelcome(username);
                cards.show(cardPanel, "coach");
                break;
            case "MEMBER":
                ((MemberPanel) getPanel("member")).setWelcome(username);
                cards.show(cardPanel, "member");
                break;
            default:
                ((DashboardPanel) getPanel("dashboard")).setWelcome(role, username);
                cards.show(cardPanel, "dashboard");
        }
    }

    public void showLogin() {
        // problem
        ((LoginPanel) getPanel("login")).clearFields();
        cards.show(cardPanel, "login");
    }

    private Component getPanel(String name) {
        switch (name) {
            case "login": return cardPanel.getComponent(0);
            case "dashboard": return cardPanel.getComponent(1);
            case "admin": return cardPanel.getComponent(2);
            case "coach": return cardPanel.getComponent(3);
            case "member": return cardPanel.getComponent(4);
            default: return cardPanel.getComponent(0);
        }
    }
}