package com.cusit.ssosmartschedule.data.sync;

import android.content.Context;
import android.content.SharedPreferences;

import com.cusit.ssosmartschedule.core.AppExecutors;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.entity.SyncLog;

import java.util.ArrayList;
import java.util.List;

public class SyncManager {

    private static final String PREFS_NAME = "sync_manager_prefs";
    private static final String KEY_LAST_SYNC = "last_sync_timestamp";

    public interface SyncCallback {
        void onResult(CentralBackendClient.SyncPayloadResult result);
    }

    private final Context context;
    private final AppDatabase db;
    private final CentralBackendClient backendClient;
    private final SharedPreferences prefs;

    public SyncManager(Context context) {
        this.context = context.getApplicationContext();
        this.db = AppDatabase.getInstance(this.context);
        this.backendClient = new CentralBackendClient(this.context);
        this.prefs = this.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public long getLastSyncTimestamp() {
        return prefs.getLong(KEY_LAST_SYNC, 0);
    }

    public void setLastSyncTimestamp(long timestamp) {
        prefs.edit().putLong(KEY_LAST_SYNC, timestamp).apply();
    }

    public void syncNow(SyncCallback callback) {
        AppExecutors.db().execute(() -> {
            List<SyncLog> unsyncedLogs = db.syncDao().getUnsyncedLogs();
            long lastSync = getLastSyncTimestamp();

            CentralBackendClient.SyncPayloadResult result = backendClient.executeSync(unsyncedLogs, lastSync);

            if (result.success) {
                List<Long> syncedIds = new ArrayList<>();
                for (SyncLog log : unsyncedLogs) {
                    syncedIds.add(log.id);
                }
                if (!syncedIds.isEmpty()) {
                    db.syncDao().markAsSynced(syncedIds);
                }
                setLastSyncTimestamp(System.currentTimeMillis());
            }

            AppExecutors.main().execute(() -> {
                if (callback != null) {
                    callback.onResult(result);
                }
            });
        });
    }

    public void logLocalChange(String entityType, long entityId, String action) {
        AppExecutors.db().execute(() -> {
            SyncLog log = new SyncLog();
            log.entityType = entityType;
            log.entityId = entityId;
            log.action = action;
            log.timestamp = System.currentTimeMillis();
            log.isSynced = false;
            db.syncDao().insert(log);
        });
    }
}
