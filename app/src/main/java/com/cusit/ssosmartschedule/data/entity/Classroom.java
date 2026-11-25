package com.cusit.ssosmartschedule.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "classrooms", indices = {@Index(value = {"name"}, unique = true)})
public class Classroom {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String name = "";
    public int capacity;
}
