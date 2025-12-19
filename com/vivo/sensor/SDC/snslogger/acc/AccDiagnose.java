package com.vivo.sensor.SDC.snslogger.acc;

import android.content.Context;
import android.hardware.SensorEvent;
import com.vivo.sensor.SDC.common.SDCManager;
import java.util.HashMap;

/* loaded from: classes.dex */
public class AccDiagnose {
    private static final String TAG = "AccDiagnose";
    private static AccDiagnose sInstance = null;
    HashMap<String, String> mAccPrams = new HashMap<>();
    private SDCManager mVCD;

    public static AccDiagnose getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AccDiagnose.class) {
                if (sInstance == null) {
                    sInstance = new AccDiagnose(context);
                }
            }
        }
        return sInstance;
    }

    private AccDiagnose(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mAccPrams.clear();
    }

    public void handleAccInfo(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 0) {
            this.mAccPrams.put("acc_const", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 1) {
            this.mAccPrams.put("heartbeat_time", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 2) {
            this.mAccPrams.put("acc_max", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 3) {
            this.mAccPrams.put("acceleration_err", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 4) {
            this.mAccPrams.put("reg1", String.valueOf((int) event.values[2]));
            this.mAccPrams.put("reg2", String.valueOf((int) event.values[3]));
            this.mAccPrams.put("reg3", String.valueOf((int) event.values[4]));
        } else if (type == 5) {
            this.mAccPrams.put("reg4", String.valueOf((int) event.values[2]));
            this.mAccPrams.put("reg5", String.valueOf((int) event.values[3]));
            this.mAccPrams.put("reg6", String.valueOf((int) event.values[4]));
        } else if (type == 6) {
            this.mAccPrams.put("reg7", String.valueOf((int) event.values[2]));
        }
    }

    public void putRecordVcode() {
        this.mVCD.singleEvent(SDCManager.EventAccel, System.currentTimeMillis(), 0L, this.mAccPrams);
        this.mAccPrams.clear();
    }
}
