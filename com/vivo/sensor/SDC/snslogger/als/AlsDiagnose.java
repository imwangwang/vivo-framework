package com.vivo.sensor.SDC.snslogger.als;

import android.content.Context;
import android.hardware.SensorEvent;
import com.vivo.sensor.SDC.common.SDCManager;
import java.util.HashMap;

/* loaded from: classes.dex */
public class AlsDiagnose {
    private static final String TAG = "AlsDiagnose";
    private static AlsDiagnose sInstance = null;
    HashMap<String, String> mAlsPrams = new HashMap<>();
    private SDCManager mVCD;

    public static AlsDiagnose getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AlsDiagnose.class) {
                if (sInstance == null) {
                    sInstance = new AlsDiagnose(context);
                }
            }
        }
        return sInstance;
    }

    public AlsDiagnose(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mAlsPrams.clear();
    }

    public void handleAlsInfo(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 0) {
            this.mAlsPrams.put("alsconst_num", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 8) {
            this.mAlsPrams.put("lux", String.valueOf((int) event.values[2]));
        } else if (type == 9) {
            this.mAlsPrams.put("ch0", String.valueOf((int) event.values[2]));
            this.mAlsPrams.put("ch1", String.valueOf((int) event.values[3]));
            this.mAlsPrams.put("ch2", String.valueOf((int) event.values[4]));
        }
    }

    public void putRecordVcode() {
        this.mVCD.singleEvent(SDCManager.EventLight, System.currentTimeMillis(), 0L, this.mAlsPrams);
        this.mAlsPrams.clear();
    }
}
