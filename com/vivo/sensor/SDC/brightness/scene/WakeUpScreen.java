package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.time.mutimode.MutiModeImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;

/* loaded from: classes.dex */
public class WakeUpScreen extends BaseSceneRecord {
    private static final int MSG_UNREGISTER_ACC = 2;
    private static final int MSG_WAKEUP_SCREEN = 1;
    private static final String TAG = "WakeUpScreen";
    private static WakeUpScreen sInstance = null;
    private Context mContext;
    private WakeUpScreenHandler mHandler = new WakeUpScreenHandler(SDCImpl.getThread().getLooper());

    public static WakeUpScreen getInstance(Context context) {
        if (sInstance == null) {
            synchronized (WakeUpScreen.class) {
                if (sInstance == null) {
                    sInstance = new WakeUpScreen(context);
                }
            }
        }
        return sInstance;
    }

    private WakeUpScreen(Context context) {
        this.mContext = context;
    }

    public void notifyScreenState(boolean screenOn) {
        CommonInfo.setScreenOnTime(screenOn);
        MutiModeImpl.getInstance(this.mContext).notifyScreenState(screenOn);
        if (screenOn && CommonInfo.isBootCompleted()) {
            if (!this.mHandler.hasMessages(1)) {
                CommonInfo.resetCurAccData();
                RegisterSensor.getInstance(this.mContext).registerAcc();
                this.mHandler.sendEmptyMessageDelayed(2, 1000L);
            }
            this.mHandler.removeMessages(1);
            this.mHandler.sendEmptyMessageDelayed(1, 800L);
        }
        if (!screenOn) {
            BrightnessAdjust.getInstance(this.mContext).notifyAutoAdjustEnd();
            RegisterSensor.getInstance(this.mContext).unregisterAcc();
        }
    }

    private class WakeUpScreenHandler extends Handler {
        public WakeUpScreenHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    WakeUpScreen.this.handleSceneChange(WakeUpScreen.this.mContext, WakeUpScreen.this.getScreenOnReason(), WakeUpScreen.this.getNitAndLcm());
                    break;
                case 2:
                    RegisterSensor.getInstance(WakeUpScreen.this.mContext).unregisterAcc();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getScreenOnReason() {
        if (CommonInfo.getScreenOnType() == 1) {
            if (CommonInfo.getLastScreenOnType() == 1) {
                if (CommonInfo.getScreenOffType() == 0) {
                    return 33;
                }
                return 29;
            }
            if (CommonInfo.getLastScreenOnType() != 0) {
                return 29;
            }
            if (CommonInfo.getScreenOnTime() - CommonInfo.getScreenOffTime() < 500) {
                return 32;
            }
            return 33;
        }
        if (CommonInfo.getScreenOnType() != 0) {
            return 29;
        }
        if (CommonInfo.getLastScreenOnType() == 0) {
            return 30;
        }
        if (CommonInfo.getLastScreenOnType() != 1) {
            return 29;
        }
        if (CommonInfo.getScreenOnTime() - CommonInfo.getScreenOffTime() < 500) {
            return 31;
        }
        return 30;
    }
}
