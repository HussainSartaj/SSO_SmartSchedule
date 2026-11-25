package com.cusit.ssosmartschedule.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sync_logs")
public class SyncLog {

    public static final String ACTION_INSERT = "INSERT";
    public static final String ACTION_UPDATE = "UPDATE";
    public static final String ACTION_DELETE = "DELETE";

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String entityType = "";
    public long entityId;
    @NonNull public String action = ACTION_INSERT;
    public long timestamp;
    public boolean isSynced;
}
