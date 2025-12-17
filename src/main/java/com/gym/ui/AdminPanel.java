package com.gym.ui;

import com.gym.model.User;
import com.gym.model.Coach;
import com.gym.model.Member;
import com.gym.model.Billing;
import com.gym.storage.FileStorage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
// import java.util.List;

public class AdminPanel extends JPanel {
    private MainFrame parent;
    private JLabel lblWelcome = new JLabel();
    
    private JPanel pnlNotification;
    private JLabel lblNotification;
    private JButton btnViewNotification;
    private JButton btnDismissNotification;

    
    private String currentAdminUsername = "";
    private JTextField txtProfileUsername;
    private JPasswordField txtProfilePassword;
    private JButton btnProfileEdit;
    private JButton btnProfileSave;
    private JButton btnProfileCancel;
    private JButton btnProfileLogout;

    private DefaultTableModel usersModel = new DefaultTableModel(new String[]{"ID","Username","Role"},0){ public boolean isCellEditable(int r,int c){return false;} };
    private DefaultTableModel coachesModel = new DefaultTableModel(new String[]{"ID","Name","Email","Phone"},0){ public boolean isCellEditable(int r,int c){return false;} };
    private DefaultTableModel membersModel = new DefaultTableModel(new String[]{"ID","Name","Email","Phone","Coach","Plan","SubEnd"},0){ public boolean isCellEditable(int r,int c){return false;} };
    private DefaultTableModel billingModel = new DefaultTableModel(new String[]{"ID","MemberId","Amount","Date","Desc"},0){ public boolean isCellEditable(int r,int c){return false;} };

    
    private javax.swing.JTextField txtCoachSearch;
    private javax.swing.JTextField txtMemberSearch;

