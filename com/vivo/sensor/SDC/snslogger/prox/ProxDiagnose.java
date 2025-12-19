package com.vivo.sensor.SDC.snslogger.prox;

import android.content.Context;
import android.hardware.SensorEvent;
import com.vivo.sensor.SDC.common.SDCManager;
import java.util.HashMap;

/* loaded from: classes.dex */
public class ProxDiagnose {
    private static final String TAG = "ProxDiagnose";
    private static ProxDiagnose sInstance = null;
    HashMap<String, String> mProxPrams = new HashMap<>();
    private SDCManager mVCD;

    public static ProxDiagnose getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ProxDiagnose.class) {
                if (sInstance == null) {
                    sInstance = new ProxDiagnose(context);
                }
            }
        }
        return sInstance;
    }

    private ProxDiagnose(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mProxPrams.clear();
    }

    public void handleProxInfo(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 0) {
            this.mProxPrams.put("inred_a_const", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 2) {
            this.mProxPrams.put("inred_a_full", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 3) {
            this.mProxPrams.put("inred_a_err", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 4) {
            this.mProxPrams.put("reg1", String.valueOf((int) event.values[2]));
            this.mProxPrams.put("reg2", String.valueOf((int) event.values[3]));
            return;
        }
        if (type == 7) {
            this.mProxPrams.put("inred_a_zero", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 10) {
            this.mProxPrams.put("inred_a_hi_cal", String.valueOf((int) event.values[2]));
            this.mProxPrams.put("inred_a_low_cal", String.valueOf((int) event.values[3]));
            return;
        }
        if (type == 11) {
            this.mProxPrams.put("inred_a_hi_max", String.valueOf((int) event.values[2]));
            this.mProxPrams.put("inred_a_hi_min", String.valueOf((int) event.values[3]));
        } else if (type == 12) {
            this.mProxPrams.put("inred_a_low_max", String.valueOf((int) event.values[2]));
            this.mProxPrams.put("inred_a_low_min", String.valueOf((int) event.values[3]));
        } else if (type == 13) {
            this.mProxPrams.put("aps", String.valueOf((int) event.values[2]));
            this.mProxPrams.put("adsps", String.valueOf((int) event.values[3]));
            this.mProxPrams.put("adspw", String.valueOf((int) event.values[4]));
        }
    }

    public void handleTS3701(SensorEvent event) {
        int type = (int) event.values[1];
        if (type == 0) {
            this.mProxPrams.put("inred_b_const", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 2) {
            this.mProxPrams.put("inred_b_full", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 3) {
            this.mProxPrams.put("inred_b_err", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 4) {
            this.mProxPrams.put("ps2_reg", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 7) {
            this.mProxPrams.put("inred_b_zero", String.valueOf((int) event.values[2]));
            return;
        }
        if (type == 10) {
            this.mProxPrams.put("inred_b_cal", String.valueOf((int) event.values[2]));
        } else if (type == 11) {
            this.mProxPrams.put("inred_b_max", String.valueOf((int) event.values[2]));
            this.mProxPrams.put("inred_b_min", String.valueOf((int) event.values[2]));
        }
    }

    public void putRecordVcode() {
        this.mVCD.singleEvent(SDCManager.EventProx, System.currentTimeMillis(), 0L, this.mProxPrams);
        this.mProxPrams.clear();
    }
}
