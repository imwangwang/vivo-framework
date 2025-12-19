package com.vivo.services.motion;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import com.vivo.rms.common.RefreshRateRequester;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;

/* loaded from: classes.dex */
public final class PocketModeService implements IMotionRecognitionService {
    private static final int MSG_POCKET_FIFO_ENABLE = 5;
    private static final int MSG_POCKET_JUDGE = 6;
    private static final int MSG_POCKET_MODE_DET_START = 1;
    private static final int MSG_POCKET_MODE_DET_STOP = 2;
    private static final int MSG_POCKET_MODE_DET_TRIGER = 3;
    private static final int MSG_POCKET_STOP_ACC_DET = 4;
    private static final String TAG = "PocketModeService";
    private long last_time;
    private long logic_time;
    private MotionSensorEventListener mAcceleromererListener;
    private SensorData[] mData;
    private MotionSensorEventListener mProximityListener;
    private SensorManager mSensorManager;
    private VivoSensorTest mVivoSensorTest;
    private static PocketModeService mSinglePocketModeService = new PocketModeService();
    private static boolean DBG = true;
    private static String QCOM_PLATFORM = "QCOM";
    private static String MTK_PLATFORM = "MTK";
    private static String PLATFORM_TAG = "ro.vivo.product.solution";
    private static final Object mObjectLock = new Object();
    private static String productModel = SystemProperties.get("ro.product.model.bbk", (String) null);
    private boolean isPocketModeWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private int getdataCnt = 0;
    private int Totalcnt = 0;
    private PowerManager pm = null;
    private PowerManager.WakeLock mAWakeLock = null;
    private PowerManager.WakeLock mSWakeLock = null;
    private float[] mAccSensorVal = new float[3];
    private int last_prox = -1;
    private int last_prox1 = -1;
    private int last_prox2 = -1;
    private int last_prox3 = -1;
    private int last_prox4 = -1;
    private boolean isAuthWorking = false;
    private float data_x = 0.0f;
    private float data_y = 0.0f;
    private float data_z = 0.0f;
    private PocketModeAnalyzer mPocketModeAnalyzer = new PocketModeAnalyzer();

    private class SensorData {
        public long timestamp;
        public final float[] values;

        SensorData(int size) {
            this.values = new float[size];
        }
    }

