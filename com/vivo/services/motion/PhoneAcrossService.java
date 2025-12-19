package com.vivo.services.motion;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.common.utils.VLog;
import java.lang.reflect.Array;

/* loaded from: classes.dex */
public final class PhoneAcrossService implements IMotionRecognitionService {
    private static final int MSG_PHONE_AWAY_DET_TRIGER = 3;
    private static final int MSG_PHONE_CLOSE_DET_TRIGER = 2;
    private static final int MSG_PICK_UP_DET_TRIGER = 1;
    private static final String TAG = "PhoneAcrossService";
    private static PhoneAcrossService singlePhoneAcrossService = new PhoneAcrossService();
    private SensorManager mSensorManager;
    private boolean aFilterFlag = true;
    private boolean gFilterFlag = true;
    private boolean isPhoneAcrossServiceWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private float[] gravityValues = new float[3];
    private final float alpha1 = 0.99f;
    private float[] gyroscopeValues = new float[3];
    private final float alpha2 = 0.0f;
    private boolean aPickUpFlag = false;
    private boolean aPickUpStaticFlag = false;
    private boolean gPickUpFlag = false;
    private boolean pickUpTriger = true;
    private Context mContext = null;
    private MotionSensorEventListener accelerometerListener = new MotionSensorEventListener();
    private MotionSensorEventListener linearAccelerationListener = new MotionSensorEventListener();
    private MotionSensorEventListener gyroscopeListener = new MotionSensorEventListener();
    private MoveAnalyzer mMoveAnalyzer = new MoveAnalyzer();
    private DataAnalysis mDataAnalysis = new DataAnalysis();

    private class MotionSensorEventListener implements SensorEventListener {
        private int pick_up_cnt;

