package com.cusit.ssosmartschedule.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = {"email"}, unique = true)})
public class User {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_FACULTY = "FACULTY";

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull public String fullName = "";
    @NonNull public String email = "";
    @NonNull public String passwordHash = "";
    @NonNull public String salt = "";
    @NonNull public String role = ROLE_FACULTY;
    public boolean isApproved = true;
}