    public AdminPanel(MainFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        lblWelcome.setFont(lblWelcome.getFont().deriveFont(16f));
        add(lblWelcome, BorderLayout.NORTH);

        
        pnlNotification = new JPanel(new FlowLayout(FlowLayout.CENTER));
        lblNotification = new JLabel();
        lblNotification.setForeground(Color.RED);
        btnViewNotification = new JButton("View");
        btnDismissNotification = new JButton("Dismiss");
        pnlNotification.add(lblNotification); pnlNotification.add(btnViewNotification); pnlNotification.add(btnDismissNotification);
        pnlNotification.setVisible(false);
        add(pnlNotification, BorderLayout.AFTER_LAST_LINE);

        JTabbedPane tabs = new JTabbedPane();

        
        JPanel pProfile = new JPanel(new GridBagLayout());
        GridBagConstraints gbcp = new GridBagConstraints();
        gbcp.insets = new Insets(5,5,5,5);
        gbcp.gridx = 0; gbcp.gridy = 0; gbcp.anchor = GridBagConstraints.WEST;
        pProfile.add(new JLabel("Username:"), gbcp);
        gbcp.gridx = 1; txtProfileUsername = new JTextField(20); pProfile.add(txtProfileUsername, gbcp);

        gbcp.gridx = 0; gbcp.gridy = 1; pProfile.add(new JLabel("Password:"), gbcp);
        gbcp.gridx = 1; txtProfilePassword = new JPasswordField(20); pProfile.add(txtProfilePassword, gbcp);

        gbcp.gridx = 0; gbcp.gridy = 2; gbcp.gridwidth = 2; gbcp.anchor = GridBagConstraints.CENTER;
        JPanel pButtons = new JPanel();
        btnProfileEdit = new JButton("Edit");
        btnProfileSave = new JButton("Save");
        btnProfileCancel = new JButton("Cancel");
        btnProfileLogout = new JButton("Logout");
        pButtons.add(btnProfileEdit); pButtons.add(btnProfileSave); pButtons.add(btnProfileCancel); pButtons.add(btnProfileLogout);
        pProfile.add(pButtons, gbcp);

        tabs.addTab("Profile", pProfile);

        
        JPanel pUsers = new JPanel(new BorderLayout());
        JTable tblUsers = new JTable(usersModel);
        pUsers.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        JPanel up = new JPanel();
        JButton btnUserAdd = new JButton("Add User"); JButton btnUserEdit = new JButton("Edit"); JButton btnUserDel = new JButton("Delete"); JButton btnUserRefresh = new JButton("Refresh"); JButton btnUserLogout = new JButton("Logout");
        up.add(btnUserAdd); up.add(btnUserEdit); up.add(btnUserDel); up.add(btnUserRefresh); up.add(btnUserLogout);
        pUsers.add(up, BorderLayout.SOUTH);
        btnUserLogout.addActionListener(e -> parent.showLogin());
        tabs.addTab("Users", pUsers);

        
        JPanel pCoaches = new JPanel(new BorderLayout());
        
        JPanel coachTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        coachTop.add(new JLabel("Search:"));
        txtCoachSearch = new JTextField(20);
        JButton btnCoachSearch = new JButton("Search");
        JButton btnCoachClear = new JButton("Clear");
        coachTop.add(txtCoachSearch); coachTop.add(btnCoachSearch); coachTop.add(btnCoachClear);
        pCoaches.add(coachTop, BorderLayout.NORTH);

        JTable tblCoaches = new JTable(coachesModel);
        pCoaches.add(new JScrollPane(tblCoaches), BorderLayout.CENTER);
        JPanel cp = new JPanel(); JButton btnCoachAdd = new JButton("Add"); JButton btnCoachEdit = new JButton("Edit"); JButton btnCoachDel = new JButton("Delete"); JButton btnCoachRefresh = new JButton("Refresh"); JButton btnCoachLogout = new JButton("Logout"); cp.add(btnCoachAdd); cp.add(btnCoachEdit); cp.add(btnCoachDel); cp.add(btnCoachRefresh); cp.add(btnCoachLogout);
        pCoaches.add(cp, BorderLayout.SOUTH);
        btnCoachLogout.addActionListener(e -> parent.showLogin());
        tabs.addTab("Coaches", pCoaches);

        
        btnCoachSearch.addActionListener(e -> loadCoaches(txtCoachSearch.getText().trim()));
        btnCoachClear.addActionListener(e -> { txtCoachSearch.setText(""); loadCoaches(); });
        txtCoachSearch.addActionListener(e -> loadCoaches(txtCoachSearch.getText().trim()));

        
        JPanel pMembers = new JPanel(new BorderLayout());
        
        JPanel memberTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        memberTop.add(new JLabel("Search:"));
        txtMemberSearch = new JTextField(20);
        JButton btnMemberSearch = new JButton("Search");
        JButton btnMemberClear = new JButton("Clear");
        memberTop.add(txtMemberSearch); memberTop.add(btnMemberSearch); memberTop.add(btnMemberClear);
        pMembers.add(memberTop, BorderLayout.NORTH);

        JTable tblMembers = new JTable(membersModel);
        pMembers.add(new JScrollPane(tblMembers), BorderLayout.CENTER);
        JPanel mp = new JPanel(); JButton btnMemberAdd = new JButton("Add"); JButton btnMemberEdit = new JButton("Edit"); JButton btnMemberDel = new JButton("Delete"); JButton btnMemberAssign = new JButton("Assign Coach"); JButton btnMemberRefresh = new JButton("Refresh"); JButton btnMemberLogout = new JButton("Logout"); mp.add(btnMemberAdd); mp.add(btnMemberEdit); mp.add(btnMemberDel); mp.add(btnMemberAssign); mp.add(btnMemberRefresh); mp.add(btnMemberLogout);
        pMembers.add(mp, BorderLayout.SOUTH);
        btnMemberLogout.addActionListener(e -> parent.showLogin());
        tabs.addTab("Members", pMembers);

        
        btnMemberSearch.addActionListener(e -> loadMembers(txtMemberSearch.getText().trim()));
        btnMemberClear.addActionListener(e -> { txtMemberSearch.setText(""); loadMembers(); });
        txtMemberSearch.addActionListener(e -> loadMembers(txtMemberSearch.getText().trim()));

        
        JPanel pBilling = new JPanel(new BorderLayout());
        JTable tblBilling = new JTable(billingModel);
        pBilling.add(new JScrollPane(tblBilling), BorderLayout.CENTER);
        JPanel bp = new JPanel(); JButton btnBillAdd = new JButton("Add"); JButton btnBillEdit = new JButton("Edit"); JButton btnBillDel = new JButton("Delete"); JButton btnBillRefresh = new JButton("Refresh"); JButton btnBillLogout = new JButton("Logout"); bp.add(btnBillAdd); bp.add(btnBillEdit); bp.add(btnBillDel); bp.add(btnBillRefresh); bp.add(btnBillLogout);
        pBilling.add(bp, BorderLayout.SOUTH);
        btnBillLogout.addActionListener(e -> parent.showLogin());
        tabs.addTab("Billing", pBilling);

        add(tabs, BorderLayout.CENTER);

        JPanel bottom = new JPanel(); JButton btnCheck = new JButton("Check subscriptions"); JButton btnReport = new JButton("Generate Member Report"); JButton btnLogout = new JButton("Logout"); bottom.add(btnCheck); bottom.add(btnReport); bottom.add(btnLogout);
        add(bottom, BorderLayout.SOUTH);

        
        btnUserRefresh.addActionListener(e -> loadUsers());
        btnUserAdd.addActionListener(e -> doAddUser());
        btnUserEdit.addActionListener(e -> doEditUser(tblUsers));
        btnUserDel.addActionListener(e -> doDeleteUser(tblUsers));

        
        btnProfileEdit.addActionListener(e -> setProfileEditable(true));
        btnProfileSave.addActionListener(e -> { saveProfile(); setProfileEditable(false); });
        btnProfileCancel.addActionListener(e -> {
            
            User user = FileStorage.findUserByUsername(currentAdminUsername).orElse(null);
            if (user != null) {
                txtProfileUsername.setText(user.getUsername());
                txtProfilePassword.setText(user.getPassword());
            }
            setProfileEditable(false);
        });
        btnProfileLogout.addActionListener(e -> parent.showLogin());

        
        txtProfileUsername.setText(""); txtProfilePassword.setText("");
        setProfileEditable(false);

        btnCoachRefresh.addActionListener(e -> loadCoaches());
        btnCoachAdd.addActionListener(e -> doAddCoach());
        btnCoachEdit.addActionListener(e -> doEditCoach(tblCoaches));
        btnCoachDel.addActionListener(e -> doDeleteCoach(tblCoaches));

        btnMemberRefresh.addActionListener(e -> loadMembers());
        btnMemberAdd.addActionListener(e -> doAddMember());
        btnMemberEdit.addActionListener(e -> doEditMember(tblMembers));
        btnMemberDel.addActionListener(e -> doDeleteMember(tblMembers));
        btnMemberAssign.addActionListener(e -> doAssignCoach(tblMembers));

        btnBillRefresh.addActionListener(e -> loadBilling());
        btnBillAdd.addActionListener(e -> doAddBilling());
        btnBillEdit.addActionListener(e -> doEditBilling(tblBilling));
        btnBillDel.addActionListener(e -> doDeleteBilling(tblBilling));

        btnCheck.addActionListener((ActionEvent e) -> SubscriptionChecker.showExpiring(this,7));
        btnReport.addActionListener(e -> generateMemberReport());
        btnLogout.addActionListener(e -> parent.showLogin());

        
        btnViewNotification.addActionListener(e -> SubscriptionChecker.showExpiring(this, 7));
        btnDismissNotification.addActionListener(e -> pnlNotification.setVisible(false));
        loadUsers(); 
        loadCoaches();
        loadMembers();
        loadBilling();        
        updateSubscriptionNotification(7);
    }

