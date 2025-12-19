package com.vivo.common.utils;

import android.content.Context;
import android.provider.Settings;
import android.text.format.DateUtils;
import android.text.format.Time;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/* loaded from: classes.dex */
public class DateTimeUtils {
    public static String getDate(long date) {
        DateFormat dateFormat;
        if (isSameYear(date)) {
            dateFormat = new SimpleDateFormat("MM-dd");
        } else {
            dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        }
        return dateFormat.format(new Date(date));
    }

    public static String getDateTime(Context context, long datetime) {
        int flags;
        boolean is24Hour = Settings.System.getString(context.getContentResolver(), "time_12_24").equals("24");
        if (DateUtils.isToday(datetime)) {
            if (is24Hour) {
                flags = 1 | 128;
            } else {
                flags = 1 | 64;
            }
            return DateUtils.formatDateTime(context, datetime, flags);
        }
        return getDate(datetime);
    }

    public static String getSimpleDate(long date) {
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.format(new Date(date));
    }

    public static String getSimpleTime(long time) {
        DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
        return dateFormat.format(new Date(time));
    }

    private static boolean isYesterday(long datetime) {
        Time time = new Time();
        time.set(datetime);
        int year = time.year;
        int month = time.month;
        int monthDay = time.monthDay;
        int yearDay = time.yearDay;
        time.set(System.currentTimeMillis());
        return year != time.year ? time.month == 0 && time.monthDay == 1 && month == 11 && monthDay == 31 : yearDay == time.yearDay - 1;
    }

    private static boolean isSameYear(long datetime) {
        Time time = new Time();
        time.set(datetime);
        int year = time.year;
        time.set(System.currentTimeMillis());
        return time.year == year;
    }
}
