package com.cusit.ssosmartschedule.data.sync;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.concurrent.TimeUnit;

public class SyncWorker extends Worker {

    public static final String WORK_NAME = "SSOSmartSchedulePeriodicSync";

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        SyncManager manager = new SyncManager(getApplicationContext());
        final Result[] workerResult = new Result[1];
        final Object lock = new Object();

        synchronized (lock) {
            manager.syncNow(result -> {
                synchronized (lock) {
                    if (result.success) {
                        workerResult[0] = Result.success();
                    } else {
                        workerResult[0] = Result.retry();
                    }
                    lock.notify();
                }
            });
            try {
                lock.wait(10000); // 10 sec timeout
            } catch (InterruptedException ignored) {}
        }

        return workerResult[0] != null ? workerResult[0] : Result.success();
    }

    public static void schedulePeriodicSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest syncRequest = new PeriodicWorkRequest.Builder(
                SyncWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        WORK_NAME,
                        androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                        syncRequest);
    }
}
