package com.vivo.sensor.SDC.proximity.call;

import android.content.Context;
import android.hardware.SensorEvent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes.dex */
public class Gesture {
    private static final int MSG_CLEAR_RECENT_GESTURE = 8;
    private static final int MSG_RECORD_ACTIVE_GESTURE = 7;
    private static final int MSG_REGISTER_ACC = 3;
    private static final int MSG_REGISTER_PROX = 1;
    private static final int MSG_REGISTER_SMART = 5;
    private static final int MSG_UNREGISTER_ACC = 4;
    private static final int MSG_UNREGISTER_PROX = 2;
    private static final int MSG_UNREGISTER_SMART = 6;
    private static final String TAG = "ProximityException";
    private static long mRegisterAccTime = -1;
    private static long mRegisterSmartTime = -1;
    private static Gesture sInstance = null;
    private Context mContext;
    private GestureHandler mHandler;
    private SDCManager mVCD;
    private boolean mIsCalling = false;
    private boolean mHorizontal = false;
    private ArrayList<AccData> mAccDataList = new ArrayList<>();
    private ArrayList<Integer> mGestureDataList = new ArrayList<>();
    private ArrayList<Integer> mGestureSceneList = new ArrayList<>();
    private int mCurgesture = 0;
    private int mLastSceneGesture = -1;

    public static Gesture getInstance(Context context) {
        if (sInstance == null) {
            synchronized (Gesture.class) {
                if (sInstance == null) {
                    sInstance = new Gesture(context);
                }
            }
        }
        return sInstance;
    }

    private Gesture(Context context) {
        this.mHandler = null;
        this.mVCD = null;
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        this.mHandler = new GestureHandler(SDCImpl.getThread().getLooper());
    }

    public void notifyRecordGesture(boolean flag) {
        if (flag) {
            this.mLastSceneGesture = -1;
            this.mHandler.removeMessages(5);
            this.mHandler.sendEmptyMessage(5);
        } else {
            this.mHandler.removeMessages(6);
            this.mHandler.sendEmptyMessage(6);
            this.mHandler.removeMessages(8);
            this.mHandler.sendEmptyMessageDelayed(8, 800L);
        }
    }

    public String getRecentGesture() {
        if (this.mGestureSceneList.isEmpty()) {
            return "";
        }
        String str = "" + this.mGestureSceneList.get(this.mGestureSceneList.size() - 1);
        int count = 0;
        for (int i = this.mGestureSceneList.size() - 2; i >= 0; i--) {
            str = str + "<-" + this.mGestureSceneList.get(i);
            count++;
            if (count > 3) {
                break;
            }
        }
        return str;
    }

    public void onPhoneStateChanged(int state) {
        boolean calling = state != 0;
        if (this.mIsCalling != calling) {
            this.mIsCalling = calling;
            if (this.mIsCalling) {
                this.mHandler.removeMessages(1);
                this.mHandler.sendEmptyMessage(1);
            } else {
                this.mHandler.removeMessages(2);
                this.mHandler.sendEmptyMessage(2);
            }
        }
    }

    public void notifyCallActive() {
        this.mHandler.removeMessages(5);
        this.mHandler.sendEmptyMessage(5);
        this.mHandler.removeMessages(3);
        this.mHandler.sendEmptyMessageDelayed(3, 4000L);
    }

    public void notifyCallIdle() {
        this.mHandler.removeMessages(5);
        this.mHandler.removeMessages(6);
        this.mHandler.sendEmptyMessage(6);
        this.mHandler.removeMessages(3);
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessage(4);
    }

    public void notifySensorDataChanged(SensorEvent event) {
        switch (event.sensor.getType()) {
            case 1:
                handleAccData(event);
                break;
            case 66554:
                handleSmartData(event);
                break;
        }
    }

