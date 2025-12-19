package com.vivo.sensor.SDC.mag;

import android.content.Context;
import android.hardware.SensorEvent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.ListenBlueTooth;
import com.vivo.sensor.SDC.common.RegisterConnectionList;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.fold.combination.CameraDoubleScreen;
import com.vivo.sensor.SDC.fold.combination.FoldingForm;
import com.vivo.sensor.SDC.fold.single.Holster;
import com.vivo.sensor.SDC.mag.DisturbInfo;
import com.vivo.sensor.SDC.mag.DisturbInfo.MapEnterInfo;
import com.vivo.sensor.SDC.mag.DisturbInfo.UseMapStatusInfo;
import com.vivo.sensor.common.SElog;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class SceneDisturb {
    private static final int MSG_GET_ENTER_MAP_MAG_INTENSITY = 5;
    private static final int MSG_GET_ENTER_MAP_NAVIGATION_STATUS = 6;
    private static final int MSG_GET_USE_MAP_MAX_MAG_INTENSITY = 7;
    private static final int MSG_HANDLE_ACTIVE_INFO = 10;
    private static final int MSG_HANDLE_MAP_REGISTER_INFO = 1;
    private static final int MSG_MAG_DISTURB_FACTOR_HAPPEN = 8;
    private static final int MSG_NAVIGATION_STATUS_CHANGED = 3;
    private static final int MSG_RECORD_GRAVITY_DATA = 9;
    private static final int MSG_REMOVE_TIMEOUT = 2;
    private static final int MSG_UPDATE_GPS_SPEED = 4;
    private static final int QTI_SENSOR_TYPE_HALL_EFFECT = 33171002;
    private static String TAG = "SceneDisturb";
    private static SceneDisturb sInstance = null;
    private Context mContext;
    private ListenBlueTooth mListenBlueTooth;
    private RegisterConnectionList mRegisterOriList;
    private ReportDisturb mReportDisturb;
    private int mLastChargeState = 0;
    private int mLastAngle = -1;
    private int mLastMaxMagIntensity = -1;
    private int mLastMagIntensity = -1;
    private int mLastKeyState = -1;
    private int mLastChangeMagIntensity = -1;
    private int mLastNavigation = -1;
    private int mMagAccuracy = -1;
    private ConcurrentHashMap<Integer, Float> mSpeedList = new ConcurrentHashMap<>();
    private float mGpsSpeedAverage = 0.0f;
    private MagDisturbHandler mHandler = new MagDisturbHandler(SDCImpl.getThread().getLooper());

    public static SceneDisturb getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SceneDisturb.class) {
                if (sInstance == null) {
                    sInstance = new SceneDisturb(context);
                }
            }
        }
        return sInstance;
    }

    private SceneDisturb(Context context) {
        this.mContext = context;
        this.mRegisterOriList = new RegisterConnectionList(this.mContext);
        this.mListenBlueTooth = ListenBlueTooth.getInstance(this.mContext);
        this.mReportDisturb = ReportDisturb.getInstance(this.mContext);
    }

    public void notifyChargeState(int chargeState) {
        this.mLastChargeState = chargeState;
        Message msg = this.mHandler.obtainMessage(8);
        msg.arg1 = 8;
        this.mHandler.sendMessage(msg);
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        if (AppList.appListContainsPkg(pkg, 3)) {
            if (type == 3 || type == 11) {
                Message msg = this.mHandler.obtainMessage(1);
                msg.arg1 = type;
                msg.arg2 = enable;
                msg.obj = pkg;
                this.mHandler.sendMessage(msg);
            }
        }
    }

    public void notifySensorActiveInfo(int type, int enable) {
        if (type == 3 || type == 11) {
            Message msg = this.mHandler.obtainMessage(10);
            msg.arg1 = type;
            msg.arg2 = enable;
            this.mHandler.sendMessage(msg);
        }
    }

    public void notifyWalkStatus(int status) {
        this.mLastNavigation = status == 1 ? 2 : 0;
        Message msg = this.mHandler.obtainMessage(3);
        this.mHandler.sendMessage(msg);
    }

    public void notifyGpsSpeed(float speed) {
        Message msg = this.mHandler.obtainMessage(4);
        msg.arg1 = (int) SystemClock.elapsedRealtime();
        msg.obj = Float.valueOf(speed);
        this.mHandler.sendMessage(msg);
    }

    public void notifyBlueToothChanged() {
        handleNavigationChanged();
    }

    public void notifyMagAccuracy(int accuracy) {
        this.mMagAccuracy = accuracy;
    }

    public void notifyFoldStateChanged() {
        Message msg = this.mHandler.obtainMessage(8);
        msg.arg1 = 3;
        this.mHandler.sendMessage(msg);
    }

    public void notifyHolsterHallStateChanged() {
        Message msg = this.mHandler.obtainMessage(8);
        msg.arg1 = 7;
        this.mHandler.sendMessage(msg);
    }

    public void notifyCameraFormChanged() {
        Message msg = this.mHandler.obtainMessage(8);
        msg.arg1 = 5;
        this.mHandler.sendMessage(msg);
    }

    public void notifyScreenOn() {
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifySensorDataChanged(SensorEvent event) {
        switch (event.sensor.getType()) {
            case 2:
                dealWithMagData(event);
                break;
            case RegisterSensor.TYPE_FOLDANGLE /* 66582 */:
                dealWithFoldAngleData(event);
                break;
            case 33171002:
                dealWithKeyData(event);
                break;
        }
    }

    public void notifyRecordVcode() {
        this.mReportDisturb.notifyRecordVcode();
    }

    private class MagDisturbHandler extends Handler {
        public MagDisturbHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    SceneDisturb.this.handleMapRegisterInfo((String) msg.obj, msg.arg1, msg.arg2);
                    break;
                case 2:
                    SceneDisturb.this.mRegisterOriList.removeTimeOut(false, 1);
                    break;
                case 3:
                    SceneDisturb.this.handleNavigationChanged();
                    break;
                case 4:
                    SceneDisturb.this.caculateSpeedAverage(msg.arg1, ((Float) msg.obj).floatValue());
                    break;
                case 5:
                    SceneDisturb.this.getMagIntensity((String) msg.obj);
                    break;
                case 6:
                    SceneDisturb.this.mReportDisturb.recordPrimeDisturbList((String) msg.obj);
                    break;
                case 7:
                    SceneDisturb.this.updateMaxMagIntensity((String) msg.obj);
                    break;
                case 8:
                    SceneDisturb.this.handleMagDisturbHappen(msg.arg1);
                    break;
                case 9:
                    SceneDisturb.this.handleCameraFormChange((DisturbInfo.UseMapStatusInfo) msg.obj);
                    break;
                case 10:
                    SceneDisturb.this.handleMapActiveInfo(msg.arg1, msg.arg2);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleNavigationChanged() {
        this.mReportDisturb.updateNavigationStatus(this.mListenBlueTooth.hasCarKitDevice() ? 0 : this.mLastNavigation);
        handleMagDisturbHappen(6);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMapRegisterInfo(String pkg, int type, int enable) {
        String key = pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type;
        boolean result = this.mRegisterOriList.containsKey(key);
        if (1 == enable) {
            this.mRegisterOriList.enable(pkg, type);
            if (!result) {
                handleEnterMap(pkg, type);
                return;
            }
            return;
        }
        if (enable == 0) {
            this.mRegisterOriList.disable(pkg, type);
            if (!result || this.mRegisterOriList.containsKey(key)) {
                return;
            }
            handleExitMap(pkg, type, false);
        }
    }

    private void handleEnterMap(String pkg, int type) {
        handleEnterMapDisturb(pkg, type);
        handleWholeUseMapDisturb(pkg, type);
        RegisterSensor.getInstance(this.mContext).registerMagDisturb();
    }

    private void handleEnterMapDisturb(String pkg, int type) {
        DisturbInfo ori = new DisturbInfo();
        Objects.requireNonNull(ori);
        DisturbInfo.MapEnterInfo info = ori.new MapEnterInfo();
        info.pkg = pkg;
        info.type = type;
        info.enterTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
        String key = info.toString();
        Message magIntensity = this.mHandler.obtainMessage(5);
        magIntensity.obj = key;
        this.mHandler.sendMessageDelayed(magIntensity, 1000L);
        Message navigation = this.mHandler.obtainMessage(6);
        navigation.obj = key;
        this.mHandler.sendMessageDelayed(navigation, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    private void handleWholeUseMapDisturb(String pkg, int type) {
        DisturbInfo ori = new DisturbInfo();
        Objects.requireNonNull(ori);
        DisturbInfo.MapEnterInfo info = ori.new MapEnterInfo();
        Objects.requireNonNull(ori);
        ori.new UseMapStatusInfo();
        info.pkg = pkg;
        info.type = type;
        info.enterTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
        Message msg = this.mHandler.obtainMessage(7);
        msg.obj = info.toString();
        this.mHandler.sendMessageDelayed(msg, 5100L);
    }

    public void handleExitMap(String pkg, int type, boolean timeout) {
        if (this.mRegisterOriList.size() == 0) {
            RegisterSensor.getInstance(this.mContext).unregisterMagDisturb();
            this.mLastChangeMagIntensity = -1;
            this.mHandler.removeMessages(1);
        }
        String key = pkg + "_" + type;
        this.mReportDisturb.notifyExitMap(key, timeout);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void caculateSpeedAverage(int time, float speed) {
        if (speed < 0.0f) {
            this.mSpeedList.clear();
            this.mGpsSpeedAverage = 0.0f;
            return;
        }
        try {
            Iterator<Map.Entry<Integer, Float>> iter = this.mSpeedList.entrySet().iterator();
            float total = 0.0f;
            int count = 0;
            while (iter.hasNext()) {
                Map.Entry<Integer, Float> entry = iter.next();
                int internal = time - entry.getKey().intValue();
                if (internal > 0 && internal < 30000) {
                    count++;
                    total += entry.getValue().floatValue();
                } else {
                    iter.remove();
                }
            }
            DecimalFormat df = new DecimalFormat("##0.00");
            this.mGpsSpeedAverage = Float.parseFloat(df.format((total + speed) / (count + 1)));
            this.mSpeedList.put(Integer.valueOf(time), Float.valueOf(speed));
        } catch (Exception e) {
            SElog.e(TAG, "caculateSpeedAverage error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getMagIntensity(String key) {
        DisturbInfo ori = new DisturbInfo();
        Objects.requireNonNull(ori);
        DisturbInfo.UseMapStatusInfo status = ori.new UseMapStatusInfo();
        status.changeTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis() - 1000);
        status.reason = 1;
        setMapStatusInfo(status);
        this.mReportDisturb.addPrimeDisturb(key, status.toString());
    }

    private void dealWithMagData(SensorEvent event) {
        int curIntensity = (int) Math.sqrt((event.values[0] * event.values[0]) + (event.values[1] * event.values[1]) + (event.values[2] * event.values[2]));
        if (curIntensity > this.mLastMaxMagIntensity) {
            this.mLastMaxMagIntensity = curIntensity;
            this.mReportDisturb.updateMaxMagIntensity(this.mLastMaxMagIntensity);
        }
        if (this.mLastChangeMagIntensity == -1) {
            this.mLastChangeMagIntensity = curIntensity;
        }
        if (Math.abs(curIntensity - this.mLastChangeMagIntensity) > 30.0f) {
            this.mLastChangeMagIntensity = curIntensity;
            handleMagDisturbHappen(2);
        }
        this.mLastMagIntensity = curIntensity;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMaxMagIntensity(String key) {
        try {
            String[] keys = key.split("_");
            keys[4] = String.valueOf(this.mLastMagIntensity);
            ArrayList<String> value = new ArrayList<>();
            if (this.mRegisterOriList.containsKey(keys[0] + VivoRemoteClipConstans.UNIX_SEPARATOR + keys[1])) {
                this.mReportDisturb.addAllDisturb(CommonInfo.stringArrayToStr(keys), value);
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateMaxMagIntensity exception " + e);
        }
    }

    private void dealWithFoldAngleData(SensorEvent event) {
        int curAngle = (int) event.values[0];
        boolean angleChange = true;
        if (curAngle < 20 && this.mLastAngle < 20) {
            angleChange = false;
        }
        if (curAngle >= 20 && this.mLastAngle >= 20 && curAngle < 160 && this.mLastAngle < 160) {
            angleChange = false;
        }
        if (curAngle >= 160 && this.mLastAngle >= 160) {
            angleChange = false;
        }
        this.mLastAngle = curAngle;
        if (angleChange) {
            handleMagDisturbHappen(4);
        }
    }

    private void dealWithKeyData(SensorEvent event) {
        this.mLastKeyState = (int) event.values[0];
        handleMagDisturbHappen(10);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMagDisturbHappen(int reason) {
        DisturbInfo ori = new DisturbInfo();
        Objects.requireNonNull(ori);
        DisturbInfo.UseMapStatusInfo status = ori.new UseMapStatusInfo();
        status.changeTime = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
        status.reason = reason;
        setMapStatusInfo(status);
        if (reason != 5) {
            this.mReportDisturb.addAllDisturbValue(status.toString());
            return;
        }
        this.mHandler.removeMessages(9);
        Message msg = this.mHandler.obtainMessage(9);
        msg.obj = status;
        this.mHandler.sendMessageDelayed(msg, 12000L);
    }

    private void setMapStatusInfo(DisturbInfo.UseMapStatusInfo status) {
        status.magIntensity = this.mLastMagIntensity;
        status.accuracy = this.mMagAccuracy;
        status.navigation = this.mListenBlueTooth.hasCarKitDevice() ? 0 : this.mLastNavigation;
        status.foldingForm = FoldingForm.getInstance(this.mContext).getFoldingForm();
        status.hasHolster = Holster.hasHolster();
        status.fold = CommonInfo.getDeviceState();
        status.holsterHall = CommonInfo.getHolsterHallState();
        status.speed = this.mGpsSpeedAverage;
        status.angle = this.mLastAngle;
        status.key = this.mLastKeyState;
        status.charge = this.mLastChargeState;
        status.temprature = RegisterSensor.getGyroTemperature();
        status.formChange = FoldingForm.getInstance(this.mContext).getFoldingFormStatusChange();
        status.cameraForm = CameraDoubleScreen.getInstance(this.mContext).getCameraScreenForm();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleCameraFormChange(DisturbInfo.UseMapStatusInfo status) {
        RegisterSensor.getInstance(this.mContext);
        status.gravity = RegisterSensor.getGravityData();
        this.mReportDisturb.addAllDisturbValue(status.toString());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleMapActiveInfo(int type, int enable) {
        if (enable == 0) {
            this.mRegisterOriList.removeDisactive(type, 1);
        }
    }
}
