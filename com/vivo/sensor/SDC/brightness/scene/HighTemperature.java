package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;

/* loaded from: classes.dex */
public class HighTemperature extends BaseSceneRecord {
    private static final int MSG_IGNORE_PEM_CHANGED = 1;
    private static final int MSG_PEM_CHANGED = 2;
    private static final String TAG = "HighTemperature";
    private static HighTemperature sInstance = null;
    private Context mContext;
    private boolean mIgnorePemChange = false;
    private TemperatureHandler mHandler = new TemperatureHandler(SDCImpl.getThread().getLooper());

    public static HighTemperature getInstance(Context context) {
        if (sInstance == null) {
            synchronized (HighTemperature.class) {
                if (sInstance == null) {
                    sInstance = new HighTemperature(context);
                }
            }
        }
        return sInstance;
    }

    private HighTemperature(Context context) {
        this.mContext = context;
    }

    public void ignorePemChange() {
        this.mHandler.removeMessages(2);
        this.mIgnorePemChange = true;
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessageDelayed(1, 4000L);
    }

    public void notifyPemChanged(int reason) {
        if (CommonInfo.isBootCompleted() && !this.mIgnorePemChange) {
            this.mHandler.removeMessages(2);
            Message msg = this.mHandler.obtainMessage(2);
            msg.arg1 = reason;
            this.mHandler.sendMessageDelayed(msg, 500L);
        }
    }

    private class TemperatureHandler extends Handler {
        public TemperatureHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    HighTemperature.this.mIgnorePemChange = false;
                    break;
                case 2:
                    if (CommonInfo.isScreenOn()) {
                        HighTemperature.this.handleSceneChange(HighTemperature.this.mContext, msg.arg1, HighTemperature.this.getNitAndLcm());
                        break;
                    }
                    break;
            }
        }
    }
}
