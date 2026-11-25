package com.cusit.ssosmartschedule.data.entity;

import static androidx.room.ForeignKey.CASCADE;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "notifications",
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId", onDelete = CASCADE)
        },
        indices = {
                @Index("userId")
        })
public class NotificationEntry {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;

    @NonNull public String title = "";
    @NonNull public String message = "";
    public long timestamp;
    public boolean isRead;
}
