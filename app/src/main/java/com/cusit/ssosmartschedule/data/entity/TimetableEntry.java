package com.cusit.ssosmartschedule.data.entity;

import static androidx.room.ForeignKey.CASCADE;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "timetable_entries",
        foreignKeys = {
                @ForeignKey(entity = Course.class, parentColumns = "id", childColumns = "courseId", onDelete = CASCADE),
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "facultyId", onDelete = CASCADE),
                @ForeignKey(entity = Classroom.class, parentColumns = "id", childColumns = "classroomId", onDelete = CASCADE)
        },
        indices = {
                @Index("courseId"),
                @Index("facultyId"),
                @Index("classroomId"),
                @Index(value = {"dayOfWeek", "startMinute"})
        })
public class TimetableEntry {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long courseId;
    public long facultyId;
    public long classroomId;

    /** 1 = Monday ... 6 = Saturday. */
    public int dayOfWeek;
    /** Minutes after midnight. */
    public int startMinute;
    public int endMinute;

    @NonNull public String section = "";
}
