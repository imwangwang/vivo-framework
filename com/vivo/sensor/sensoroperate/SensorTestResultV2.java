package com.vivo.sensor.sensoroperate;

/* loaded from: classes.dex */
public class SensorTestResultV2 {
    private static final String TAG = "SensorTestResultV2";
    public float[] mData = new float[32];
    public int mSuccess = -1;
    public String mInfo = "Not finish yet.";

    public int getTestResult(float[] Result) {
        if (Result.length != this.mData.length) {
            return 0;
        }
        for (int i = 0; i < Result.length; i++) {
            Result[i] = this.mData[i];
        }
        int i2 = this.mSuccess;
        return i2;
    }

    public String getInfo() {
        return this.mInfo;
    }
}
