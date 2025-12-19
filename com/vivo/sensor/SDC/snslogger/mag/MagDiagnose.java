package com.vivo.sensor.SDC.snslogger.mag;

import android.content.Context;
import android.hardware.SensorEvent;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;

/* loaded from: classes.dex */
public class MagDiagnose {
    private static final String TAG = "MagDiagnose";
    private static MagDiagnose sInstance = null;
    HashMap<String, String> mMagPrams = new HashMap<>();
    private SDCManager mVCD;

    public static MagDiagnose getInstance(Context context) {
        if (sInstance == null) {
            synchronized (MagDiagnose.class) {
                if (sInstance == null) {
                    sInstance = new MagDiagnose(context);
                }
            }
        }
        return sInstance;
    }

    private MagDiagnose(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mMagPrams.clear();
    }

    public void handleMagInfo(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 0) {
            this.mMagPrams.put("mag_const", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 2) {
            this.mMagPrams.put("mag_max", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 3) {
            this.mMagPrams.put("geomagnetism_err", String.valueOf((int) event.values[2]));
        } else if (type == 4) {
            this.mMagPrams.put("reg1", String.valueOf((int) event.values[2]));
            this.mMagPrams.put("reg2", String.valueOf((int) event.values[3]));
            this.mMagPrams.put("reg3", String.valueOf((int) event.values[4]));
        }
    }

    public void handleMagLib(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 34) {
            handleMagCount(event);
        } else if (type == 35) {
            handleMagTime(event);
        } else if (type == 36) {
            handleMagWarn(event);
        }
    }

    private void handleMagCount(SensorEvent event) {
        try {
            String[] count = {String.valueOf((int) event.values[2]), String.valueOf((int) event.values[3]), String.valueOf((int) event.values[4])};
            this.mMagPrams.put("maglib_count", CommonInfo.stringArrayToStr(count));
        } catch (Exception e) {
            SElog.e(TAG, "handleMagCount error" + e);
        }
    }

    private void handleMagTime(SensorEvent event) {
        try {
            String[] time = {String.valueOf((int) event.values[2]), String.valueOf((int) event.values[3]), String.valueOf((int) event.values[4])};
            this.mMagPrams.put("maglib_times", CommonInfo.stringArrayToStr(time));
        } catch (Exception e) {
            SElog.e(TAG, "handleMagTime error" + e);
        }
    }

    private void handleMagWarn(SensorEvent event) {
        try {
            String[] warn = {String.valueOf((int) event.values[2]), String.valueOf((int) event.values[3]), String.valueOf((int) event.values[4])};
            this.mMagPrams.put("maglib_warn", CommonInfo.stringArrayToStr(warn));
        } catch (Exception e) {
            SElog.e(TAG, "handleMagWarn error" + e);
        }
    }

    public void putRecordVcode() {
        this.mVCD.singleEvent(SDCManager.EventMagScreen, System.currentTimeMillis(), 0L, this.mMagPrams);
        this.mMagPrams.clear();
    }
}
