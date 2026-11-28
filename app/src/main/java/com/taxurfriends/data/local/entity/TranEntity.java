package com.taxurfriends.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.taxurfriends.domain.model.BillingType;

@Entity(tableName = "transactions",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "id",
                        childColumns = "ownerId",
                        onDelete = ForeignKey.RESTRICT,
                        onUpdate = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = SubEntity.class,
                        parentColumns = "id",
                        childColumns = "subId",
                        onDelete = ForeignKey.RESTRICT,
                        onUpdate = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = "ownerId"),
                @Index(value = "personId"),
                @Index(value = "subId")
        }
)
public class TranEntity {
    @PrimaryKey
    @NonNull
    private String id;
    @NonNull
    private String ownerId;
    @NonNull
    private String personId;
    @NonNull
    private String subId;
    private int amount;
    @NonNull
    @ColumnInfo(name = "isBilling")
    private BillingType billingType;
    private long date;
    private String description;

    public TranEntity(@NonNull String id, @NonNull String ownerId, @NonNull String personId, @NonNull String subId,
                      int amount, @NonNull BillingType billingType, long date, String description) {
        this.id = id;
        this.ownerId = ownerId;
        this.personId = personId;
        this.subId = subId;
        this.amount = amount;
        this.billingType = billingType;
        this.date = date;
        this.description = description;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    @NonNull
    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(@NonNull String ownerId) {
        this.ownerId = ownerId;
    }
    @NonNull
    public String getPersonId() {
        return personId;
    }

    public void setPersonId(@NonNull String personId) {
        this.personId = personId;
    }

    @NonNull
    public String getSubId() {
        return subId;
    }

    public void setSubId(@NonNull String subId) {
        this.subId = subId;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    @NonNull
    public BillingType getBillingType() {
        return billingType;
    }

    public void setBillingType(@NonNull BillingType billingType) {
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
