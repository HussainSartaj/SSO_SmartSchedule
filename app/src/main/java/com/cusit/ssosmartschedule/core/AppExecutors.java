package com.cusit.ssosmartschedule.core;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** Central place for threading. The single DB thread also serialises writes. */
public final class AppExecutors {

    private static final Executor DB = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Executor MAIN = MAIN_HANDLER::post;

    private AppExecutors() { }

    public static Executor db() {
        return DB;
    }

    public static Executor main() {
        return MAIN;
    }
}