        private MotionSensorEventListener() {
            this.pick_up_cnt = 0;
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 1:
                    if (PhoneAcrossService.this.aPickUpFlag && PhoneAcrossService.this.gPickUpFlag && PhoneAcrossService.this.pickUpTriger) {
                        if (PhoneAcrossService.this.mServiceHandler != null) {
                            PhoneAcrossService.this.mServiceHandler.sendEmptyMessage(1);
                        }
                        PhoneAcrossService.this.pickUpTriger = false;
                    }
                    if (PhoneAcrossService.this.aFilterFlag) {
                        PhoneAcrossService.this.gravityValues[0] = event.values[0];
                        PhoneAcrossService.this.gravityValues[1] = event.values[1];
                        PhoneAcrossService.this.gravityValues[2] = event.values[2];
                        PhoneAcrossService.this.aFilterFlag = false;
                    }
                    PhoneAcrossService.this.gravityValues[0] = (PhoneAcrossService.this.gravityValues[0] * 0.99f) + (event.values[0] * 0.00999999f);
                    PhoneAcrossService.this.gravityValues[1] = (PhoneAcrossService.this.gravityValues[1] * 0.99f) + (event.values[1] * 0.00999999f);
                    PhoneAcrossService.this.gravityValues[2] = (PhoneAcrossService.this.gravityValues[2] * 0.99f) + (event.values[2] * 0.00999999f);
                    if (!PhoneAcrossService.this.aPickUpFlag || !PhoneAcrossService.this.aPickUpStaticFlag) {
                        PhoneAcrossService.this.mMoveAnalyzer.judge(PhoneAcrossService.this.gravityValues[0], PhoneAcrossService.this.gravityValues[1], PhoneAcrossService.this.gravityValues[2]);
                        break;
                    }
                    break;
                case 4:
                    if (!PhoneAcrossService.this.gPickUpFlag) {
                        if (Math.abs(event.values[0]) > 1.0f && Math.abs(event.values[2]) > 1.5d) {
                            this.pick_up_cnt++;
                        } else {
                            this.pick_up_cnt = 0;
                        }
                        if (this.pick_up_cnt >= 5) {
                            VLog.d(PhoneAcrossService.TAG, " gPickUpFlag: true");
                            this.pick_up_cnt = 0;
                            PhoneAcrossService.this.gPickUpFlag = true;
                        }
                    }
                    if (PhoneAcrossService.this.gFilterFlag) {
                        PhoneAcrossService.this.gyroscopeValues[0] = event.values[0];
                        PhoneAcrossService.this.gyroscopeValues[1] = event.values[1];
                        PhoneAcrossService.this.gyroscopeValues[2] = event.values[2];
                        PhoneAcrossService.this.gFilterFlag = false;
                    }
                    PhoneAcrossService.this.gyroscopeValues[0] = (PhoneAcrossService.this.gyroscopeValues[0] * 0.0f) + (event.values[0] * 1.0f);
                    PhoneAcrossService.this.gyroscopeValues[1] = (PhoneAcrossService.this.gyroscopeValues[1] * 0.0f) + (event.values[1] * 1.0f);
                    PhoneAcrossService.this.gyroscopeValues[2] = (PhoneAcrossService.this.gyroscopeValues[2] * 0.0f) + (event.values[2] * 1.0f);
                    event.values[0] = PhoneAcrossService.this.gyroscopeValues[0];
                    event.values[1] = PhoneAcrossService.this.gyroscopeValues[1];
                    event.values[2] = PhoneAcrossService.this.gyroscopeValues[2];
                    if (PhoneAcrossService.this.mDataAnalysis.linearAccelerationState == 1) {
                        PhoneAcrossService.this.mDataAnalysis.gyroscopeAnalysis(event);
                        break;
                    }
                    break;
                case 10:
                    PhoneAcrossService.this.mDataAnalysis.linearAccelerationAnalysis(event);
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class motionPara {
        float curVal;
        float maxVal;
        float minVal;
        float oldVal;
        float temVal;

        private motionPara() {
            this.curVal = 0.0f;
            this.oldVal = 0.0f;
            this.temVal = 0.0f;
            this.maxVal = 0.0f;
            this.minVal = 0.0f;
        }
    }

    private class MoveAnalyzer {
        private static final int INTERVAL_NUM = 10;
        private static final int SAMPLE_NUM = 3;
        private int countNum;
        private boolean dataFlag = true;
        private float[] dataSum = new float[3];
        private float[] dataAve = new float[3];
        private float[] dataLasAve = new float[3];
        private float[][] dataBuf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 3);

        public MoveAnalyzer() {
        }

        public void reset() {
            this.countNum = 0;
            this.dataFlag = true;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judge(float x, float y, float z) {
            for (int i = 2; i > 0; i--) {
                this.dataBuf[0][i] = this.dataBuf[0][i - 1];
                this.dataBuf[1][i] = this.dataBuf[1][i - 1];
                this.dataBuf[2][i] = this.dataBuf[2][i - 1];
            }
            this.dataBuf[0][0] = x;
            this.dataBuf[1][0] = y;
            this.dataBuf[2][0] = z;
            this.dataSum[0] = 0.0f;
            this.dataSum[1] = 0.0f;
            this.dataSum[2] = 0.0f;
            if (this.dataFlag) {
                for (int i2 = 0; i2 < 3; i2++) {
                    this.dataBuf[0][i2] = x;
                    this.dataBuf[1][i2] = y;
                    this.dataBuf[2][i2] = z;
                }
                this.dataLasAve[0] = x;
                this.dataLasAve[1] = y;
                this.dataLasAve[2] = z;
                this.dataFlag = false;
            }
            for (int i3 = 0; i3 < 3; i3++) {
                this.dataSum[0] = this.dataSum[0] + this.dataBuf[0][i3];
                this.dataSum[1] = this.dataSum[1] + this.dataBuf[1][i3];
                this.dataSum[2] = this.dataSum[2] + this.dataBuf[2][i3];
            }
            this.dataAve[0] = this.dataSum[0] / 3.0f;
            this.dataAve[1] = this.dataSum[1] / 3.0f;
            this.dataAve[2] = this.dataSum[2] / 3.0f;
            VLog.d(PhoneAcrossService.TAG, " Math.abs(dataAve[0] - dataLasAve[0]): " + Math.abs(this.dataAve[0] - this.dataLasAve[0]) + " Math.abs(dataAve[1] - dataLasAve[1]): " + Math.abs(this.dataAve[1] - this.dataLasAve[1]) + " Math.abs(dataAve[2] - dataLasAve[2]): " + Math.abs(this.dataAve[2] - this.dataLasAve[2]));
            if (Math.abs(this.dataAve[2] - this.dataLasAve[2]) > 0.25d && ((Math.abs(this.dataAve[0] - this.dataLasAve[0]) > 0.3d || Math.abs(this.dataAve[1] - this.dataLasAve[1]) > 0.3d) && !PhoneAcrossService.this.aPickUpFlag)) {
                reset();
                if (!PhoneAcrossService.this.aPickUpFlag) {
                    VLog.d(PhoneAcrossService.TAG, " aPickUpFlag: true");
                    PhoneAcrossService.this.aPickUpFlag = true;
                }
                this.countNum = 0;
                this.dataLasAve[0] = this.dataAve[0];
                this.dataLasAve[1] = this.dataAve[1];
                this.dataLasAve[2] = this.dataAve[2];
                PhoneAcrossService.this.mDataAnalysis.linearAccelerationState = 1;
                VLog.d(PhoneAcrossService.TAG, "+++++0+++++to+++++State:" + PhoneAcrossService.this.mDataAnalysis.linearAccelerationState);
            } else if (Math.abs(this.dataAve[0] - this.dataLasAve[0]) < 0.15d && Math.abs(this.dataAve[1] - this.dataLasAve[1]) < 0.15d && Math.abs(this.dataAve[2] - this.dataLasAve[2]) < 0.15d) {
                if (!PhoneAcrossService.this.aPickUpStaticFlag) {
                    VLog.d(PhoneAcrossService.TAG, " aPickUpStaticFlag: true");
                    PhoneAcrossService.this.aPickUpStaticFlag = true;
                }
                PhoneAcrossService.this.mDataAnalysis.linearAccelerationState = 0;
                VLog.d(PhoneAcrossService.TAG, "+++++1+++++to+++++State:" + PhoneAcrossService.this.mDataAnalysis.linearAccelerationState);
            }
            if (this.countNum > 10) {
                this.countNum = 0;
                this.dataLasAve[0] = this.dataAve[0];
                this.dataLasAve[1] = this.dataAve[1];
                this.dataLasAve[2] = this.dataAve[2];
                return;
            }
            this.countNum++;
        }
    }

    private class DataAnalysis {
        private static final int GYRO_NUM1 = 15;
        private static final int GYRO_NUM2 = 6;
        private static final int LACC_MOVE_NUM = 5;
        private static final int LACC_STATIC_NUM = 5;
        private static final int MOTION_DET_GYRO_SAMPLE_TOTAL = 100;
        private static final int MOTION_DET_LACC_SAMPLE_TOTAL = 100;
        private double GYRO_THRESHOLD1;
        private double GYRO_THRESHOLD2;
        private int awayErrorNum1;
        private int awayErrorNum2;
        private int closeErrorNum1;
        private int closeErrorNum2;
        public float[][] gyro_count_gather_buf;
        private int gyroscopeAwayDataNum1;
        private int gyroscopeAwayDataNum2;
        private int gyroscopeAwayNumMax1;
        private int gyroscopeAwayNumMax2;
        private int gyroscopeCloseDataNum1;
        private int gyroscopeCloseDataNum2;
        private int gyroscopeCloseNumMax1;
        private int gyroscopeCloseNumMax2;
        private boolean gyroscopeFlag;
        private int gyroscopeState;
        private motionPara gyroscopeX;
        private motionPara gyroscopeY;
        private motionPara gyroscopeZ;
        public float[] lacc_count_gather_buf;
        private motionPara linearAcceleration;
        private int linearAccelerationState;
        Message msg;

        private DataAnalysis() {
            this.GYRO_THRESHOLD1 = 0.0d;
            this.GYRO_THRESHOLD2 = 2.0d;
            this.linearAcceleration = new motionPara();
            this.gyroscopeX = new motionPara();
            this.gyroscopeY = new motionPara();
            this.gyroscopeZ = new motionPara();
            this.lacc_count_gather_buf = new float[100];
            this.gyro_count_gather_buf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 100, 3);
            this.linearAccelerationState = 0;
            this.gyroscopeState = 0;
            this.gyroscopeCloseDataNum1 = 0;
            this.closeErrorNum1 = 0;
            this.gyroscopeAwayDataNum1 = 0;
            this.awayErrorNum1 = 0;
            this.gyroscopeCloseDataNum2 = 0;
            this.closeErrorNum2 = 0;
            this.gyroscopeAwayDataNum2 = 0;
            this.awayErrorNum2 = 0;
            this.gyroscopeCloseNumMax1 = 0;
            this.gyroscopeAwayNumMax1 = 0;
            this.gyroscopeCloseNumMax2 = 0;
            this.gyroscopeAwayNumMax2 = 0;
            this.gyroscopeFlag = true;
        }

        public void linearAccelerationAnalysis(SensorEvent event) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            switch (this.linearAccelerationState) {
                case 0:
                    for (int i = 99; i > 0; i--) {
                        this.lacc_count_gather_buf[i] = this.lacc_count_gather_buf[i - 1];
                    }
                    this.lacc_count_gather_buf[0] = (float) Math.sqrt((x * x) + (y * y) + (z * z));
                    this.linearAcceleration.maxVal = this.lacc_count_gather_buf[0];
                    this.linearAcceleration.minVal = this.lacc_count_gather_buf[0];
                    for (int i2 = 1; i2 < 5; i2++) {
                        if (this.linearAcceleration.maxVal < this.lacc_count_gather_buf[i2]) {
                            this.linearAcceleration.maxVal = this.lacc_count_gather_buf[i2];
                        }
                        if (this.linearAcceleration.minVal > this.lacc_count_gather_buf[i2]) {
                            this.linearAcceleration.minVal = this.lacc_count_gather_buf[i2];
                        }
                    }
                    VLog.d(PhoneAcrossService.TAG, "maxminVal1:" + (this.linearAcceleration.maxVal - this.linearAcceleration.minVal));
                    if (this.linearAcceleration.maxVal - this.linearAcceleration.minVal > 1.3d) {
                        this.linearAccelerationState = 1;
                        VLog.d(PhoneAcrossService.TAG, "+++++0+++++linearAccelerationState:" + this.linearAccelerationState);
                        break;
                    }
                    break;
                case 1:
                    for (int i3 = 99; i3 > 0; i3--) {
                        this.lacc_count_gather_buf[i3] = this.lacc_count_gather_buf[i3 - 1];
                    }
                    this.lacc_count_gather_buf[0] = (float) Math.sqrt((x * x) + (y * y) + (z * z));
                    this.linearAcceleration.maxVal = this.lacc_count_gather_buf[0];
                    this.linearAcceleration.minVal = this.lacc_count_gather_buf[0];
                    for (int i4 = 1; i4 < 5; i4++) {
                        if (this.linearAcceleration.maxVal < this.lacc_count_gather_buf[i4]) {
                            this.linearAcceleration.maxVal = this.lacc_count_gather_buf[i4];
                        }
                        if (this.linearAcceleration.minVal > this.lacc_count_gather_buf[i4]) {
                            this.linearAcceleration.minVal = this.lacc_count_gather_buf[i4];
                        }
                    }
                    VLog.d(PhoneAcrossService.TAG, " linearAcceleration.maxVal: " + this.linearAcceleration.maxVal + " linearAcceleration.minVal: " + this.linearAcceleration.minVal);
                    if (this.linearAcceleration.maxVal < 1.0d && this.linearAcceleration.minVal < 0.5d) {
                        this.linearAccelerationState = 0;
                        VLog.d(PhoneAcrossService.TAG, "+++++1+++++linearAccelerationState:" + this.linearAccelerationState);
                    }
                    if (this.linearAccelerationState == 0) {
                        for (int i5 = 1; i5 < 100; i5++) {
                            if (this.linearAcceleration.maxVal < this.lacc_count_gather_buf[i5]) {
                                this.linearAcceleration.maxVal = this.lacc_count_gather_buf[i5];
                            }
                            if (this.linearAcceleration.minVal > this.lacc_count_gather_buf[i5]) {
                                this.linearAcceleration.minVal = this.lacc_count_gather_buf[i5];
                            }
                        }
                        VLog.d(PhoneAcrossService.TAG, "maxminVal2:" + (this.linearAcceleration.maxVal - this.linearAcceleration.minVal));
                        if (this.linearAcceleration.maxVal - this.linearAcceleration.minVal > 3.0f) {
                            PhoneAcrossService.this.mDataAnalysis.gyroscopeJudge();
                            if (this.gyroscopeState == 1) {
                                this.gyroscopeState = 0;
                                if (PhoneAcrossService.this.mServiceHandler != null) {
                                    PhoneAcrossService.this.mServiceHandler.sendEmptyMessage(2);
                                }
                            } else if (this.gyroscopeState == 2) {
                                this.gyroscopeState = 0;
                                if (PhoneAcrossService.this.mServiceHandler != null) {
                                    PhoneAcrossService.this.mServiceHandler.sendEmptyMessage(3);
                                }
                            }
                        }
                        PhoneAcrossService.this.mDataAnalysis.reset();
                        break;
                    }
                    break;
            }
        }

