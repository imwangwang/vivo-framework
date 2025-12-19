package com.vivo.sensor.SDC.fold.combination;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.mag.SceneDisturb;

/* loaded from: classes.dex */
public class CameraDoubleScreen {
    public static final int CAMERA_UNKNOWN = 0;
    public static final int DOUBLE_SCREEN_FOLDED = 6;
    public static final int DOUBLE_SCREEN_HLAF_FOLD_FOUR = 5;
    public static final int DOUBLE_SCREEN_HLAF_FOLD_ONE = 2;
    public static final int DOUBLE_SCREEN_HLAF_FOLD_THREE = 4;
    public static final int DOUBLE_SCREEN_HLAF_FOLD_TWO = 3;
    public static final int DOUBLE_SCREEN_UNFOLD = 1;
    private static final int MSG_GET_GRAVITY_DATA = 1;
    private static final int MSG_NOTIFY_CAMERA_FORM = 2;
    private static CameraDoubleScreen sInstance = null;
    private Context mContext;
    private int mCameraForm = 0;
    private long mCameraFormChangeTime = -1;
    private CameraHandler mHandler = new CameraHandler(SDCImpl.getThread().getLooper());

    public static CameraDoubleScreen getInstance(Context context) {
        if (sInstance == null) {
            synchronized (CameraDoubleScreen.class) {
                if (sInstance == null) {
                    sInstance = new CameraDoubleScreen(context);
                }
            }
        }
        return sInstance;
    }

    private CameraDoubleScreen(Context context) {
        this.mContext = context;
    }

    public void updateCameraForm() {
        int type;
        if (CommonInfo.getDeviceState() != 100 || this.mCameraForm == (type = angeleToForm())) {
            return;
        }
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessageDelayed(1, 10000L);
        this.mHandler.removeMessages(2);
        Message msg = this.mHandler.obtainMessage(2);
        msg.arg1 = this.mCameraForm;
        msg.arg2 = type;
        this.mHandler.sendMessageDelayed(msg, 12000L);
        this.mCameraForm = type;
        SceneDisturb.getInstance(this.mContext).notifyCameraFormChanged();
        this.mCameraFormChangeTime = SystemClock.elapsedRealtime();
    }

    private int angeleToForm() {
        int angle = CommonInfo.getFoldAngle();
        if (angle > 170) {
            return 1;
        }
        if (angle > 135) {
            return 2;
        }
        if (angle > 90) {
            return 3;
        }
        if (angle > 45) {
            return 4;
        }
        if (angle > 10) {
            return 5;
        }
        return 6;
    }

    public int getCameraScreenForm() {
        if (CommonInfo.getDeviceState() == 100) {
            return this.mCameraForm;
        }
        return 0;
    }

    private class CameraHandler extends Handler {
        public CameraHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    RegisterSensor.getInstance(CameraDoubleScreen.this.mContext).registerGravity();
                    break;
                case 2:
                    FormRecord.getInstance(CameraDoubleScreen.this.mContext).notifyCameraFormChanged(msg.arg1, msg.arg2);
                    break;
            }
        }
    }
}