    private void writeFile(String path, String data) throws IOException {
        FileOutputStream fos = null;
        try {
            try {
                try {
                    fos = new FileOutputStream(path);
                    fos.write(data.getBytes());
                    fos.close();
                } catch (IOException e) {
                    VLog.d(TAG, "Unable to write " + path);
                    if (fos == null) {
                    } else {
                        fos.close();
                    }
                }
            } catch (Throwable th) {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException e2) {
                    }
                }
                throw th;
            }
        } catch (IOException e3) {
        }
    }

    private static String readFile(String fileName) throws IOException {
        StringBuilder sb;
        File file = new File(fileName);
        BufferedReader reader = null;
        String tempString = null;
        try {
            try {
                reader = new BufferedReader(new FileReader(file));
                try {
                    tempString = reader.readLine();
                    reader.close();
                } catch (Exception e) {
                    VLog.d(TAG, "reader.readLine():" + e.getMessage());
                }
            } catch (FileNotFoundException e2) {
                VLog.d(TAG, "the readFile is:" + e2.getMessage());
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e3) {
                        e1 = e3;
                        sb = new StringBuilder();
                        VLog.d(TAG, sb.append("the readFile is:").append(e1.getMessage()).toString());
                        return tempString;
                    }
                }
            }
            try {
                reader.close();
            } catch (IOException e4) {
                e1 = e4;
                sb = new StringBuilder();
                VLog.d(TAG, sb.append("the readFile is:").append(e1.getMessage()).toString());
                return tempString;
            }
            return tempString;
        } catch (Throwable th) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e1) {
                    VLog.d(TAG, "the readFile is:" + e1.getMessage());
                }
            }
            throw th;
        }
    }

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 1:
                    if (PocketModeService.productModel != null && AllConfig.mIsArchADSP) {
                        PocketModeService.this.mPocketModeAnalyzer.judgewithoutfifo(event);
                        return;
                    } else {
                        PocketModeService.this.mPocketModeAnalyzer.judge(event);
                        return;
                    }
                case 8:
                case 32:
                    int logic_value = event.values[0] > 0.0f ? 1 : 0;
                    VLog.d(PocketModeService.TAG, "onSensorChanged  value " + event.values[0] + " logic_value " + logic_value);
                    PocketModeService.this.logic_time = event.timestamp / 1000000;
                    if (PocketModeService.this.last_prox == logic_value) {
                        PocketModeService.this.last_prox = logic_value;
                        return;
                    }
                    if (logic_value == 1 && PocketModeService.this.last_prox == 0 && PocketModeService.this.logic_time - PocketModeService.this.last_time > 1500 && !PocketModeService.this.isAuthWorking) {
                        if (PocketModeService.this.mAWakeLock != null && !PocketModeService.this.mAWakeLock.isHeld()) {
                            VLog.d(PocketModeService.TAG, "mAWakeLock acquire");
                            PocketModeService.this.mAWakeLock.acquire(2500L);
                        }
                        if (PocketModeService.this.mSensorManager != null) {
                            VLog.d(PocketModeService.TAG, "registerListener mAcceleromererListener");
                            synchronized (PocketModeService.mObjectLock) {
                                if (PocketModeService.this.mServiceHandler != null) {
                                    PocketModeService.this.mSensorManager.registerListener(PocketModeService.this.mAcceleromererListener, PocketModeService.this.mSensorManager.getDefaultSensor(1), 25000, PocketModeService.this.mServiceHandler);
                                }
                            }
                            PocketModeService.this.mPocketModeAnalyzer.judge(event);
                        }
                        synchronized (PocketModeService.mObjectLock) {
                            if (PocketModeService.this.mServiceHandler != null) {
                                VLog.d(PocketModeService.TAG, "MSG_POCKET_STOP_ACC_DET,1000");
                                if (PocketModeService.productModel != null && AllConfig.mIsArchADSP) {
                                    PocketModeService.this.mServiceHandler.sendEmptyMessageDelayed(4, 2000L);
                                } else {
                                    PocketModeService.this.mServiceHandler.sendEmptyMessageDelayed(4, 1200L);
                                }
                                PocketModeService.this.isAuthWorking = true;
                            }
                        }
                    }
                    PocketModeService.this.last_prox = logic_value;
                    PocketModeService.this.last_time = PocketModeService.this.logic_time;
                    return;
                default:
                    return;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class PocketModeServiceHandler extends Handler {
        public PocketModeServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            try {
                switch (msg.what) {
                    case 1:
                        VLog.d(PocketModeService.TAG, "MSG_POCKET_MODE_DET_START");
                        return;
                    case 2:
                        VLog.d(PocketModeService.TAG, "MSG_POCKET_MODE_DET_STOP");
                        return;
                    case 3:
                        Message smsg = Message.obtain();
                        smsg.what = 16;
                        Integer IntegerActionType = new Integer(6);
                        smsg.obj = IntegerActionType;
                        synchronized (PocketModeService.mObjectLock) {
                            if (PocketModeService.this.mCallBackHandler != null) {
                                PocketModeService.this.mCallBackHandler.sendMessage(smsg);
                            }
                            if (PocketModeService.this.mServiceHandler != null) {
                                VLog.d(PocketModeService.TAG, "MSG_POCKET_STOP_ACC_DET");
                                PocketModeService.this.mServiceHandler.removeMessages(4);
                                PocketModeService.this.mServiceHandler.sendEmptyMessage(4);
                            }
                        }
                        VLog.d(PocketModeService.TAG, "MSG_POCKET_MODE_DET_TRIGER");
                        return;
                    case 4:
                        if (PocketModeService.this.mSensorManager != null) {
                            PocketModeService.this.mSensorManager.unregisterListener(PocketModeService.this.mAcceleromererListener);
                        }
                        PocketModeService.this.mPocketModeAnalyzer.reset();
                        VLog.d(PocketModeService.TAG, "MSG_POCKET_STOP_ACC_DET");
                        return;
                    case 5:
                        return;
                    case 6:
                        boolean result = PocketModeService.this.getDataFromI2c();
                        if (!result) {
                            VLog.d(PocketModeService.TAG, "get data error" + result);
                            return;
                        }
                        PocketModeService.this.getdataCnt++;
                        PocketModeService.this.mPocketModeAnalyzer.judge_one(PocketModeService.this.data_x, PocketModeService.this.data_y, PocketModeService.this.data_z);
                        VLog.d(PocketModeService.TAG, "getdataCnt:" + PocketModeService.this.getdataCnt);
                        if (PocketModeService.this.getdataCnt != PocketModeService.this.Totalcnt && PocketModeService.this.getdataCnt <= 31) {
                            synchronized (PocketModeService.mObjectLock) {
                                if (PocketModeService.this.mServiceHandler != null) {
                                    if (PocketModeService.productModel != null && (PocketModeService.productModel.equals("PD1227B") || PocketModeService.productModel.equals("PD1227BT") || PocketModeService.productModel.equals("PD1227BW") || PocketModeService.productModel.equals("PD1227T") || PocketModeService.productModel.equals("TD1305") || PocketModeService.productModel.equals("PD1401L") || PocketModeService.productModel.equals("PD1401LG4"))) {
                                        PocketModeService.this.mServiceHandler.sendEmptyMessageDelayed(6, 25L);
                                    } else {
                                        PocketModeService.this.mServiceHandler.sendEmptyMessageDelayed(6, 18L);
                                    }
                                }
                            }
                            return;
                        }
                        VLog.d(PocketModeService.TAG, "Fianl data get:" + PocketModeService.this.getdataCnt);
                        PocketModeService.this.getdataCnt = 0;
                        PocketModeService.this.Totalcnt = 0;
                        return;
                    default:
                        return;
                }
            } catch (Exception e) {
                VLog.d(PocketModeService.TAG, "PocketModeServiceHandler handleMessage failed = " + e);
            }
            VLog.d(PocketModeService.TAG, "PocketModeServiceHandler handleMessage failed = " + e);
        }
    }

    private class PocketModeAnalyzer {
        private static final int gsensorNum = 30;
        private int authCnt;
        public int authStep;
        private int data_debounce;
        private int phone_up_count;
        private int mFinalStateCnt = 0;
        private boolean mflag = true;
        private float minX = 0.0f;
        private float maxX = 0.0f;
        private float minY = 0.0f;
        private float maxY = 0.0f;
        private float minZ = 0.0f;
        private float maxZ = 0.0f;
        private int phone_negative = 0;
        private int data_negative = 0;
        private float xMaxValue = 0.0f;
        private float xMinValue = 0.0f;
        private float yMaxValue = 0.0f;
        private float yMinValue = 0.0f;
        private float zMaxValue = 10.0f;
        private float zMinValue = 10.0f;
        private boolean judgeflag = true;
        private float lastvalueZ = 0.0f;
        private float lastxyz = -4096.0f;
        private float countxyz = -4096.0f;
        private int errNum = 0;
        private float[] gsensorDataMin = new float[3];
        private float[] gsensorDataMax = new float[3];
        private float[][] gsensorData = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 30, 3);

        public PocketModeAnalyzer() {
        }

        public void reset() {
            this.mFinalStateCnt = 0;
            this.authCnt = 0;
            this.authStep = 0;
            this.mFinalStateCnt = 0;
            PocketModeService.this.isAuthWorking = false;
            this.judgeflag = true;
            this.phone_up_count = 0;
            this.data_debounce = 0;
            this.mflag = true;
            this.lastxyz = -4096.0f;
            this.countxyz = -4096.0f;
            this.minX = 0.0f;
            this.maxX = 0.0f;
            this.minY = 0.0f;
            this.maxY = 0.0f;
            this.minZ = 0.0f;
            this.maxZ = 0.0f;
            this.phone_negative = 0;
            this.data_negative = 0;
            this.errNum = 0;
            for (int i = 0; i < 30; i++) {
                for (int j = 0; j < 3; j++) {
                    this.gsensorData[i][j] = 0.0f;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judge_one(float x, float y, float z) {
            float xyTotalValue = (x * x) + (y * y) + (z * z);
            VLog.d(PocketModeService.TAG, " xyTotalValue: " + xyTotalValue + " event.values[0]: " + x + " event.values[1]: " + y + " event.values[2]: " + z);
            if (this.authStep == 2 && this.judgeflag) {
                this.xMaxValue = x;
                this.xMinValue = x;
                this.yMaxValue = y;
                this.yMinValue = y;
                this.zMaxValue = z;
                this.zMinValue = z;
            }
            if (this.errNum < 5) {
                this.errNum++;
            } else {
                for (int i = 29; i > 0; i--) {
                    for (int j = 0; j < 3; j++) {
                        this.gsensorData[i][j] = this.gsensorData[i - 1][j];
                    }
                }
                this.gsensorData[0][0] = x;
                this.gsensorData[0][1] = y;
                this.gsensorData[0][2] = z;
            }
            switch (this.authStep) {
                case 0:
                    this.authStep = 1;
                    break;
                case 1:
                    if (Math.abs(z) < 15.0f) {
                        this.authCnt++;
                    } else {
                        this.authCnt = 0;
                    }
                    if (this.authCnt >= 3) {
                        this.authStep = 2;
                        this.authCnt = 0;
                        break;
                    }
                    break;
                case 2:
                    if (this.authCnt < 3) {
                        if (z > this.lastvalueZ) {
                            this.authCnt++;
                        } else {
                            this.authCnt = 0;
                        }
                    }
                    if (this.xMaxValue < x) {
                        this.xMaxValue = x;
                    }
                    if (this.xMinValue > x) {
                        this.xMinValue = x;
                    }
                    if (this.yMaxValue < y) {
                        this.yMaxValue = y;
                    }
                    if (this.yMinValue > y) {
                        this.yMinValue = y;
                    }
                    if (this.zMaxValue < z) {
                        this.zMaxValue = z;
                    }
                    if (this.zMinValue > z) {
                        this.zMinValue = z;
                    }
                    this.judgeflag = false;
                    if (this.authCnt >= 2 && this.zMaxValue - this.zMinValue > 0.2d) {
                        this.authStep = 3;
                        this.judgeflag = true;
                        this.authCnt = 0;
                        break;
                    }
                    break;
                case 3:
                    if (x > -6.5d && x < 6.5d && y > -3.0f && y < 10.0f && z > 2.0f && z < 12.0f) {
                        this.mFinalStateCnt++;
                        if (this.mFinalStateCnt >= 5) {
                            for (int p = 0; p < 3; p++) {
                                this.gsensorDataMin[p] = this.gsensorData[0][p];
                                this.gsensorDataMax[p] = this.gsensorData[0][p];
                            }
                            for (int m = 1; m < 30 && (this.gsensorData[m][0] != 0.0f || this.gsensorData[m][1] != 0.0f || this.gsensorData[m][2] != 0.0f); m++) {
                                for (int n = 0; n < 3; n++) {
                                    if (this.gsensorData[m][n] < this.gsensorDataMin[n]) {
                                        this.gsensorDataMin[n] = this.gsensorData[m][n];
                                    }
                                    if (this.gsensorData[m][n] > this.gsensorDataMax[n]) {
                                        this.gsensorDataMax[n] = this.gsensorData[m][n];
                                    }
                                }
                            }
                            if (this.gsensorDataMax[0] - this.gsensorDataMin[0] > 1.5d || this.gsensorDataMax[1] - this.gsensorDataMin[1] > 1.5d || this.gsensorDataMax[2] - this.gsensorDataMin[2] > 1.5d) {
                                if (PocketModeService.this.mServiceHandler != null) {
                                    SensorManager unused = PocketModeService.this.mSensorManager;
                                    synchronized (PocketModeService.mObjectLock) {
                                        if (PocketModeService.this.mServiceHandler != null) {
                                            PocketModeService.this.mServiceHandler.sendEmptyMessage(3);
                                        }
                                    }
                                }
                                this.authStep = 4;
                                PocketModeService.this.Totalcnt = PocketModeService.this.getdataCnt;
                                break;
                            }
                        }
                    } else {
                        this.mFinalStateCnt = 0;
                        break;
                    }
                    break;
            }
            this.lastvalueZ = z;
            VLog.d(PocketModeService.TAG, "fifo auth step" + this.authStep + ",cnt:" + this.authCnt + "mFinalStateCnt:" + this.mFinalStateCnt + "phone_up_count: " + this.phone_up_count);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judge(SensorEvent event) {
            if (event.sensor.getType() == 1) {
                float xyTotalValue = (event.values[0] * event.values[0]) + (event.values[1] * event.values[1]);
                VLog.d(PocketModeService.TAG, " xyTotalValue: " + xyTotalValue + " event.values[0]: " + event.values[0] + " event.values[1]: " + event.values[1] + " event.values[2]: " + event.values[2]);
                if (this.authStep == 2 && this.judgeflag) {
                    this.xMaxValue = event.values[0];
                    this.xMinValue = event.values[0];
                    this.yMaxValue = event.values[1];
                    this.yMinValue = event.values[1];
                    this.zMaxValue = event.values[2];
                    this.zMinValue = event.values[2];
                }
                switch (this.authStep) {
                    case 0:
                        if (Math.abs(event.values[2]) < 10.0f && (Math.abs(event.values[0]) > 5.0f || Math.abs(event.values[1]) > 5.0f)) {
                            this.authCnt++;
                        } else {
                            this.authCnt = 0;
                        }
                        if (this.authCnt >= 4) {
                            this.authStep = 1;
                            this.authCnt = 0;
                            break;
                        }
                        break;
                    case 1:
                        if (Math.abs(event.values[2]) < 15.0f && (Math.abs(event.values[0]) > 1.0f || Math.abs(event.values[1]) > 1.0f)) {
                            this.authCnt++;
                        } else {
                            this.authCnt = 0;
                        }
                        if (this.authCnt >= 3) {
                            this.authStep = 2;
                            this.authCnt = 0;
                            break;
                        }
                        break;
                    case 2:
                        if (this.authCnt < 3) {
                            if (event.values[2] > this.lastvalueZ) {
                                this.authCnt++;
                            } else {
                                this.authCnt = 0;
                            }
                        }
                        if (this.xMaxValue < event.values[0]) {
                            this.xMaxValue = event.values[0];
                        }
                        if (this.xMinValue > event.values[0]) {
                            this.xMinValue = event.values[0];
                        }
                        if (this.yMaxValue < event.values[1]) {
                            this.yMaxValue = event.values[1];
                        }
                        if (this.yMinValue > event.values[1]) {
                            this.yMinValue = event.values[1];
                        }
                        if (this.zMaxValue < event.values[2]) {
                            this.zMaxValue = event.values[2];
                        }
                        if (this.zMinValue > event.values[2]) {
                            this.zMinValue = event.values[2];
                        }
                        this.judgeflag = false;
                        VLog.d(PocketModeService.TAG, "(zMaxValue-zMinValue): " + (this.zMaxValue - this.zMinValue));
                        if (this.authCnt >= 3 && this.zMaxValue - this.zMinValue > 0.2d) {
                            this.authStep = 3;
                            this.judgeflag = true;
                            this.authCnt = 0;
                            break;
                        }
                        break;
                    case 3:
                        if (event.values[0] > -6.5d && event.values[0] < 6.5d && event.values[1] > -3.0f && event.values[1] < 10.0f && event.values[2] > 2.0f && event.values[2] < 12.0f) {
                            this.mFinalStateCnt++;
                            if (this.mFinalStateCnt == 5) {
                                if (PocketModeService.this.mServiceHandler != null && this.authStep == 3) {
                                    if (PocketModeService.this.mSensorManager != null) {
                                        PocketModeService.this.mSensorManager.unregisterListener(PocketModeService.this.mAcceleromererListener);
                                    }
                                    synchronized (PocketModeService.mObjectLock) {
                                        if (PocketModeService.this.mServiceHandler != null) {
                                            PocketModeService.this.mServiceHandler.sendEmptyMessage(3);
                                        }
                                    }
                                }
                                this.authStep = 4;
                                break;
                            }
                        } else {
                            this.mFinalStateCnt = 0;
                            break;
                        }
                        break;
                }
                this.lastvalueZ = event.values[2];
                VLog.d(PocketModeService.TAG, "judge gsensor data:" + event.values[0] + "," + event.values[1] + "," + event.values[2] + "," + this.mFinalStateCnt);
                VLog.d(PocketModeService.TAG, "fifo auth step" + this.authStep + ",cnt:" + this.authCnt + "mFinalStateCnt:" + this.mFinalStateCnt);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judgewithoutfifo(SensorEvent event) {
            float xyz;
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            if (PocketModeService.productModel != null && AllConfig.mIsArchADSP) {
                xyz = (float) ((9.81d - Math.sqrt(((x * x) + (y * y)) + (z * z))) - 0.6d);
            } else {
                xyz = (float) ((9.81d - Math.sqrt(((x * x) + (y * y)) + (z * z))) - 0.2d);
            }
            VLog.d(PocketModeService.TAG, "x " + x + " y " + y + " z " + z + " xyz " + xyz + " mflag " + this.mflag + " authStep " + this.authStep + " phone_up_count " + this.phone_up_count + " data_debounce " + this.data_debounce);
            if (this.mflag) {
                this.mflag = false;
                this.minX = x;
                this.maxX = x;
                this.minY = y;
                this.maxY = y;
                this.minZ = z;
                this.maxZ = z;
            }
            if (this.minX > x) {
                this.minX = x;
            }
            if (this.minY > y) {
                this.minY = y;
            }
            if (this.minZ > z) {
                this.minZ = z;
            }
            if (this.maxX < x) {
                this.maxX = x;
            }
            if (this.maxY < y) {
                this.maxY = y;
            }
            if (this.maxZ < z) {
                this.maxZ = z;
            }
            if (this.authStep == 0 && (xyz > 0.3d || xyz < -0.3d)) {
                this.authStep = 1;
            }
            if (this.authStep == 1) {
                if (xyz > 0.0d) {
                    this.phone_up_count++;
                    if (this.phone_up_count >= 3) {
                        this.phone_up_count = 0;
                        this.data_debounce = 0;
                        this.authStep = 2;
                    }
                } else {
                    this.data_debounce++;
                    if (this.data_debounce > 1) {
                        this.phone_up_count = 0;
                        this.data_debounce = 0;
                    }
                }
                if (xyz < 0.0d) {
                    this.phone_negative++;
                    if (this.phone_negative >= 3) {
                        this.phone_negative = 0;
                        this.data_negative = 0;
                        this.authStep = 3;
                    }
                } else {
                    this.data_negative++;
                    if (this.data_negative > 1) {
                        this.phone_negative = 0;
                        this.data_negative = 0;
                    }
                }
            }
            if (this.authStep == 2) {
                if (xyz < 0.0d) {
                    this.phone_up_count++;
                    if (this.phone_up_count >= 3) {
                        this.phone_up_count = 0;
                        this.data_debounce = 0;
                        this.authStep = 3;
                    }
                } else {
                    this.data_debounce++;
                    if (this.data_debounce > 1) {
                        this.phone_up_count = 0;
                        this.data_debounce = 0;
                    }
                }
            }
            if (this.authStep == 3) {
                if (x > -6.6d && x < 6.6d && y > -3.0d && y < 10.0d && z > 2.0d && z < 12.0d) {
                    this.phone_up_count++;
                    if (this.phone_up_count >= 3) {
                        this.phone_up_count = 0;
                        this.data_debounce = 0;
                        this.authStep = 4;
                    }
                } else {
                    this.data_debounce++;
                    if (this.data_debounce > 1) {
                        this.phone_up_count = 0;
                        this.data_debounce = 0;
                    }
                }
            }
            if (this.authStep == 4 && this.maxX - this.minX > 0.5d && this.maxY - this.minY > 0.5d && this.maxZ - this.minZ > 0.5d && ((this.maxX - this.minX > 1.0d || this.maxY - this.minY > 1.0d || this.maxZ - this.minZ > 1.0d) && PocketModeService.this.mServiceHandler != null)) {
                synchronized (PocketModeService.mObjectLock) {
                    if (PocketModeService.this.mServiceHandler != null) {
                        PocketModeService.this.mServiceHandler.sendEmptyMessage(3);
                    }
                }
                if (PocketModeService.this.mSensorManager != null) {
                    PocketModeService.this.mSensorManager.unregisterListener(PocketModeService.this.mAcceleromererListener);
                }
            }
            VLog.d(PocketModeService.TAG, "judgewithoutfifo authStep: " + this.authStep + " phone_up_count: " + this.phone_up_count + " data_negative " + this.data_negative);
        }
    }

    public static PocketModeService getInstance() {
        return mSinglePocketModeService;
    }

    private PocketModeService() {
        this.mVivoSensorTest = null;
        this.mAcceleromererListener = new MotionSensorEventListener();
        this.mProximityListener = new MotionSensorEventListener();
        if (productModel != null && AllConfig.mIsArchADSP) {
            this.mVivoSensorTest = VivoSensorTest.getInstance();
        }
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService ");
        if (!this.isPocketModeWorking) {
            this.mContext = context;
            this.isPocketModeWorking = true;
            this.mCallBackHandler = handler;
            this.mPocketModeAnalyzer.reset();
            this.mServiceHandler = new PocketModeServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            this.pm = (PowerManager) this.mContext.getSystemService("power");
            this.mAWakeLock = this.pm.newWakeLock(1, TAG);
            this.mSWakeLock = this.pm.newWakeLock(805306394, TAG);
            if (this.mSensorManager != null) {
                this.mSensorManager.registerListener(this.mProximityListener, this.mSensorManager.getDefaultSensor(8), RefreshRateRequester.ANIMATION_PRIORITY);
                this.last_prox = -1;
                VLog.d(TAG, "startMotionRecognitionService last_prox = " + this.last_prox);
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
        Message msg = Message.obtain();
        msg.what = 2;
        if (this.mServiceHandler != null) {
            this.mServiceHandler.sendMessage(msg);
        }
        VLog.d(TAG, "stopMotionRecognitionService " + this.isPocketModeWorking);
        if (this.isPocketModeWorking) {
            this.isPocketModeWorking = false;
            this.mServiceHandler.removeMessages(4);
            synchronized (mObjectLock) {
                this.mCallBackHandler = null;
                this.mServiceHandler = null;
            }
            if (this.mSensorManager != null) {
                this.mSensorManager.unregisterListener(this.mAcceleromererListener);
                this.mSensorManager.unregisterListener(this.mProximityListener);
            }
            this.mSensorManager = null;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean getDataFromI2c() throws IOException {
        String data = null;
        float pocke_x = 0.0f;
        float pocke_y = 0.0f;
        float pocke_z = 0.0f;
        try {
            data = readFile("/sys/bus/platform/drivers/gsensor/data");
        } catch (Exception e) {
            VLog.d(TAG, "readFileByline:" + e.getMessage());
        }
        if (data != null) {
            String[] out = data.split(" ");
            if (out == null) {
                VLog.d(TAG, "out null");
                return false;
            }
            try {
                pocke_x = Float.parseFloat(out[0]) / 1000.0f;
                pocke_y = Float.parseFloat(out[1]) / 1000.0f;
                pocke_z = Float.parseFloat(out[2]) / 1000.0f;
                this.data_x = pocke_x;
                this.data_y = pocke_y;
                this.data_z = pocke_z;
            } catch (Exception e2) {
                VLog.d(TAG, "pocke_x" + pocke_x + "pocke_y" + pocke_y + "pocke_z" + pocke_z);
                VLog.d(TAG, "data error");
                return false;
            }
        }
        return true;
    }
}
