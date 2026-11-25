package com.cusit.ssosmartschedule.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.cusit.ssosmartschedule.data.entity.SyncLog;

import java.util.List;

@Dao
public interface SyncDao {

    @Insert
    long insert(SyncLog syncLog);

    @Query("SELECT * FROM sync_logs WHERE isSynced = 0 ORDER BY timestamp ASC")
    List<SyncLog> getUnsyncedLogs();

    @Query("UPDATE sync_logs SET isSynced = 1 WHERE id IN (:ids)")
    void markAsSynced(List<Long> ids);

    @Query("SELECT COUNT(*) FROM sync_logs WHERE isSynced = 0")
    int countUnsynced();
}
