package com.vivo.sensor.brightness.min;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.provider.Calendar;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class MinimumBrightness {
    private static final int BRIGHTNESS_LOW_THRES = 1;
    private static final int MSG_BOOT_COMPLETE = 3;
    private static final int MSG_UPDATE_LOCATION = 2;
    private static final int MSG_UPDATE_SUN_TIME = 1;
    public static final String TAG = "MinimumBrightness";
    private static MinimumBrightness mInstance = null;
    private MinHandler mHandler;
    private LocationManager mLocationManager;
    private boolean mBootCompleted = false;
    private Location mLocation = new Location("passive");
    private float mSunrise = 8.0f;
    private float mSunset = 18.0f;
    private boolean wakingInMorning = false;
    private int mSceneType = 0;
    private boolean mDarkUserModified = false;
    private Calendar mCalendar = Calendar.getInstance();
    private Context mContext = AutomaticBrightnessController.getContext();

    public static synchronized MinimumBrightness getInstance() {
        if (mInstance == null) {
            mInstance = new MinimumBrightness();
        }
        return mInstance;
    }

    private MinimumBrightness() {
        startHandler();
        setDefaultLocation();
    }

    private void startHandler() {
        this.mHandler = new MinHandler(AutomaticBrightnessController.getInfoThread().getLooper());
    }

    private void setDefaultLocation() {
        this.mLocation.setLatitude(34.0f);
        this.mLocation.setLongitude(108.0f);
    }

    public void notifyBootComplete() {
        this.mBootCompleted = true;
        this.mHandler.removeMessages(3);
        this.mHandler.sendEmptyMessageDelayed(3, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    public void updateSceneType(int type) {
        this.mSceneType = type;
    }

    public void setLightSensorEnabled(boolean enabled) {
        if (!enabled) {
            return;
        }
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    public void updateSunTime() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessage(1);
    }

    public int getMinBrightness(int algo) {
        int minBr;
        if (algo >= CurveConfig.nit2algoInt(5.0d)) {
            return algo;
        }
        float currentHours = getCurrentHours();
        if (this.mDarkUserModified) {
            minBr = algo;
        } else {
            minBr = getReduceMinBrightness(currentHours);
        }
        SElog.i(TAG, "sunrise = " + this.mSunrise + "; mSunset = " + this.mSunset + "; minBr = " + minBr + "; currentBr = " + algo + ", mDarkUserModified = " + this.mDarkUserModified);
        return minBr > algo ? minBr : algo;
    }

    public void handleDarkUserModifed(int lux, int modifyBr) {
        if (modifyBr < CurveConfig.nit2algoInt(5.0d) && lux < 5) {
            setDarkUserModified(true);
        }
    }

    public void handleCancelDarkUserModifed(int lux, int modifyBr) {
        if (this.mDarkUserModified && modifyBr > CurveConfig.nit2algoInt(5.0d) && lux > 50) {
            setDarkUserModified(false);
        }
    }

    public void setDarkUserModified(boolean status) {
        this.mDarkUserModified = status;
    }

    public float getCurrentHours() {
        this.mCalendar.setTimeInMillis(System.currentTimeMillis());
        int hour = this.mCalendar.get(11);
        int minute = this.mCalendar.get(12);
        float hours = hour + (minute / 60.0f);
        return hours;
    }

    private int getReduceMinBrightness(float hours) {
        int minBr;
        if (isWakingUpTime(hours) && BrightnessInfo.getCurrentLux() < 1) {
            int minBr2 = CurveConfig.getMinBrightnessLevel(0);
            return minBr2;
        }
        if (isSnoozeTime(hours)) {
            int minBr3 = CurveConfig.nit2algoInt(3.0d);
            return minBr3;
        }
        if (hours < Math.max(0.0d, this.mSunrise - 1.0d)) {
            minBr = 1;
        } else if (hours < this.mSunset) {
            float upStep = (CurveConfig.nit2algoInt(5.0d) - 1) / 3.0f;
            float step = (hours - this.mSunrise) * upStep;
            minBr = Math.round(1.0f + step);
        } else {
            minBr = CurveConfig.nit2algoInt(3.5d);
            if (hours > 22.5f) {
                minBr = CurveConfig.getMinBrightnessLevel(0);
            }
        }
        return Math.min(CurveConfig.nit2algoInt(5.0d), Math.max(1, Math.round(minBr)));
    }

    private boolean isWakingUpTime(float hours) {
        if (hours >= 5.0d && hours <= 7.0d) {
            return true;
        }
        return false;
    }

    private boolean isSnoozeTime(float hours) {
        if (hours >= 12.3d && hours <= 14.0d) {
            return true;
        }
        return false;
    }

    private class MinHandler extends Handler {
        public MinHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    MinimumBrightness.this.updateSunTimeInner();
                    break;
                case 2:
                    MinimumBrightness.this.updateLocation();
                    break;
                case 3:
                    MinimumBrightness.this.getBootLocation();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSunTimeInner() {
        this.mCalendar.setTimeInMillis(System.currentTimeMillis());
        SunLocation location = new SunLocation(this.mLocation.getLatitude(), this.mLocation.getLongitude());
        SunCalculator calculator = new SunCalculator(location, TimeZone.getDefault());
        this.mSunrise = getSunRiseHours(calculator);
        this.mSunset = getSunSetHours(calculator);
        SElog.i(TAG, "updateSunTime sunrise = " + this.mSunrise + "; mSunset = " + this.mSunset);
    }

    private float getSunRiseHours(SunCalculator calculator) {
        String officialSunrise = calculator.getOfficialSunriseForDate(this.mCalendar);
        float sunRise = convertStr2Hours(officialSunrise);
        if (sunRise <= 0.0f) {
            return 8.0f;
        }
        return sunRise;
    }

    private float getSunSetHours(SunCalculator calculator) {
        String officialSunset = calculator.getOfficialSunsetForDate(this.mCalendar);
        float sunSet = convertStr2Hours(officialSunset);
        if (sunSet <= 0.0f) {
            return 18.0f;
        }
        return sunSet;
    }

    private float convertStr2Hours(String time) {
        if (time == null || !time.contains(":")) {
            return -1.0f;
        }
        if (!Pattern.matches("[0-9][0-9]?:[0-9][0-9]?", time)) {
            SElog.d(TAG, "str to millis invalid:" + time);
            return -1.0f;
        }
        String[] hrMin = time.split(":");
        try {
            int hr = Integer.valueOf(hrMin[0]).intValue();
            int min = Integer.valueOf(hrMin[1]).intValue();
            if (hr < 0 || hr > 23 || min < 0 || min > 59) {
                return -1.0f;
            }
            float hours = hr + (min / 60.0f);
            return hours;
        } catch (Exception e) {
            SElog.i(TAG, "convertStr2Hours failed = " + e);
            return -1.0f;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateLocation() {
        Location loc = getLastKnownLocation();
        if (loc != null && this.mLocation.distanceTo(loc) > 35000.0f) {
            this.mLocation.set(loc);
            this.mHandler.removeMessages(1);
            this.mHandler.sendEmptyMessage(1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getBootLocation() {
        Location loc = getLastKnownLocation();
        if (loc != null) {
            this.mLocation.set(loc);
            this.mHandler.removeMessages(1);
            this.mHandler.sendEmptyMessage(1);
        }
    }

    private Location getLastKnownLocation() {
        Location loc = null;
        if (!this.mBootCompleted) {
            SElog.d(TAG, "not complete.");
            return null;
        }
        try {
            if (this.mLocationManager == null) {
                Context appContext = this.mContext.getApplicationContext();
                if (appContext == null) {
                    this.mLocationManager = (LocationManager) this.mContext.getSystemService(Calendar.Calendars.LOCATION);
                } else {
                    this.mLocationManager = (LocationManager) appContext.createAttributionContext("sensor").getSystemService(Calendar.Calendars.LOCATION);
                }
            }
            if (this.mLocationManager == null) {
                return null;
            }
            loc = this.mLocationManager.getLastKnownLocation("gps");
            if (loc == null) {
                loc = this.mLocationManager.getLastKnownLocation("network");
            }
            if (loc == null) {
                Location loc2 = this.mLocationManager.getLastKnownLocation("passive");
                return loc2;
            }
            return loc;
        } catch (Exception e) {
            SElog.e(TAG, "getLastKnownLocation failed = " + e);
            return loc;
        }
    }
}
