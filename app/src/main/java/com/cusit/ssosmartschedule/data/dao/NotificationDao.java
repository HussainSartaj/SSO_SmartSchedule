package com.cusit.ssosmartschedule.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.cusit.ssosmartschedule.data.entity.NotificationEntry;

import java.util.List;

@Dao
public interface NotificationDao {

    @Insert
    long insert(NotificationEntry notification);

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY timestamp DESC")
    LiveData<List<NotificationEntry>> observeForUser(long userId);

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    LiveData<Integer> observeUnreadCount(long userId);

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    void markAsRead(long id);

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    void markAllAsRead(long userId);
}
