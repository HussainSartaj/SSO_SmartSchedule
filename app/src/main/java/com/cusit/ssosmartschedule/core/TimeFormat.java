package com.cusit.ssosmartschedule.core;

import android.content.Context;

import com.cusit.ssosmartschedule.R;

import java.util.Locale;

public final class TimeFormat {

    private TimeFormat() { }

    /** Minutes after midnight -> "9:30 AM". */
    public static String minutes(int minutesAfterMidnight) {
        int h = minutesAfterMidnight / 60;
        int m = minutesAfterMidnight % 60;
        String suffix = h >= 12 ? "PM" : "AM";
        int h12 = h % 12 == 0 ? 12 : h % 12;
        return String.format(Locale.getDefault(), "%d:%02d %s", h12, m, suffix);
    }

    /** 1 = Monday ... 6 = Saturday. */
    public static String dayName(Context context, int dayOfWeek) {
        String[] days = context.getResources().getStringArray(R.array.days);
        int index = Math.max(1, Math.min(dayOfWeek, days.length)) - 1;
        return days[index];
    }
}
