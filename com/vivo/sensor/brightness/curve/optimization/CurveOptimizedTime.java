package com.vivo.sensor.brightness.curve.optimization;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/* loaded from: classes.dex */
public class CurveOptimizedTime {
    private static final String TAG = "CurveOptimizedTime";
    private static CurveOptimizedTime mInstance = null;
    private AlarmManager mAlarmManager;
    private Calendar mCalendar;
    private Context mContext;
    private PendingIntent mCurveOptimizedIntent;
    private final String ACTION_OPTIMIZED_CURVE = "android.intent.action.auto_curve.optimized";
    private int mCurveOptimizationTimeIntenal = 30;
    private long mCurveOptimizationStartTime = -1;
    private boolean mCurveOptimizationPrepared = false;

    public static CurveOptimizedTime getInstance(Context context) {
        if (mInstance == null) {
            synchronized (CurveOptimizedTime.class) {
                if (mInstance == null) {
                    mInstance = new CurveOptimizedTime(context);
                }
            }
        }
        return mInstance;
    }

    private CurveOptimizedTime(Context context) {
        this.mContext = context;
        this.mAlarmManager = (AlarmManager) this.mContext.getSystemService("alarm");
        setBroadcastIntent();
    }

    private void setBroadcastIntent() {
        this.mCurveOptimizedIntent = getPendingIntent("android.intent.action.auto_curve.optimized");
    }

    private PendingIntent getPendingIntent(String action) {
        Intent intent = new Intent(action);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this.mContext, 0, intent, 67108864);
        return pendingIntent;
    }

    public void setOptimizedAlarm() {
        this.mCurveOptimizationStartTime = System.currentTimeMillis();
        long delayMs = this.mCurveOptimizationTimeIntenal * 60 * 1000;
        cancelOptimizedAlarm();
        this.mAlarmManager.setExact(0, this.mCurveOptimizationStartTime + delayMs, this.mCurveOptimizedIntent);
        this.mCurveOptimizationPrepared = true;
        SElog.i(TAG, "need OptimizedCurve, setOptimizedAlarm, time:" + (delayMs / 60000));
    }

    public void resetOptimizedAlarm(int timeInternal) {
        long now = System.currentTimeMillis();
        long delayMs = Math.max(1000L, ((timeInternal * 60) * 1000) - (now - this.mCurveOptimizationStartTime));
        cancelOptimizedAlarm();
        this.mAlarmManager.setExact(0, now + delayMs, this.mCurveOptimizedIntent);
        this.mCurveOptimizationPrepared = true;
        SElog.i(TAG, "need OptimizedCurve, resetOptimizedAlarm, time: " + (delayMs / 60000));
    }

    public void cancelOptimizedAlarm() {
        try {
            if (this.mCurveOptimizedIntent != null) {
                this.mAlarmManager.cancel(this.mCurveOptimizedIntent);
            }
            this.mCurveOptimizationPrepared = false;
        } catch (Exception e) {
            SElog.i(TAG, "cancelOptimizedAlarm failed = " + e);
        }
    }

    public void setRestoreDefaultCurveAlarm() throws NumberFormatException {
        SimpleDateFormat sdf = new SimpleDateFormat("HH");
        int currentHour = Integer.parseInt(sdf.format(new Date()));
        if (currentHour >= 0 && currentHour < 6) {
            currentHour += 24;
        }
        long delayMs = Math.max(2, 27 - currentHour) * 3600 * 1000;
        long now = System.currentTimeMillis();
        this.mAlarmManager.setExact(0, now + delayMs, this.mCurveOptimizedIntent);
    }

    public void setCurveOptimizationTimeIntenal(int timeInternal) {
        if (timeInternal != this.mCurveOptimizationTimeIntenal) {
            this.mCurveOptimizationTimeIntenal = timeInternal;
            SElog.i(TAG, "setCurveOptimizationTimeIntenal = " + timeInternal);
            if (this.mCurveOptimizationPrepared && BrightnessInfo.needOptimizedCurve()) {
                resetOptimizedAlarm(timeInternal);
            }
        }
    }
}
