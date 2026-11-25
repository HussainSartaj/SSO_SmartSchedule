package com.cusit.ssosmartschedule.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cusit.ssosmartschedule.data.entity.Classroom;

import java.util.List;

@Dao
public interface ClassroomDao {

    @Insert
    long insert(Classroom classroom);

    @Update
    void update(Classroom classroom);

    @Query("DELETE FROM classrooms WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM classrooms WHERE id = :id LIMIT 1")
    Classroom findById(long id);

    @Query("SELECT * FROM classrooms ORDER BY name")
    List<Classroom> getAll();

    @Query("SELECT * FROM classrooms ORDER BY name")
    LiveData<List<Classroom>> observeAll();

    @Query("SELECT COUNT(*) FROM classrooms")
    LiveData<Integer> observeCount();
}
