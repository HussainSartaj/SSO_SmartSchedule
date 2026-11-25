package com.cusit.ssosmartschedule.data.model;

/** Read-only, display-ready join of a timetable entry. */
public class TimetableItem {
    public long id;
    public int dayOfWeek;
    public int startMinute;
    public int endMinute;
    public String section;
    public String courseCode;
    public String courseTitle;
    public String facultyName;
    public String classroomName;
}
