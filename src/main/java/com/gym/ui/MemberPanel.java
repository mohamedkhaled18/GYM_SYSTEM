package com.gym.ui;

import com.gym.model.Coach;
import com.gym.model.Member;
import com.gym.model.User;
import com.gym.storage.FileStorage;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MemberPanel extends JPanel {
    private MainFrame parent;
    private JLabel lblWelcome = new JLabel();
    private String memberId = "";
    private JTextField txtProfileName;
    private JTextField txtProfileEmail;
    private JTextField txtProfilePhone;
    private JButton btnProfileEdit;
    private JButton btnProfileSave;
    private JButton btnProfileCancel;
    private JButton btnProfileLogout;

    public MemberPanel(MainFrame parent) {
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

        JPanel pInfo = new JPanel(new BorderLayout());
        JTextArea info = new JTextArea(); info.setEditable(false);
        pInfo.add(new JScrollPane(info), BorderLayout.CENTER);
        JPanel bottom = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        JButton btnUpdate = new JButton("Update info");
        JButton btnCheck = new JButton("Check subscription");
        JButton btnViewCoachSchedule = new JButton("View Coach Schedule");
        JButton btnLogout = new JButton("Logout");
        bottom.add(btnRefresh); bottom.add(btnUpdate); bottom.add(btnCheck); bottom.add(btnViewCoachSchedule); bottom.add(btnLogout);
        pInfo.add(bottom, BorderLayout.SOUTH);
        tabs.addTab("Info", pInfo);

        JPanel pCoachSchedule = new JPanel(new BorderLayout());
        JTextArea coachScheduleArea = new JTextArea();
        coachScheduleArea.setEditable(false);
        JScrollPane coachScheduleScroll = new JScrollPane(coachScheduleArea);
        pCoachSchedule.add(coachScheduleScroll, BorderLayout.CENTER);
        JButton btnRefreshSchedule = new JButton("Refresh Schedule");
        JPanel scheduleBottom = new JPanel();
        scheduleBottom.add(btnRefreshSchedule);
        pCoachSchedule.add(scheduleBottom, BorderLayout.SOUTH);
        tabs.addTab("Coach Schedule", pCoachSchedule);

        add(tabs, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadInfo(info));

        btnUpdate.addActionListener(e -> doUpdate(info));
        btnCheck.addActionListener(e -> SubscriptionChecker.showExpiring(this,0));
        btnLogout.addActionListener(e -> parent.showLogin());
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
            Member m = FileStorage.findMemberById(memberId).orElse(null);
            if (m == null) { JOptionPane.showMessageDialog(this, "Member record not found"); return; }
            m.setName(txtProfileName.getText());
            m.setEmail(txtProfileEmail.getText());
            m.setPhone(txtProfilePhone.getText());
            try { FileStorage.updateMember(m); JOptionPane.showMessageDialog(this, "Updated"); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            txtProfileName.setEditable(false);
            txtProfileEmail.setEditable(false);
            txtProfilePhone.setEditable(false);
            btnProfileEdit.setEnabled(true);
            btnProfileSave.setEnabled(false);
            btnProfileCancel.setEnabled(false);
        });
        btnProfileCancel.addActionListener(e -> {
            Member m = FileStorage.findMemberById(memberId).orElse(null);
            if (m != null) {
                txtProfileName.setText(m.getName());
                txtProfileEmail.setText(m.getEmail());
                txtProfilePhone.setText(m.getPhone());
            }
            txtProfileName.setEditable(false);
            txtProfileEmail.setEditable(false);
            txtProfilePhone.setEditable(false);
            btnProfileEdit.setEnabled(true);
            btnProfileSave.setEnabled(false);
            btnProfileCancel.setEnabled(false);
        });

        btnRefreshSchedule.addActionListener(e -> {
            Member m = FileStorage.findMemberById(memberId).orElse(null);
            if (m == null || m.getCoachId() == null || m.getCoachId().isEmpty()) {
                coachScheduleArea.setText("No coach assigned.");
                return;
            }
            try {
                java.util.List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Path.of(System.getProperty("user.dir"), "data", "plans.txt"));
                StringBuilder sb = new StringBuilder();
                for (String line : lines) {
                    if (line.startsWith(m.getCoachId() + "|")) {
                        String[] parts = line.split("\\|", 3);
                        if (parts.length == 3) {
                            sb.append("Date: ").append(parts[1]).append("\n");
                            sb.append("Plan: ").append(parts[2]).append("\n\n");
                        }
                    }
                }
                if (sb.length() == 0) sb.append("No schedule/plan found for your coach.");
                coachScheduleArea.setText(sb.toString());
            } catch (Exception ex) {
                coachScheduleArea.setText("Error reading coach schedule: " + ex.getMessage());
            }
        });
    }

    public void setWelcome(String username) {
        lblWelcome.setText("Member: " + username);
        User u = FileStorage.findUserByUsername(username).orElse(null);
        memberId = "";
        if (u != null) {
            for (Member m : FileStorage.loadMembers()) {
                if (m.getId().equals(username) || m.getName().equalsIgnoreCase(username) || m.getEmail().equalsIgnoreCase(username)) {
                    memberId = m.getId();
                    break;
                }
            }
        }
        Member m = FileStorage.findMemberById(memberId).orElse(null);
        if (m != null) {
            txtProfileName.setText(m.getName());
            txtProfileEmail.setText(m.getEmail());
            txtProfilePhone.setText(m.getPhone());
            txtProfileName.setEditable(false);
            txtProfileEmail.setEditable(false);
            txtProfilePhone.setEditable(false);
            btnProfileEdit.setEnabled(true);
            btnProfileSave.setEnabled(false);
            btnProfileCancel.setEnabled(false);
            for (Component comp : this.getComponents()) {
                if (comp instanceof JTabbedPane) {
                    JTabbedPane tabs = (JTabbedPane) comp;
                    int idx = tabs.indexOfTab("Coach Schedule");
                    if (idx >= 0) {
                        JPanel pCoachSchedule = (JPanel) tabs.getComponentAt(idx);
                        JScrollPane scroll = (JScrollPane) pCoachSchedule.getComponent(0);
                        JTextArea coachScheduleArea = (JTextArea) scroll.getViewport().getView();
                        try {
                            java.util.List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Path.of(System.getProperty("user.dir"), "data", "plans.txt"));
                            StringBuilder sb = new StringBuilder();
                            for (String line : lines) {
                                if (line.startsWith(m.getCoachId() + "|")) {
                                    String[] parts = line.split("\\|", 3);
                                    if (parts.length == 3) {
                                        sb.append("Date: ").append(parts[1]).append("\n");
                                        sb.append("Plan: ").append(parts[2]).append("\n\n");
                                    }
                                }
                            }
                            if (sb.length() == 0) sb.append("No schedule/plan found for your coach.");
                            coachScheduleArea.setText(sb.toString());
                        } catch (Exception ex) {
                            coachScheduleArea.setText("Error reading coach schedule: " + ex.getMessage());
                        }
                    }
                }
            }
            for (Component comp : this.getComponents()) {
                if (comp instanceof JTabbedPane) {
                    JTabbedPane tabs = (JTabbedPane) comp;
                    int idx = tabs.indexOfTab("Coach Schedule");
                    if (idx >= 0) {
                        JPanel pCoachSchedule = (JPanel) tabs.getComponentAt(idx);
                        JScrollPane scroll = (JScrollPane) pCoachSchedule.getComponent(0);
                        JTextArea coachScheduleArea = (JTextArea) scroll.getViewport().getView();
                        try {
                            java.util.List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Path.of(System.getProperty("user.dir"), "data", "plans.txt"));
                            StringBuilder sb = new StringBuilder();
                            for (String line : lines) {
                                if (line.startsWith(m.getCoachId() + "|")) {
                                    String[] parts = line.split("\\|", 3);
                                    if (parts.length == 3) {
                                        sb.append("Date: ").append(parts[1]).append("\n");
                                        sb.append("Plan: ").append(parts[2]).append("\n\n");
                                    }
                                }
                            }
                            if (sb.length() == 0) sb.append("No schedule/plan found for your coach.");
                            coachScheduleArea.setText(sb.toString());
                        } catch (Exception ex) {
                            coachScheduleArea.setText("Error reading coach schedule: " + ex.getMessage());
                        }
                    }
                }
            }
        }
    }

    private void loadInfo(JTextArea info) {
        Member m = FileStorage.findMemberById(memberId).orElse(null);
        if (m == null) { info.setText("Member record not found"); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(m.getId()).append("\nName: ").append(m.getName()).append("\nEmail: ").append(m.getEmail()).append("\nPhone: ").append(m.getPhone()).append("\nPlan: ").append(m.getPlan()).append("\nSubscriptionEnd: ").append(m.getSubscriptionEnd()).append("\n");
        if (m.getCoachId()!=null && !m.getCoachId().isEmpty()) {
            Coach c = FileStorage.findCoachById(m.getCoachId()).orElse(null);
            if (c != null) sb.append("Coach: ").append(c.getName()).append(" ("+c.getId()+" - "+c.getEmail()+")\n");
            else sb.append("Coach ID: ").append(m.getCoachId()).append("\n");
        } else {
            sb.append("Coach: None\n");
        }
        info.setText(sb.toString());
    }

    private void doUpdate(JTextArea info) {
        Member m = FileStorage.findMemberById(memberId).orElse(null);
        if (m == null) { JOptionPane.showMessageDialog(this, "Member record not found"); return; }
        String name = JOptionPane.showInputDialog(this, "Name:", m.getName()); if (name==null) return;
        String email = JOptionPane.showInputDialog(this, "Email:", m.getEmail()); if (email==null) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:", m.getPhone()); if (phone==null) return;
        m.setName(name); m.setEmail(email); m.setPhone(phone);
        try { FileStorage.updateMember(m); loadInfo(info); JOptionPane.showMessageDialog(this, "Updated"); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
