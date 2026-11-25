package com.cusit.ssosmartschedule.data.entity;

import static androidx.room.ForeignKey.CASCADE;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "change_requests",
        foreignKeys = {
                @ForeignKey(entity = TimetableEntry.class, parentColumns = "id", childColumns = "timetableEntryId", onDelete = CASCADE),
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "facultyId", onDelete = CASCADE),
                @ForeignKey(entity = Classroom.class, parentColumns = "id", childColumns = "requestedClassroomId", onDelete = CASCADE)
        },
        indices = {
                @Index("timetableEntryId"),
                @Index("facultyId"),
                @Index("requestedClassroomId")
        })
public class ChangeRequest {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long timetableEntryId;
    public long facultyId;

    public int requestedDay;
    public int requestedStartMinute;
    public int requestedEndMinute;
    public long requestedClassroomId;

    @NonNull public String reason = "";
    @NonNull public String status = STATUS_PENDING;
    @NonNull public String adminRemark = "";
    public long createdAt;
}