        public void gyroscopeAnalysis(SensorEvent event) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            VLog.d(PhoneAcrossService.TAG, " gyroscopeX: " + x + " Y: " + y + " Z: " + z);
            for (int i = 99; i > 0; i--) {
                this.gyro_count_gather_buf[i][0] = this.gyro_count_gather_buf[i - 1][0];
                this.gyro_count_gather_buf[i][1] = this.gyro_count_gather_buf[i - 1][1];
                this.gyro_count_gather_buf[i][2] = this.gyro_count_gather_buf[i - 1][2];
            }
            this.gyro_count_gather_buf[0][0] = x;
            this.gyro_count_gather_buf[0][1] = y;
            this.gyro_count_gather_buf[0][2] = z;
            if (this.gyroscopeFlag) {
                this.gyroscopeX.maxVal = x;
                this.gyroscopeY.maxVal = y;
                this.gyroscopeZ.maxVal = z;
                this.gyroscopeX.minVal = x;
                this.gyroscopeY.minVal = y;
                this.gyroscopeZ.minVal = z;
                this.gyroscopeFlag = false;
            }
            if (this.gyroscopeX.maxVal < x) {
                this.gyroscopeX.maxVal = x;
            }
            if (this.gyroscopeY.maxVal < y) {
                this.gyroscopeY.maxVal = y;
            }
            if (this.gyroscopeZ.maxVal < z) {
                this.gyroscopeZ.maxVal = z;
            }
            if (this.gyroscopeX.minVal > x) {
                this.gyroscopeX.minVal = x;
            }
            if (this.gyroscopeY.minVal > y) {
                this.gyroscopeY.minVal = y;
            }
            if (this.gyroscopeZ.minVal > z) {
                this.gyroscopeZ.minVal = z;
            }
            if ((x > this.GYRO_THRESHOLD1 && z > this.GYRO_THRESHOLD1) || (x > this.GYRO_THRESHOLD1 && z < (-this.GYRO_THRESHOLD1))) {
                this.gyroscopeCloseDataNum1++;
                if (this.gyroscopeCloseDataNum1 > this.gyroscopeCloseNumMax1) {
                    this.gyroscopeCloseNumMax1 = this.gyroscopeCloseDataNum1;
                }
            } else {
                this.closeErrorNum1++;
                if (this.closeErrorNum1 > 1) {
                    this.gyroscopeCloseDataNum1 = 0;
                    this.closeErrorNum1 = 0;
                }
            }
            if ((x < (-this.GYRO_THRESHOLD1) && z > this.GYRO_THRESHOLD1) || (x < (-this.GYRO_THRESHOLD1) && z < (-this.GYRO_THRESHOLD1))) {
                this.gyroscopeAwayDataNum1++;
                if (this.gyroscopeAwayDataNum1 > this.gyroscopeAwayNumMax1) {
                    this.gyroscopeAwayNumMax1 = this.gyroscopeAwayDataNum1;
                }
            } else {
                this.awayErrorNum1++;
                if (this.awayErrorNum1 > 1) {
                    this.gyroscopeAwayDataNum1 = 0;
                    this.awayErrorNum1 = 0;
                }
            }
            if ((x > this.GYRO_THRESHOLD2 && z > this.GYRO_THRESHOLD2) || (x > this.GYRO_THRESHOLD2 && z < (-this.GYRO_THRESHOLD2))) {
                this.gyroscopeCloseDataNum2++;
                if (this.gyroscopeCloseDataNum2 > this.gyroscopeCloseNumMax2) {
                    this.gyroscopeCloseNumMax2 = this.gyroscopeCloseDataNum2;
                }
            } else {
                this.closeErrorNum2++;
                if (this.closeErrorNum2 > 1) {
                    this.gyroscopeCloseDataNum2 = 0;
                    this.closeErrorNum2 = 0;
                }
            }
            if ((x < (-this.GYRO_THRESHOLD2) && z > this.GYRO_THRESHOLD2) || (x < (-this.GYRO_THRESHOLD2) && z < (-this.GYRO_THRESHOLD2))) {
                this.gyroscopeAwayDataNum2++;
                if (this.gyroscopeAwayDataNum2 > this.gyroscopeAwayNumMax2) {
                    this.gyroscopeAwayNumMax2 = this.gyroscopeAwayDataNum2;
                }
            } else {
                this.awayErrorNum2++;
                if (this.awayErrorNum2 > 1) {
                    this.gyroscopeAwayDataNum2 = 0;
                    this.awayErrorNum2 = 0;
                }
            }
            VLog.d(PhoneAcrossService.TAG, " gyroscopeCloseDataNum1: " + this.gyroscopeCloseDataNum1 + " gyroscopeAwayDataNum1: " + this.gyroscopeAwayDataNum1 + " gyroscopeCloseDataNum2: " + this.gyroscopeCloseDataNum2 + " gyroscopeAwayDataNum2: " + this.gyroscopeAwayDataNum2);
        }

