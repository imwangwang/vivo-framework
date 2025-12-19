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
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import vivo.app.VivoFrameworkFactory;
import vivo.app.proxcali.AbsVivoProxCaliManager;

/* loaded from: classes.dex */
public final class ScreenOffWakeupService implements IMotionRecognitionService {
    private static final int AIROPERATION_TYPE_SCREEN_OFF_WAKEUP = 1;
    private static final int DATA_COUNT = 6;
    private static final String HALL_STATE_PATH = "/sys/class/switch/hall/state";
    private static final int MSG_PROXIMITY_PARAM_DISABLE = 8;
    private static final int MSG_PROXIMITY_PARAM_ENABLE = 7;
    private static final int MSG_SCREEN_OFF_WAKEUP_DET_START = 1;
    private static final int MSG_SCREEN_OFF_WAKEUP_DET_STOP = 2;
    private static final int MSG_SCREEN_OFF_WAKEUP_DET_TRIGER = 3;
    private static final int MSG_SCREEN_OFF_WAKEUP_Get_AccData = 5;
    private static final int MSG_SCREEN_OFF_WAKEUP_STOP_ACC_DET = 4;
    private static final int MSG_SCREEN_OFF_WAKEUP_TEM_RESET_DET = 6;
    private static final String TAG = "ScreenOffWakeupService";
    private static final int TRIGGERED = 0;
    private static final float TYPICAL_PROXIMITY_THRESHOLD = 5.0f;
    private static final int UNTRIGGERED_FOR_NEAR_TO_FAR_TOO_LONG = 2;
    private static final int UNTRIGGERED_FOR_NOT_IN_RIGHT_GESTURE = 1;
    private MotionSensorEventListener mAcceleromererListener;
    private SensorData[] mData;
    private MotionSensorEventListener mProximityListener;
    private Sensor mProximitySensor;
    private SensorManager mSensorManager;
    private static ScreenOffWakeupService mSingleScreenOffWakeupService = new ScreenOffWakeupService();
    private static boolean DBG = true;
    private static int newState = 1;
    private static String QCOM_PLATFORM = "QCOM";
    private static String MTK_PLATFORM = "MTK";
    private static String PLATFORM_TAG = "ro.vivo.product.solution";
    private static int datacount = 0;
    private static int registerstate = 0;
    private static final Object mObjectLock = new Object();
    private boolean isScreenOffWakeupWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Handler getAccDataHandler = null;
    private Context mContext = null;
    private PowerManager pm = null;
    private PowerManager.WakeLock mAWakeLock = null;
    private PowerManager.WakeLock mBWakeLock = null;
    private boolean isAuthWorking = false;
    private VivoSensorTest mVivoSensorTest = null;
    private ScreenOffWakeupAnalyzer mScreenOffWakeupAnalyzer = new ScreenOffWakeupAnalyzer();
    private ProximityAnalyzer mProximityAnalyzer = new ProximityAnalyzer();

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
                    if (ScreenOffWakeupService.registerstate == 1) {
                        ScreenOffWakeupService.datacount++;
                        if (ScreenOffWakeupService.datacount > 2) {
                            ScreenOffWakeupService.this.mScreenOffWakeupAnalyzer.judge(event);
                        }
                        if (ScreenOffWakeupService.datacount > 6) {
                            synchronized (ScreenOffWakeupService.mObjectLock) {
                                if (ScreenOffWakeupService.this.mServiceHandler != null) {
                                    ScreenOffWakeupService.this.mServiceHandler.sendEmptyMessageDelayed(4, 0L);
                                }
                            }
                            return;
                        }
                        return;
                    }
                    return;
                case 8:
                case 32:
                    ScreenOffWakeupService.this.mProximityAnalyzer.judge(event);
                    return;
                default:
                    return;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class ScreenOffWakeupServiceHandler extends Handler {
        public ScreenOffWakeupServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws IOException {
            switch (msg.what) {
                case 1:
                    VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_DET_START");
                    return;
                case 2:
                    VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_DET_STOP");
                    return;
                case 3:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(8);
                    smsg.obj = IntegerActionType;
                    if (ScreenOffWakeupService.this.mCallBackHandler != null) {
                        ScreenOffWakeupService.this.mCallBackHandler.sendMessage(smsg);
                    }
                    VLog.d(ScreenOffWakeupService.TAG, "isScreenOffWakeupWorking=====2:" + ScreenOffWakeupService.this.isScreenOffWakeupWorking);
                    synchronized (ScreenOffWakeupService.mObjectLock) {
                        if (ScreenOffWakeupService.this.mServiceHandler != null && ScreenOffWakeupService.this.isScreenOffWakeupWorking) {
                            VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_DET_TRIGER");
                            if (ScreenOffWakeupService.this.mServiceHandler != null) {
                                ScreenOffWakeupService.this.mServiceHandler.removeMessages(4);
                                ScreenOffWakeupService.this.mServiceHandler.sendEmptyMessage(4);
                            }
                        }
                    }
                    VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_DET_TRIGER");
                    return;
                case 4:
                    if (ScreenOffWakeupService.this.mSensorManager != null && ScreenOffWakeupService.registerstate == 1) {
                        ScreenOffWakeupService.this.mSensorManager.unregisterListener(ScreenOffWakeupService.this.mAcceleromererListener);
                        ScreenOffWakeupService.registerstate = 0;
                    }
                    ScreenOffWakeupService.this.mScreenOffWakeupAnalyzer.reset();
                    ScreenOffWakeupService.this.mProximityAnalyzer.reset();
                    VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_STOP_ACC_DET");
                    return;
                case 5:
                    ScreenOffWakeupService.this.mScreenOffWakeupAnalyzer.judge();
                    return;
                case 6:
                    ScreenOffWakeupService.this.mProximityAnalyzer.temreset();
                    return;
                case 7:
                case 8:
                    try {
                        AbsVivoProxCaliManager mVivoProxCaliManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoProxCaliManager();
                        mVivoProxCaliManager.changeProximityParam(msg.arg1 == 1, 8);
                        return;
                    } catch (Exception e) {
                        VLog.d(ScreenOffWakeupService.TAG, "Failed in changeProximityParam");
                        return;
                    }
                default:
                    return;
            }
        }
    }

