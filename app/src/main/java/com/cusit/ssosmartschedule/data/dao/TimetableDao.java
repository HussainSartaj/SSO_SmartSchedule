package com.cusit.ssosmartschedule.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cusit.ssosmartschedule.data.entity.TimetableEntry;
import com.cusit.ssosmartschedule.data.model.TimetableItem;

import java.util.List;

@Dao
public interface TimetableDao {

    String ITEM_SELECT =
            "SELECT t.id AS id, t.dayOfWeek AS dayOfWeek, t.startMinute AS startMinute, "
                    + "t.endMinute AS endMinute, t.section AS section, "
                    + "c.code AS courseCode, c.title AS courseTitle, "
                    + "u.fullName AS facultyName, r.name AS classroomName "
                    + "FROM timetable_entries t "
                    + "JOIN courses c ON c.id = t.courseId "
                    + "JOIN users u ON u.id = t.facultyId "
                    + "JOIN classrooms r ON r.id = t.classroomId ";

    @Insert
    long insert(TimetableEntry entry);

    @Update
    void update(TimetableEntry entry);

    @Query("DELETE FROM timetable_entries WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM timetable_entries")
    void deleteAll();

    @Query("SELECT * FROM timetable_entries WHERE id = :id LIMIT 1")
    TimetableEntry findById(long id);

    @Query("SELECT * FROM timetable_entries")
    List<TimetableEntry> getAllEntries();

    @Query(ITEM_SELECT + "ORDER BY t.dayOfWeek, t.startMinute")
    List<TimetableItem> getAllItemsDirect();

    @Query(ITEM_SELECT + "ORDER BY t.dayOfWeek, t.startMinute")
    LiveData<List<TimetableItem>> observeAll();

    @Query(ITEM_SELECT + "WHERE t.facultyId = :facultyId ORDER BY t.dayOfWeek, t.startMinute")
    LiveData<List<TimetableItem>> observeForFaculty(long facultyId);

    @Query(ITEM_SELECT + "WHERE t.classroomId = :roomId ORDER BY t.dayOfWeek, t.startMinute")
    LiveData<List<TimetableItem>> observeForRoom(long roomId);

    @Query("SELECT COUNT(*) FROM timetable_entries")
    LiveData<Integer> observeCount();

    @Query("SELECT COUNT(*) FROM timetable_entries WHERE facultyId = :facultyId")
    LiveData<Integer> observeCountForFaculty(long facultyId);

    /** Entries on the same day, sharing the faculty or room, that overlap the given window. */
    @Query("SELECT * FROM timetable_entries WHERE dayOfWeek = :day "
            + "AND (facultyId = :facultyId OR classroomId = :classroomId) "
            + "AND startMinute < :newEnd AND endMinute > :newStart "
            + "AND (:excludeId <= 0 OR id != :excludeId)")
    List<TimetableEntry> findOverlapsExcluding(int day, long facultyId, long classroomId, int newStart, int newEnd, long excludeId);

    default List<TimetableEntry> findOverlaps(int day, long facultyId, long classroomId, int newStart, int newEnd) {
        return findOverlapsExcluding(day, facultyId, classroomId, newStart, newEnd, 0);
    }
}
