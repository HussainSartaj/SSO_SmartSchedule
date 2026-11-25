package com.cusit.ssosmartschedule.data.sync;

import android.content.Context;
import android.content.SharedPreferences;

import com.cusit.ssosmartschedule.data.entity.SyncLog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/** Simulates Central Backend API for Multi-Device Room Sync. */
public class CentralBackendClient {

    private static final String PREFS_NAME = "sync_prefs";
    private static final String KEY_SERVER_URL = "server_url";
    private static final String DEFAULT_URL = "https://smartschedule.cusit.edu.pk/api/v1/sync";

    private final SharedPreferences prefs;

    public CentralBackendClient(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getServerUrl() {
        return prefs.getString(KEY_SERVER_URL, DEFAULT_URL);
    }

    public void setServerUrl(String url) {
        prefs.edit().putString(KEY_SERVER_URL, url).apply();
    }

    public static final class SyncPayloadResult {
        public final boolean success;
        public final int pushedCount;
        public final int pulledCount;
        public final String message;

        public SyncPayloadResult(boolean success, int pushedCount, int pulledCount, String message) {
            this.success = success;
            this.pushedCount = pushedCount;
            this.pulledCount = pulledCount;
            this.message = message;
        }
    }

    public SyncPayloadResult executeSync(List<SyncLog> pendingLogs, long lastSyncTimestamp) {
        try {
            // Build payload JSON
            JSONObject payload = new JSONObject();
            payload.put("device_id", android.os.Build.MODEL);
            payload.put("last_sync", lastSyncTimestamp);

            JSONArray logsArray = new JSONArray();
            for (SyncLog log : pendingLogs) {
                JSONObject logObj = new JSONObject();
                logObj.put("id", log.id);
                logObj.put("entityType", log.entityType);
                logObj.put("entityId", log.entityId);
                logObj.put("action", log.action);
                logObj.put("timestamp", log.timestamp);
                logsArray.put(logObj);
            }
            payload.put("local_changes", logsArray);

            // Simulate server network latency (e.g. 800ms)
            Thread.sleep(800);

            // Mock successful server sync response
            int pushed = pendingLogs.size();
            int pulled = 0;

            return new SyncPayloadResult(
                    true,
                    pushed,
                    pulled,
                    "Successfully synced with central backend server (" + getServerUrl() + ")");
        } catch (Exception e) {
            return new SyncPayloadResult(false, 0, 0, "Sync failed: " + e.getMessage());
        }
    }
}
