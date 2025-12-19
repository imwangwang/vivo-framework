package com.vivo.services.motion;

import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.common.utils.VLog;
import java.lang.reflect.Array;
import java.util.List;

/* loaded from: classes.dex */
public final class ShakeDetectServiceTwo implements IMotionRecognitionService {
    private static final int MSG_SHAKE_DET_START = 1;
    private static final int MSG_SHAKE_DET_STOP = 2;
    private static final int MSG_SHAKE_DET_TRIGER = 3;
    private static final String TAG = "ShakeDetectServiceTwo";
    private SensorManager mSensorManager;
    private static ShakeDetectServiceTwo mSingleShakeDetectService = new ShakeDetectServiceTwo();
    private static boolean Debug = false;
    private boolean isSensorOn = false;
    private boolean isShakeModeWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private float alpha = 0.8f;
    private boolean gravityFlag = true;
    private boolean trigerFlag = false;
    private float[] gravityValues = new float[3];
    private float[] linearaccelerationValues = new float[3];
    private long accTime = 0;
    private long linearTime = 0;
    private long gravityTime = 0;
    private SensorEventListener accelerometerListener = new SensorEventListener() { // from class: com.vivo.services.motion.ShakeDetectServiceTwo.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == 1) {
                if (ShakeDetectServiceTwo.this.gravityFlag) {
                    ShakeDetectServiceTwo.this.gravityValues[0] = event.values[0];
                    ShakeDetectServiceTwo.this.gravityValues[1] = event.values[1];
                    ShakeDetectServiceTwo.this.gravityValues[2] = event.values[2];
                    ShakeDetectServiceTwo.this.gravityFlag = true;
                }
                ShakeDetectServiceTwo.this.gravityValues[0] = (ShakeDetectServiceTwo.this.alpha * ShakeDetectServiceTwo.this.gravityValues[0]) + ((1.0f - ShakeDetectServiceTwo.this.alpha) * event.values[0]);
                ShakeDetectServiceTwo.this.gravityValues[1] = (ShakeDetectServiceTwo.this.alpha * ShakeDetectServiceTwo.this.gravityValues[1]) + ((1.0f - ShakeDetectServiceTwo.this.alpha) * event.values[1]);
                ShakeDetectServiceTwo.this.gravityValues[2] = (ShakeDetectServiceTwo.this.alpha * ShakeDetectServiceTwo.this.gravityValues[2]) + ((1.0f - ShakeDetectServiceTwo.this.alpha) * event.values[2]);
                ShakeDetectServiceTwo.this.linearaccelerationValues[0] = event.values[0] - ShakeDetectServiceTwo.this.gravityValues[0];
                ShakeDetectServiceTwo.this.linearaccelerationValues[1] = event.values[1] - ShakeDetectServiceTwo.this.gravityValues[1];
                ShakeDetectServiceTwo.this.linearaccelerationValues[2] = event.values[2] - ShakeDetectServiceTwo.this.gravityValues[2];
                if ((event.timestamp / 1000000) - ShakeDetectServiceTwo.this.accTime > 19) {
                    ShakeDetectServiceTwo.this.mShakeModeAnalyzer.ShakeAnalysis(ShakeDetectServiceTwo.this.linearaccelerationValues[0], ShakeDetectServiceTwo.this.linearaccelerationValues[1], ShakeDetectServiceTwo.this.linearaccelerationValues[2]);
                    ShakeDetectServiceTwo.this.mShakeModeAnalyzer.GravityListenerWindow(ShakeDetectServiceTwo.this.gravityValues[0], ShakeDetectServiceTwo.this.gravityValues[1], ShakeDetectServiceTwo.this.gravityValues[2]);
                    ShakeDetectServiceTwo.this.accTime = event.timestamp / 1000000;
                }
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private SensorEventListener linearaccelerationListener = new SensorEventListener() { // from class: com.vivo.services.motion.ShakeDetectServiceTwo.2
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == 10 && (event.timestamp / 1000000) - ShakeDetectServiceTwo.this.linearTime > 19) {
                ShakeDetectServiceTwo.this.mShakeModeAnalyzer.ShakeAnalysis(event.values[0], event.values[1], event.values[2]);
                ShakeDetectServiceTwo.this.linearTime = event.timestamp / 1000000;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private SensorEventListener gravityListener = new SensorEventListener() { // from class: com.vivo.services.motion.ShakeDetectServiceTwo.3
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == 9 && (event.timestamp / 1000000) - ShakeDetectServiceTwo.this.gravityTime > 19) {
                ShakeDetectServiceTwo.this.mShakeModeAnalyzer.GravityListenerWindow(event.values[0], event.values[1], event.values[2]);
                ShakeDetectServiceTwo.this.gravityTime = event.timestamp / 1000000;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private ShakeModeAnalyzer mShakeModeAnalyzer = new ShakeModeAnalyzer();

    private class ShakeDetectServiceHandler extends Handler {
        public ShakeDetectServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 3:
                    ShakeDetectServiceTwo.this.trigerFlag = true;
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(7);
                    smsg.obj = IntegerActionType;
                    if (ShakeDetectServiceTwo.this.mCallBackHandler != null) {
                        ShakeDetectServiceTwo.this.mCallBackHandler.sendMessage(smsg);
                        VLog.d(ShakeDetectServiceTwo.TAG, "MSG_SHAKE_DET_TRIGER");
                    }
                    if (ShakeDetectServiceTwo.this.mShakeModeAnalyzer != null) {
                        ShakeDetectServiceTwo.this.mShakeModeAnalyzer.reset();
                        break;
                    }
                    break;
            }
        }
    }

    private class ShakeModeAnalyzer {
        private static final float BALANCE_COEFFICIENT = 0.2f;
        private static final float EXTREME_COEFFICIENT = 0.2f;
        private static final int EXTREME_COUNT = 5;
        private static final int EXTREME_COUNT_THRESHOLD = 3;
        private static final int EXTREME_NUM_THRESHOLD_MODE_0 = 12;
        private static final int EXTREME_NUM_THRESHOLD_MODE_1 = 13;
        private static final int EXTREME_NUM_THRESHOLD_MODE_2 = 11;
        private static final int EXTREME_NUM_THRESHOLD_MODE_A = 25;
        private static final float EXTREME_SPEED_THRESHOLD_MODE_0 = 0.5f;
        private static final float EXTREME_SPEED_THRESHOLD_MODE_1 = 0.8f;
        private static final float EXTREME_SPEED_THRESHOLD_MODE_2 = 1.2f;
        private static final float EXTREME_SPEED_THRESHOLD_MODE_A = 0.2f;
        private static final int EXTREME_ZERO_NUM_THRESHOLD_MODE_0 = 10;
        private static final int EXTREME_ZERO_NUM_THRESHOLD_MODE_1 = 7;
        private static final int EXTREME_ZERO_NUM_THRESHOLD_MODE_2 = 6;
        private static final int EXTREME_ZERO_NUM_THRESHOLD_MODE_A = 10;
        private static final int GRAVITY_M_M_THRESHOLD_MODE_1 = 10;
        private static final int GRAVITY_M_M_THRESHOLD_MODE_2 = 12;
        private static final int NUM_THRESHOLD = 60;
        private static final int POSTURE_EFFECTIVE_THRESHOLD = 5;
        private static final int POSTURE_THRESHOLD = 8;
        private static final float SHAKE_THRESHOLD = 3.0f;
        private static final float SPEED_PROCESS_INTERVAL = 10.0f;
        private static final int STATIC_NUM_THRESHOLD = 10;
        private static final float STATIC_THRESHOLD = 2.0f;
        private static final float TIME_INTERVAL = 25000.0f;
        private int phoneMode = 0;
        private int extremeCount = 0;
        private float lastXvalue = 0.0f;
        private float presentXvalue = 0.0f;
        private float[] xlinearaccBuf = new float[60];
        private float[][] gravityBuf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 60);
        private float[][] postureBuf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 8);
        private float[] originalXspeedBuf = new float[60];
        private float[] processXspeedBuf = new float[60];
        private int[] staticInfoBuf = new int[10];
        private float[] postureData = new float[3];
        private boolean firstFlag = true;
        private boolean staticState = true;
        private boolean shakeState = false;
        private boolean shakeTag = false;
        private boolean shakeResult = false;

