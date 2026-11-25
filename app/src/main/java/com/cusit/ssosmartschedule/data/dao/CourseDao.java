package com.cusit.ssosmartschedule.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cusit.ssosmartschedule.data.entity.Course;

import java.util.List;

@Dao
public interface CourseDao {

    @Insert
    long insert(Course course);

    @Update
    void update(Course course);

    @Query("DELETE FROM courses WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    Course findById(long id);

    @Query("SELECT * FROM courses ORDER BY code")
    List<Course> getAll();

    @Query("SELECT * FROM courses ORDER BY code")
    LiveData<List<Course>> observeAll();

    @Query("SELECT COUNT(*) FROM courses")
    LiveData<Integer> observeCount();
}