    private class GestureHandler extends Handler {
        public GestureHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    RegisterSensor.getInstance(Gesture.this.mContext).registerProx();
                    break;
                case 2:
                    RegisterSensor.getInstance(Gesture.this.mContext).unregisterProx();
                    break;
                case 3:
                    Gesture.this.handleRegisterAcc();
                    break;
                case 4:
                    Gesture.this.handleUnRegisterAcc();
                    break;
                case 5:
                    Gesture.this.handleRegisterSmart();
                    break;
                case 6:
                    Gesture.this.handleUnRegisterSmart();
                    break;
                case 7:
                    Gesture.this.recordActiveGesture();
                    break;
                case 8:
                    Gesture.this.mGestureSceneList.clear();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRegisterAcc() {
        RegisterSensor.getInstance(this.mContext).registerAcc();
        this.mAccDataList.clear();
        this.mHorizontal = false;
        mRegisterAccTime = SystemClock.elapsedRealtime();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUnRegisterAcc() {
        RegisterSensor.getInstance(this.mContext).unregisterAcc();
        mRegisterAccTime = -1L;
        this.mAccDataList.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRegisterSmart() {
        RegisterSensor.getInstance(this.mContext).registerSmartProx();
        this.mGestureDataList.clear();
        this.mCurgesture = 0;
        mRegisterSmartTime = SystemClock.elapsedRealtime();
        this.mHandler.removeMessages(7);
        this.mHandler.sendEmptyMessageDelayed(7, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUnRegisterSmart() {
        RegisterSensor.getInstance(this.mContext).unregisterSmartProx();
        mRegisterSmartTime = -1L;
        this.mCurgesture = 0;
        this.mGestureDataList.clear();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordActiveGesture() {
        if (ProximityException.getInstance(this.mContext).hasWakeLock() && mRegisterSmartTime != -1) {
            String gesture = "0";
            for (int i = 0; i < this.mGestureDataList.size(); i++) {
                gesture = gesture + "->" + this.mGestureDataList.get(i);
            }
            if (this.mGestureDataList.size() == 0) {
                return;
            }
            handleUnRegisterSmart();
            HashMap<String, String> map = new HashMap<>();
            map.put("gesture", gesture);
            this.mVCD.singleEvent(SDCManager.EventCallingStatus, System.currentTimeMillis(), 0L, map);
        }
    }

    private void handleAccData(SensorEvent event) {
        if (ProximityException.getInstance(this.mContext).hasWakeLock() && SystemClock.elapsedRealtime() - mRegisterAccTime < 6000) {
            AccData record = new AccData(event.values[0], event.values[1], event.values[2]);
            this.mAccDataList.add(record);
        }
    }

    public void checkPhoneStatus() {
        double[] average = {0.0d, 0.0d, 0.0d};
        double[] variance = {0.0d, 0.0d, 0.0d};
        int len = this.mAccDataList.size();
        for (int i = 0; i < len; i++) {
            average[0] = average[0] + (this.mAccDataList.get(i).x / len);
            average[1] = average[1] + (this.mAccDataList.get(i).y / len);
            average[2] = average[2] + (this.mAccDataList.get(i).z / len);
        }
        for (int i2 = 0; i2 < len; i2++) {
            variance[0] = variance[0] + ((this.mAccDataList.get(i2).x - average[0]) * (this.mAccDataList.get(i2).x - average[0]));
            variance[1] = variance[1] + ((this.mAccDataList.get(i2).y - average[1]) * (this.mAccDataList.get(i2).y - average[1]));
            variance[2] = variance[2] + ((this.mAccDataList.get(i2).z - average[2]) * (this.mAccDataList.get(i2).z - average[2]));
        }
        if (len > 0) {
            variance[0] = Math.sqrt(variance[0] / len);
            variance[1] = Math.sqrt(variance[1] / len);
            variance[2] = Math.sqrt(variance[2] / len);
        }
        if (len > 0 && variance[0] < 1.0d && variance[1] < 1.0d && variance[2] < 1.0d && Math.abs(average[0]) < 1.0d && average[1] > -0.5d && average[1] < 3.0d && average[2] > 9.0d) {
            this.mHorizontal = true;
        }
        handleUnRegisterAcc();
    }

    private void handleSmartData(SensorEvent event) {
        if (this.mVCD.isDebug()) {
            SElog.i(TAG, "mLastSceneGesture = " + this.mLastSceneGesture + "; gesture = " + ((int) event.values[1]) + "; mGestureSceneList = " + this.mGestureSceneList);
        }
        if (this.mLastSceneGesture != ((int) event.values[1])) {
            this.mGestureSceneList.add(Integer.valueOf((int) event.values[1]));
            this.mLastSceneGesture = (int) event.values[1];
        }
        if (ProximityException.getInstance(this.mContext).hasWakeLock() && SystemClock.elapsedRealtime() - mRegisterSmartTime < 3000 && this.mCurgesture != ((int) event.values[1])) {
            this.mCurgesture = (int) event.values[1];
            this.mGestureDataList.add(Integer.valueOf(this.mCurgesture));
        }
    }

    public boolean isHorizontal() {
        return this.mHorizontal;
    }

    class AccData {
        private float x;
        private float y;
        private float z;

        public AccData(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
