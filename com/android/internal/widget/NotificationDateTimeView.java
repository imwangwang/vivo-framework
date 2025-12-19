package com.android.internal.widget;

import android.app.ActivityThread;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Time;
import android.util.AttributeSet;
import android.util.PluralsMessageFormatter;
import android.view.RemotableViewMethod;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.RemoteViews;
import android.widget.TextView;
import com.android.internal.R;
import com.vivo.common.utils.VLog;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

@RemoteViews.RemoteView
/* loaded from: classes.dex */
public class NotificationDateTimeView extends TextView {
    private static final int SHOW_MONTH_DAY_YEAR = 1;
    private static final int SHOW_TIME = 0;
    private static final String TAG = "NotificationDateTimeView";
    int mLastDisplay;
    DateFormat mLastFormat;
    private String mNowText;
    private boolean mShowRelativeTime;
    Date mTime;
    long mTimeMillis;
    private long mUpdateTimeMillis;
    private static final ThreadLocal<ReceiverInfo> sReceiverInfo = new ThreadLocal<>();
    private static boolean mGlobalFreshEnabled = true;
    private static boolean mGlobalFreshNewEvent = false;

    public NotificationDateTimeView(Context context) {
        this(context, null);
    }

    public NotificationDateTimeView(Context context, AttributeSet attrs) throws Resources.NotFoundException {
        super(context, attrs);
        this.mLastDisplay = -1;
        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.DateTimeView, 0, 0);
        int N = a.getIndexCount();
        for (int i = 0; i < N; i++) {
            int attr = a.getIndex(i);
            switch (attr) {
                case 0:
                    boolean relative = a.getBoolean(i, false);
                    showRelativeTime(relative);
                    break;
            }
        }
        a.recycle();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onAttachedToWindow() throws Resources.NotFoundException {
        super.onAttachedToWindow();
        ReceiverInfo ri = sReceiverInfo.get();
        if (ri == null) {
            ri = new ReceiverInfo();
            sReceiverInfo.set(ri);
        }
        ri.addView(this);
        if (this.mShowRelativeTime) {
            update();
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ReceiverInfo ri = sReceiverInfo.get();
        if (ri != null) {
            ri.removeView(this);
        }
    }

    @RemotableViewMethod
    public void setTime(long time) throws Resources.NotFoundException {
        Time t = new Time();
        t.set(time);
        this.mTimeMillis = t.toMillis(false);
        this.mTime = new Date(t.year - 1900, t.month, t.monthDay, t.hour, t.minute, 0);
        update();
    }

    @RemotableViewMethod
    public void showRelativeTime(boolean value) throws Resources.NotFoundException {
        this.mShowRelativeTime = value;
        updateNowText();
        update();
    }

    @Override // android.view.View
    @RemotableViewMethod
    public void setVisibility(int visibility) throws Resources.NotFoundException {
        boolean gotVisible = visibility != 8 && getVisibility() == 8;
        super.setVisibility(visibility);
        if (gotVisible) {
            update();
        }
    }

    void update() throws Resources.NotFoundException {
        int display;
        DateFormat format;
        if (this.mTime == null || getVisibility() == 8) {
            return;
        }
        if (this.mShowRelativeTime) {
            updateRelativeTime();
            return;
        }
        Date date = this.mTime;
        Time t = new Time();
        t.set(this.mTimeMillis);
        t.second = 0;
        t.hour -= 12;
        long twelveHoursBefore = t.toMillis(false);
        t.hour += 12;
        long twelveHoursAfter = t.toMillis(false);
        t.hour = 0;
        t.minute = 0;
        long midnightBefore = t.toMillis(false);
        t.monthDay++;
        long midnightAfter = t.toMillis(false);
        t.set(System.currentTimeMillis());
        t.second = 0;
        long nowMillis = t.normalize(false);
        if ((nowMillis >= midnightBefore && nowMillis < midnightAfter) || (nowMillis >= twelveHoursBefore && nowMillis < twelveHoursAfter)) {
            display = 0;
        } else {
            display = 1;
        }
        if (display == this.mLastDisplay && this.mLastFormat != null) {
            format = this.mLastFormat;
        } else {
            switch (display) {
                case 0:
                    format = getTimeFormat();
                    break;
                case 1:
                    format = DateFormat.getDateInstance(3);
                    break;
                default:
                    throw new RuntimeException("unknown display value: " + display);
            }
            this.mLastFormat = format;
        }
        String text = format.format(this.mTime);
        setText(text);
        if (display == 0) {
            this.mUpdateTimeMillis = twelveHoursAfter > midnightAfter ? twelveHoursAfter : midnightAfter;
        } else if (this.mTimeMillis < nowMillis) {
            this.mUpdateTimeMillis = 0L;
        } else {
            this.mUpdateTimeMillis = twelveHoursBefore < midnightBefore ? twelveHoursBefore : midnightBefore;
        }
    }

    private void updateRelativeTime() throws Resources.NotFoundException {
        String result;
        long now = System.currentTimeMillis();
        long duration = Math.abs(now - this.mTimeMillis);
        boolean past = now >= this.mTimeMillis;
        if (duration < 60000) {
            setText(this.mNowText);
            this.mUpdateTimeMillis = this.mTimeMillis + 60000 + 1;
            return;
        }
        Map<String, Object> arguments = new HashMap<>();
        if (past) {
            TimeZone timeZone = TimeZone.getDefault();
            Calendar lastCalendar = Calendar.getInstance(timeZone);
            Calendar nowCalendar = Calendar.getInstance(timeZone);
            lastCalendar.setTimeInMillis(this.mTimeMillis);
            nowCalendar.setTimeInMillis(now);
            lastCalendar.setFirstDayOfWeek(2);
            nowCalendar.setFirstDayOfWeek(2);
            boolean isSameDay = lastCalendar.get(1) == nowCalendar.get(1) && lastCalendar.get(2) == nowCalendar.get(2) && lastCalendar.get(5) == nowCalendar.get(5);
            boolean isSameWeek = isSameWeek(this.mTimeMillis, now, timeZone);
            boolean isSameYear = lastCalendar.get(1) == nowCalendar.get(1);
            if (isSameDay) {
                if (duration < 3600000) {
                    int count = (int) (duration / 60000);
                    arguments.put("count", Integer.valueOf(count));
                    String result2 = PluralsMessageFormatter.format(getContext().getResources(), arguments, android.R.string.face_recalibrate_notification_content);
                    this.mUpdateTimeMillis = this.mTimeMillis + ((count + 1) * 60000) + 1;
                    result = result2;
                } else {
                    int count2 = (int) (duration / 3600000);
                    arguments.put("count", Integer.valueOf(count2));
                    if (duration >= 10800000) {
                        result = getTimeFormat().format(this.mTime);
                        this.mUpdateTimeMillis = computeNextMidnight(timeZone) + 1;
                    } else {
                        String result3 = PluralsMessageFormatter.format(getContext().getResources(), arguments, android.R.string.face_icon_content_description);
                        this.mUpdateTimeMillis = this.mTimeMillis + ((count2 + 1) * 3600000) + 1;
                        result = result3;
                    }
                }
            } else if (now < computeNextMidnightOfTime(this.mTimeMillis, timeZone)) {
                result = getResources().getString(51250290) + " " + getTimeFormat().format(this.mTime);
                this.mUpdateTimeMillis = computeNextMidnightOfTime(this.mTimeMillis, timeZone);
            } else if (isSameWeek) {
                int dayOfWeek = lastCalendar.get(7) - 1;
                String result4 = getContext().getResources().getStringArray(50724867)[dayOfWeek] + " " + getTimeFormat().format(this.mTime);
                this.mUpdateTimeMillis = computeNextWeekBeginingTime(this.mTimeMillis, timeZone) + 1;
                result = result4;
            } else if (isSameYear) {
                result = android.text.format.DateFormat.getDateFormat(getContext()).format(this.mTime);
                this.mUpdateTimeMillis = computeNextYearBeginingTime(this.mTimeMillis, timeZone) + 1;
            } else {
                result = String.valueOf(this.mTime.getYear() + 1900);
                this.mUpdateTimeMillis = Long.MAX_VALUE;
            }
        } else if (duration < 3600000) {
            int count3 = (int) (duration / 60000);
            result = getContext().getResources().getString(android.R.string.face_sensor_privacy_enabled, Integer.valueOf(count3));
            this.mUpdateTimeMillis = (this.mTimeMillis - (count3 * 60000)) + 1;
        } else if (duration < 10800000) {
            int count4 = (int) (duration / 3600000);
            result = getContext().getResources().getString(android.R.string.face_or_screen_lock_dialog_default_subtitle, Integer.valueOf(count4));
            this.mUpdateTimeMillis = (this.mTimeMillis - (count4 * 3600000)) + 1;
        } else if (duration < 86400000) {
            result = getTimeFormat().format(this.mTime);
            this.mUpdateTimeMillis = (this.mTimeMillis - 10800000) + 1;
        } else if (((int) (duration / 86400000)) < 7) {
            Calendar c = Calendar.getInstance();
            c.setTimeZone(TimeZone.getDefault());
            c.setTimeInMillis(this.mTimeMillis);
            int dayOfWeek2 = c.get(7) - 1;
            result = getContext().getResources().getStringArray(50724867)[dayOfWeek2] + " " + getTimeFormat().format(this.mTime);
            this.mUpdateTimeMillis = (this.mTimeMillis - 86400000) + 1;
        } else if (duration < 31449600000L) {
            result = android.text.format.DateFormat.format("M/d", this.mTime).toString();
            this.mUpdateTimeMillis = (this.mTimeMillis - 604800000) + 1;
        } else {
            result = String.valueOf(this.mTime.getYear() + 1900);
            this.mUpdateTimeMillis = (this.mTimeMillis - 31449600000L) + 1;
        }
        setText(result);
    }

    private boolean isSameWeek(long lastTime, long nowTime, TimeZone timeZone) {
        Calendar calendar = Calendar.getInstance(timeZone);
        calendar.setTimeInMillis(lastTime);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        int day_of_week = calendar.get(7) - 1;
        if (day_of_week == 0) {
            day_of_week = 7;
        }
        calendar.add(5, -(day_of_week - 1));
        long weekBegining = calendar.getTimeInMillis();
        calendar.add(5, 7);
        long weekEnding = calendar.getTimeInMillis();
        return nowTime > weekBegining && nowTime < weekEnding;
    }

    private long computeNextMidnightOfTime(long timeMillis, TimeZone timeZone) {
        Calendar calendar = Calendar.getInstance(timeZone);
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        calendar.add(5, 2);
        return calendar.getTimeInMillis();
    }

    private long computeNextWeekBeginingTime(long timeMillis, TimeZone timeZone) {
        Calendar calendar = Calendar.getInstance(timeZone);
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        int day_of_week = calendar.get(7) - 1;
        if (day_of_week == 0) {
            day_of_week = 7;
        }
        calendar.add(5, (-day_of_week) + 8);
        return calendar.getTimeInMillis();
    }

    private long computeNextYearBeginingTime(long timeMillis, TimeZone timeZone) {
        Calendar calendar = Calendar.getInstance(timeZone);
        calendar.setTimeInMillis(timeMillis);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        calendar.set(2, 0);
        calendar.set(5, 1);
        calendar.add(1, 1);
        return calendar.getTimeInMillis();
    }

    private long computeNextMidnight(TimeZone timeZone) {
        Calendar c = Calendar.getInstance();
        c.setTimeZone(timeZone);
        c.add(5, 1);
        c.set(11, 0);
        c.set(12, 0);
        c.set(13, 0);
        c.set(14, 0);
        return c.getTimeInMillis();
    }

    @Override // android.widget.TextView, android.view.View
    protected void onConfigurationChanged(Configuration newConfig) throws Resources.NotFoundException {
        super.onConfigurationChanged(newConfig);
        updateNowText();
        update();
    }

    private void updateNowText() {
        if (!this.mShowRelativeTime) {
            return;
        }
        this.mNowText = getContext().getResources().getString(android.R.string.permgroupdesc_calendar);
    }

    private static int dayDistance(TimeZone timeZone, long startTime, long endTime) {
        return Time.getJulianDay(endTime, timeZone.getOffset(endTime) / 1000) - Time.getJulianDay(startTime, timeZone.getOffset(startTime) / 1000);
    }

    private DateFormat getTimeFormat() {
        return android.text.format.DateFormat.getTimeFormat(getContext());
    }

    void clearFormatAndUpdate() throws Resources.NotFoundException {
        this.mLastFormat = null;
        update();
    }

    public void onInitializeAccessibilityNodeInfoInternal(AccessibilityNodeInfo info) {
        int i;
        String result;
        int i2;
        int i3;
        int i4;
        super.onInitializeAccessibilityNodeInfoInternal(info);
        if (this.mShowRelativeTime) {
            long now = System.currentTimeMillis();
            long duration = Math.abs(now - this.mTimeMillis);
            boolean past = now >= this.mTimeMillis;
            Map<String, Object> arguments = new HashMap<>();
            if (duration < 60000) {
                result = this.mNowText;
            } else if (duration < 3600000) {
                int count = (int) (duration / 60000);
                arguments.put("count", Integer.valueOf(count));
                Resources resources = getContext().getResources();
                if (past) {
                    i4 = android.R.string.face_recalibrate_notification_content;
                } else {
                    i4 = android.R.string.face_recalibrate_notification_name;
                }
                result = PluralsMessageFormatter.format(resources, arguments, i4);
            } else if (duration < 86400000) {
                int count2 = (int) (duration / 3600000);
                arguments.put("count", Integer.valueOf(count2));
                Resources resources2 = getContext().getResources();
                if (past) {
                    i3 = android.R.string.face_icon_content_description;
                } else {
                    i3 = android.R.string.face_name_template;
                }
                result = PluralsMessageFormatter.format(resources2, arguments, i3);
            } else if (duration < 31449600000L) {
                TimeZone timeZone = TimeZone.getDefault();
                int count3 = Math.max(Math.abs(dayDistance(timeZone, this.mTimeMillis, now)), 1);
                arguments.put("count", Integer.valueOf(count3));
                Resources resources3 = getContext().getResources();
                if (past) {
                    i2 = android.R.string.face_error_timeout;
                } else {
                    i2 = android.R.string.face_error_unable_to_process;
                }
                String result2 = PluralsMessageFormatter.format(resources3, arguments, i2);
                result = result2;
            } else {
                int count4 = (int) (duration / 31449600000L);
                arguments.put("count", Integer.valueOf(count4));
                Resources resources4 = getContext().getResources();
                if (past) {
                    i = android.R.string.faceunlock_multiple_failures;
                } else {
                    i = android.R.string.factory_reset_message;
                }
                result = PluralsMessageFormatter.format(resources4, arguments, i);
            }
            info.setText(result);
        }
    }

    public static void setReceiverHandler(Handler handler) {
        ReceiverInfo ri = sReceiverInfo.get();
        if (ri == null) {
            ri = new ReceiverInfo();
            sReceiverInfo.set(ri);
        }
        ri.setHandler(handler);
    }

    public static void setEnableGlobalFresh(Context context, boolean enable) {
        VLog.d(TAG, "setEnableGlobalFresh, enable: " + enable + ", last mGlobalFreshEnabled: " + mGlobalFreshEnabled);
        if (context != null && context.getPackageName().equals("com.android.systemui")) {
            mGlobalFreshEnabled = enable;
            ReceiverInfo ri = sReceiverInfo.get();
            if (ri != null) {
                ri.scheduleUpdateAll();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static class ReceiverInfo {
        private final ArrayList<NotificationDateTimeView> mAttachedViews;
        private Handler mHandler;
        private Handler mMainHandler;
        private final ContentObserver mObserver;
        private final BroadcastReceiver mReceiver;

        private ReceiverInfo() {
            this.mAttachedViews = new ArrayList<>();
            this.mReceiver = new BroadcastReceiver() { // from class: com.android.internal.widget.NotificationDateTimeView.ReceiverInfo.1
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    String action = intent.getAction();
                    if ("android.intent.action.TIME_TICK".equals(action) && System.currentTimeMillis() < ReceiverInfo.this.getSoonestUpdateTime()) {
                        return;
                    }
                    ReceiverInfo.this.updateAll();
                }
            };
            this.mObserver = new ContentObserver(new Handler()) { // from class: com.android.internal.widget.NotificationDateTimeView.ReceiverInfo.2
                @Override // android.database.ContentObserver
                public void onChange(boolean selfChange) {
                    ReceiverInfo.this.updateAll();
                }
            };
            this.mHandler = new Handler();
            this.mMainHandler = new Handler(Looper.getMainLooper());
        }

        public void addView(NotificationDateTimeView v) {
            synchronized (this.mAttachedViews) {
                boolean register = this.mAttachedViews.isEmpty();
                this.mAttachedViews.add(v);
                if (register) {
                    register(getApplicationContextIfAvailable(v.getContext()));
                }
            }
        }

        public void removeView(NotificationDateTimeView v) {
            synchronized (this.mAttachedViews) {
                boolean removed = this.mAttachedViews.remove(v);
                if (removed && this.mAttachedViews.isEmpty()) {
                    unregister(getApplicationContextIfAvailable(v.getContext()));
                }
            }
        }

        void updateAll() {
            NotificationDateTimeView.mGlobalFreshNewEvent = true;
            scheduleUpdateAll();
        }

        void scheduleUpdateAll() {
            if (NotificationDateTimeView.mGlobalFreshNewEvent && NotificationDateTimeView.mGlobalFreshEnabled) {
                if (Thread.currentThread() == Looper.getMainLooper().getThread()) {
                    updateAllInner();
                } else {
                    this.mMainHandler.post(new Runnable() { // from class: com.android.internal.widget.NotificationDateTimeView$ReceiverInfo$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            this.f$0.lambda$scheduleUpdateAll$0();
                        }
                    });
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$scheduleUpdateAll$0() {
            if (NotificationDateTimeView.mGlobalFreshNewEvent) {
                updateAllInner();
            }
        }

        void updateAllInner() {
            NotificationDateTimeView.mGlobalFreshNewEvent = false;
            synchronized (this.mAttachedViews) {
                int count = this.mAttachedViews.size();
                for (int i = 0; i < count; i++) {
                    NotificationDateTimeView view = this.mAttachedViews.get(i);
                    view.clearFormatAndUpdate();
                }
            }
        }

        long getSoonestUpdateTime() {
            long result = Long.MAX_VALUE;
            synchronized (this.mAttachedViews) {
                int count = this.mAttachedViews.size();
                for (int i = 0; i < count; i++) {
                    long time = this.mAttachedViews.get(i).mUpdateTimeMillis;
                    if (time < result) {
                        result = time;
                    }
                }
            }
            return result;
        }

        static final Context getApplicationContextIfAvailable(Context context) {
            Context ac = context.getApplicationContext();
            return ac != null ? ac : ActivityThread.currentApplication().getApplicationContext();
        }

        void register(Context context) {
            IntentFilter filter = new IntentFilter();
            filter.addAction("android.intent.action.TIME_TICK");
            filter.addAction("android.intent.action.TIME_SET");
            filter.addAction("android.intent.action.CONFIGURATION_CHANGED");
            filter.addAction("android.intent.action.TIMEZONE_CHANGED");
            context.registerReceiver(this.mReceiver, filter, null, this.mHandler);
        }

        void unregister(Context context) {
            context.unregisterReceiver(this.mReceiver);
        }

        public void setHandler(Handler handler) {
            this.mHandler = handler;
            synchronized (this.mAttachedViews) {
                if (!this.mAttachedViews.isEmpty()) {
                    unregister(this.mAttachedViews.get(0).getContext());
                    register(this.mAttachedViews.get(0).getContext());
                }
            }
        }
    }
}
