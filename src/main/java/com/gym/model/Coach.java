package com.gym.model;

public class Coach {
    private String id;
    private String name;
    private String email;
    private String phone;

    public Coach() {}

    public Coach(String id, String name, String email, String phone) {
        this.id = id; this.name = name; this.email = email; this.phone = phone;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String toCsv() {
        return String.join(",", id, escape(name), escape(email), escape(phone));
    }

    public static String escape(String s) { return s == null ? "" : s.replace("\n", "\\n").replace(",", "\\,"); }
    public static String unescape(String s) { return s == null ? "" : s.replace("\\,", ",").replace("\\n", "\n"); }
}