    private class ScreenOffWakeupAnalyzer {
        private int authCnt;
        public int authStep;
        private int mFinalStateCnt = 0;

        public ScreenOffWakeupAnalyzer() {
        }

        public void reset() {
            this.mFinalStateCnt = 0;
            this.authCnt = 0;
            this.authStep = 0;
            ScreenOffWakeupService.this.isAuthWorking = false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judge() throws IOException {
            float x = 0.0f;
            float y = 0.0f;
            float z = 0.0f;
            float[] mAccSensorVal = new float[3];
            float[] DefBase_digit = new float[3];
            float[] MinBase_digit = new float[3];
            float[] MaxBase_digit = new float[3];
            String data = null;
            SystemProperties.get("ro.product.model.bbk", (String) null);
            if (AllConfig.mIsArchADSP) {
                SensorTestResult vivo_result = new SensorTestResult();
                int[] arg = {1};
                if (ScreenOffWakeupService.this.mVivoSensorTest != null && ScreenOffWakeupService.this.mVivoSensorTest.vivoSensorTest(49, vivo_result, arg, 1) == 0) {
                    data = "1";
                    vivo_result.getAllTestResult(mAccSensorVal, DefBase_digit, MinBase_digit, MaxBase_digit);
                }
                if (data != null) {
                    x = mAccSensorVal[0] / 100.0f;
                    y = mAccSensorVal[1] / 100.0f;
                    z = mAccSensorVal[2] / 100.0f;
                }
            } else {
                SystemProperties.get(ScreenOffWakeupService.PLATFORM_TAG);
                try {
                    if (!AllConfig.mIsArchADSP) {
                        data = ScreenOffWakeupService.readFileByline("/sys/bus/platform/drivers/gsensor/data");
                    }
                } catch (Exception e) {
                    VLog.d(ScreenOffWakeupService.TAG, "readFileByline:" + e.getMessage());
                }
                if (data != null) {
                    String[] out = data.split(" ");
                    if (!AllConfig.mIsArchADSP) {
                        if (out != null) {
                            try {
                                x = Float.parseFloat(out[0].trim()) / 1000.0f;
                                y = Float.parseFloat(out[1].trim()) / 1000.0f;
                                z = Float.parseFloat(out[2].trim()) / 1000.0f;
                            } catch (Exception e2) {
                                VLog.d(ScreenOffWakeupService.TAG, "data error");
                            }
                        } else {
                            VLog.d(ScreenOffWakeupService.TAG, "out null");
                        }
                    } else if (out != null) {
                        try {
                            x = Float.parseFloat(out[0].trim()) / 100000.0f;
                            y = Float.parseFloat(out[1].trim()) / 100000.0f;
                            z = Float.parseFloat(out[2].trim()) / 100000.0f;
                        } catch (Exception e3) {
                            VLog.d(ScreenOffWakeupService.TAG, "data error");
                        }
                    } else {
                        VLog.d(ScreenOffWakeupService.TAG, "out null");
                    }
                }
            }
            VLog.d(ScreenOffWakeupService.TAG, "x:" + x + "y:" + y + "z:" + z);
            switch (this.authStep) {
                case 0:
                    if (Math.abs(x) >= 4.0f || Math.abs(y) >= 4.0f || Math.abs(z) <= 8.0f) {
                        this.authCnt = 0;
                    } else {
                        this.authCnt++;
                    }
                    VLog.d(ScreenOffWakeupService.TAG, "==============authCnt:" + this.authCnt);
                    if (this.authCnt >= 2) {
                        this.authStep = 1;
                        this.authCnt = 0;
                        break;
                    }
                    break;
                case 1:
                    if (ScreenOffWakeupService.this.mServiceHandler != null) {
                        if (ScreenOffWakeupService.this.mBWakeLock != null && !ScreenOffWakeupService.this.mBWakeLock.isHeld()) {
                            VLog.d(ScreenOffWakeupService.TAG, "mBWakeLock acquire");
                            ScreenOffWakeupService.this.mBWakeLock.acquire(3000L);
                        }
                        if (ScreenOffWakeupService.this.mSensorManager != null && ScreenOffWakeupService.registerstate == 1) {
                            ScreenOffWakeupService.this.mSensorManager.unregisterListener(ScreenOffWakeupService.this.mAcceleromererListener);
                            ScreenOffWakeupService.registerstate = 0;
                        }
                        VLog.d(ScreenOffWakeupService.TAG, "isScreenOffWakeupWorking=====1:" + ScreenOffWakeupService.this.isScreenOffWakeupWorking);
                        synchronized (ScreenOffWakeupService.mObjectLock) {
                            if (ScreenOffWakeupService.this.mServiceHandler != null && ScreenOffWakeupService.this.isScreenOffWakeupWorking) {
                                VLog.d(ScreenOffWakeupService.TAG, "mServiceHandler can  TRIGER");
                                ScreenOffWakeupService.this.mServiceHandler.sendEmptyMessage(3);
                            } else {
                                VLog.d(ScreenOffWakeupService.TAG, "mServiceHandler is NULL");
                            }
                        }
                    }
                    this.authStep = 2;
                    break;
            }
            VLog.d(ScreenOffWakeupService.TAG, "authStep" + this.authStep + ",cnt:" + this.authCnt);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judge(SensorEvent event) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            VLog.d(ScreenOffWakeupService.TAG, "x:" + x + "y:" + y + "z:" + z);
            switch (this.authStep) {
                case 0:
                    if (Math.abs(x) < 4.0f && Math.abs(y) < 4.0f && Math.abs(z) > 8.0f) {
                        this.authCnt++;
                    } else {
                        this.authCnt = 0;
                    }
                    VLog.d(ScreenOffWakeupService.TAG, "authCnt:" + this.authCnt);
                    if (this.authCnt >= 2) {
                        this.authStep = 1;
                        this.authCnt = 0;
                        break;
                    }
                    break;
                case 1:
                    if (ScreenOffWakeupService.this.mServiceHandler != null) {
                        if (ScreenOffWakeupService.this.mBWakeLock != null && !ScreenOffWakeupService.this.mBWakeLock.isHeld()) {
                            VLog.d(ScreenOffWakeupService.TAG, "mBWakeLock acquire");
                            ScreenOffWakeupService.this.mBWakeLock.acquire(3000L);
                        }
                        if (ScreenOffWakeupService.this.mSensorManager != null && ScreenOffWakeupService.registerstate == 1) {
                            ScreenOffWakeupService.this.mSensorManager.unregisterListener(ScreenOffWakeupService.this.mAcceleromererListener);
                            ScreenOffWakeupService.registerstate = 0;
                        }
                        VLog.d(ScreenOffWakeupService.TAG, "isScreenOffWakeupWorking:" + ScreenOffWakeupService.this.isScreenOffWakeupWorking);
                        synchronized (ScreenOffWakeupService.mObjectLock) {
                            if (ScreenOffWakeupService.this.mServiceHandler != null && ScreenOffWakeupService.this.isScreenOffWakeupWorking) {
                                VLog.d(ScreenOffWakeupService.TAG, "mServiceHandler can  TRIGER");
                                ScreenOffWakeupService.this.mServiceHandler.sendEmptyMessage(3);
                            } else {
                                VLog.d(ScreenOffWakeupService.TAG, "mServiceHandler is NULL");
                            }
                        }
                    }
                    this.authStep = 2;
                    break;
            }
            VLog.d(ScreenOffWakeupService.TAG, "authStep" + this.authStep + ",cnt:" + this.authCnt);
        }
    }