    private void updateSubscriptionNotification(int days) {
        java.util.List<Member> exp = FileStorage.getExpiringMembers(days);
        if (exp == null || exp.isEmpty()) {
            pnlNotification.setVisible(false);
            return;
        }
        lblNotification.setText("⚠ " + exp.size() + " subscription(s) expiring within " + days + " days");
        pnlNotification.setVisible(true);
    }

    public void setWelcome(String username) { 
        lblWelcome.setText("Admin: " + username); 
        currentAdminUsername = username;
        
        if (txtProfileUsername != null && txtProfilePassword != null) {
            com.gym.model.User u = FileStorage.findUserByUsername(username).orElse(null);
            if (u != null) {
                txtProfileUsername.setText(u.getUsername());
                txtProfilePassword.setText(u.getPassword());
            } else {
                txtProfileUsername.setText(username);
                txtProfilePassword.setText("");
            }
        }
    }

    private void loadUsers() {
        usersModel.setRowCount(0);
        for (User u : FileStorage.loadUsers()) usersModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
    }

    private void loadCoaches() { loadCoaches(""); }

    private void loadCoaches(String filter) {
        coachesModel.setRowCount(0);
        String q = (filter == null) ? "" : filter.toLowerCase();
        for (Coach c : FileStorage.loadCoaches()) {
            if (!q.isEmpty()) {
                boolean match = false;
                if (c.getId() != null && c.getId().toLowerCase().contains(q)) match = true;
                if (c.getName() != null && c.getName().toLowerCase().contains(q)) match = true;
                if (c.getEmail() != null && c.getEmail().toLowerCase().contains(q)) match = true;
                if (c.getPhone() != null && c.getPhone().toLowerCase().contains(q)) match = true;
                if (!match) continue;
            }
            coachesModel.addRow(new Object[]{c.getId(), c.getName(), c.getEmail(), c.getPhone()});
        }
    }

