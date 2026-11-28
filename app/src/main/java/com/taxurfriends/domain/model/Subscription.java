package com.taxurfriends.domain.model;

public class Subscription {

    private String id;
    private String userId;
    private String personId;
    private String name = "";
    private int amount;
    private int billPeriod;
    private PeriodType perType;
    private long nextDate;
    private long startDate;
    private boolean isActive;

    public Subscription() {}

    public Subscription(String id, String userId, String personId, String name, int amount, int billPeriod, PeriodType perType, long nextDate, long startDate, boolean isActive) {
        this.id = id;
        this.userId = userId;
        this.personId = personId;
        this.name = name;
        this.amount = amount;
        this.billPeriod = billPeriod;
        this.perType = perType;
        this.nextDate = nextDate;
        this.startDate = startDate;
        this.isActive = isActive;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public int getBillPeriod() {
        return billPeriod;
    }

    public void setBillPeriod(int period) {
        this.billPeriod = period;
    }

    public PeriodType getPerType() {
        return perType;
    }

    public void setPerType(PeriodType perType) {
        this.perType = perType;
    }

    public long getNextDate() {
        return nextDate;
    }

    public void setNextDate(long date) {
        this.nextDate = date;
    }

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long date) {
        this.startDate = date;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
