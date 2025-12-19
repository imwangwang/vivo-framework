package com.vivo.sensor.SDC.brightness.time.mutimode;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;

/* loaded from: classes.dex */
public class MutiModeImpl {
    private static final int MSG_CAMERA_LIGHT_OPEN = 7;
    private static final int MSG_NOTIFY_OPTIMIZED = 2;
    private static final int MSG_PUT_MODE_VCODE = 6;
    private static final int MSG_RESET_USED_TIME = 5;
    private static final int MSG_SCREEN_OFF_OVER_THIRTY_MINUTES = 3;
    private static final int MSG_SCREEN_STATUS_CHANGED = 1;
    private static final int MSG_SHUTDOWN_REBOOT = 4;
    private static MutiModeImpl sInstance = null;
    private MutiModeImplHandler mHandler = new MutiModeImplHandler(SDCImpl.getThread().getLooper());
    private TimeAndCount mTimeAndCount;

    public static MutiModeImpl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (MutiModeImpl.class) {
                if (sInstance == null) {
                    sInstance = new MutiModeImpl(context);
                }
            }
        }
        return sInstance;
    }

    private MutiModeImpl(Context context) {
        this.mTimeAndCount = TimeAndCount.getInstance(context);
    }

    public void notifyScreenState(boolean z) {
        Message messageObtainMessage = this.mHandler.obtainMessage(1);
        messageObtainMessage.arg1 = z ? 1 : 0;
        this.mHandler.sendMessage(messageObtainMessage);
    }

    public void notifyOptimized() {
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifyOffOverThirtyMinutes() {
        this.mHandler.sendEmptyMessage(3);
    }

    public void notifyShutdownReboot() {
        this.mHandler.sendEmptyMessage(4);
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(5);
    }

    public void notifyRecordVcode() {
        this.mHandler.sendEmptyMessage(6);
    }

    public void setDragFlag(boolean flag) {
        this.mTimeAndCount.setDragFlag(flag);
    }

    public void recordDragAndOpenCount(int pMod, int mod) {
        this.mTimeAndCount.handleDragAndOpenCount(pMod, mod);
    }

    public void notifyGameStatusChanged(int gameMode, int lockBrightness) {
        this.mTimeAndCount.notifyGameStatusChanged(gameMode, lockBrightness);
    }

    public void initialize(int accRotation) {
        this.mTimeAndCount.initialize(accRotation);
    }

    public void handleModeByType(int type, int mode, boolean single, boolean off) {
        this.mTimeAndCount.handleModeByType(type, mode, single, off);
    }

    public void notifyCameraLightOpen() {
        this.mHandler.sendEmptyMessage(7);
    }

    private class MutiModeImplHandler extends Handler {
        public MutiModeImplHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    MutiModeImpl.this.mTimeAndCount.notifyScreenState(msg.arg1 == 1);
                    break;
                case 2:
                    MutiModeImpl.this.mTimeAndCount.notifyOptimized();
                    break;
                case 3:
                    MutiModeImpl.this.mTimeAndCount.notifyOffOverThirtyMinutes();
                    break;
                case 4:
                    MutiModeImpl.this.mTimeAndCount.updateAllModeTime(false);
                    MutiModeImpl.this.mTimeAndCount.updateShutdownTime();
                    break;
                case 5:
                    MutiModeImpl.this.mTimeAndCount.resetUsedTime();
                    break;
                case 6:
                    MutiModeImpl.this.mTimeAndCount.putAutoModeVcode();
                    break;
                case 7:
                    MutiModeImpl.this.mTimeAndCount.notifyCameraLightOpen();
                    break;
            }
        }
    }
}
