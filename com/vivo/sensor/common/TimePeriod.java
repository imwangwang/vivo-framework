package com.vivo.sensor.common;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemProperties;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class TimePeriod {
    private static final long DAY_REPEAT_INTERVAL = 86400000;
    private static final String INTENT_DAY_END_CLOCK_TIMER = "android.intent.action.auto_bright.day.end";
    private static final String INTENT_DAY_MID_CLOCK_TIMER = "android.intent.action.auto_bright.day.mid";
    private static final String INTENT_DAY_START_CLOCK_TIMER = "android.intent.action.auto_bright.day.start";
    private static final String INTENT_SDC_EIGHT_CLOCK = "android.intent.action.sdc.eight";
    private static final String INTENT_SDC_NIGHT_CLOCK = "android.intent.action.sdc.night";
    private static final String INTENT_SDC_NINE_CLOCK = "android.intent.action.sdc.nine";
    private static final long MILLI_OF_HOUR = 3600000;
    private static final String TAG = "TimePeriod";
    private Context mContext;
    private boolean mFirstSetup;
    private Handler mHandler;
    private PowerManager.WakeLock mWakeLock;
    private static long mMorningStartTime = 18000000;
    private static long mDayStartTime = 25200000;
    private static long mSnoozeStartTime = 45000000;
    private static long mSnoozeEndTime = 50400000;
    private static long mDayEndTime = 72000000;
    private static long mNightEndTime = 82800000;
    private static long mEightTime = 28800000;
    private static long mNineTime = 32400000;
    private static Object mLock = new Object();
    private static TimePeriod mInstance = null;
    private boolean mWaitSunRise = false;
    private boolean mIsResting = false;
    private long mDays = 0;
    private PeriodType mPeriodType = PeriodType.NIGHT_TIME;
    private RestType mRestType = RestType.ACTIVE_MORNING;
    private PendingIntent mPendingStartIntent = null;
    private PendingIntent mPendingEndIntent = null;
    private PendingIntent mPendingMidIntent = null;
    private PendingIntent mPendingEightIntent = null;
    private PendingIntent mPendingNineIntent = null;
    private PendingIntent mPendingNightIntent = null;
    private TimePeriodReceiver mReceiver = new TimePeriodReceiver();
    private Calendar mCalendar = Calendar.getInstance();
    private Runnable mRunnable = new Runnable() { // from class: com.vivo.sensor.common.TimePeriod.1
        @Override // java.lang.Runnable
        public void run() {
            TimePeriod.this.initTimeIntent();
            TimePeriod.this.registerBroadCast();
            TimePeriod.this.setupTimer();
        }
    };

    public enum PeriodType {
        DAY_TIME,
        NIGHT_TIME,
        DARK_NIGHT_TIME,
        MORNING_TIME
    }

    public enum RestType {
        ACTIVE_MORNING,
        SNOOZE,
        ACTIVE_AFTERNOON,
        ACTIVE_NIGHT,
        INBED
    }

    public static TimePeriod getInstance(Context context, Looper looper) {
        if (mInstance == null) {
            synchronized (mLock) {
                if (mInstance == null) {
                    mInstance = new TimePeriod(context, looper);
                }
            }
        }
        return mInstance;
    }

    private TimePeriod(Context context, Looper looper) {
        this.mFirstSetup = false;
        this.mContext = context;
        this.mHandler = new Handler(looper);
        this.mFirstSetup = true;
        PowerManager powerManager = (PowerManager) this.mContext.getSystemService("power");
        if (powerManager != null) {
            this.mWakeLock = powerManager.newWakeLock(1, TAG);
        }
        initTime();
        calcNowPeriodTypeLocked();
        this.mHandler.postDelayed(this.mRunnable, 3000L);
    }

    private void initTime() {
        mSnoozeStartTime = getProp("persist.vivo.auto.snooze.start", mSnoozeStartTime);
        mSnoozeEndTime = getProp("persist.vivo.auto.snooze.end", mSnoozeEndTime);
        mNightEndTime = getProp("persist.vivo.auto.night.end", mNightEndTime);
        mDayStartTime = getProp("persist.vivo.auto.day.start", mDayStartTime);
        SElog.d(TAG, "snooze ss:" + mSnoozeStartTime + " se:" + mSnoozeEndTime + " ne:" + mNightEndTime + " ds:" + mDayStartTime);
    }

    private long getProp(String prop, long defValue) {
        long daymillis = TimeUnit.DAYS.toMillis(1L) - 1;
        long val = SystemProperties.getLong(prop, defValue);
        if (val < 0 || val > daymillis) {
        }
        return defValue;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initTimeIntent() {
        this.mPendingStartIntent = getPendingIntent(INTENT_DAY_START_CLOCK_TIMER);
        this.mPendingEndIntent = getPendingIntent(INTENT_DAY_END_CLOCK_TIMER);
        this.mPendingMidIntent = getPendingIntent(INTENT_DAY_MID_CLOCK_TIMER);
        this.mPendingEightIntent = getPendingIntent(INTENT_SDC_EIGHT_CLOCK);
        this.mPendingNineIntent = getPendingIntent(INTENT_SDC_NINE_CLOCK);
        this.mPendingNightIntent = getPendingIntent(INTENT_SDC_NIGHT_CLOCK);
    }

    private PendingIntent getPendingIntent(String action) {
        Intent intent = new Intent(action);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 67108864);
        return pendingIntent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerBroadCast() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(INTENT_DAY_START_CLOCK_TIMER);
        intentFilter.addAction(INTENT_DAY_END_CLOCK_TIMER);
        intentFilter.addAction(INTENT_DAY_MID_CLOCK_TIMER);
        intentFilter.addAction(INTENT_SDC_EIGHT_CLOCK);
        intentFilter.addAction(INTENT_SDC_NINE_CLOCK);
        intentFilter.addAction(INTENT_SDC_NIGHT_CLOCK);
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        intentFilter.addAction("android.intent.action.DATE_CHANGED");
        this.mContext.registerReceiver(this.mReceiver, intentFilter, null, this.mHandler, 2);
    }

    private class TimePeriodReceiver extends BroadcastReceiver {
        private TimePeriodReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            TimePeriod.this.acquireWakeLock();
            TimePeriod.this.calcNowPeriodType();
            if (TimePeriod.this.mWaitSunRise) {
                if (action.equals(TimePeriod.INTENT_DAY_START_CLOCK_TIMER)) {
                    TimePeriod.this.mDays++;
                }
            } else if (action.equals(TimePeriod.INTENT_DAY_END_CLOCK_TIMER)) {
                TimePeriod.this.mDays++;
            }
            if (TimePeriod.this.mFirstSetup) {
                TimePeriod.this.mFirstSetup = false;
                TimePeriod.this.mDays = 0L;
            }
            TimePeriod.this.mHandler.post(new Runnable() { // from class: com.vivo.sensor.common.TimePeriod.TimePeriodReceiver.1
                @Override // java.lang.Runnable
                public void run() {
                    TimePeriod.this.setupTimer();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void acquireWakeLock() {
        if (this.mWakeLock != null && !this.mWakeLock.isHeld()) {
            this.mWakeLock.acquire(500L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void calcNowPeriodType() {
        synchronized (mLock) {
            calcNowPeriodTypeLocked();
        }
    }

    private void calcNowPeriodTypeLocked() {
        long millis = getNowOfDay();
        if (millis >= mDayStartTime && millis < mDayEndTime) {
            this.mPeriodType = PeriodType.DAY_TIME;
            this.mIsResting = millis >= mSnoozeStartTime && millis <= mSnoozeEndTime;
            if (this.mIsResting) {
                this.mRestType = RestType.SNOOZE;
            } else if (millis < mSnoozeStartTime) {
                this.mRestType = RestType.ACTIVE_MORNING;
            } else {
                this.mRestType = RestType.ACTIVE_AFTERNOON;
            }
        } else if (millis >= mMorningStartTime && millis < mDayStartTime) {
            this.mPeriodType = PeriodType.MORNING_TIME;
            this.mRestType = RestType.ACTIVE_MORNING;
            this.mIsResting = false;
        } else if (millis >= mDayEndTime && millis < mNightEndTime) {
            this.mPeriodType = PeriodType.NIGHT_TIME;
            this.mRestType = RestType.ACTIVE_NIGHT;
            this.mIsResting = false;
        } else {
            this.mPeriodType = PeriodType.DARK_NIGHT_TIME;
            this.mRestType = RestType.INBED;
            this.mIsResting = true;
        }
        SElog.d(TAG, "mPeriod = " + this.mPeriodType + ", mRestType = " + this.mRestType + ", isResting = " + this.mIsResting);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupTimer() {
        try {
            AlarmManager alarmManager = (AlarmManager) this.mContext.getSystemService("alarm");
            cancelTimer(alarmManager);
            setTimeAlarm(alarmManager);
        } catch (Exception e) {
            SElog.e(TAG, "setupTimer fail: " + e);
        }
    }

    private void cancelTimer(AlarmManager alarmManager) {
        alarmManager.cancel(this.mPendingStartIntent);
        alarmManager.cancel(this.mPendingEndIntent);
        alarmManager.cancel(this.mPendingMidIntent);
        alarmManager.cancel(this.mPendingEightIntent);
        alarmManager.cancel(this.mPendingNineIntent);
        alarmManager.cancel(this.mPendingNightIntent);
    }

    private void setTimeAlarm(AlarmManager alarmManager) {
        long nowOfDay = getNowOfDay();
        long now = this.mCalendar.getTimeInMillis();
        long j = mDayStartTime;
        long j2 = mDayStartTime;
        if (j <= nowOfDay) {
            j2 += DAY_REPEAT_INTERVAL;
        }
        long timeToDayStart = j2 - nowOfDay;
        long j3 = mDayEndTime;
        long j4 = mDayEndTime;
        if (j3 <= nowOfDay) {
            j4 += DAY_REPEAT_INTERVAL;
        }
        long timeTodayEnd = j4 - nowOfDay;
        long j5 = mEightTime;
        long j6 = mEightTime;
        if (j5 <= nowOfDay) {
            j6 += DAY_REPEAT_INTERVAL;
        }
        long timeToEight = j6 - nowOfDay;
        long j7 = mNineTime;
        long j8 = mNineTime;
        if (j7 <= nowOfDay) {
            j8 += DAY_REPEAT_INTERVAL;
        }
        long timeToNine = j8 - nowOfDay;
        long timeToNight = mNightEndTime > nowOfDay ? mNightEndTime - nowOfDay : (mNightEndTime + DAY_REPEAT_INTERVAL) - nowOfDay;
        long timeToNight2 = timeToNight;
        long timeTodayMid = caculateTimeMid(nowOfDay);
        if (this.mFirstSetup) {
            this.mWaitSunRise = timeTodayEnd > timeToDayStart;
        }
        long timeToEight2 = now + timeToDayStart;
        alarmManager.setExact(0, timeToEight2, this.mPendingStartIntent);
        alarmManager.setExact(0, now + timeTodayEnd, this.mPendingEndIntent);
        alarmManager.setExact(0, now + timeTodayMid, this.mPendingMidIntent);
        alarmManager.setExact(0, now + timeToEight, this.mPendingEightIntent);
        alarmManager.setExact(0, now + timeToNine, this.mPendingNineIntent);
        alarmManager.setExact(0, now + timeToNight2, this.mPendingNightIntent);
        SElog.d(TAG, "setupTimer timeInMills=" + now + " nowOfDay=" + nowOfDay + " timeToDayStart=" + timeToDayStart + " timeTodayEnd=" + timeTodayEnd + " timeTodayMid=" + timeTodayMid);
    }

    private long getNowOfDay() {
        this.mCalendar.setTimeInMillis(System.currentTimeMillis());
        return (((((this.mCalendar.get(11) * 60) + this.mCalendar.get(12)) * 60) + this.mCalendar.get(13)) * 1000) + this.mCalendar.get(14);
    }

    private long caculateTimeMid(long nowOfDay) {
        if (mMorningStartTime > nowOfDay) {
            long timeTodayMid = mMorningStartTime - nowOfDay;
            return timeTodayMid;
        }
        long timeTodayMid2 = mSnoozeStartTime;
        if (timeTodayMid2 > nowOfDay) {
            long timeTodayMid3 = mSnoozeStartTime - nowOfDay;
            return timeTodayMid3;
        }
        long timeTodayMid4 = mSnoozeEndTime;
        if (timeTodayMid4 > nowOfDay) {
            long timeTodayMid5 = mSnoozeEndTime - nowOfDay;
            return timeTodayMid5;
        }
        long timeTodayMid6 = mNightEndTime;
        if (timeTodayMid6 > nowOfDay) {
            long timeTodayMid7 = mNightEndTime - nowOfDay;
            return timeTodayMid7;
        }
        long timeTodayMid8 = (mMorningStartTime + DAY_REPEAT_INTERVAL) - nowOfDay;
        return timeTodayMid8;
    }

    public PeriodType getTimePeriod() {
        return this.mPeriodType;
    }

    public long getDays() {
        return this.mDays;
    }

    public boolean getRest() {
        calcNowPeriodType();
        return this.mIsResting;
    }

    public RestType getRestType() {
        return this.mRestType;
    }

    public void onProvisitoned() {
        synchronized (mLock) {
            this.mCalendar = Calendar.getInstance();
            calcNowPeriodTypeLocked();
        }
    }
}
