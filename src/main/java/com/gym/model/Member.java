package com.gym.model;

public class Member {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String coachId;
    private String plan;
    private String subscriptionEnd;

    public Member() {
    }

    public Member(String id, String name, String email, String phone, String coachId, String plan,
            String subscriptionEnd) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.coachId = coachId;
        this.plan = plan;
        this.subscriptionEnd = subscriptionEnd;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCoachId() {
        return coachId;
    }

    public void setCoachId(String coachId) {
        this.coachId = coachId;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getSubscriptionEnd() {
        return subscriptionEnd;
    }

    public void setSubscriptionEnd(String subscriptionEnd) {
        this.subscriptionEnd = subscriptionEnd;
    }

    public String toCsv() {
        return String.join(",", id, escape(name), escape(email), escape(phone), escape(coachId == null ? "" : coachId),
                escape(plan == null ? "" : plan), escape(subscriptionEnd == null ? "" : subscriptionEnd));
    }

    public static String escape(String s) {
        return s == null ? "" : s.replace("\n", "\\n").replace(",", "\\,");
    }

    public static String unescape(String s) {
        return s == null ? "" : s.replace("\\,", ",").replace("\\n", "\n");
    }
}