        public void gyroscopeJudge() {
            if (this.gyroscopeCloseNumMax1 >= 15 && this.gyroscopeCloseNumMax1 > this.gyroscopeAwayNumMax1) {
                this.gyroscopeState = 1;
            } else if (this.gyroscopeAwayNumMax1 >= 15 && this.gyroscopeAwayNumMax1 > this.gyroscopeCloseNumMax1) {
                this.gyroscopeState = 2;
            }
            if (this.gyroscopeCloseNumMax2 >= 6 && this.gyroscopeState == 0 && this.gyroscopeCloseNumMax2 > this.gyroscopeAwayNumMax2) {
                this.gyroscopeState = 1;
            } else if (this.gyroscopeAwayNumMax2 >= 6 && this.gyroscopeState == 0 && this.gyroscopeAwayNumMax2 > this.gyroscopeCloseNumMax2) {
                this.gyroscopeState = 2;
            }
            VLog.d(PhoneAcrossService.TAG, " gyroscopeCloseNumMax1: " + this.gyroscopeCloseNumMax1 + " gyroscopeAwayNumMax1: " + this.gyroscopeAwayNumMax1 + " gyroscopeCloseNumMax2: " + this.gyroscopeCloseNumMax2 + " gyroscopeAwayNumMax2: " + this.gyroscopeAwayNumMax2);
        }

