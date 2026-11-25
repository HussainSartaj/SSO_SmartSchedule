package com.cusit.ssosmartschedule.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cusit.ssosmartschedule.data.entity.ChangeRequest;
import com.cusit.ssosmartschedule.data.model.ChangeRequestItem;

import java.util.List;

@Dao
public interface ChangeRequestDao {

    String REQUEST_ITEM_SELECT =
            "SELECT r.id AS id, r.timetableEntryId AS timetableEntryId, r.facultyId AS facultyId, "
                    + "u.fullName AS facultyName, c.code AS courseCode, c.title AS courseTitle, "
                    + "t.section AS currentSection, rCurr.name AS currentRoomName, "
                    + "t.dayOfWeek AS currentDayOfWeek, t.startMinute AS currentStartMinute, t.endMinute AS currentEndMinute, "
                    + "r.requestedDay AS requestedDayOfWeek, r.requestedStartMinute AS requestedStartMinute, "
                    + "r.requestedEndMinute AS requestedEndMinute, r.requestedClassroomId AS requestedClassroomId, "
                    + "rReq.name AS requestedRoomName, r.reason AS reason, r.status AS status, "
                    + "r.adminRemark AS adminRemark, r.createdAt AS createdAt "
                    + "FROM change_requests r "
                    + "JOIN timetable_entries t ON t.id = r.timetableEntryId "
                    + "JOIN courses c ON c.id = t.courseId "
                    + "JOIN users u ON u.id = r.facultyId "
                    + "JOIN classrooms rCurr ON rCurr.id = t.classroomId "
                    + "JOIN classrooms rReq ON rReq.id = r.requestedClassroomId ";

    @Insert
    long insert(ChangeRequest request);

    @Update
    void update(ChangeRequest request);

    @Query("SELECT * FROM change_requests WHERE id = :id LIMIT 1")
    ChangeRequest findById(long id);

    @Query("DELETE FROM change_requests WHERE id = :id")
    void deleteById(long id);

    @Query(REQUEST_ITEM_SELECT + "ORDER BY CASE WHEN r.status = 'PENDING' THEN 0 ELSE 1 END, r.createdAt DESC")
    LiveData<List<ChangeRequestItem>> observeAll();

    @Query(REQUEST_ITEM_SELECT + "WHERE r.facultyId = :facultyId ORDER BY r.createdAt DESC")
    LiveData<List<ChangeRequestItem>> observeForFaculty(long facultyId);

    @Query("SELECT COUNT(*) FROM change_requests WHERE status = 'PENDING'")
    LiveData<Integer> observePendingCount();
}
