package com.vivo.sensor.SDC.snslogger.gyro;

import android.content.Context;
import android.hardware.SensorEvent;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;

/* loaded from: classes.dex */
public class GyroDiagnose {
    private static final String TAG = "GyroDiagnose";
    private static GyroDiagnose sInstance = null;
    HashMap<String, String> mGyroPrams = new HashMap<>();
    private SDCManager mVCD;

    public static GyroDiagnose getInstance(Context context) {
        if (sInstance == null) {
            synchronized (GyroDiagnose.class) {
                if (sInstance == null) {
                    sInstance = new GyroDiagnose(context);
                }
            }
        }
        return sInstance;
    }

    private GyroDiagnose(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mGyroPrams.clear();
    }

    public void handleGyroInfo(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 37) {
            handleGyroBroken(event);
        }
    }

    public void handleGyroLib(SensorEvent event) {
    }

    private void handleGyroBroken(SensorEvent event) {
        try {
            String[] broken = {String.valueOf((int) event.values[2]), String.valueOf((int) event.values[3])};
            this.mGyroPrams.put("gyro_broken", CommonInfo.stringArrayToStr(broken));
        } catch (Exception e) {
            SElog.e(TAG, "handleGyroBroken error" + e);
        }
    }

    public void putRecordVcode() {
        this.mVCD.singleEvent(SDCManager.EventNormalGyroCali, System.currentTimeMillis(), 0L, this.mGyroPrams);
        this.mGyroPrams.clear();
    }
}