        public void reset() {
            this.linearAccelerationState = 0;
            this.gyroscopeState = 0;
            this.gyroscopeCloseDataNum1 = 0;
            this.closeErrorNum1 = 0;
            this.gyroscopeAwayDataNum1 = 0;
            this.awayErrorNum1 = 0;
            this.gyroscopeCloseDataNum2 = 0;
            this.closeErrorNum2 = 0;
            this.gyroscopeAwayDataNum2 = 0;
            this.awayErrorNum2 = 0;
            this.gyroscopeCloseNumMax1 = 0;
            this.gyroscopeAwayNumMax1 = 0;
            this.gyroscopeCloseNumMax2 = 0;
            this.gyroscopeAwayNumMax2 = 0;
            this.gyroscopeFlag = true;
            VLog.d(PhoneAcrossService.TAG, "++++++++++++++++++++++++++++reset+++++++++++++++++++++++++++++++");
        }
    }

    private class PhoneAcrossServiceHandler extends Handler {
        public PhoneAcrossServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(5);
                    smsg.obj = IntegerActionType;
                    if (PhoneAcrossService.this.mCallBackHandler != null) {
                        PhoneAcrossService.this.mCallBackHandler.sendMessage(smsg);
                        VLog.d(PhoneAcrossService.TAG, "MSG_PICK_UP_DET_TRIGER");
                        break;
                    }
                    break;
                case 2:
                    Message msg2 = Message.obtain();
                    msg2.what = 16;
                    Integer IntegerActionType2 = new Integer(17);
                    msg2.obj = IntegerActionType2;
                    if (PhoneAcrossService.this.mCallBackHandler != null) {
                        PhoneAcrossService.this.mCallBackHandler.sendMessage(msg2);
                        VLog.d(PhoneAcrossService.TAG, "++++++++++++++++++++++++++++PHONEACROSS---+CLOSE+---SUCCESS+++++++++++++++++++++++++++++++");
                        break;
                    }
                    break;
                case 3:
                    Message msg3 = Message.obtain();
                    msg3.what = 16;
                    Integer IntegerActionType3 = new Integer(18);
                    msg3.obj = IntegerActionType3;
                    if (PhoneAcrossService.this.mCallBackHandler != null) {
                        PhoneAcrossService.this.mCallBackHandler.sendMessage(msg3);
                        VLog.d(PhoneAcrossService.TAG, "++++++++++++++++++++++++++++PHONEACROSS---+AWAY+---SUCCESS+++++++++++++++++++++++++++++++");
                        break;
                    }
                    break;
            }
        }
    }

    public static PhoneAcrossService getInstance() {
        return singlePhoneAcrossService;
    }

    private PhoneAcrossService() {
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        if (!this.isPhoneAcrossServiceWorking) {
            this.aFilterFlag = true;
            this.gFilterFlag = true;
            this.aPickUpFlag = false;
            this.aPickUpStaticFlag = false;
            this.gPickUpFlag = false;
            this.pickUpTriger = true;
            this.isPhoneAcrossServiceWorking = true;
            this.mMoveAnalyzer.reset();
            this.mDataAnalysis.reset();
            this.mCallBackHandler = handler;
            this.mContext = context;
            this.mServiceHandler = new PhoneAcrossServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) context.getSystemService("sensor");
            this.mSensorManager.registerListener(this.accelerometerListener, this.mSensorManager.getDefaultSensor(1), 25000);
            this.mSensorManager.registerListener(this.linearAccelerationListener, this.mSensorManager.getDefaultSensor(10), 1);
            this.mSensorManager.registerListener(this.gyroscopeListener, this.mSensorManager.getDefaultSensor(4), 1);
        }
        VLog.d(TAG, "startMotionRecognitionService");
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        if (this.isPhoneAcrossServiceWorking) {
            this.aFilterFlag = false;
            this.gFilterFlag = false;
            this.mSensorManager.unregisterListener(this.accelerometerListener);
            this.mSensorManager.unregisterListener(this.linearAccelerationListener);
            this.mSensorManager.unregisterListener(this.gyroscopeListener);
            this.isPhoneAcrossServiceWorking = false;
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            this.mSensorManager = null;
        }
        VLog.d(TAG, "stopMotionRecognitionService");
        return true;
    }
}
