package com.cusit.ssosmartschedule.data.model;

public class ChangeRequestItem {
    public long id;
    public long timetableEntryId;
    public long facultyId;
    public String facultyName;
    public String courseCode;
    public String courseTitle;
    public String currentSection;
    public String currentRoomName;
    public int currentDayOfWeek;
    public int currentStartMinute;
    public int currentEndMinute;

    public int requestedDayOfWeek;
    public int requestedStartMinute;
    public int requestedEndMinute;
    public long requestedClassroomId;
    public String requestedRoomName;

    public String reason;
    public String status;
    public String adminRemark;
    public long createdAt;
}
