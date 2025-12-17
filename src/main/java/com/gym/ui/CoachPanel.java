package com.gym.ui;

import com.gym.model.Member;
import com.gym.model.Coach;
import com.gym.model.User;
import com.gym.storage.FileStorage;

import javax.swing.*;
import javax.swing.table.*;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

public class CoachPanel extends JPanel {
    private MainFrame parent;
    private JLabel lblWelcome = new JLabel();
    private String coachId = "";
    private JTextField txtProfileName;
    private JTextField txtProfileEmail;
    private JTextField txtProfilePhone;
    private JButton btnProfileEdit;
    private JButton btnProfileSave;
    private JButton btnProfileCancel;
    private JButton btnProfileLogout;
    
    public boolean isCellEditable(int r,int c){return false;} 
    public CoachPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        lblWelcome.setFont(lblWelcome.getFont().deriveFont(16f));
        add(lblWelcome, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        JPanel pProfile = new JPanel(new GridBagLayout());
        GridBagConstraints gbcp = new GridBagConstraints();
        gbcp.insets = new Insets(5,5,5,5);
        gbcp.gridx = 0; gbcp.gridy = 0; gbcp.anchor = GridBagConstraints.WEST;
        pProfile.add(new JLabel("Name:"), gbcp);
        gbcp.gridx = 1; txtProfileName = new JTextField(20); txtProfileName.setEditable(false); pProfile.add(txtProfileName, gbcp);

        gbcp.gridx = 0; gbcp.gridy = 1; pProfile.add(new JLabel("Email:"), gbcp);
        gbcp.gridx = 1; txtProfileEmail = new JTextField(20); txtProfileEmail.setEditable(false); pProfile.add(txtProfileEmail, gbcp);

        gbcp.gridx = 0; gbcp.gridy = 2; pProfile.add(new JLabel("Phone:"), gbcp);
        gbcp.gridx = 1; txtProfilePhone = new JTextField(20); txtProfilePhone.setEditable(false); pProfile.add(txtProfilePhone, gbcp);

        gbcp.gridx = 0; gbcp.gridy = 3; gbcp.gridwidth = 2; gbcp.anchor = GridBagConstraints.CENTER;
        JPanel pButtons = new JPanel();
        btnProfileEdit = new JButton("Edit");
        btnProfileSave = new JButton("Save");
        btnProfileCancel = new JButton("Cancel");
        btnProfileLogout = new JButton("Logout");
        pButtons.add(btnProfileEdit); pButtons.add(btnProfileSave); pButtons.add(btnProfileCancel); pButtons.add(btnProfileLogout);
        pProfile.add(pButtons, gbcp);

        tabs.addTab("Profile", pProfile);

        JPanel pPlan = new JPanel(new BorderLayout());
        JTextArea planArea = new JTextArea(); planArea.setLineWrap(true); planArea.setWrapStyleWord(true);
        pPlan.add(new JScrollPane(planArea), BorderLayout.CENTER);
        JPanel planBottom = new JPanel();
        JButton btnSavePlan = new JButton("Save plan");
        planBottom.add(btnSavePlan);
        pPlan.add(planBottom, BorderLayout.SOUTH);
        tabs.addTab("Plan", pPlan);

        JPanel pMessage = new JPanel(new BorderLayout());
        JTextArea msgArea = new JTextArea(); msgArea.setLineWrap(true); msgArea.setWrapStyleWord(true);
        pMessage.add(new JScrollPane(msgArea), BorderLayout.CENTER);
        JPanel msgBottom = new JPanel();
        JButton btnSendMsg = new JButton("Send Message");
        msgBottom.add(btnSendMsg);
        pMessage.add(msgBottom, BorderLayout.SOUTH);
        tabs.addTab("Message", pMessage);

        JPanel pMembers = new JPanel(new BorderLayout());
        String[] memberCols = {"ID","Name","Email","Phone","Plan","SubEnd"};
        DefaultTableModel membersModel = new DefaultTableModel(memberCols,0);
        JTable tblMembers = new JTable(membersModel);
        pMembers.add(new JScrollPane(tblMembers), BorderLayout.CENTER);
        JButton btnRefreshMembers = new JButton("Refresh");
        JPanel membersBottom = new JPanel();
        membersBottom.add(btnRefreshMembers);
        pMembers.add(membersBottom, BorderLayout.SOUTH);
        tabs.addTab("View Members", pMembers);

        add(tabs, BorderLayout.CENTER);

        btnSavePlan.addActionListener(e -> {
            String plan = planArea.getText();
            if (plan == null || plan.isBlank()) { JOptionPane.showMessageDialog(this, "Enter plan text"); return; }
            try {
                Files.writeString(Path.of(System.getProperty("user.dir"), "data", "plans.txt"), coachId + "|" + Instant.now().toString() + "|" + plan + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                JOptionPane.showMessageDialog(this, "Plan saved");
            } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnSendMsg.addActionListener(e -> {
            String msg = msgArea.getText();
            if (msg == null || msg.isBlank()) { JOptionPane.showMessageDialog(this, "Enter message text"); return; }
            try {
                Files.writeString(Path.of(System.getProperty("user.dir"), "data", "messages.txt"), coachId + "|" + Instant.now().toString() + "|" + msg + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                JOptionPane.showMessageDialog(this, "Message sent");
            } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        btnRefreshMembers.addActionListener(e -> {
            membersModel.setRowCount(0);
            List<Member> members = FileStorage.loadMembers();
            for (Member m : members) {
                if (coachId.equals(m.getCoachId())) {
                    membersModel.addRow(new Object[]{m.getId(), m.getName(), m.getEmail(), m.getPhone(), m.getPlan(), m.getSubscriptionEnd()});
                }
            }
        });
        btnProfileLogout.addActionListener(e -> parent.showLogin());
        btnProfileEdit.addActionListener(e -> {
            txtProfileName.setEditable(true);
            txtProfileEmail.setEditable(true);
            txtProfilePhone.setEditable(true);
            btnProfileEdit.setEnabled(false);
            btnProfileSave.setEnabled(true);
            btnProfileCancel.setEnabled(true);
        });
        btnProfileSave.addActionListener(e -> {
            Coach c = FileStorage.findCoachById(coachId).orElse(null);
            if (c == null) { JOptionPane.showMessageDialog(this, "Coach record not found"); return; }
            c.setName(txtProfileName.getText());
            c.setEmail(txtProfileEmail.getText());
            c.setPhone(txtProfilePhone.getText());
            try { FileStorage.updateCoach(c); JOptionPane.showMessageDialog(this, "Updated"); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            txtProfileName.setEditable(false);
            txtProfileEmail.setEditable(false);
            txtProfilePhone.setEditable(false);
            btnProfileEdit.setEnabled(true);
            btnProfileSave.setEnabled(false);
            btnProfileCancel.setEnabled(false);
        });
        btnProfileCancel.addActionListener(e -> {
            Coach c = FileStorage.findCoachById(coachId).orElse(null);
            if (c != null) {
                txtProfileName.setText(c.getName());
                txtProfileEmail.setText(c.getEmail());
                txtProfilePhone.setText(c.getPhone());
            }
            txtProfileName.setEditable(false);
            txtProfileEmail.setEditable(false);
            txtProfilePhone.setEditable(false);
            btnProfileEdit.setEnabled(true);
            btnProfileSave.setEnabled(false);
            btnProfileCancel.setEnabled(false);
        });
    }

    public void setWelcome(String username) {
        lblWelcome.setText("Coach: " + username);
        User u = FileStorage.findUserByUsername(username).orElse(null);
        coachId = "";
        if (u != null) {
            for (Coach c : FileStorage.loadCoaches()) {
                if (c.getId().equals(username) || c.getName().equalsIgnoreCase(username) || c.getEmail().equalsIgnoreCase(username)) {
                    coachId = c.getId();
                    break;
                }
            }
        }

        Coach c = FileStorage.findCoachById(coachId).orElse(null);
        if (c != null) {
            txtProfileName.setText(c.getName());
            txtProfileEmail.setText(c.getEmail());
            txtProfilePhone.setText(c.getPhone());
            txtProfileName.setEditable(false);
            txtProfileEmail.setEditable(false);
            txtProfilePhone.setEditable(false);
            btnProfileEdit.setEnabled(true);
            btnProfileSave.setEnabled(false);
            btnProfileCancel.setEnabled(false);
        }
    }
}
