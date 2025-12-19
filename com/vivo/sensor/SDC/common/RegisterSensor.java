package com.vivo.sensor.SDC.common;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.fold.combination.CameraDoubleScreen;
import com.vivo.sensor.SDC.fold.combination.FoldingForm;
import com.vivo.sensor.SDC.fold.single.FoldStatus;
import com.vivo.sensor.SDC.mag.SceneDisturb;
import com.vivo.sensor.SDC.mems.drop.DropDepth;
import com.vivo.sensor.SDC.proximity.call.Gesture;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class RegisterSensor {
    private static final int ACC = 3;
    private static final int ANGLE = 6;
    private static final int DROPDEPTH = 2;
    private static final int GRAVITY = 8;
    private static final int LIGHT = 0;
    private static final int MAG = 5;
    private static final int PROX = 1;
    public static final int QTI_SENSOR_TYPE_HALL_EFFECT = 33171002;
    private static final int SILENTKEY = 7;
    private static final int SMART = 4;
    private static final String TAG = "RegisterSensor";
    private static final int TEMPERATURE = 9;
    public static final int TYPE_FOLDANGLE = 66582;
    public static final int TYPE_SENSOR_TEMPERATURE = 66565;
    private static final int WINDOW_ORIENTATION = 10;
    private Context mContext;
    private SensorManager mSensorManager;
    private static int PROXIMITY_NEAR = 0;
    private static int PROXIMITY_FAR = 1;
    private static String mGravityDataXYZ = "-1_-1_-1";
    private static String mGyroTemperature = "0";
    private static RegisterSensor sInstance = null;
    private Sensor[] mBaseSensor = {null, null, null, null, null, null, null, null, null, null, null};
    private RegisterSensorListener[] mSensorListener = {null, null, null, null, null, null, null, null, null, null, null};
    private boolean[] mSensorRegistered = {false, false, false, false, false, false, false, false, false, false, false};
    private int[] mSensorRegisterCount = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private boolean mMagDisturbRegistered = false;
    private int mLightLux = -1;
    private int mCctLux = -1;
    private int mProximityStatus = -1;
    private HashMap<String, ArrayList<Float>> mGravityData = new HashMap<>();
    private SensorHandler mHandler = new SensorHandler(SDCImpl.getThread().getLooper());

    public static RegisterSensor getInstance(Context context) {
        if (sInstance == null) {
            synchronized (RegisterSensor.class) {
                if (sInstance == null) {
                    sInstance = new RegisterSensor(context);
                }
            }
        }
        return sInstance;
    }

    private RegisterSensor(Context context) {
        this.mContext = context;
        this.mSensorManager = (SensorManager) context.getSystemService("sensor");
    }

    private class SensorHandler extends Handler {
        public SensorHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int i = msg.what;
        }
    }

    public List<Sensor> getSensorList() {
        if (this.mSensorManager == null) {
            return null;
        }
        List<Sensor> fullList = this.mSensorManager.getSensorList(-1);
        return fullList;
    }

    public void registerLight() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[0] = iArr[0] + 1;
        if (!this.mSensorRegistered[0]) {
            this.mSensorRegistered[0] = true;
            if (this.mSensorListener[0] == null) {
                this.mSensorListener[0] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[0] == null) {
                this.mBaseSensor[0] = this.mSensorManager.getDefaultSensor(5);
            }
            if (this.mBaseSensor[0] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[0], this.mBaseSensor[0], 3, this.mHandler);
            }
        }
    }

    public void unregisterLight() {
        if (this.mSensorRegisterCount[0] > 0) {
            this.mSensorRegisterCount[0] = r0[0] - 1;
        }
        if (this.mSensorRegistered[0] && this.mSensorRegisterCount[0] == 0) {
            this.mSensorRegistered[0] = false;
            if (this.mSensorListener[0] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[0]);
            }
            this.mLightLux = -1;
        }
    }

    public void registerDepth() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[2] = iArr[2] + 1;
        if (!this.mSensorRegistered[2]) {
            this.mSensorRegistered[2] = true;
            if (this.mSensorListener[2] == null) {
                this.mSensorListener[2] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[2] == null) {
                this.mBaseSensor[2] = this.mSensorManager.getDefaultSensor(CommonInfo.getSensorType("TYPE_DROP_DEPTH"));
            }
            if (this.mBaseSensor[2] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[2], this.mBaseSensor[2], 1, this.mHandler);
                DropDepth.getInstance(this.mContext).setDropDepthStartTime();
            }
        }
    }

    public void unregisterDepth() {
        if (this.mSensorRegisterCount[2] > 0) {
            this.mSensorRegisterCount[2] = r0[2] - 1;
        }
        if (this.mSensorRegistered[2] && this.mSensorRegisterCount[2] == 0) {
            this.mSensorRegistered[2] = false;
            if (this.mSensorListener[2] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[2]);
            }
        }
    }

    public void registerProx() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[1] = iArr[1] + 1;
        if (!this.mSensorRegistered[1]) {
            this.mSensorRegistered[1] = true;
            if (this.mSensorListener[1] == null) {
                this.mSensorListener[1] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[1] == null) {
                this.mBaseSensor[1] = this.mSensorManager.getDefaultSensor(8);
            }
            if (this.mBaseSensor[1] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[1], this.mBaseSensor[1], 1, this.mHandler);
            }
            this.mProximityStatus = -1;
        }
    }

    public void unregisterProx() {
        if (this.mSensorRegisterCount[1] > 0) {
            int[] iArr = this.mSensorRegisterCount;
            iArr[1] = iArr[1] - 1;
        }
        if (this.mSensorRegistered[1] && this.mSensorRegisterCount[1] == 0) {
            this.mSensorRegistered[1] = false;
            if (this.mSensorListener[1] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[1]);
            }
        }
    }

    public void registerAcc() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[3] = iArr[3] + 1;
        if (!this.mSensorRegistered[3]) {
            this.mSensorRegistered[3] = true;
            if (this.mSensorListener[3] == null) {
                this.mSensorListener[3] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[3] == null) {
                this.mBaseSensor[3] = this.mSensorManager.getDefaultSensor(1);
            }
            if (this.mBaseSensor[3] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[3], this.mBaseSensor[3], 3, this.mHandler);
            }
        }
    }

    public void unregisterAcc() {
        if (this.mSensorRegisterCount[3] > 0) {
            this.mSensorRegisterCount[3] = r0[3] - 1;
        }
        if (this.mSensorRegistered[3] && this.mSensorRegisterCount[3] == 0) {
            this.mSensorRegistered[3] = false;
            if (this.mSensorListener[3] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[3]);
            }
        }
    }

    public void registerSmartProx() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[4] = iArr[4] + 1;
        if (!this.mSensorRegistered[4]) {
            this.mSensorRegistered[4] = true;
            if (this.mSensorListener[4] == null) {
                this.mSensorListener[4] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[4] == null) {
                this.mBaseSensor[4] = this.mSensorManager.getDefaultSensor(CommonInfo.getSensorType("TYPE_SMARTPROX"), true);
            }
            if (this.mBaseSensor[4] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[4], this.mBaseSensor[4], 3, this.mHandler);
            }
        }
    }

    public void unregisterSmartProx() {
        if (this.mSensorRegisterCount[4] > 0) {
            this.mSensorRegisterCount[4] = r0[4] - 1;
        }
        if (this.mSensorRegistered[4] && this.mSensorRegisterCount[4] == 0) {
            this.mSensorRegistered[4] = false;
            if (this.mSensorListener[4] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[4]);
            }
        }
    }

    public void registerMagDisturb() {
        if (this.mMagDisturbRegistered) {
            return;
        }
        this.mMagDisturbRegistered = true;
        registerMag();
        registerFoldAngle();
        registerSilentKey();
        registerTemperature();
    }

    public void unregisterMagDisturb() {
        if (this.mMagDisturbRegistered) {
            this.mMagDisturbRegistered = false;
            unregisterMag();
            unregisterFoldAngle(false);
            unregisterSilentKey();
            unregisterTemperature();
        }
    }

    public void registerMag() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[5] = iArr[5] + 1;
        if (!this.mSensorRegistered[5]) {
            this.mSensorRegistered[5] = true;
            if (this.mSensorListener[5] == null) {
                this.mSensorListener[5] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[5] == null) {
                this.mBaseSensor[5] = this.mSensorManager.getDefaultSensor(2);
            }
            if (this.mBaseSensor[5] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[5], this.mBaseSensor[5], 3, this.mHandler);
            }
        }
    }

    public void unregisterMag() {
        if (this.mSensorRegisterCount[5] > 0) {
            this.mSensorRegisterCount[5] = r0[5] - 1;
        }
        if (this.mSensorRegistered[5] && this.mSensorRegisterCount[5] == 0) {
            this.mSensorRegistered[5] = false;
            if (this.mSensorListener[5] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[5]);
            }
        }
    }

    public void registerFoldAngle() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[6] = iArr[6] + 1;
        if (!this.mSensorRegistered[6]) {
            this.mSensorRegistered[6] = true;
            if (this.mSensorListener[6] == null) {
                this.mSensorListener[6] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[6] == null) {
                this.mBaseSensor[6] = this.mSensorManager.getDefaultSensor(TYPE_FOLDANGLE);
            }
            if (this.mBaseSensor[6] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[6], this.mBaseSensor[6], 3, this.mHandler);
            }
        }
    }

    public void unregisterFoldAngle(boolean force) {
        if (this.mSensorRegisterCount[6] > 0) {
            int[] iArr = this.mSensorRegisterCount;
            iArr[6] = iArr[6] - 1;
        }
        if (this.mSensorRegistered[6]) {
            if (!CommonInfo.isScreenOn() || this.mSensorRegisterCount[6] == 0 || (force && this.mSensorRegisterCount[6] == 1)) {
                this.mSensorRegistered[6] = false;
                this.mSensorRegisterCount[6] = 0;
                if (this.mSensorListener[6] != null) {
                    this.mSensorManager.unregisterListener(this.mSensorListener[6]);
                }
                CommonInfo.setFoldAngle(-1);
                FoldStatus.getInstance(this.mContext).resetFoldAngle();
            }
        }
    }

    public void registerSilentKey() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[7] = iArr[7] + 1;
        if (!this.mSensorRegistered[7]) {
            this.mSensorRegistered[7] = true;
            if (this.mSensorListener[7] == null) {
                this.mSensorListener[7] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[7] == null) {
                this.mBaseSensor[7] = this.mSensorManager.getDefaultSensor(QTI_SENSOR_TYPE_HALL_EFFECT, true);
            }
            if (this.mBaseSensor[7] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[7], this.mBaseSensor[7], 3, this.mHandler);
            }
        }
    }

    public void unregisterSilentKey() {
        if (this.mSensorRegisterCount[7] > 0) {
            this.mSensorRegisterCount[7] = r0[7] - 1;
        }
        if (this.mSensorRegistered[7] && this.mSensorRegisterCount[7] == 0) {
            this.mSensorRegistered[7] = false;
            if (this.mSensorListener[7] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[7]);
            }
        }
    }

    public void registerGravity() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[8] = iArr[8] + 1;
        if (!this.mSensorRegistered[8]) {
            this.mSensorRegistered[8] = true;
            this.mGravityData.clear();
            if (this.mSensorListener[8] == null) {
                this.mSensorListener[8] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[8] == null) {
                this.mBaseSensor[8] = this.mSensorManager.getDefaultSensor(9);
            }
            if (this.mBaseSensor[8] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[8], this.mBaseSensor[8], 3, this.mHandler);
            }
        }
    }

    public void unregisterGravity() {
        if (this.mSensorRegisterCount[8] > 0) {
            this.mSensorRegisterCount[8] = r0[8] - 1;
        }
        if (this.mSensorRegistered[8] && this.mSensorRegisterCount[8] == 0) {
            this.mSensorRegistered[8] = false;
            if (this.mSensorListener[8] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[8]);
            }
            this.mGravityData.clear();
        }
    }

    public void registerTemperature() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[9] = iArr[9] + 1;
        if (!this.mSensorRegistered[9]) {
            this.mSensorRegistered[9] = true;
            if (this.mSensorListener[9] == null) {
                this.mSensorListener[9] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[9] == null) {
                this.mBaseSensor[9] = this.mSensorManager.getDefaultSensor(TYPE_SENSOR_TEMPERATURE);
            }
            if (this.mBaseSensor[9] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[9], this.mBaseSensor[9], 3, this.mHandler);
            }
        }
    }

    public void unregisterTemperature() {
        if (this.mSensorRegisterCount[9] > 0) {
            this.mSensorRegisterCount[9] = r0[9] - 1;
        }
        if (this.mSensorRegistered[9] && this.mSensorRegisterCount[9] == 0) {
            this.mSensorRegistered[9] = false;
            if (this.mSensorListener[9] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[9]);
            }
        }
    }

    public void registerWindowOrientation() {
        int[] iArr = this.mSensorRegisterCount;
        iArr[10] = iArr[10] + 1;
        if (!this.mSensorRegistered[10]) {
            this.mSensorRegistered[10] = true;
            if (this.mSensorListener[10] == null) {
                this.mSensorListener[10] = new RegisterSensorListener();
            }
            if (this.mBaseSensor[10] == null) {
                this.mBaseSensor[10] = this.mSensorManager.getDefaultSensor(66537);
            }
            if (this.mBaseSensor[10] != null) {
                this.mSensorManager.registerListener(this.mSensorListener[10], this.mBaseSensor[10], 3, this.mHandler);
            }
        }
    }

    public void unregisterWindowOrientation() {
        if (this.mSensorRegisterCount[10] > 0) {
            this.mSensorRegisterCount[10] = r0[10] - 1;
        }
        if (this.mSensorRegistered[10] && this.mSensorRegisterCount[10] == 0) {
            this.mSensorRegistered[10] = false;
            if (this.mSensorListener[10] != null) {
                this.mSensorManager.unregisterListener(this.mSensorListener[10]);
            }
        }
    }

    private class RegisterSensorListener implements SensorEventListener {
        private RegisterSensorListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 1:
                    Gesture.getInstance(RegisterSensor.this.mContext).notifySensorDataChanged(event);
                    CommonInfo.setAccData(event.values[0], event.values[1], event.values[2]);
                    break;
                case 2:
                    SceneDisturb.getInstance(RegisterSensor.this.mContext).notifySensorDataChanged(event);
                    break;
                case 5:
                    RegisterSensor.this.handleLuxData(event);
                    RegisterSensor.this.mLightLux = (int) event.values[0];
                    break;
                case 8:
                    RegisterSensor.this.handleProxData(event);
                    break;
                case 9:
                    RegisterSensor.this.handleGravityData(event);
                    break;
                case 66537:
                    CommonInfo.setWindowOri((int) event.values[0]);
                    break;
                case 66554:
                    Gesture.getInstance(RegisterSensor.this.mContext).notifySensorDataChanged(event);
                    break;
                case 66561:
                    DropDepth.getInstance(RegisterSensor.this.mContext).notifyDropDepthChanged(event.values);
                    break;
                case RegisterSensor.TYPE_SENSOR_TEMPERATURE /* 66565 */:
                    RegisterSensor.this.handleTemperatureData(event);
                    break;
                case RegisterSensor.TYPE_FOLDANGLE /* 66582 */:
                    CommonInfo.setFoldAngle((int) event.values[0]);
                    FoldingForm.getInstance(RegisterSensor.this.mContext).updateFoldingForm();
                    CameraDoubleScreen.getInstance(RegisterSensor.this.mContext).updateCameraForm();
                    FoldStatus.getInstance(RegisterSensor.this.mContext).notifyFoldAngleChanged((int) event.values[0]);
                    SceneDisturb.getInstance(RegisterSensor.this.mContext).notifySensorDataChanged(event);
                    DropDepth.getInstance(RegisterSensor.this.mContext).notifyAngleChanged((int) event.values[0]);
                    break;
                case RegisterSensor.QTI_SENSOR_TYPE_HALL_EFFECT /* 33171002 */:
                    SceneDisturb.getInstance(RegisterSensor.this.mContext).notifySensorDataChanged(event);
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
            switch (sensor.getType()) {
                case 2:
                    SceneDisturb.getInstance(RegisterSensor.this.mContext).notifyMagAccuracy(accuracy);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleLuxData(SensorEvent event) {
        this.mLightLux = (int) event.values[0];
        this.mCctLux = event.values.length > 7 ? (int) event.values[7] : -1;
    }

    public int getLightLux() {
        return this.mLightLux;
    }

    public int getCctLux() {
        return this.mCctLux;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleProxData(SensorEvent event) {
        boolean near = false;
        float distance = event.values[0];
        if (distance >= 0.0f && distance < 5.0f) {
            near = true;
        }
        this.mProximityStatus = near ? PROXIMITY_NEAR : PROXIMITY_FAR;
    }

    public boolean isProximityNear() {
        return this.mProximityStatus == PROXIMITY_NEAR;
    }

    public boolean isProximityFar() {
        return this.mProximityStatus == PROXIMITY_FAR;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleGravityData(SensorEvent event) {
        if (this.mGravityData.size() < 5) {
            ArrayList<Float> array = new ArrayList<>();
            for (int index = 0; index < 3; index++) {
                array.add(index, Float.valueOf(event.values[index]));
            }
            this.mGravityData.put(String.valueOf(this.mGravityData.size()), array);
            if (this.mGravityData.size() == 5) {
                getGravityAverage();
                unregisterGravity();
            }
        }
    }

    private void getGravityAverage() {
        float[] data = {0.0f, 0.0f, 0.0f};
        int size = this.mGravityData.size();
        for (Map.Entry<String, ArrayList<Float>> entry : this.mGravityData.entrySet()) {
            ArrayList<Float> array = entry.getValue();
            for (int index = 0; index < data.length; index++) {
                data[index] = data[index] + (array.get(index).floatValue() / size);
            }
        }
        DecimalFormat df = new DecimalFormat("##0.00000");
        String x = df.format(data[0]);
        String y = df.format(data[1]);
        String z = df.format(data[2]);
        mGravityDataXYZ = x + "_" + y + "_" + z;
    }

    public static String getGravityData() {
        return mGravityDataXYZ;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTemperatureData(SensorEvent event) {
        DecimalFormat df = new DecimalFormat("##0.00");
        mGyroTemperature = df.format(event.values[0]);
    }

    public static String getGyroTemperature() {
        return mGyroTemperature;
    }

    public boolean isFoldAngleRegistered() {
        return this.mSensorRegistered[6];
    }
}
