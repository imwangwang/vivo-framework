package com.vivo.sensor.common;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.info.InfoImpl;

/* loaded from: classes.dex */
public class SensorSceneManager {
    private static final String TAG = "SensorSceneManager";
    private static SensorSceneManager mInstance = null;
    private AutomaticBrightnessController mAutomaticBrightnessController;
    private Context mContext = null;
    private final int SCENE_TYPE_ON_FOOT_MOVE = 0;
    private final int SCENE_TYPE_ON_FOOT_STAY = 1;
    private int mCurrentSceneOnfootState = -1;
    private final int SCENE_TYPE_ON_FOOT = 3;
    private final int MSG_REGISTER_ON_FOOT = 103;
    private final int REGISTER_MAX_TRY_TIME = 3;
    private int mRegisterOnFootTime = 0;
    private SensorSceneHandler mSensorSceneHandler = new SensorSceneHandler(AutomaticBrightnessController.getInfoThread().getLooper());

    public static synchronized SensorSceneManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new SensorSceneManager(context);
        }
        return mInstance;
    }

    private SensorSceneManager(Context context) {
        this.mAutomaticBrightnessController = AutomaticBrightnessController.getInstance(context);
    }

    public void initialize() {
        this.mSensorSceneHandler.removeMessages(103);
        this.mSensorSceneHandler.sendEmptyMessageDelayed(103, 3000L);
    }

    public void notifySceneStateChanged(int sceneType, float[] values) {
        Message msg = Message.obtain();
        msg.what = sceneType;
        msg.arg1 = (int) values[0];
        this.mSensorSceneHandler.sendMessageAtFrontOfQueue(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSceneListener(int sceneType) {
        boolean registerResult = false;
        if (InfoImpl.getSceneCallback() != null && (registerResult = InfoImpl.getSceneCallback().registerSceneListener(sceneType, false))) {
            this.mRegisterOnFootTime = 0;
            this.mSensorSceneHandler.removeMessages(103);
        }
        if ((!registerResult || InfoImpl.getSceneCallback() == null) && this.mRegisterOnFootTime < 3) {
            this.mRegisterOnFootTime++;
            this.mSensorSceneHandler.removeMessages(103);
            this.mSensorSceneHandler.sendEmptyMessageDelayed(103, 3000L);
        }
    }

    private class SensorSceneHandler extends Handler {
        public SensorSceneHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 3:
                    if (SensorSceneManager.this.mCurrentSceneOnfootState != msg.arg1) {
                        BrightnessInfo.setSensorSceneOnfootStata(msg.arg1);
                        SensorSceneManager.this.mAutomaticBrightnessController.updateThresLux(BrightnessInfo.getCurrentBrightnessLux());
                        SensorSceneManager.this.mCurrentSceneOnfootState = msg.arg1;
                        break;
                    }
                    break;
                case 103:
                    SensorSceneManager.this.registerSceneListener(3);
                    break;
            }
        }
    }
}