    private class ProximityAnalyzer {
        private int last_prox = -1;
        private int last_prox1 = -1;
        private int last_prox2 = -1;
        private int last_prox3 = -1;
        private int last_prox4 = -1;
        private int logic_value = -1;
        private int proximityStep = 1;
        private long mUpTime = 0;
        private long mUpTime1 = 0;
        private long mDownTime = 0;
        private long mDownTime1 = 0;
        private long mStartTime = 0;

        public ProximityAnalyzer() {
        }

        public void reset() {
            this.last_prox = -1;
            this.last_prox1 = -1;
            this.last_prox2 = -1;
            this.last_prox3 = -1;
            this.last_prox4 = -1;
            this.logic_value = -1;
            this.proximityStep = 1;
            this.mUpTime = 0L;
            this.mUpTime1 = 0L;
            this.mDownTime = 0L;
            this.mDownTime1 = 0L;
            this.mStartTime = 0L;
        }

        public void temreset() {
            this.last_prox = 1;
            this.proximityStep = 1;
            this.mUpTime = 0L;
            this.mUpTime1 = 0L;
            this.mDownTime = 0L;
            this.mDownTime1 = 0L;
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        public void judge(SensorEvent event) {
            float mProximityThreshold;
            char[] buffer;
            FileReader file;
            if (event.sensor.getType() == 32 || event.sensor.getType() == 8) {
                if (ScreenOffWakeupService.this.mSensorManager == null && ScreenOffWakeupService.this.mContext != null) {
                    ScreenOffWakeupService.this.mSensorManager = (SensorManager) ScreenOffWakeupService.this.mContext.getSystemService("sensor");
                }
                if (ScreenOffWakeupService.this.mSensorManager != null) {
                    ScreenOffWakeupService.this.mProximitySensor = ScreenOffWakeupService.this.mSensorManager.getDefaultSensor(8);
                }
                if (ScreenOffWakeupService.this.mProximitySensor == null) {
                    mProximityThreshold = 0.0f;
                } else {
                    float mProximityThreshold2 = Math.min(ScreenOffWakeupService.this.mProximitySensor.getMaximumRange(), ScreenOffWakeupService.TYPICAL_PROXIMITY_THRESHOLD);
                    mProximityThreshold = mProximityThreshold2;
                }
                this.logic_value = (event.values[0] < 0.0f || event.values[0] >= mProximityThreshold) ? 1 : 0;
                try {
                    buffer = new char[1024];
                    file = new FileReader(ScreenOffWakeupService.HALL_STATE_PATH);
                } catch (FileNotFoundException e) {
                    VLog.w(ScreenOffWakeupService.TAG, "This kernel does not have hall support");
                } catch (Exception e2) {
                    VLog.e(ScreenOffWakeupService.TAG, "", e2);
                }
                try {
                    int len = file.read(buffer, 0, 1024);
                    ScreenOffWakeupService.newState = Integer.valueOf(new String(buffer, 0, len).trim()).intValue();
                    file.close();
                    VLog.d(ScreenOffWakeupService.TAG, "newState:" + ScreenOffWakeupService.newState);
                    if (ScreenOffWakeupService.newState == 0) {
                        this.logic_value = 0;
                        ScreenOffWakeupService.newState = 1;
                    }
                    if (this.logic_value != this.last_prox) {
                        VLog.d("screenoff", "logic_value:" + this.logic_value + "last_prox:" + this.last_prox + "last_prox1:" + this.last_prox1);
                    }
                    switch (this.proximityStep) {
                        case 1:
                            if (this.logic_value == 0 && this.last_prox == 1) {
                                this.mDownTime = event.timestamp / 1000000;
                                this.proximityStep = 2;
                            }
                            this.last_prox4 = this.last_prox3;
                            this.last_prox3 = this.last_prox2;
                            this.last_prox2 = this.last_prox1;
                            this.last_prox1 = this.last_prox;
                            this.last_prox = this.logic_value;
                            this.mStartTime = event.timestamp / 1000000;
                        case 2:
                            if (this.logic_value == 1) {
                                this.mUpTime = event.timestamp / 1000000;
                                VLog.d(ScreenOffWakeupService.TAG, "mUpTime:" + this.mUpTime + "mUpTime-mDownTime:" + (this.mUpTime - this.mDownTime) + "proximityStep:" + this.proximityStep);
                                if (this.mUpTime - this.mDownTime < 1000) {
                                    this.proximityStep = 3;
                                    break;
                                } else {
                                    this.proximityStep = 1;
                                    VLog.d(ScreenOffWakeupService.TAG, "down time too long, return.");
                                    this.last_prox1 = this.last_prox;
                                    this.last_prox = this.logic_value;
                                    this.mStartTime = event.timestamp / 1000000;
                                    return;
                                }
                            } else if (this.logic_value == 0) {
                                this.mDownTime1 = event.timestamp / 1000000;
                                if (this.mDownTime1 - this.mDownTime > 1000) {
                                    this.proximityStep = 1;
                                    VLog.d(ScreenOffWakeupService.TAG, "down time too long, return.");
                                    break;
                                }
                            }
                            break;
                        case 3:
                            break;
                        default:
                            this.last_prox4 = this.last_prox3;
                            this.last_prox3 = this.last_prox2;
                            this.last_prox2 = this.last_prox1;
                            this.last_prox1 = this.last_prox;
                            this.last_prox = this.logic_value;
                            this.mStartTime = event.timestamp / 1000000;
                    }
                    if (!ScreenOffWakeupService.this.isAuthWorking && this.proximityStep == 3) {
                        if (ScreenOffWakeupService.this.mAWakeLock != null && !ScreenOffWakeupService.this.mAWakeLock.isHeld()) {
                            VLog.d(ScreenOffWakeupService.TAG, "mAWakeLock acquire");
                            ScreenOffWakeupService.this.mAWakeLock.acquire(500L);
                        }
                        ScreenOffWakeupService.this.isAuthWorking = true;
                        VLog.d(ScreenOffWakeupService.TAG, "registerListener mAcceleromererListener");
                        if (AllConfig.mScreenOffWakeupDeviceNode) {
                            Message msg = Message.obtain();
                            msg.what = 5;
                            synchronized (ScreenOffWakeupService.mObjectLock) {
                                if (ScreenOffWakeupService.this.getAccDataHandler != null) {
                                    VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_Get_AccData,3");
                                    for (int i = 0; i < 4; i++) {
                                        ScreenOffWakeupService.this.getAccDataHandler.sendEmptyMessageDelayed(5, (i + 1) * 100);
                                    }
                                }
                            }
                            synchronized (ScreenOffWakeupService.mObjectLock) {
                                if (ScreenOffWakeupService.this.mServiceHandler != null) {
                                    VLog.d(ScreenOffWakeupService.TAG, "MSG_SCREEN_OFF_WAKEUP_STOP_ACC_DET,500");
                                    ScreenOffWakeupService.this.mServiceHandler.sendEmptyMessageDelayed(4, 450L);
                                }
                            }
                        } else if (ScreenOffWakeupService.this.mSensorManager != null && ScreenOffWakeupService.registerstate == 0) {
                            ScreenOffWakeupService.this.mSensorManager.registerListener(ScreenOffWakeupService.this.mAcceleromererListener, ScreenOffWakeupService.this.mSensorManager.getDefaultSensor(1), 25000, ScreenOffWakeupService.this.mServiceHandler);
                            ScreenOffWakeupService.datacount = 0;
                            ScreenOffWakeupService.registerstate = 1;
                        }
                        this.proximityStep = 4;
                    }
                    this.last_prox4 = this.last_prox3;
                    this.last_prox3 = this.last_prox2;
                    this.last_prox2 = this.last_prox1;
                    this.last_prox1 = this.last_prox;
                    this.last_prox = this.logic_value;
                    this.mStartTime = event.timestamp / 1000000;
                } catch (Throwable th) {
                    file.close();
                    throw th;
                }
            }
        }
    }

