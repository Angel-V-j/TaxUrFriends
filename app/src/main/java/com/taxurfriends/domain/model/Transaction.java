package com.taxurfriends.domain.model;

public class Transaction {
    private final String id;
    private final String userId;
    private final String subId;
    private boolean isBilling;
    private long date;
    private String description;

    public Transaction(String id, String userId, String subId, boolean isBilling, long date, String description) {
        this.id = id;
        this.userId = userId;
        this.subId = subId;
        this.isBilling = isBilling;
        this.date = date;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getSubId() {
        return subId;
    }

    public boolean getIsBilling() {
        return isBilling;
    }

    public void setIsBilling(boolean isBilling) {
        this.isBilling = isBilling;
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