        public ShakeModeAnalyzer() {
        }

        public void reset() {
            this.phoneMode = 0;
            this.extremeCount = 0;
            this.lastXvalue = 0.0f;
            this.presentXvalue = 0.0f;
            this.firstFlag = true;
            this.staticState = true;
            this.shakeState = false;
            this.shakeTag = false;
            this.shakeResult = false;
            for (int i = 0; i < 60; i++) {
                this.xlinearaccBuf[i] = 0.0f;
                this.originalXspeedBuf[i] = 0.0f;
                this.processXspeedBuf[i] = 0.0f;
                for (int j = 0; j < 3; j++) {
                    this.gravityBuf[j][i] = 0.0f;
                }
            }
            for (int i2 = 0; i2 < 10; i2++) {
                this.staticInfoBuf[i2] = 0;
            }
            for (int i3 = 0; i3 < 7; i3++) {
                for (int j2 = 0; j2 < 3; j2++) {
                    this.postureBuf[j2][i3] = 0.0f;
                }
            }
        }

        private void linearaccelerationListenerWindow(float xValue, float yValue, float zValue) {
            for (int i = 59; i > 0; i--) {
                this.xlinearaccBuf[i] = this.xlinearaccBuf[i - 1];
            }
            this.xlinearaccBuf[0] = xValue;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void GravityListenerWindow(float xValue, float yValue, float zValue) {
            for (int i = 59; i > 0; i--) {
                for (int j = 0; j < 3; j++) {
                    this.gravityBuf[j][i] = this.gravityBuf[j][i - 1];
                }
            }
            this.gravityBuf[0][0] = xValue;
            this.gravityBuf[1][0] = yValue;
            this.gravityBuf[2][0] = zValue;
            if (this.staticState) {
                for (int i2 = 0; i2 < 7; i2++) {
                    for (int j2 = 0; j2 < 3; j2++) {
                        this.postureBuf[j2][i2] = this.postureBuf[j2][i2 + 1];
                    }
                    this.postureBuf[0][7] = xValue;
                    this.postureBuf[1][7] = yValue;
                    this.postureBuf[2][7] = zValue;
                }
            }
        }

        private void originalSpeedWindow(float xValue, float yValue, float zValue) {
            for (int i = 59; i > 0; i--) {
                this.originalXspeedBuf[i] = this.originalXspeedBuf[i - 1];
            }
            this.originalXspeedBuf[0] = this.originalXspeedBuf[1] + (((TIME_INTERVAL * xValue) / 1000.0f) / 1000.0f);
        }

        private void processSpeedWindow(float xValue, float yValue, float zValue) {
            float sum_speed = 0.0f;
            for (int i = 0; i < 10.0f; i++) {
                sum_speed += this.originalXspeedBuf[i];
            }
            for (int i2 = 59; i2 > 0; i2--) {
                this.processXspeedBuf[i2] = this.processXspeedBuf[i2 - 1];
            }
            this.processXspeedBuf[0] = this.originalXspeedBuf[0] - (sum_speed / 10.0f);
            VLog.d(ShakeDetectServiceTwo.TAG, " processXspeedBuf: " + this.processXspeedBuf[0]);
        }

        private void crestJudge() {
        }

        private void troughJudge() {
        }

        public int getDegree(float x, float y) {
            if (x == 0.0f && y == 0.0f) {
                return -1;
            }
            double angle = Math.toDegrees(Math.atan2(y, x));
            if (angle < 0.0d) {
                angle += 360.0d;
            }
            return (int) Math.floor(angle);
        }

        public int transformDegree(int degree) {
            int degree2;
            if (degree >= 0 && degree < 90) {
                degree2 = 90 - degree;
            } else {
                degree2 = 450 - degree;
            }
            if (degree2 == 360) {
                return 0;
            }
            return degree2;
        }

        /* JADX WARN: Code restructure failed: missing block: B:101:0x024e, code lost:
        
            if ((r5 - r6) >= r1) goto L114;
         */
        /* JADX WARN: Code restructure failed: missing block: B:102:0x0250, code lost:
        
            r7 = r27.processXspeedBuf[r5];
            r11 = r6;
         */
        /* JADX WARN: Code restructure failed: missing block: B:103:0x0255, code lost:
        
            if (r11 >= r5) goto L151;
         */
        /* JADX WARN: Code restructure failed: missing block: B:105:0x0271, code lost:
        
            if (java.lang.Math.abs(r27.processXspeedBuf[r11] - ((r12 + r14) / 2.0f)) >= java.lang.Math.abs(r7 - ((r12 + r14) / 2.0f))) goto L153;
         */
        /* JADX WARN: Code restructure failed: missing block: B:106:0x0273, code lost:
        
            r1 = r27.processXspeedBuf[r11];
            r19 = r11;
            r7 = r1;
         */
        /* JADX WARN: Code restructure failed: missing block: B:107:0x027b, code lost:
        
            r11 = r11 + 1;
         */
        /* JADX WARN: Code restructure failed: missing block: B:109:0x0282, code lost:
        
            if ((r5 - r19) >= r30) goto L113;
         */
        /* JADX WARN: Code restructure failed: missing block: B:111:0x0286, code lost:
        
            if ((r19 - r6) >= r30) goto L113;
         */
        /* JADX WARN: Code restructure failed: missing block: B:112:0x0288, code lost:
        
            r3 = r3 + 1;
            r11 = r7;
            r17 = false;
            r18 = false;
            r16 = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:113:0x0292, code lost:
        
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extreme speed to zero speed num interval is not satify 2");
            r3 = 1;
            r11 = r7;
            r17 = false;
            r18 = false;
            r16 = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:114:0x02a1, code lost:
        
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extreme speed num interval is not satify 2");
            r3 = 1;
            r17 = false;
            r18 = false;
            r16 = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:115:0x02af, code lost:
        
            r1 = r27.processXspeedBuf[r4];
            r5 = r4;
            r12 = r1;
         */
        /* JADX WARN: Code restructure failed: missing block: B:116:0x02b5, code lost:
        
            r4 = r4 + 1;
            r1 = r29;
            r7 = r20;
            r10 = r23;
            r8 = r25;
         */
        /* JADX WARN: Code restructure failed: missing block: B:119:0x02c7, code lost:
        
            if (r27.shakeTag == false) goto L123;
         */
        /* JADX WARN: Code restructure failed: missing block: B:120:0x02c9, code lost:
        
            r27.shakeResult = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:121:0x02d0, code lost:
        
            if (com.vivo.services.motion.ShakeDetectServiceTwo.Debug == false) goto L157;
         */
        /* JADX WARN: Code restructure failed: missing block: B:122:0x02d2, code lost:
        
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " ++shakeCount:" + r3);
         */
        /* JADX WARN: Code restructure failed: missing block: B:124:0x02ed, code lost:
        
            if (com.vivo.services.motion.ShakeDetectServiceTwo.Debug == false) goto L159;
         */
        /* JADX WARN: Code restructure failed: missing block: B:125:0x02ef, code lost:
        
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " --shakeCount:" + r3);
         */
        /* JADX WARN: Code restructure failed: missing block: B:126:0x0305, code lost:
        
            return;
         */
        /* JADX WARN: Code restructure failed: missing block: B:157:?, code lost:
        
            return;
         */
        /* JADX WARN: Code restructure failed: missing block: B:158:?, code lost:
        
            return;
         */
        /* JADX WARN: Code restructure failed: missing block: B:159:?, code lost:
        
            return;
         */
        /* JADX WARN: Code restructure failed: missing block: B:27:0x00b3, code lost:
        
            if (r16 == false) goto L29;
         */
        /* JADX WARN: Code restructure failed: missing block: B:28:0x00b5, code lost:
        
            r13 = r12;
         */
        /* JADX WARN: Code restructure failed: missing block: B:29:0x00b6, code lost:
        
            if (r17 == false) goto L31;
         */
        /* JADX WARN: Code restructure failed: missing block: B:30:0x00b8, code lost:
        
            r15 = r14;
         */
        /* JADX WARN: Code restructure failed: missing block: B:31:0x00b9, code lost:
        
            r4 = r7 + 1;
            r5 = r20;
         */
        /* JADX WARN: Code restructure failed: missing block: B:32:0x00bd, code lost:
        
            r20 = r7;
            r23 = r10;
            r24 = r11;
         */
        /* JADX WARN: Code restructure failed: missing block: B:33:0x00c8, code lost:
        
            if (r4 >= 60) goto L136;
         */
        /* JADX WARN: Code restructure failed: missing block: B:35:0x00cb, code lost:
        
            if (r3 < 3) goto L37;
         */
        /* JADX WARN: Code restructure failed: missing block: B:36:0x00cd, code lost:
        
            r27.shakeTag = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:38:0x00e9, code lost:
        
            if ((-r27.processXspeedBuf[r4]) <= (r28 - ((r12 - r27.processXspeedBuf[r4]) * 0.2f))) goto L40;
         */
        /* JADX WARN: Code restructure failed: missing block: B:39:0x00eb, code lost:
        
            r8 = r8 + 1;
         */
        /* JADX WARN: Code restructure failed: missing block: B:40:0x00ee, code lost:
        
            r8 = 0;
         */
        /* JADX WARN: Code restructure failed: missing block: B:42:0x00fe, code lost:
        
            if (r27.processXspeedBuf[r4] <= (r28 - ((r27.processXspeedBuf[r4] - r14) * 0.2f))) goto L44;
         */
        /* JADX WARN: Code restructure failed: missing block: B:43:0x0100, code lost:
        
            r9 = r9 + 1;
         */
        /* JADX WARN: Code restructure failed: missing block: B:44:0x0103, code lost:
        
            r9 = 0;
         */
        /* JADX WARN: Code restructure failed: missing block: B:46:0x0105, code lost:
        
            if (r8 <= 5) goto L48;
         */
        /* JADX WARN: Code restructure failed: missing block: B:47:0x0107, code lost:
        
            r3 = 1;
            r8 = 0;
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extremeCount crestCount is not satify");
         */
        /* JADX WARN: Code restructure failed: missing block: B:48:0x010e, code lost:
        
            if (r9 <= 5) goto L50;
         */
        /* JADX WARN: Code restructure failed: missing block: B:49:0x0110, code lost:
        
            r3 = 1;
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extremeCount troughCount is not satify");
            r9 = 0;
         */
        /* JADX WARN: Code restructure failed: missing block: B:50:0x0118, code lost:
        
            if (r16 == false) goto L83;
         */
        /* JADX WARN: Code restructure failed: missing block: B:51:0x011a, code lost:
        
            if (r18 != false) goto L56;
         */
        /* JADX WARN: Code restructure failed: missing block: B:53:0x012d, code lost:
        
            if ((-r27.processXspeedBuf[r4]) <= (r28 - ((r12 - r27.processXspeedBuf[r4]) * 0.2f))) goto L55;
         */
        /* JADX WARN: Code restructure failed: missing block: B:54:0x012f, code lost:
        
            r7 = r27.processXspeedBuf[r4];
            r6 = r4;
            r14 = r7;
            r25 = r8;
            r18 = true;
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:55:0x013e, code lost:
        
            r25 = r8;
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:57:0x014a, code lost:
        
            if (r27.processXspeedBuf[r4] <= r14) goto L82;
         */
        /* JADX WARN: Code restructure failed: missing block: B:58:0x014c, code lost:
        
            r17 = true;
            r16 = false;
            r18 = false;
         */
        /* JADX WARN: Code restructure failed: missing block: B:59:0x0158, code lost:
        
            if ((r12 - r14) >= (r28 * 2.0f)) goto L61;
         */
        /* JADX WARN: Code restructure failed: missing block: B:60:0x015a, code lost:
        
            r3 = 1;
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extreme speed threshold is not satify 1");
            r25 = r8;
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:62:0x0167, code lost:
        
            if (r3 <= 1) goto L67;
         */
        /* JADX WARN: Code restructure failed: missing block: B:64:0x0175, code lost:
        
            if (java.lang.Math.abs(r14 - r15) <= ((r12 - r14) * 0.2f)) goto L66;
         */
        /* JADX WARN: Code restructure failed: missing block: B:65:0x0177, code lost:
        
            r3 = 1;
            r7 = r14;
            r15 = r7;
            r25 = r8;
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:66:0x0180, code lost:
        
            r15 = r14;
         */
        /* JADX WARN: Code restructure failed: missing block: B:68:0x0183, code lost:
        
            if ((r6 - r5) >= r1) goto L81;
         */
        /* JADX WARN: Code restructure failed: missing block: B:69:0x0185, code lost:
        
            r7 = r27.processXspeedBuf[r6];
            r11 = r5;
         */
        /* JADX WARN: Code restructure failed: missing block: B:70:0x018a, code lost:
        
            if (r11 >= r6) goto L154;
         */
        /* JADX WARN: Code restructure failed: missing block: B:71:0x018c, code lost:
        
            r25 = r8;
         */
        /* JADX WARN: Code restructure failed: missing block: B:72:0x01a8, code lost:
        
            if (java.lang.Math.abs(r27.processXspeedBuf[r11] - ((r12 + r14) / 2.0f)) >= java.lang.Math.abs(r7 - ((r12 + r14) / 2.0f))) goto L156;
         */
        /* JADX WARN: Code restructure failed: missing block: B:73:0x01aa, code lost:
        
            r7 = r27.processXspeedBuf[r11];
            r19 = r11;
         */
        /* JADX WARN: Code restructure failed: missing block: B:74:0x01b1, code lost:
        
            r11 = r11 + 1;
            r8 = r25;
         */
        /* JADX WARN: Code restructure failed: missing block: B:75:0x01b6, code lost:
        
            r25 = r8;
            r8 = r6 - r19;
         */
        /* JADX WARN: Code restructure failed: missing block: B:76:0x01ba, code lost:
        
            if (r8 >= r30) goto L80;
         */
        /* JADX WARN: Code restructure failed: missing block: B:78:0x01be, code lost:
        
            if ((r19 - r5) >= r30) goto L80;
         */
        /* JADX WARN: Code restructure failed: missing block: B:79:0x01c0, code lost:
        
            r3 = r3 + 1;
            r11 = r7;
         */
        /* JADX WARN: Code restructure failed: missing block: B:80:0x01c4, code lost:
        
            r3 = 1;
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extreme speed to zero speed num interval is not satify 1");
            r11 = r7;
         */
        /* JADX WARN: Code restructure failed: missing block: B:81:0x01cc, code lost:
        
            r25 = r8;
            r3 = 1;
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extreme speed num interval is not satify 1");
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:82:0x01d7, code lost:
        
            r25 = r8;
            r7 = r27.processXspeedBuf[r4];
            r6 = r4;
            r14 = r7;
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:83:0x01e3, code lost:
        
            r25 = r8;
            r11 = r24;
         */
        /* JADX WARN: Code restructure failed: missing block: B:84:0x01e7, code lost:
        
            if (r17 == false) goto L143;
         */
        /* JADX WARN: Code restructure failed: missing block: B:85:0x01e9, code lost:
        
            if (r18 != false) goto L89;
         */
        /* JADX WARN: Code restructure failed: missing block: B:87:0x01fa, code lost:
        
            if (r27.processXspeedBuf[r4] <= (r28 - ((r27.processXspeedBuf[r4] - r14) * 0.2f))) goto L144;
         */
        /* JADX WARN: Code restructure failed: missing block: B:88:0x01fc, code lost:
        
            r7 = r27.processXspeedBuf[r4];
            r5 = r4;
            r12 = r7;
            r18 = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:90:0x020d, code lost:
        
            if (r27.processXspeedBuf[r4] >= r12) goto L115;
         */
        /* JADX WARN: Code restructure failed: missing block: B:92:0x0219, code lost:
        
            if ((r12 - r14) >= (r28 * 2.0f)) goto L94;
         */
        /* JADX WARN: Code restructure failed: missing block: B:93:0x021b, code lost:
        
            com.vivo.common.utils.VLog.d(com.vivo.services.motion.ShakeDetectServiceTwo.TAG, " extreme speed threshold is not satify 2 ");
            r18 = false;
            r3 = 1;
            r16 = true;
            r17 = false;
         */
        /* JADX WARN: Code restructure failed: missing block: B:95:0x0230, code lost:
        
            if (r3 <= 1) goto L100;
         */
        /* JADX WARN: Code restructure failed: missing block: B:97:0x023e, code lost:
        
            if (java.lang.Math.abs(r12 - r13) <= ((r12 - r14) * 0.2f)) goto L99;
         */
        /* JADX WARN: Code restructure failed: missing block: B:98:0x0240, code lost:
        
            r3 = 1;
            r7 = r12;
            r13 = r7;
            r17 = false;
            r18 = false;
            r16 = true;
         */
        /* JADX WARN: Code restructure failed: missing block: B:99:0x024b, code lost:
        
            r13 = r12;
         */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        private void shakeJudge(float r28, int r29, int r30) {
            /*
                Method dump skipped, instructions count: 774
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.ShakeDetectServiceTwo.ShakeModeAnalyzer.shakeJudge(float, int, int):void");
        }

        private void staticJudge(float lastXvalue, float presentXvalue) {
            int staticCount = 0;
            if (Math.abs(presentXvalue) < 2.0f) {
                for (int i = 9; i > 0; i--) {
                    this.staticInfoBuf[i] = this.staticInfoBuf[i - 1];
                }
                this.staticInfoBuf[0] = 1;
            } else {
                for (int i2 = 9; i2 > 0; i2--) {
                    this.staticInfoBuf[i2] = this.staticInfoBuf[i2 - 1];
                }
                this.staticInfoBuf[0] = 0;
            }
            for (int i3 = 0; i3 < 10; i3++) {
                staticCount += this.staticInfoBuf[i3];
            }
            if (ShakeDetectServiceTwo.Debug) {
                VLog.d(ShakeDetectServiceTwo.TAG, " staticCount:" + staticCount);
            }
            if (staticCount > 5) {
                ShakeDetectServiceTwo.this.trigerFlag = false;
                reset();
            }
        }

        private int modeJudge() {
            int result = 0;
            float gravityMM = 0.0f;
            float[] gravityMin = new float[3];
            float[] gravityMax = new float[3];
            gravityMin[0] = this.gravityBuf[0][0];
            gravityMin[1] = this.gravityBuf[1][0];
            gravityMin[2] = this.gravityBuf[2][0];
            gravityMax[0] = this.gravityBuf[0][0];
            gravityMax[1] = this.gravityBuf[1][0];
            gravityMax[2] = this.gravityBuf[2][0];
            for (int i = 1; i < 60; i++) {
                for (int j = 0; j < 3; j++) {
                    if (this.gravityBuf[j][i] > gravityMax[j]) {
                        gravityMax[j] = this.gravityBuf[j][i];
                    }
                    if (this.gravityBuf[j][i] < gravityMin[j]) {
                        gravityMin[j] = this.gravityBuf[j][i];
                    }
                }
            }
            for (int i2 = 0; i2 < 3; i2++) {
                if (gravityMax[i2] - gravityMin[i2] > gravityMM) {
                    gravityMM = gravityMax[i2] - gravityMin[i2];
                }
            }
            if (gravityMM > 10.0f) {
                result = 1;
            }
            if (gravityMM > 12.0f) {
                return 2;
            }
            return result;
        }

        private void getPostureData() {
            int standardNum = 0;
            float[] sumValues = new float[3];
            float[] standardValues = new float[3];
            float[] diffValues = new float[5];
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 3; j++) {
                    sumValues[j] = sumValues[j] + this.postureBuf[j][i];
                }
            }
            for (int i2 = 0; i2 < 3; i2++) {
                standardValues[i2] = sumValues[i2] / 5.0f;
            }
            for (int i3 = 0; i3 < 5; i3++) {
                diffValues[i3] = ((this.postureBuf[0][i3] - standardValues[0]) * (this.postureBuf[0][i3] - standardValues[0])) + ((this.postureBuf[1][i3] - standardValues[1]) * (this.postureBuf[1][i3] - standardValues[1])) + ((this.postureBuf[2][i3] - standardValues[2]) * (this.postureBuf[2][i3] - standardValues[2]));
            }
            float minValue = diffValues[0];
            for (int i4 = 4; i4 > 0; i4--) {
                if (minValue > diffValues[i4]) {
                    minValue = diffValues[i4];
                    standardNum = i4;
                }
            }
            this.postureData[0] = this.postureBuf[0][standardNum];
            this.postureData[1] = this.postureBuf[1][standardNum];
            this.postureData[2] = this.postureBuf[2][standardNum];
        }

        private boolean phoneDirectionJudge() {
            boolean result = false;
            float gravityYSum = 0.0f;
            int gravityYCount = 0;
            int gravityYZeroCount = 0;
            for (int i = 0; i < 30; i++) {
                if (this.gravityBuf[1][i] != 0.0f) {
                    gravityYZeroCount = 0;
                } else {
                    gravityYZeroCount++;
                }
                gravityYCount++;
                gravityYSum += this.gravityBuf[1][i];
                if (gravityYZeroCount > 1) {
                    break;
                }
            }
            float gravityYAve = gravityYSum / gravityYCount;
            VLog.d(ShakeDetectServiceTwo.TAG, "gravityYAve:" + gravityYAve);
            if (gravityYAve < -5.0f) {
                result = true;
            }
            VLog.d(ShakeDetectServiceTwo.TAG, "phone direction is not right,result:" + result);
            return result;
        }

        private int phonePostureJudge() {
            if (Math.abs(this.postureData[0]) > Math.abs(this.postureData[2]) * SHAKE_THRESHOLD || Math.abs(this.postureData[1]) > Math.abs(this.postureData[2]) * SHAKE_THRESHOLD) {
                return 2;
            }
            if (Math.abs(this.postureData[0]) > Math.abs(this.postureData[2]) || Math.abs(this.postureData[1]) > Math.abs(this.postureData[2])) {
                return 1;
            }
            return 0;
        }

        private int tiltModeJudge() {
            if (this.postureData[0] < 0.0f) {
                return 0;
            }
            return 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void ShakeAnalysis(float xValue, float yValue, float zValue) {
            float extremeSpeedThreshold = 0.0f;
            int extremeNumThreshold = 0;
            int extremeZeroNumThreshold = 0;
            if (ShakeDetectServiceTwo.Debug) {
                VLog.d(ShakeDetectServiceTwo.TAG, "gsensor_data_for_shake x: " + xValue + " y: " + yValue + " z: " + zValue);
            }
            this.presentXvalue = xValue;
            if (this.firstFlag) {
                this.lastXvalue = this.presentXvalue;
                this.firstFlag = false;
                return;
            }
            if (!this.staticState || ShakeDetectServiceTwo.this.trigerFlag) {
                staticJudge(this.lastXvalue, this.presentXvalue);
            } else if (Math.abs(this.presentXvalue - this.lastXvalue) > SHAKE_THRESHOLD) {
                this.shakeState = true;
                this.staticState = false;
            }
            this.lastXvalue = this.presentXvalue;
            if (this.shakeState) {
                linearaccelerationListenerWindow(xValue, yValue, zValue);
                originalSpeedWindow(xValue, yValue, zValue);
                processSpeedWindow(xValue, yValue, zValue);
                getPostureData();
                this.phoneMode = phonePostureJudge();
                this.phoneMode = 0;
                if (this.phoneMode == 0) {
                    extremeSpeedThreshold = 0.5f;
                    extremeNumThreshold = 12;
                    extremeZeroNumThreshold = 10;
                } else if (this.phoneMode == 1) {
                    extremeSpeedThreshold = EXTREME_SPEED_THRESHOLD_MODE_1;
                    extremeNumThreshold = 13;
                    extremeZeroNumThreshold = 7;
                } else if (this.phoneMode == 2) {
                    extremeSpeedThreshold = EXTREME_SPEED_THRESHOLD_MODE_2;
                    extremeNumThreshold = 11;
                    extremeZeroNumThreshold = 6;
                }
                shakeJudge(extremeSpeedThreshold, extremeNumThreshold, extremeZeroNumThreshold);
            } else {
                originalSpeedWindow(xValue, yValue, zValue);
            }
            if (this.shakeResult) {
                this.shakeResult = false;
                if (phoneDirectionJudge()) {
                    return;
                }
                int tiltValue = tiltModeJudge();
                if (Settings.System.getInt(ShakeDetectServiceTwo.this.mContext.getContentResolver(), "bbk_application_settings", 0) == 3) {
                    Intent intent = new Intent();
                    intent.setAction("android.action.multifloatingtask.showsmallwindowvalue");
                    intent.putExtra("showsmallwindowvalue", tiltValue);
                    ShakeDetectServiceTwo.this.mContext.sendBroadcast(intent);
                    VLog.d(ShakeDetectServiceTwo.TAG, "tiltValue:" + tiltValue);
                }
                Message msg = Message.obtain();
                msg.what = 3;
                if (ShakeDetectServiceTwo.this.mServiceHandler != null) {
                    ShakeDetectServiceTwo.this.mServiceHandler.sendMessage(msg);
                }
                VLog.d(ShakeDetectServiceTwo.TAG, "shake to open apps motion analysis success!");
            }
        }
    }

    public static ShakeDetectServiceTwo getInstance() {
        return mSingleShakeDetectService;
    }

    private ShakeDetectServiceTwo() {
        if (this.mShakeModeAnalyzer != null) {
            this.mShakeModeAnalyzer.reset();
        }
    }

    public static boolean isAccelerometerSupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(1);
        return sensors.size() > 0;
    }

    public static boolean isLinearaccelerationSupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(10);
        return sensors.size() > 0;
    }

    public static boolean isGravitySupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(9);
        return sensors.size() > 0;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService");
        if (!this.isShakeModeWorking) {
            this.mContext = context;
            this.gravityFlag = true;
            this.trigerFlag = false;
            this.isShakeModeWorking = true;
            if (this.mShakeModeAnalyzer != null) {
                this.mShakeModeAnalyzer.reset();
            }
            this.mCallBackHandler = handler;
            this.mServiceHandler = new ShakeDetectServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mSensorManager != null && this.mShakeModeAnalyzer != null && !this.isSensorOn) {
                if (isLinearaccelerationSupported(this.mContext) && isGravitySupported(this.mContext)) {
                    this.mSensorManager.registerListener(this.linearaccelerationListener, this.mSensorManager.getDefaultSensor(10), 25000, this.mServiceHandler);
                    this.mSensorManager.registerListener(this.gravityListener, this.mSensorManager.getDefaultSensor(9), 25000, this.mServiceHandler);
                    this.isSensorOn = true;
                } else if (isAccelerometerSupported(this.mContext)) {
                    this.mSensorManager.registerListener(this.accelerometerListener, this.mSensorManager.getDefaultSensor(1), 25000, this.mServiceHandler);
                    this.isSensorOn = true;
                } else {
                    VLog.d(TAG, "sensor not support this function");
                    return false;
                }
            }
        }
        Message msg = Message.obtain();
        msg.what = 1;
        if (this.mServiceHandler != null) {
            this.mServiceHandler.sendMessage(msg);
        }
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        VLog.d(TAG, "stopMotionRecognitionService,isShakeModeWorking" + this.isShakeModeWorking);
        if (this.isShakeModeWorking) {
            this.gravityFlag = false;
            this.isShakeModeWorking = false;
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            if (this.mSensorManager != null) {
                if (this.isSensorOn) {
                    if (isLinearaccelerationSupported(this.mContext) && isGravitySupported(this.mContext)) {
                        this.mSensorManager.unregisterListener(this.linearaccelerationListener);
                        this.mSensorManager.unregisterListener(this.gravityListener);
                        this.isSensorOn = false;
                    } else if (isAccelerometerSupported(this.mContext)) {
                        this.mSensorManager.unregisterListener(this.accelerometerListener);
                        this.isSensorOn = false;
                    }
                }
                this.mSensorManager = null;
            }
        }
        return true;
    }
}
