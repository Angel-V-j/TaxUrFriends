package com.taxurfriends.domain.model;

public class Transaction {
    private String id;
    private String userId;
    private String personId;
    private String subId;
    private int amount;
    private BillingType billingType;
    private long date;
    private String description;

    public Transaction() {}
    public Transaction(String id, String userId, String personId, String subId, int amount, BillingType billingType, long date, String description) {
        this.id = id;
        this.userId = userId;
        this.personId = personId;
        this.subId = subId;
        this.amount = amount;
        this.billingType = billingType;
        this.date = date;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }
    public String getPersonId() {
        return personId;
    }

    public String getSubId() {
        return subId;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public BillingType getBillingType() {
        return billingType;
    }

    public void setBillingType(BillingType billingType) {
        this.billingType = billingType;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
