package com.gym.model;

public class Billing {
    private String id;
    private String memberId;
    private String amount;
    private String date;
    private String description;

    public Billing() {}

    public Billing(String id, String memberId, String amount, String date, String description) {
        this.id = id; this.memberId = memberId; this.amount = amount; this.date = date; this.description = description;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String toCsv() {
        return String.join(",", id, escape(memberId), escape(amount), escape(date), escape(description));
    }

    public static String escape(String s) { return s == null ? "" : s.replace("\n", "\\n").replace(",", "\\,"); }
    public static String unescape(String s) { return s == null ? "" : s.replace("\\,", ",").replace("\\n", "\n"); }
}
