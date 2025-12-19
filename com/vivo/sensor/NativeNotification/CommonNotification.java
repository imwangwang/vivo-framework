package com.vivo.sensor.NativeNotification;

import android.content.Context;
import android.os.Handler;
import android.os.Message;

/* loaded from: classes.dex */
class CommonNotification {
    private static final String TAG = "NativeNotification";
    private static CommonNotification mInstance = null;
    private Handler mHandler = NativeNotificationManager.getNotifyHandler();

    public static synchronized CommonNotification getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new CommonNotification(context);
        }
        return mInstance;
    }

    private CommonNotification(Context context) {
    }

    void notifyLogSwitch(boolean z) {
        sendCommonMessage(1, new int[]{z ? 1 : 0});
    }

    void notifySystemBootCompleted(boolean z) {
        sendCommonMessage(2, new int[]{z ? 1 : 0});
    }

    void notifyScreenChange(int screenId) {
        int[] value = {screenId};
        sendCommonMessage(3, value);
    }

    void notifyFingerKeyWake() {
    }

    void notifyUsbState(int usbState) {
        int[] value = {usbState};
        sendCommonMessage(4, value);
    }

    void notifyBatteryChargeState(int state) {
        int[] value = {state};
        sendCommonMessage(5, value);
    }

    void notifyUsedTime(int time) {
        int[] value = {time};
        sendCommonMessage(6, value);
    }

    void notifySdcClock(int time) {
        int[] value = {time};
        sendCommonMessage(7, value);
    }

    void notifySdcReset(int time) {
        int[] value = {time};
        sendCommonMessage(8, value);
    }

    void notifyWalkStatus(int status) {
        int[] value = {status};
        sendCommonMessage(9, value);
    }

    private void sendCommonMessage(int pos, int[] value) {
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = pos;
        msg.obj = value;
        this.mHandler.sendMessage(msg);
    }
}
