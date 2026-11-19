package com.taxurfriends.domain.model;

import com.taxurfriends.data.local.mapper.TranMapper;

public class Transaction {
    private String id;
    private String userId;
    private String subId;
    private boolean isBilling;
    private long date;
    private String description;

    public Transaction() {}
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