    private void loadMembers() { loadMembers(""); }

    private void loadMembers(String filter) {
        membersModel.setRowCount(0);
        String q = (filter == null) ? "" : filter.toLowerCase();
        for (Member m : FileStorage.loadMembers()) {
            
            String coachDisplay = "";
            if (m.getCoachId() != null && !m.getCoachId().isEmpty()) {
                coachDisplay = m.getCoachId();
                java.util.Optional<Coach> oc = FileStorage.findCoachById(m.getCoachId());
                if (oc.isPresent()) {
                    Coach c = oc.get();
                    coachDisplay = c.getName() + " (" + c.getId() + ")";
                }
            }

            if (!q.isEmpty()) {
                boolean match = false;
                if (m.getId() != null && m.getId().toLowerCase().contains(q)) match = true;
                if (m.getName() != null && m.getName().toLowerCase().contains(q)) match = true;
                if (m.getEmail() != null && m.getEmail().toLowerCase().contains(q)) match = true;
                if (m.getPhone() != null && m.getPhone().toLowerCase().contains(q)) match = true;
                if (coachDisplay != null && coachDisplay.toLowerCase().contains(q)) match = true;
                if (m.getPlan() != null && m.getPlan().toLowerCase().contains(q)) match = true;
                if (m.getSubscriptionEnd() != null && m.getSubscriptionEnd().toLowerCase().contains(q)) match = true;
                if (!match) continue;
            }
            membersModel.addRow(new Object[]{m.getId(), m.getName(), m.getEmail(), m.getPhone(), coachDisplay, m.getPlan(), m.getSubscriptionEnd()});
        }
        
        updateSubscriptionNotification(7);
    }

    private void loadBilling() {
        billingModel.setRowCount(0);
        for (Billing b : FileStorage.loadBillings()) billingModel.addRow(new Object[]{b.getId(), b.getMemberId(), b.getAmount(), b.getDate(), b.getDescription()});
    }

