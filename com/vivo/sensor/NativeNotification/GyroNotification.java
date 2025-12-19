package com.vivo.sensor.NativeNotification;

import android.content.Context;
import android.os.Handler;
import android.os.Message;

/* loaded from: classes.dex */
class GyroNotification {
    public static final String GAME_GYRO_PROMOTION = "vivo_game_gyro_promotion";
    private static final String TAG = "NativeNotification";
    private static GyroNotification mInstance = null;
    private Context mContext;
    private Handler mHandler = NativeNotificationManager.getNotifyHandler();

    public static synchronized GyroNotification getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new GyroNotification(context);
        }
        return mInstance;
    }

    private GyroNotification(Context context) {
        this.mContext = context;
    }

    void notifyGyroEnhanceParam(int uid, int xGyroCoef, int yGyroCoef) {
        int[] value = {uid, xGyroCoef, yGyroCoef};
        sendGyroMessage(1, value);
    }

    void notifyGyroPromotionParam(int mode, int state) {
        int[] value = {mode, state};
        sendGyroMessage(4, value);
    }

    public void notifyGyroDataPrediction(int enable) {
        int[] value = {enable};
        sendGyroMessage(5, value);
    }

    private void sendGyroMessage(int pos, int[] value) {
        Message msg = this.mHandler.obtainMessage(5);
        msg.arg1 = pos;
        msg.obj = value;
        this.mHandler.sendMessage(msg);
    }
}
