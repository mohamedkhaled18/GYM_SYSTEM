package com.gym.ui;

import com.gym.model.Member;
import com.gym.storage.FileStorage;

import javax.swing.*;
import java.awt.Component;
import java.util.List;

public class SubscriptionChecker {
    public static void showExpiring(Component parent, int days) {
        List<Member> exp = FileStorage.getExpiringMembers(days);
        if (exp.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No subscriptions expiring within " + days + " days.", "Subscriptions", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Member m : exp) sb.append(m.getId()).append(" - ").append(m.getName()).append(" : ").append(m.getSubscriptionEnd()).append("\n");
        JOptionPane.showMessageDialog(parent, sb.toString(), "Expiring subscriptions", JOptionPane.WARNING_MESSAGE);
    }
}