    public static boolean isProximitySupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(8);
        return sensors.size() > 0;
    }

    public static boolean isProximityRawSupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(32);
        return sensors.size() > 0;
    }

    public static ScreenOffWakeupService getInstance() {
        return mSingleScreenOffWakeupService;
    }

    private ScreenOffWakeupService() {
        this.mAcceleromererListener = new MotionSensorEventListener();
        this.mProximityListener = new MotionSensorEventListener();
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService: " + this.isScreenOffWakeupWorking);
        if (!this.isScreenOffWakeupWorking) {
            this.mContext = context;
            registerstate = 0;
            this.isScreenOffWakeupWorking = true;
            this.mCallBackHandler = handler;
            this.mScreenOffWakeupAnalyzer.reset();
            this.mProximityAnalyzer.reset();
            this.mServiceHandler = new ScreenOffWakeupServiceHandler(handler.getLooper());
            this.getAccDataHandler = new ScreenOffWakeupServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            this.pm = (PowerManager) this.mContext.getSystemService("power");
            this.mAWakeLock = this.pm.newWakeLock(1, TAG);
            this.mBWakeLock = this.pm.newWakeLock(1, TAG);
            if (this.mSensorManager != null) {
                if (isProximitySupported(this.mContext)) {
                    this.mServiceHandler.removeMessages(7);
                    Message message = this.mServiceHandler.obtainMessage(7);
                    message.arg1 = 1;
                    this.mServiceHandler.sendMessage(message);
                    this.mSensorManager.registerListener(this.mProximityListener, this.mSensorManager.getDefaultSensor(8), RefreshRateRequester.ANIMATION_PRIORITY);
                    VLog.d(TAG, "registerListener TYPE_PROXIMITY");
                } else if (isProximityRawSupported(this.mContext)) {
                    this.mSensorManager.registerListener(this.mProximityListener, this.mSensorManager.getDefaultSensor(32), RefreshRateRequester.ANIMATION_PRIORITY);
                    VLog.d(TAG, "registerListener TYPE_PROXIMITY_RAW");
                } else {
                    VLog.d(TAG, "no proximity type support!");
                    return false;
                }
            }
        }
        Message msg = Message.obtain();
        msg.what = 1;
        synchronized (mObjectLock) {
            if (this.mServiceHandler != null) {
                this.mServiceHandler.sendMessage(msg);
            }
        }
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        Message msg = Message.obtain();
        msg.what = 2;
        synchronized (mObjectLock) {
            if (this.mServiceHandler != null) {
                this.mServiceHandler.sendMessage(msg);
            }
        }
        VLog.d(TAG, "stopMotionRecognitionService " + this.isScreenOffWakeupWorking);
        if (this.isScreenOffWakeupWorking) {
            this.isScreenOffWakeupWorking = false;
            synchronized (mObjectLock) {
                if (this.mServiceHandler != null) {
                    this.mServiceHandler.removeMessages(4);
                }
                if (this.mSensorManager != null && this.mServiceHandler != null) {
                    this.mServiceHandler.removeMessages(8);
                    Message message = this.mServiceHandler.obtainMessage(8);
                    message.arg1 = 0;
                    this.mServiceHandler.sendMessage(message);
                }
            }
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            synchronized (mObjectLock) {
                if (this.getAccDataHandler != null) {
                    this.getAccDataHandler.removeMessages(5);
                }
            }
            synchronized (mObjectLock) {
                this.getAccDataHandler = null;
            }
            if (this.mSensorManager != null && registerstate == 1) {
                this.mSensorManager.unregisterListener(this.mAcceleromererListener);
                registerstate = 0;
            }
            if (this.mSensorManager != null) {
                this.mSensorManager.unregisterListener(this.mProximityListener);
            }
            this.mSensorManager = null;
        }
        return true;
    }

    public static String readFileByline(String fileName) throws IOException {
        StringBuilder sb;
        File file = new File(fileName);
        BufferedReader reader = null;
        String tempString = null;
        try {
            try {
                reader = new BufferedReader(new FileReader(file));
                tempString = reader.readLine();
                try {
                    reader.close();
                } catch (IOException e) {
                    e1 = e;
                    sb = new StringBuilder();
                    VLog.d(RefreshRateRequester.ENGINEER_MODE_SCENE, sb.append("the readFileByline is:").append(e1.getMessage()).toString());
                    return tempString;
                }
            } catch (Throwable th) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e1) {
                        VLog.d(RefreshRateRequester.ENGINEER_MODE_SCENE, "the readFileByline is:" + e1.getMessage());
                    }
                }
                throw th;
            }
        } catch (Exception e2) {
            VLog.d(RefreshRateRequester.ENGINEER_MODE_SCENE, "the readFileByline is:" + e2.getMessage());
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e3) {
                    e1 = e3;
                    sb = new StringBuilder();
                    VLog.d(RefreshRateRequester.ENGINEER_MODE_SCENE, sb.append("the readFileByline is:").append(e1.getMessage()).toString());
                    return tempString;
                }
            }
        }
        return tempString;
    }
}
