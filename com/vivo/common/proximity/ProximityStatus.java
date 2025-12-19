package com.vivo.common.proximity;

import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;

/* loaded from: classes.dex */
public class ProximityStatus {
    private static final int PROXIMITY_DUAL = 2;
    private static final int PROXIMITY_SINGLE = 1;
    private static final int PROX_B_GET_TEMP_PARA = 829;
    private static final int PROX_B_RAWDATA_TEST = 818;
    private static final int PS_GET_TEMP_PARA = 47;
    private static final int PS_RAWDATA_TEST = 33;
    private static final String TAG = "ProximityStatus";
    private VivoSensorTest mVivoSensorTest;
    private SensorTestResult result = new SensorTestResult();
    private boolean isUseDualProximity = false;
    private float[] TestVal = new float[3];
    private float[] DefBase = new float[3];
    private float[] MinBase = new float[3];
    private float[] MaxBase = new float[3];
    private float[] data = new float[6];
    private float[] range = new float[6];
    private int[] args = new int[1];

    public static class ProximityData {
        public float mDataX;
        public float mDataY;
        public float mDataZ;
    }

    public static class ProximityRange {
        public float mDefault;
        public float mMax;
        public float mMin;
    }

    public ProximityStatus() {
        this.mVivoSensorTest = null;
        this.mVivoSensorTest = VivoSensorTest.getInstance();
        this.args[0] = 1;
    }

    private boolean isUseDualProximitySensor() {
        return this.isUseDualProximity;
    }

    public int getProximityCounts() {
        return this.isUseDualProximity ? 2 : 1;
    }

    public ProximityData getProximityData(int index) {
        ProximityData mProximityData = new ProximityData();
        if (BrightnessImpl.isUnderProx()) {
            mProximityData.mDataX = 0.0f;
            mProximityData.mDataY = 0.0f;
            mProximityData.mDataZ = 0.0f;
            return mProximityData;
        }
        if (BrightnessImpl.isDoubleScreen()) {
            this.mVivoSensorTest.vivoSensorTest(PROX_B_RAWDATA_TEST, this.result, this.args, 0);
        } else {
            this.mVivoSensorTest.vivoSensorTest(33, this.result, this.args, 0);
        }
        this.result.getAllTestResult(this.TestVal, this.DefBase, this.MinBase, this.MaxBase);
        switch (index) {
            case 2:
                mProximityData.mDataX = this.DefBase[0];
                mProximityData.mDataY = this.DefBase[1];
                mProximityData.mDataZ = this.DefBase[2];
                return mProximityData;
            default:
                mProximityData.mDataX = this.TestVal[0];
                mProximityData.mDataY = this.TestVal[1];
                mProximityData.mDataZ = this.DefBase[0];
                return mProximityData;
        }
    }

    public ProximityRange getProximityRange(int index) {
        ProximityRange mProximityRange = new ProximityRange();
        if (BrightnessImpl.isDoubleScreen()) {
            this.mVivoSensorTest.vivoSensorTest(PROX_B_GET_TEMP_PARA, this.result, this.args, 0);
        } else {
            this.mVivoSensorTest.vivoSensorTest(47, this.result, this.args, 0);
        }
        this.result.getAllTestResult(this.TestVal, this.DefBase, this.MinBase, this.MaxBase);
        switch (index) {
            case 2:
                mProximityRange.mMin = this.MinBase[1];
                mProximityRange.mMax = this.MaxBase[1];
                mProximityRange.mDefault = this.DefBase[1];
                return mProximityRange;
            default:
                mProximityRange.mMin = this.MinBase[0];
                mProximityRange.mMax = this.MaxBase[0];
                mProximityRange.mDefault = this.MaxBase[1];
                return mProximityRange;
        }
    }
}
