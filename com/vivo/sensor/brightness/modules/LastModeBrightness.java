package com.vivo.sensor.brightness.modules;

import android.content.Context;
import android.os.OnLastModeStatusListener;
import android.os.PowerManager;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class LastModeBrightness {
    private static final String TAG = "LastModeBrightness";
    private static volatile LastModeBrightness mInstance = null;

    public static LastModeBrightness getInstance() {
        if (mInstance == null) {
            synchronized (LastModeBrightness.class) {
                if (mInstance == null) {
                    mInstance = new LastModeBrightness();
                }
            }
        }
        return mInstance;
    }

    private LastModeBrightness() {
    }

    public void addLastModeStatusListener(final Context context) {
        PowerManager pm = (PowerManager) context.getSystemService("power");
        try {
            pm.addLastModeStatusListener(context.getMainExecutor(), new OnLastModeStatusListener() { // from class: com.vivo.sensor.brightness.modules.LastModeBrightness.1
                public void onLastModeStatusChanged(int status, int KeepTime) {
                    SElog.i(LastModeBrightness.TAG, "last mode status =  " + status + ", keepTime = " + KeepTime);
                    AutomaticBrightnessController.getInstance(context).notifyLastModeStatus(status);
                }
            });
        } catch (Exception e) {
            SElog.i(TAG, "fail to add listener");
        }
    }
}