    private String promptFutureDate(String message, String initial) {
        while (true) {
            String s = JOptionPane.showInputDialog(this, message, initial);
            if (s == null) return null;
            s = s.trim();
            if (s.isEmpty()) { JOptionPane.showMessageDialog(this, "Date is required and must be in YYYY-MM-DD format.", "Invalid Date", JOptionPane.ERROR_MESSAGE); continue; }
            try {
                java.time.LocalDate d = LocalDate.parse(s);
                if (d.isBefore(LocalDate.now())) { JOptionPane.showMessageDialog(this, "Date cannot be before today.", "Invalid Date", JOptionPane.ERROR_MESSAGE); continue; }
                return s;
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Invalid Date", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    

    
    private void generateMemberReport() {
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Compose Report", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(700, 500);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel(new BorderLayout(8,8));
        JPanel top = new JPanel(new BorderLayout(6,6));
        JTextField titleField = new JTextField();
        top.add(new JLabel("Title:"), BorderLayout.WEST);
        top.add(titleField, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        p.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel btns = new JPanel();
        JButton btnSave = new JButton("Save Report");
        JButton btnCancel = new JButton("Cancel");
        btns.add(btnSave); btns.add(btnCancel);
        p.add(btns, BorderLayout.SOUTH);


        btnSave.addActionListener(e -> {
            try {
                String title = titleField.getText().trim();
                DateTimeFormatter tf = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
                String stamp = LocalDateTime.now().format(tf);
                String fileName = (title.isEmpty() ? "report_" + stamp : title.replaceAll("[^a-zA-Z0-9-_]", "_") + "_" + stamp) + ".txt";
                Path reportsDir = Path.of(System.getProperty("user.dir"), "data", "reports");
                if (!Files.exists(reportsDir)) Files.createDirectories(reportsDir);
                Path out = reportsDir.resolve(fileName);
                try (java.io.PrintWriter pw = new java.io.PrintWriter(Files.newBufferedWriter(out))) {
                    if (!title.isEmpty()) pw.println(title + "\n");
                    pw.println(area.getText());
                }
                int opt = JOptionPane.showConfirmDialog(dlg, "Report saved:\n" + out.toString() + "\n\nOpen the report file?", "Report", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (opt == JOptionPane.YES_OPTION) {
                    try {
                        if (java.awt.Desktop.isDesktopSupported()) {
                            java.awt.Desktop.getDesktop().open(out.toFile());
                        } else {
                            
                            java.awt.Desktop.getDesktop().open(out.getParent().toFile());
                        }
                    } catch (Exception ex) {
                        try {
                            
                            java.awt.Desktop.getDesktop().open(out.getParent().toFile());
                        } catch (Exception ex2) {
                            JOptionPane.showMessageDialog(dlg, "Could not open file or folder: " + ex2.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
                dlg.dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(dlg, "Failed to save report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancel.addActionListener(e -> dlg.dispose());

        dlg.add(p);
        dlg.setVisible(true);
    }
    private void doAddUser() {
        String username = JOptionPane.showInputDialog(this, "Username:"); if (username==null) return;
        String pass = JOptionPane.showInputDialog(this, "Password:"); if (pass==null) return;
        String role = JOptionPane.showInputDialog(this, "Role (ADMIN/COACH/MEMBER):", "MEMBER"); if (role==null) return;
        String id = String.valueOf(System.currentTimeMillis()%1000000);
        User u = new User(id, username, pass, role.toUpperCase());
        try { FileStorage.addUser(u); loadUsers(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doEditUser(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a user"); return; }
        String id = (String) usersModel.getValueAt(r,0);
        User u = FileStorage.loadUsers().stream().filter(x->x.getId().equals(id)).findFirst().orElse(null); if (u==null) return;

        
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Edit Profile", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel p = new JPanel(new BorderLayout(8,8));
        JPanel fields = new JPanel(new GridLayout(0,2,6,6));
        fields.add(new JLabel("Username:"));
        JTextField txtUser = new JTextField(u.getUsername());
        fields.add(txtUser);
        fields.add(new JLabel("Password:"));
        JPasswordField txtPass = new JPasswordField(u.getPassword());
        fields.add(txtPass);
        fields.add(new JLabel("Role (ADMIN/COACH/MEMBER):"));
        JTextField txtRole = new JTextField(u.getRole());
        fields.add(txtRole);
        p.add(fields, BorderLayout.CENTER);

        JPanel bp = new JPanel();
        JButton btnSave = new JButton("Save"); JButton btnCancel = new JButton("Cancel");
        bp.add(btnSave); bp.add(btnCancel);
        p.add(bp, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> {
            String newUser = txtUser.getText().trim();
            String newPass = new String(txtPass.getPassword()).trim();
            String newRole = txtRole.getText().trim().toUpperCase();
            if (newUser.isEmpty() || newPass.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Username and password cannot be empty", "Validation", JOptionPane.ERROR_MESSAGE); return; }
            boolean exists = FileStorage.loadUsers().stream().anyMatch(x -> !x.getId().equals(id) && x.getUsername().equalsIgnoreCase(newUser));
            if (exists) { JOptionPane.showMessageDialog(dlg, "Username already exists", "Validation", JOptionPane.ERROR_MESSAGE); return; }
            u.setUsername(newUser); u.setPassword(newPass); u.setRole(newRole);
            try { FileStorage.updateUser(u); loadUsers(); updateSubscriptionNotification(7); JOptionPane.showMessageDialog(dlg, "Saved", "Success", JOptionPane.INFORMATION_MESSAGE); dlg.dispose(); } catch (IOException ex) { JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        });

        btnCancel.addActionListener(e -> dlg.dispose());

        dlg.add(p);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void doDeleteUser(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a user"); return; }
        String id = (String) usersModel.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Delete user " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { FileStorage.deleteUser(id); loadUsers(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void doAddCoach() {
        String id = String.valueOf(System.currentTimeMillis()%1000000);
        String name = JOptionPane.showInputDialog(this, "Name:"); if (name==null) return;
        String email = JOptionPane.showInputDialog(this, "Email:"); if (email==null) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:"); if (phone==null) return;
        try { FileStorage.addCoach(new Coach(id, name, email, phone)); loadCoaches(); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doEditCoach(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a coach"); return; }
        String id = (String) coachesModel.getValueAt(r,0);
        Coach c = FileStorage.loadCoaches().stream().filter(x->x.getId().equals(id)).findFirst().orElse(null); if (c==null) return;
        String name = JOptionPane.showInputDialog(this, "Name:", c.getName()); if (name==null) return;
        String email = JOptionPane.showInputDialog(this, "Email:", c.getEmail()); if (email==null) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:", c.getPhone()); if (phone==null) return;
        c.setName(name); c.setEmail(email); c.setPhone(phone); try { FileStorage.updateCoach(c); loadCoaches(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doDeleteCoach(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a coach"); return; }
        String id = (String) coachesModel.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Delete coach " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { FileStorage.deleteCoach(id); loadCoaches(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void doAddMember() {
        String id = String.valueOf(System.currentTimeMillis()%1000000);
        String name = JOptionPane.showInputDialog(this, "Name:"); if (name==null) return;
        String email = JOptionPane.showInputDialog(this, "Email:"); if (email==null) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:"); if (phone==null) return;
        String plan = JOptionPane.showInputDialog(this, "Plan:", "Monthly"); if (plan==null) return;
        String end = promptFutureDate("Subscription end (YYYY-MM-DD):", "2025-12-31"); if (end==null) return;
        try { FileStorage.addMember(new Member(id, name, email, phone, "", plan, end)); loadMembers(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doEditMember(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a member"); return; }
        String id = (String) membersModel.getValueAt(r,0);
        Member m = FileStorage.findMemberById(id).orElse(null); if (m==null) return;
        String name = JOptionPane.showInputDialog(this, "Name:", m.getName()); if (name==null) return;
        String email = JOptionPane.showInputDialog(this, "Email:", m.getEmail()); if (email==null) return;
        String phone = JOptionPane.showInputDialog(this, "Phone:", m.getPhone()); if (phone==null) return;
        String plan = JOptionPane.showInputDialog(this, "Plan:", m.getPlan()); if (plan==null) return;
        String end = promptFutureDate("Subscription end (YYYY-MM-DD):", m.getSubscriptionEnd()); if (end==null) return;
        m.setName(name); m.setEmail(email); m.setPhone(phone); m.setPlan(plan); m.setSubscriptionEnd(end);
        try { FileStorage.updateMember(m); loadMembers(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doDeleteMember(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a member"); return; }
        String id = (String) membersModel.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Delete member " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { FileStorage.deleteMember(id); loadMembers(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void doAssignCoach(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a member"); return; }
        String id = (String) membersModel.getValueAt(r,0);
        Member m = FileStorage.findMemberById(id).orElse(null); if (m==null) return;

        java.util.List<Coach> coaches = FileStorage.loadCoaches();
        if (coaches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No coaches found. Add a coach first.", "No Coaches", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] options = new String[coaches.size() + 1];
        options[0] = "None";
        int sel = 0;
        for (int i = 0; i < coaches.size(); i++) {
            Coach c = coaches.get(i);
            options[i + 1] = c.getId() + " - " + c.getName();
            if (c.getId().equals(m.getCoachId())) sel = i + 1;
        }

        String choice = (String) JOptionPane.showInputDialog(this, "Select coach:", "Assign Coach", JOptionPane.PLAIN_MESSAGE, null, options, options[sel]);
        if (choice == null) return;

        String newCoachId = "";
        if (!choice.equals("None")) {
            String[] parts = choice.split(" - ");
            newCoachId = parts[0];
        }

        m.setCoachId(newCoachId);
        try {
            FileStorage.updateMember(m);
            loadMembers();
            updateSubscriptionNotification(7);
            JOptionPane.showMessageDialog(this, "Member updated.");
        } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doAddBilling() {
        String id = String.valueOf(System.currentTimeMillis()%1000000);
        String memberId = JOptionPane.showInputDialog(this, "Member ID:"); if (memberId==null) return;
        String amount = JOptionPane.showInputDialog(this, "Amount:", "0.00"); if (amount==null) return;
        String date = JOptionPane.showInputDialog(this, "Date (YYYY-MM-DD):", "2025-01-01"); if (date==null) return;
        String desc = JOptionPane.showInputDialog(this, "Description:"); if (desc==null) return;
        try { FileStorage.addBilling(new Billing(id, memberId, amount, date, desc)); loadBilling(); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doEditBilling(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a billing row"); return; }
        String id = (String) billingModel.getValueAt(r,0);
        Billing b = FileStorage.loadBillings().stream().filter(x->x.getId().equals(id)).findFirst().orElse(null); if (b==null) return;
        String memberId = JOptionPane.showInputDialog(this, "Member ID:", b.getMemberId()); if (memberId==null) return;
        String amount = JOptionPane.showInputDialog(this, "Amount:", b.getAmount()); if (amount==null) return;
        String date = JOptionPane.showInputDialog(this, "Date:", b.getDate()); if (date==null) return;
        String desc = JOptionPane.showInputDialog(this, "Desc:", b.getDescription()); if (desc==null) return;
        b.setMemberId(memberId); b.setAmount(amount); b.setDate(date); b.setDescription(desc);
        try { FileStorage.updateBilling(b); loadBilling(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void doDeleteBilling(JTable tbl) {
        int r = tbl.getSelectedRow(); if (r<0) { JOptionPane.showMessageDialog(this, "Select a billing row"); return; }
        String id = (String) billingModel.getValueAt(r,0);
        if (JOptionPane.showConfirmDialog(this, "Delete billing " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { FileStorage.deleteBilling(id); loadBilling(); updateSubscriptionNotification(7); } catch (IOException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void saveProfile() {
        if (currentAdminUsername == null || currentAdminUsername.isEmpty()) { JOptionPane.showMessageDialog(this, "No admin context available", "Error", JOptionPane.ERROR_MESSAGE); return; }
        String newUser = txtProfileUsername.getText().trim();
        String newPass = new String(txtProfilePassword.getPassword()).trim();
        if (newUser.isEmpty() || newPass.isEmpty()) { JOptionPane.showMessageDialog(this, "Username and password cannot be empty", "Validation", JOptionPane.ERROR_MESSAGE); return; }
        
        com.gym.model.User u = FileStorage.findUserByUsername(currentAdminUsername).orElse(null);
        if (u == null) { JOptionPane.showMessageDialog(this, "Current admin user not found", "Error", JOptionPane.ERROR_MESSAGE); return; }

        boolean exists = FileStorage.loadUsers().stream().anyMatch(x -> !x.getId().equals(u.getId()) && x.getUsername().equalsIgnoreCase(newUser));
        if (exists) { JOptionPane.showMessageDialog(this, "Username already exists", "Validation", JOptionPane.ERROR_MESSAGE); return; }
        u.setUsername(newUser); u.setPassword(newPass);
        try {
            FileStorage.updateUser(u);
            currentAdminUsername = newUser;
            lblWelcome.setText("Admin: " + newUser);
            loadUsers();
            JOptionPane.showMessageDialog(this, "Profile updated", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setProfileEditable(boolean editable) {
        txtProfileUsername.setEditable(editable);
        txtProfilePassword.setEditable(editable);
        btnProfileSave.setVisible(editable);
        btnProfileCancel.setVisible(editable);
        btnProfileEdit.setVisible(!editable);
    }
}
