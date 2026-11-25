package com.cusit.ssosmartschedule.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.cusit.ssosmartschedule.data.entity.User;

import java.util.List;

@Dao
public interface UserDao {

    @Insert
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("DELETE FROM users WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User findById(long id);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT COUNT(*) FROM users")
    int count();

    @Query("SELECT * FROM users ORDER BY fullName")
    List<User> getAll();

    @Query("SELECT * FROM users ORDER BY fullName")
    LiveData<List<User>> observeAll();

    @Query("SELECT * FROM users WHERE role = 'FACULTY' ORDER BY fullName")
    List<User> getFaculty();

    @Query("SELECT * FROM users WHERE role = 'FACULTY' ORDER BY fullName")
    LiveData<List<User>> observeFaculty();

    @Query("SELECT * FROM users WHERE role = 'FACULTY' AND isApproved = 0 ORDER BY fullName")
    LiveData<List<User>> observePendingFaculty();

    @Query("SELECT COUNT(*) FROM users WHERE role = 'FACULTY' AND isApproved = 0")
    LiveData<Integer> observePendingFacultyCount();

    @Query("UPDATE users SET isApproved = 1 WHERE id = :id")
    void approveUser(long id);

    @Query("SELECT COUNT(*) FROM users WHERE role = 'FACULTY'")
    LiveData<Integer> observeFacultyCount();
}
