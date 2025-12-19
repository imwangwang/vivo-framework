package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;

/* loaded from: classes.dex */
public class LuxChange extends BaseSceneRecord {
    private static final int CHANGE_LUX_RANGE = 10000;
    private static final int MSG_LUX_CHANGED = 1;
    private static final String TAG = "LuxChange";
    private static LuxChange sInstance = null;
    private Context mContext;
    private int mLastRecordLux = 10000;
    private LuxChangeHandler mHandler = new LuxChangeHandler(SDCImpl.getThread().getLooper());

    public static LuxChange getInstance(Context context) {
        if (sInstance == null) {
            synchronized (LuxChange.class) {
                if (sInstance == null) {
                    sInstance = new LuxChange(context);
                }
            }
        }
        return sInstance;
    }

    private LuxChange(Context context) {
        this.mContext = context;
    }

    public void notifyNewLux(int lux) {
        if (lux > 10000) {
            if (this.mLastRecordLux > 10000) {
                if (Math.abs(lux - this.mLastRecordLux) > 10000) {
                    this.mLastRecordLux = lux;
                    this.mHandler.removeMessages(1);
                    this.mHandler.sendEmptyMessageDelayed(1, 1000L);
                    return;
                }
                return;
            }
            this.mLastRecordLux = lux;
            return;
        }
        this.mLastRecordLux = 10000;
    }

    private class LuxChangeHandler extends Handler {
        public LuxChangeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    LuxChange.this.handleLuxChange();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleLuxChange() {
        if (BrightnessInfo.getCurrentLux() > 10000) {
            handleSceneChange(this.mContext, 49, getNitAndLcm());
        }
    }
}
