package com.taxurfriends.domain.model;

public enum BillingType {
    PAYMENT(0),
    BILLING(1);

    private final int databaseValue;

    BillingType(int databaseValue) {
        this.databaseValue = databaseValue;
    }

    public int getDatabaseValue() {
        return databaseValue;
    }

    public static BillingType fromDatabaseValue(int value) {
        for (BillingType type : values()) {
            if (type.databaseValue == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown billing type value: " + value);
    }
}
