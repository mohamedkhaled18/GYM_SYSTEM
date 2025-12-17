package com.gym.storage;

import com.gym.model.User;
import com.gym.model.Member;
import com.gym.model.Coach;
import com.gym.model.Billing;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

public class FileStorage {
    private static final Path DATA_DIR = Path.of(System.getProperty("user.dir"), "data");
    private static final Path USERS_FILE = DATA_DIR.resolve("users.txt");
    private static final Path MEMBERS_FILE = DATA_DIR.resolve("members.txt");
    private static final Path COACHES_FILE = DATA_DIR.resolve("coaches.txt");
    private static final Path BILLING_FILE = DATA_DIR.resolve("billing.txt");

    static {
        try {
            if (!Files.exists(DATA_DIR)) Files.createDirectories(DATA_DIR);
            if (!Files.exists(USERS_FILE)) {
                Files.writeString(USERS_FILE, "id,username,password,role\n1,admin,admin,ADMIN\n");
            }
            if (!Files.exists(COACHES_FILE)) {
                Files.writeString(COACHES_FILE, "id,name,email,phone\n1,Coach One,coach1@example.com,555-0001\n");
            }
            if (!Files.exists(MEMBERS_FILE)) {
                Files.writeString(MEMBERS_FILE, "id,name,email,phone,coachId,plan,subscriptionEnd\n1,Member One,member1@example.com,555-0002,1,Monthly,2025-12-31\n");
            }
            if (!Files.exists(BILLING_FILE)) {
                Files.writeString(BILLING_FILE, "id,memberId,amount,date,description\n1,1,50.00,2025-01-01,Registration\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<User> loadUsers() {
        List<User> res = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE.toFile()))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line);
                if (parts.length >= 4) {
                    User u = new User(parts[0], User.unescape(parts[1]), User.unescape(parts[2]), parts[3]);
                    res.add(u);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return res;
    }

    public static Optional<User> findUserByUsername(String username) {
        return loadUsers().stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    public static void saveUsers(List<User> users) throws IOException {
        File tmp = USERS_FILE.resolveSibling("users.txt.tmp").toFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(tmp))) {
            pw.println("id,username,password,role");
            for (User u : users) pw.println(u.toCsv());
        }
        Files.move(tmp.toPath(), USERS_FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }

    public static List<Coach> loadCoaches() {
        List<Coach> res = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(COACHES_FILE.toFile()))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line);
                if (parts.length >= 4) {
                    Coach c = new Coach(parts[0], Coach.unescape(parts[1]), Coach.unescape(parts[2]), Coach.unescape(parts[3]));
                    res.add(c);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return res;
    }

    public static void saveCoaches(List<Coach> coaches) throws IOException {
        File tmp = COACHES_FILE.resolveSibling("coaches.txt.tmp").toFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(tmp))) {
            pw.println("id,name,email,phone");
            for (Coach c : coaches) pw.println(c.toCsv());
        }
        Files.move(tmp.toPath(), COACHES_FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }

    public static List<Member> loadMembers() {
        List<Member> res = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(MEMBERS_FILE.toFile()))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line);
                if (parts.length >= 7) {
                    Member m = new Member(parts[0], Member.unescape(parts[1]), Member.unescape(parts[2]), Member.unescape(parts[3]), Member.unescape(parts[4]), Member.unescape(parts[5]), Member.unescape(parts[6]));
                    res.add(m);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return res;
    }

    public static void saveMembers(List<Member> members) throws IOException {
        File tmp = MEMBERS_FILE.resolveSibling("members.txt.tmp").toFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(tmp))) {
            pw.println("id,name,email,phone,coachId,plan,subscriptionEnd");
            for (Member m : members) pw.println(m.toCsv());
        }
        Files.move(tmp.toPath(), MEMBERS_FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }

    public static List<Billing> loadBillings() {
        List<Billing> res = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(BILLING_FILE.toFile()))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line);
                if (parts.length >= 5) {
                    Billing b = new Billing(parts[0], Billing.unescape(parts[1]), Billing.unescape(parts[2]), Billing.unescape(parts[3]), Billing.unescape(parts[4]));
                    res.add(b);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return res;
    }

    public static void saveBillings(List<Billing> billings) throws IOException {
        File tmp = BILLING_FILE.resolveSibling("billing.txt.tmp").toFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(tmp))) {
            pw.println("id,memberId,amount,date,description");
            for (Billing b : billings) pw.println(b.toCsv());
        }
        Files.move(tmp.toPath(), BILLING_FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }

    public static Optional<Coach> findCoachById(String id) {
        return loadCoaches().stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public static Optional<Member> findMemberById(String id) {
        return loadMembers().stream().filter(m -> m.getId().equals(id)).findFirst();
    }


    public static void addUser(User u) throws IOException {
        List<User> users = loadUsers();
        users.add(u);
        saveUsers(users);
    }

    public static void updateUser(User u) throws IOException {
        List<User> users = loadUsers();
        for (int i = 0; i < users.size(); i++) if (users.get(i).getId().equals(u.getId())) users.set(i, u);
        saveUsers(users);
    }

    public static void deleteUser(String id) throws IOException {
        List<User> users = loadUsers().stream().filter(x -> !x.getId().equals(id)).collect(Collectors.toList());
        saveUsers(users);
    }

    public static void addCoach(Coach c) throws IOException { List<Coach> list = loadCoaches(); list.add(c); saveCoaches(list); }
    public static void updateCoach(Coach c) throws IOException { List<Coach> list = loadCoaches(); for (int i=0;i<list.size();i++) if (list.get(i).getId().equals(c.getId())) list.set(i,c); saveCoaches(list); }
    public static void deleteCoach(String id) throws IOException { List<Coach> list = loadCoaches().stream().filter(x->!x.getId().equals(id)).collect(Collectors.toList()); saveCoaches(list); }

    public static void addMember(Member m) throws IOException { List<Member> list = loadMembers(); list.add(m); saveMembers(list); }
    public static void updateMember(Member m) throws IOException { List<Member> list = loadMembers(); for (int i=0;i<list.size();i++) if (list.get(i).getId().equals(m.getId())) list.set(i,m); saveMembers(list); }
    public static void deleteMember(String id) throws IOException { List<Member> list = loadMembers().stream().filter(x->!x.getId().equals(id)).collect(Collectors.toList()); saveMembers(list); }

    public static void addBilling(Billing b) throws IOException { List<Billing> list = loadBillings(); list.add(b); saveBillings(list); }
    public static void updateBilling(Billing b) throws IOException { List<Billing> list = loadBillings(); for (int i=0;i<list.size();i++) if (list.get(i).getId().equals(b.getId())) list.set(i,b); saveBillings(list); }
    public static void deleteBilling(String id) throws IOException { List<Billing> list = loadBillings().stream().filter(x->!x.getId().equals(id)).collect(Collectors.toList()); saveBillings(list); }


    public static List<Member> getExpiringMembers(int days) {
        DateTimeFormatter f = DateTimeFormatter.ISO_LOCAL_DATE;
        LocalDate cutoff = LocalDate.now().plusDays(days);
        return loadMembers().stream().filter(m -> {
            try {
                if (m.getSubscriptionEnd() == null || m.getSubscriptionEnd().isEmpty()) return false;
                LocalDate d = LocalDate.parse(m.getSubscriptionEnd(), f);
                return !d.isAfter(cutoff);
            } catch (Exception ex) { return false; }
        }).collect(Collectors.toList());
    }

    private static String[] splitCsv(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (esc) {
                cur.append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else if (c == ',') {
                out.add(cur.toString()); cur.setLength(0);
            } else cur.append(c);
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}