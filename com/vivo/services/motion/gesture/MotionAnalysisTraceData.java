package com.vivo.services.motion.gesture;

/* loaded from: classes.dex */
public class MotionAnalysisTraceData {
    public long curAccTimeStamp;
    public long lasAccTimeStamp;
    public int mTraceCount;
    public float[] curSpeed = new float[3];
    public float[] lasSpeed = new float[3];
    public float[] curAcc = new float[3];
    public float[] lasAcc = new float[3];
    public final int mBufferCount = 600;
    public float[] mTraceX = new float[600];
    public float[] mTraceY = new float[600];
    public float[] mTraceZ = new float[600];
    public float[] mRotationMatrix = new float[16];
    public float[] yTraceX = new float[600];
    public float[] yTraceY = new float[600];
    public float[] zTraceX = new float[600];
    public float[] zTraceY = new float[600];

    public MotionAnalysisTraceData() {
        clearTrace();
    }

    public void clearTrace() {
        for (int i = 0; i < 3; i++) {
            this.curSpeed[i] = 0.0f;
            this.lasSpeed[i] = 0.0f;
            this.curAcc[i] = 0.0f;
            this.lasAcc[i] = 0.0f;
        }
        for (int i2 = 0; i2 < 600; i2++) {
            this.mTraceX[i2] = 0.0f;
            this.mTraceY[i2] = 0.0f;
            this.yTraceX[i2] = 0.0f;
            this.yTraceY[i2] = 0.0f;
        }
        this.curAccTimeStamp = 0L;
        this.lasAccTimeStamp = 0L;
        this.mTraceX[0] = 0.0f;
        this.mTraceY[0] = 0.0f;
        this.mTraceZ[0] = 0.0f;
        this.mTraceCount = 1;
    }
}
