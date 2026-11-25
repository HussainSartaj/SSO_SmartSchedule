package com.cusit.ssosmartschedule.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "courses", indices = {@Index(value = {"code"}, unique = true)})
public class Course {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String code = "";
    @NonNull public String title = "";
    public int creditHours;
}
