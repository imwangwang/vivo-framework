package com.vivo.sensor.SDC.proximity.scene;

import android.content.Context;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.common.provider.Calendar;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.SDC.proximity.call.Gesture;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.util.HashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ProxSceneInfo {
    private static final int MSG_ACCIDENTAL_ACQUIRE = 5;
    private static final int MSG_NOT_RELEASE = 4;
    private static final int MSG_RECORD_PROX_INFO = 1;
    private static final int MSG_REGISTER_WINDOW_ORIENTATION = 2;
    private static final int MSG_UNREGISTER_WINDOW_ORIENTATION = 3;
    private static final String TAG = "ProxSceneInfo";
    private static final int TRACE_TYPE_PROX = 6;
    private static final int VIRTUAL_GET_EXCEPTION_INFO = 6406;
    private Context mContext;
    private Gesture mGesture;
    private SDCManager mVCD;
    private VivoSensorTest mVivoSensorTest;
    private static ProxSceneHandler mHandler = null;
    private static int mAudioDevice = -1;
    private static int mAudioState = -1;
    private static boolean mBootComplete = false;
    private static boolean mProxLock = false;
    private static ProxSceneInfo sInstance = null;
    private SensorManager mSensorManager = null;
    private String mWakeLockTag = "-1";
    private String mReason = "-1";

    public static ProxSceneInfo getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ProxSceneInfo.class) {
                if (sInstance == null) {
                    sInstance = new ProxSceneInfo(context);
                }
            }
        }
        return sInstance;
    }

    private ProxSceneInfo(Context context) {
        this.mVCD = null;
        this.mVivoSensorTest = null;
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        this.mVivoSensorTest = VivoSensorTest.getInstance();
        this.mGesture = Gesture.getInstance(this.mContext);
        mHandler = new ProxSceneHandler(SDCImpl.getThread().getLooper());
    }

    public void handleBootComplete() {
        mBootComplete = true;
    }

    public void onProximityLockChanged(String tag, String packageName, boolean acquired) {
        SceneData data = new SceneData();
        int delay = 0;
        if (acquired) {
            data.reason = "acquireWakeLock";
            this.mGesture.notifyRecordGesture(true);
            delay = 300;
        } else {
            data.reason = "releaseWakeLock";
            this.mGesture.notifyRecordGesture(false);
        }
        data.wakeLockPkg = packageName;
        data.wakeLockTag = tag;
        sendProxSceneData(data, delay);
    }

    public void notifyAudioState(int device, int state) {
        mAudioDevice = device;
        mAudioState = state;
        sendExceptionMsg(1);
    }

    public static void notifyProxLockState(boolean lock) {
        mProxLock = lock;
        if (lock) {
            mHandler.sendEmptyMessage(2);
        } else {
            mHandler.sendEmptyMessage(3);
        }
        sendExceptionMsg(2);
    }

    private static void sendExceptionMsg(int trigger) {
        if (mHandler == null || !mBootComplete) {
            return;
        }
        boolean result = isAudioOrProxLockMistake();
        if (trigger == 1 && result) {
            mHandler.sendEmptyMessageDelayed(4, 10000L);
        } else if (trigger == 2 && result) {
            mHandler.sendEmptyMessageDelayed(5, 10000L);
        } else {
            mHandler.removeMessages(4);
            mHandler.removeMessages(5);
        }
    }

    private static boolean isAudioOrProxLockMistake() {
        return mProxLock && mAudioState == 0;
    }

    public void handleProxSceneInfo(String reason) {
        SceneData data = new SceneData();
        data.reason = reason;
        sendProxSceneData(data, 0);
    }

    private void sendProxSceneData(SceneData data, int delay) {
        Message msg = mHandler.obtainMessage(1);
        msg.obj = data;
        mHandler.sendMessageDelayed(msg, delay);
        if (this.mVCD.isDebug()) {
            data.print();
        }
    }

    private class ProxSceneHandler extends Handler {
        public ProxSceneHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    SceneData data = (SceneData) msg.obj;
                    ProxSceneInfo.this.putProxSceneInfo(data);
                    break;
                case 2:
                    RegisterSensor.getInstance(ProxSceneInfo.this.mContext).registerWindowOrientation();
                    break;
                case 3:
                    RegisterSensor.getInstance(ProxSceneInfo.this.mContext).unregisterWindowOrientation();
                    break;
                case 4:
                    ProxSceneInfo.this.checkAudioAndProxLock("not_release");
                    break;
                case 5:
                    ProxSceneInfo.this.checkAudioAndProxLock("accidental_acquire");
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putProxSceneInfo(SceneData data) throws JSONException {
        try {
            JSONObject json = new JSONObject();
            getProxDriverInfo(json);
            json.put("lux", "" + BrightnessInfo.getCurrentLux());
            json.put("callingState", "" + CommonInfo.getCallingState());
            json.put("phoneUI", "" + CommonInfo.getCallingUI());
            json.put("audioState", "" + CommonInfo.getAudioState());
            json.put("audioDevice", "" + CommonInfo.getAudioDevice());
            json.put("deviceState", "" + CommonInfo.getDeviceState());
            json.put("winOri", "" + CommonInfo.getWindowOri());
            json.put("gesture", "" + this.mGesture.getRecentGesture());
            json.put("reason", "" + data.reason);
            json.put("wakeLockPkg", "" + data.wakeLockPkg);
            HashMap<String, String> map = new HashMap<>();
            map.put("pkg", "" + CommonInfo.getCurrentPkg());
            map.put("registerPkg", "-1");
            map.put("wakeLockTag", "" + data.wakeLockTag);
            map.put("info", json.toString());
            this.mVCD.singleEvent(SDCManager.EventProxScene, System.currentTimeMillis(), 0L, map);
        } catch (Exception e) {
            SElog.i(TAG, "putProxSceneInfo failed = " + e);
        }
    }

    private void getProxDriverInfo(JSONObject json) throws JSONException {
        try {
            SensorTestResult result = new SensorTestResult();
            int[] args = {6, 0, 0};
            this.mVivoSensorTest.vivoSensorTest(VIRTUAL_GET_EXCEPTION_INFO, result, args, 0);
            if (this.mVCD.isDebug()) {
                SElog.i(TAG, "getProxDriverInfo result = " + result.dumpString());
            }
            json.put(Calendar.CalendarAlertsColumns.STATE, "" + result.mTestVal[0]);
            json.put("raw", "" + result.mTestVal[1]);
            json.put("temperature", "" + result.mTestVal[2]);
            json.put("nearThd", "" + result.mDefBase[0]);
            json.put("farThd", "" + result.mDefBase[1]);
            json.put("base", "" + result.mDefBase[2]);
            json.put("calibase", "" + result.mMinBase[0]);
            json.put("baseTempera", "" + result.mMinBase[1]);
            if (this.mVCD.isDebug()) {
                SElog.i(TAG, "result = " + result.dumpString());
            }
        } catch (Exception e) {
            SElog.i(TAG, "getProxDriverInfo failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAudioAndProxLock(String reason) {
        if (isAudioOrProxLockMistake()) {
            handleProxSceneInfo(reason);
        }
    }

    private class SceneData {
        String reason;
        String wakeLockPkg;
        String wakeLockTag;

        private SceneData() {
            this.reason = "-1";
            this.wakeLockPkg = "-1";
            this.wakeLockTag = "-1";
        }

        public void print() {
            SElog.i(ProxSceneInfo.TAG, "reason = " + this.reason + "; wakeLockPkg = " + this.wakeLockPkg + "; wakeLockTag = " + this.wakeLockTag);
        }
    }
}
