package com.vivo.services.motion;

import android.app.ActivityManager;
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
import android.provider.Settings;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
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
public final class ProximityAcrossService implements IMotionRecognitionService {
    private static final int AIROPERATION_TYPE_PROXIMITY_ACROSS = 0;
    private static final int MSG_PROXIMITY_PARAM_DISABLE = 5;
    private static final int MSG_PROXIMITY_PARAM_ENABLE = 4;
    private static final int MSG_PROX_ACROSS_DET_START = 1;
    private static final int MSG_PROX_ACROSS_DET_STOP = 2;
    private static final int MSG_PROX_ACROSS_DET_TRIGER = 3;
    private static final int PROXIMITY_SPECIAL_STATE_ACROSS_CHECK = 12;
    private static final int PROXIMITY_SPECIAL_STATE_EXIT = 11;
    private static final int PROXIMITY_THRES_NOTIFY_EVENT = 200;
    private static final String PROX_ACROSS_PATH = "/sys/bus/platform/drivers/als_ps/prox_across";
    private static final String TAG = "ProximityAcrossService";
    private static final int TRIGGERED = 0;
    private static final float TYPICAL_PROXIMITY_THRESHOLD = 5.0f;
    private static final int UNTRIGGERED_FOR_NEAR_TO_FAR_TOO_LONG = 2;
    private static final int UNTRIGGERED_FOR_NOT_STEADY = 1;
    private static final int UNTRIGGERED_FOR_SCREEN_OFF = 3;
    private MotionSensorEventListener mAcceleromererListener;
    private SensorData[] mData;
    private FactoryOperationImpl mFactory;
    private boolean mNeedUpdateWorkingState;
    private MotionSensorEventListener mProximityAcrossListener;
    private MotionSensorEventListener mProximityListener;
    private Sensor mProximitySensor;
    private SensorManager mSensorManager;
    private static ProximityAcrossService mSingleProximityAcrossService = new ProximityAcrossService();
    private static boolean DBG = true;
    private static final Object mObjectLock = new Object();
    private static float acc_data_x = 0.0f;
    private static float acc_data_y = 0.0f;
    private static float acc_data_z = 9.8f;
    private static long last_acc_x = 65535;
    private static long last_acc_y = 65535;
    private static long last_acc_z = 65535;
    private boolean isProximityAcrossWorking = false;
    private boolean isACC_z = true;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private boolean isSupportAcross = false;
    private int TYPE_PROXIMITY_ACROSS = -1;
    private AcrossAnalyzer mAcrossAnalyzer = new AcrossAnalyzer();

    private class SensorData {
        public long timestamp;
        public final float[] values;

        SensorData(int size) {
            this.values = new float[size];
        }
    }

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (ProximityAcrossService.this.TYPE_PROXIMITY_ACROSS != -1 && event.sensor.getType() == ProximityAcrossService.this.TYPE_PROXIMITY_ACROSS) {
                VLog.d(ProximityAcrossService.TAG, "get prox across data " + event.values[0]);
                if (FlatPositionInfo.IsProxAcrossInFlatState() && event.values[0] == 1.0f) {
                    ProximityAcrossService.this.mAcrossAnalyzer.pushData(event);
                    VLog.d(ProximityAcrossService.TAG, "ready to send a msg MSG_PROX_ACROSS_DET_TRIGER");
                    if (ProximityAcrossService.this.isProximityAcrossWorking && (!ProximityAcrossService.this.callNotice() || ProximityAcrossService.this.isACC_z)) {
                        Message msg = Message.obtain();
                        msg.what = 3;
                        synchronized (ProximityAcrossService.mObjectLock) {
                            if (ProximityAcrossService.this.mServiceHandler != null) {
                                VLog.d(ProximityAcrossService.TAG, "send a msg MSG_PROX_ACROSS_DET_TRIGER");
                                ProximityAcrossService.this.mServiceHandler.sendMessage(msg);
                            }
                        }
                        ProximityAcrossService.this.mAcrossAnalyzer.reset();
                        return;
                    }
                    ProximityAcrossService.this.mAcrossAnalyzer.reset();
                    return;
                }
                return;
            }
            switch (event.sensor.getType()) {
                case 1:
                    ProximityAcrossService.acc_data_x = event.values[0];
                    ProximityAcrossService.acc_data_y = event.values[1];
                    ProximityAcrossService.acc_data_z = event.values[2];
                    ProximityAcrossService.this.mAcrossAnalyzer.isSteady(event.values[0], event.values[1], event.values[2]);
                    return;
                case 8:
                case 32:
                    SystemProperties.get("ro.product.model.bbk", (String) null);
                    if (ProximityAcrossService.this.mAcrossAnalyzer.IsProxAcrossInFlatState_isSteady(ProximityAcrossService.acc_data_x, ProximityAcrossService.acc_data_y, ProximityAcrossService.acc_data_z)) {
                        ProximityAcrossService.this.mAcrossAnalyzer.pushData(event);
                        if (ProximityAcrossService.this.isProximityAcrossWorking) {
                            ProximityAcrossService.this.mAcrossAnalyzer.judge(event);
                            return;
                        }
                        return;
                    }
                    ProximityAcrossService.this.mAcrossAnalyzer.reset();
                    return;
                default:
                    return;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class ProximityAcrossServiceHandler extends Handler {
        public ProximityAcrossServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                case 2:
                default:
                    return;
                case 3:
                    if (ProximityAcrossService.this.mContext != null) {
                        Context context = ProximityAcrossService.this.mContext;
                        Context unused = ProximityAcrossService.this.mContext;
                        if (true == ((PowerManager) context.getSystemService("power")).isScreenOn()) {
                            VLog.d(ProximityAcrossService.TAG, "MSG_PROX_ACROSS_DET_TRIGER+++");
                            Message smsg = Message.obtain();
                            smsg.what = 16;
                            Integer IntegerActionType = new Integer(4);
                            smsg.obj = IntegerActionType;
                            synchronized (ProximityAcrossService.mObjectLock) {
                                if (ProximityAcrossService.this.mCallBackHandler != null) {
                                    ProximityAcrossService.this.mCallBackHandler.sendMessage(smsg);
                                }
                            }
                            VLog.d(ProximityAcrossService.TAG, "MSG_PROX_ACROSS_DET_TRIGER---");
                        } else if (Settings.System.getInt(ProximityAcrossService.this.mContext.getContentResolver(), "bbk_smart_touch_setting", 0) == 1 && ProximityAcrossService.this.callNotice()) {
                            Message smsg2 = Message.obtain();
                            smsg2.what = 16;
                            Integer IntegerActionType2 = new Integer(4);
                            smsg2.obj = IntegerActionType2;
                            synchronized (ProximityAcrossService.mObjectLock) {
                                if (ProximityAcrossService.this.mCallBackHandler != null) {
                                    ProximityAcrossService.this.mCallBackHandler.sendMessage(smsg2);
                                }
                            }
                            VLog.d(ProximityAcrossService.TAG, "BBK_SMART_TOUCH_SETTING open triger");
                        } else {
                            VLog.d(ProximityAcrossService.TAG, "MSG_PROX_ACROSS_DET_TRIGER, BUT SCREEN IS OFF");
                            new Handler().postDelayed(new Runnable() { // from class: com.vivo.services.motion.ProximityAcrossService.ProximityAcrossServiceHandler.1
                                @Override // java.lang.Runnable
                                public void run() {
                                }
                            }, 1000L);
                            Context context2 = ProximityAcrossService.this.mContext;
                            Context unused2 = ProximityAcrossService.this.mContext;
                            if (true == ((PowerManager) context2.getSystemService("power")).isScreenOn()) {
                                VLog.d(ProximityAcrossService.TAG, "MSG_PROX_ACROSS_DET_TRIGER, AFTER DELAY SCREEN IS ON");
                                Message smsg3 = Message.obtain();
                                smsg3.what = 16;
                                Integer IntegerActionType3 = new Integer(4);
                                smsg3.obj = IntegerActionType3;
                                synchronized (ProximityAcrossService.mObjectLock) {
                                    if (ProximityAcrossService.this.mCallBackHandler != null) {
                                        ProximityAcrossService.this.mCallBackHandler.sendMessage(smsg3);
                                    }
                                }
                            } else {
                                VLog.d(ProximityAcrossService.TAG, "MSG_PROX_ACROSS_DET_TRIGER, AFTER DELAY SCREEN IS STILL OFF");
                            }
                        }
                        VLog.d(ProximityAcrossService.TAG, "callNotice():" + ProximityAcrossService.this.callNotice());
                        return;
                    }
                    return;
                case 4:
                case 5:
                    try {
                        AbsVivoProxCaliManager mVivoProxCaliManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoProxCaliManager();
                        mVivoProxCaliManager.changeProximityParam(msg.arg1 == 1, 4);
                        return;
                    } catch (Exception e) {
                        VLog.d(ProximityAcrossService.TAG, "Failed in changeProximityParam");
                        return;
                    }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean callNotice() {
        int CallState;
        if (this.mContext == null || (CallState = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "vivo_sensor_call_state", 0, ActivityManager.getCurrentUser())) == 0) {
            return false;
        }
        VLog.d(TAG, "CallState:" + CallState);
        return true;
    }

    private class AcrossAnalyzer {
        private static final int TRIGGER_COUNT = 10;
        private int mNum;
        private float mDownThreshold = 230.0f;
        private int mAcrossState = 0;
        private int mSteady = 0;
        private int zCount = 0;
        private int mCount = 0;
        private long mUpTime = 0;
        private long mDownTime = 0;
        private SensorData[] mData = new SensorData[10];

        public AcrossAnalyzer() {
            this.mNum = 0;
            this.mNum = 10;
            for (int i = 0; i < this.mNum; i++) {
                this.mData[i] = ProximityAcrossService.this.new SensorData(3);
            }
        }

        public void getThreshold() {
            ProximityThresholdCal mProximityThresholdCal = new ProximityThresholdCal();
            if (mProximityThresholdCal.GetProximityCloseThreshold() >= 0) {
                this.mDownThreshold = mProximityThresholdCal.GetProximityCloseThreshold();
            }
            VLog.d(ProximityAcrossService.TAG, "getThreshold: " + this.mDownThreshold);
        }

        private String readFile(String fileName) throws IOException {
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
                        VLog.d("TAG", "reader.readLine():" + e.getMessage());
                    }
                } catch (FileNotFoundException e2) {
                    VLog.d("TAG", "the readFile is:" + e2.getMessage());
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (IOException e3) {
                            e1 = e3;
                            sb = new StringBuilder();
                            VLog.d("TAG", sb.append("the readFile is:").append(e1.getMessage()).toString());
                            return tempString;
                        }
                    }
                }
                try {
                    reader.close();
                } catch (IOException e4) {
                    e1 = e4;
                    sb = new StringBuilder();
                    VLog.d("TAG", sb.append("the readFile is:").append(e1.getMessage()).toString());
                    return tempString;
                }
                return tempString;
            } catch (Throwable th) {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e1) {
                        VLog.d("TAG", "the readFile is:" + e1.getMessage());
                    }
                }
                throw th;
            }
        }

        public void reset() {
            for (int i = 0; i < this.mNum; i++) {
                this.mData[i].values[0] = 65535.0f;
                this.mData[i].values[1] = 65535.0f;
                this.mData[i].values[2] = 65535.0f;
                this.mData[i].timestamp = 0L;
            }
            this.mUpTime = 0L;
            this.mDownTime = 0L;
            this.mAcrossState = 0;
            this.mSteady = 0;
            ProximityAcrossService.this.isACC_z = true;
            this.zCount = 0;
            VLog.d(ProximityAcrossService.TAG, "reset ");
        }

        public void pushData(SensorEvent event) {
            for (int i = this.mNum - 1; i > 0; i--) {
                this.mData[i].values[0] = this.mData[i - 1].values[0];
                this.mData[i].values[1] = this.mData[i - 1].values[1];
                this.mData[i].values[2] = this.mData[i - 1].values[2];
                this.mData[i].timestamp = this.mData[i - 1].timestamp;
            }
            this.mData[0].values[0] = event.values[0];
            this.mData[0].values[1] = event.values[1];
            this.mData[0].values[2] = event.values[2];
            this.mData[0].timestamp = event.timestamp;
            VLog.d(ProximityAcrossService.TAG, "pushData");
        }

        public void isSteady(float x, float y, float z) {
            float comp_sum = (x * x) + (y * y) + (z * z);
            if (z < 0.0f) {
                this.zCount++;
            } else {
                this.zCount = 0;
            }
            if (this.zCount > 2) {
                ProximityAcrossService.this.isACC_z = false;
                this.zCount--;
            } else {
                ProximityAcrossService.this.isACC_z = true;
            }
            if (comp_sum < 110.0f && comp_sum > 70.0f) {
                this.mSteady = 1;
            }
        }

        public boolean IsProxAcrossInFlatState_isSteady(float x, float y, float z) {
            boolean result;
            long acc_x = (long) (x * 1000.0f);
            long acc_y = (long) (y * 1000.0f);
            long acc_z = (long) (1000.0f * z);
            long comp_sum = (acc_x * acc_x) + (acc_y * acc_y) + (acc_z * acc_z);
            if (comp_sum < 240000000 && comp_sum > 30000000) {
                ProximityAcrossService.last_acc_x = acc_x;
                ProximityAcrossService.last_acc_y = acc_y;
                ProximityAcrossService.last_acc_z = acc_z;
                result = true;
            } else {
                ProximityAcrossService.last_acc_x = 65535L;
                ProximityAcrossService.last_acc_y = 65535L;
                ProximityAcrossService.last_acc_z = 65535L;
                result = false;
            }
            if (result && ProximityAcrossService.last_acc_x != 65535 && ProximityAcrossService.last_acc_y != 65535 && ProximityAcrossService.last_acc_z != 65535 && (Math.abs(acc_x - ProximityAcrossService.last_acc_x) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || Math.abs(acc_y - ProximityAcrossService.last_acc_y) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || Math.abs(acc_z - ProximityAcrossService.last_acc_z) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || acc_y < -8000)) {
                result = false;
            }
            if (!result && Math.abs(acc_x) < 3000 && Math.abs(acc_y) < 3000 && acc_z > -3000) {
                ProximityAcrossService.last_acc_x = 65535L;
                ProximityAcrossService.last_acc_y = 65535L;
                ProximityAcrossService.last_acc_z = 65535L;
                result = true;
            }
            VLog.d(ProximityAcrossService.TAG, "IsDevInFlatState--" + acc_x + "," + acc_y + "," + acc_z + "," + comp_sum + "," + ProximityAcrossService.last_acc_x + "," + ProximityAcrossService.last_acc_y + "," + ProximityAcrossService.last_acc_z + "," + result);
            return result;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void judge(SensorEvent event) {
            float mProximityThreshold = 0.0f;
            synchronized (ProximityAcrossService.mObjectLock) {
                if (ProximityAcrossService.this.mSensorManager == null && ProximityAcrossService.this.mContext != null) {
                    ProximityAcrossService.this.mSensorManager = (SensorManager) ProximityAcrossService.this.mContext.getSystemService("sensor");
                }
                if (ProximityAcrossService.this.mSensorManager != null) {
                    ProximityAcrossService.this.mProximitySensor = ProximityAcrossService.this.mSensorManager.getDefaultSensor(8);
                }
            }
            if (ProximityAcrossService.this.mProximitySensor != null) {
                mProximityThreshold = Math.min(ProximityAcrossService.this.mProximitySensor.getMaximumRange(), ProximityAcrossService.TYPICAL_PROXIMITY_THRESHOLD);
            }
            int logic_value = (event.values[0] < 0.0f || event.values[0] >= mProximityThreshold) ? 1 : 0;
            switch (this.mAcrossState) {
                case 0:
                    if (logic_value == 1) {
                        this.mAcrossState = 1;
                        VLog.d(ProximityAcrossService.TAG, "mAcrossState:" + this.mAcrossState);
                        return;
                    }
                    return;
                case 1:
                    if (logic_value == 0) {
                        this.mAcrossState = 2;
                        this.mDownTime = event.timestamp / 1000000;
                        VLog.d(ProximityAcrossService.TAG, "mAcrossState:" + this.mAcrossState);
                        return;
                    }
                    return;
                case 2:
                    if (logic_value == 1) {
                        this.mAcrossState = 3;
                        this.mUpTime = event.timestamp / 1000000;
                        VLog.d(ProximityAcrossService.TAG, "mAcrossState:" + this.mAcrossState + "mUpTime - mDownTime:" + (this.mUpTime - this.mDownTime));
                        if (this.mUpTime - this.mDownTime < 500 && (!ProximityAcrossService.this.callNotice() || ProximityAcrossService.this.isACC_z)) {
                            Message msg = Message.obtain();
                            msg.what = 3;
                            synchronized (ProximityAcrossService.mObjectLock) {
                                if (ProximityAcrossService.this.mServiceHandler != null) {
                                    ProximityAcrossService.this.mServiceHandler.sendMessage(msg);
                                }
                            }
                            reset();
                            this.mAcrossState = 1;
                            return;
                        }
                        VLog.d(ProximityAcrossService.TAG, "judge state 2: down time too long or isACC_z:" + ProximityAcrossService.this.isACC_z);
                        this.mAcrossState = 1;
                        return;
                    }
                    return;
                default:
                    reset();
                    return;
            }
        }

        private void judge() {
            switch (this.mAcrossState) {
                case 0:
                    boolean up = false;
                    VLog.d(ProximityAcrossService.TAG, "judge state 0");
                    for (int i = this.mNum - 1; i > -1; i--) {
                        if (this.mData[i].values[0] == 1.0f) {
                            up = true;
                        } else {
                            up = false;
                        }
                    }
                    if (up) {
                        this.mDownTime = 0L;
                        this.mAcrossState = 1;
                        VLog.d(ProximityAcrossService.TAG, "mAcrossState:" + this.mAcrossState);
                        return;
                    }
                    return;
                case 1:
                    VLog.d(ProximityAcrossService.TAG, "judge state 1");
                    if (this.mData[0].values[0] == 0.0f) {
                        this.mAcrossState = 2;
                        if (this.mData[0].timestamp > this.mData[1].timestamp) {
                            this.mDownTime += (this.mData[0].timestamp - this.mData[1].timestamp) / 1000000;
                            return;
                        } else {
                            this.mDownTime += 25;
                            return;
                        }
                    }
                    return;
                case 2:
                    if (this.mData[0].values[0] == 0.0f) {
                        if (this.mData[0].timestamp > this.mData[1].timestamp) {
                            this.mDownTime += (this.mData[0].timestamp - this.mData[1].timestamp) / 1000000;
                        } else {
                            this.mDownTime += 25;
                        }
                        this.mCount = 0;
                        VLog.d(ProximityAcrossService.TAG, "judge state 2: time-" + this.mDownTime);
                        if (this.mDownTime > 400) {
                            VLog.d(ProximityAcrossService.TAG, "judge state 2: down time too long");
                            reset();
                            return;
                        }
                        return;
                    }
                    this.mCount++;
                    if (this.mCount >= 6) {
                        this.mAcrossState = 3;
                        VLog.d(ProximityAcrossService.TAG, "judge state 3");
                        if (!ProximityAcrossService.this.callNotice() || ProximityAcrossService.this.isACC_z) {
                            VLog.d(ProximityAcrossService.TAG, "judge send triger message");
                            Message msg = Message.obtain();
                            msg.what = 3;
                            synchronized (ProximityAcrossService.mObjectLock) {
                                if (ProximityAcrossService.this.mServiceHandler != null) {
                                    ProximityAcrossService.this.mServiceHandler.sendMessage(msg);
                                }
                            }
                        }
                        this.mCount = 0;
                        reset();
                        return;
                    }
                    return;
                default:
                    reset();
                    return;
            }
        }
    }

    public static ProximityAcrossService getInstance() {
        return mSingleProximityAcrossService;
    }

    private ProximityAcrossService() {
        this.mNeedUpdateWorkingState = false;
        this.mAcceleromererListener = new MotionSensorEventListener();
        this.mProximityAcrossListener = new MotionSensorEventListener();
        this.mProximityListener = new MotionSensorEventListener();
        this.mNeedUpdateWorkingState = jugdeNeedUpdateWorkingState();
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) throws IOException {
        VLog.d(TAG, "startMotionRecognitionService ");
        if (!this.isProximityAcrossWorking) {
            this.mContext = context;
            this.isProximityAcrossWorking = true;
            this.mCallBackHandler = handler;
            this.mAcrossAnalyzer.reset();
            String prop = SystemProperties.get("ro.product.model.bbk", (String) null);
            this.mServiceHandler = new ProximityAcrossServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            this.isSupportAcross = isSupportProximityAcross();
            notifyProxAcrossToDriver(12);
            VLog.d(TAG, "is the project support across " + this.isSupportAcross);
            synchronized (mObjectLock) {
                if (this.mServiceHandler != null) {
                    this.mSensorManager.registerListener(this.mAcceleromererListener, this.mSensorManager.getDefaultSensor(1), 25000, this.mServiceHandler);
                    if (this.isSupportAcross) {
                        this.mSensorManager.registerListener(this.mProximityAcrossListener, this.mSensorManager.getDefaultSensor(this.TYPE_PROXIMITY_ACROSS), DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS, this.mServiceHandler);
                    } else {
                        this.mServiceHandler.removeMessages(4);
                        Message message = this.mServiceHandler.obtainMessage(4);
                        message.arg1 = 1;
                        this.mServiceHandler.sendMessage(message);
                        if (prop != null && (prop.equals("PD1421") || prop.equals("PD1421L") || prop.equals("PD1421D") || prop.equals("PD1421LG4") || prop.equals("PD1421V"))) {
                            this.mSensorManager.registerListener(this.mProximityListener, this.mSensorManager.getDefaultSensor(8), DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS, this.mServiceHandler);
                        } else {
                            this.mSensorManager.registerListener(this.mProximityListener, this.mSensorManager.getDefaultSensor(8), 25000, this.mServiceHandler);
                        }
                    }
                }
            }
            if (this.mNeedUpdateWorkingState) {
                updateWorkingState(true);
            } else {
                VLog.d(TAG, "updateWorkingState start not need update!");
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
    public boolean stopMotionRecognitionService() throws IOException {
        Message msg = Message.obtain();
        msg.what = 2;
        synchronized (mObjectLock) {
            if (this.mServiceHandler != null) {
                this.mServiceHandler.sendMessage(msg);
            }
        }
        VLog.d(TAG, "stopMotionRecognitionService " + this.isProximityAcrossWorking);
        if (this.isProximityAcrossWorking) {
            notifyProxAcrossToDriver(11);
            this.isProximityAcrossWorking = false;
            if (this.mServiceHandler != null && this.mSensorManager != null && !this.isSupportAcross) {
                this.mServiceHandler.removeMessages(5);
                Message message = this.mServiceHandler.obtainMessage(5);
                message.arg1 = 0;
                this.mServiceHandler.sendMessage(message);
            }
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            synchronized (mObjectLock) {
                if (this.mSensorManager != null) {
                    this.mSensorManager.unregisterListener(this.mAcceleromererListener);
                }
                if (this.isSupportAcross) {
                    this.mSensorManager.unregisterListener(this.mProximityAcrossListener);
                } else {
                    this.mSensorManager.unregisterListener(this.mProximityListener);
                }
                this.mSensorManager = null;
            }
            if (this.mNeedUpdateWorkingState) {
                updateWorkingState(false);
            } else {
                VLog.d(TAG, "updateWorkingState stop not need update!");
            }
        }
        return true;
    }

    private void notifyProxAcrossToDriver(int cmd) {
        if (this.mFactory == null) {
            this.mFactory = FactoryOperationImpl.getInstance(this.mContext);
        }
        SensorTestResult mTempRes = new SensorTestResult();
        int[] mTempTestArg = {cmd, cmd, 0};
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(200, mTempRes, mTempTestArg, 0L);
        }
    }

    private static boolean jugdeNeedUpdateWorkingState() {
        String[] mNeedUpdateWorkingStateProjects = {"PD1421", "PD1421L", "PD1421LG4", "PD1421V"};
        String model = SystemProperties.get("ro.product.model.bbk", "unkown");
        VLog.d(TAG, "mNeedUpdateWorkingStateProjects=" + ("not_Null length:" + mNeedUpdateWorkingStateProjects.length));
        for (int i = 0; i < mNeedUpdateWorkingStateProjects.length; i++) {
            VLog.d(TAG, "model:" + model + " i=" + i + mNeedUpdateWorkingStateProjects[i]);
            if (model.equals(mNeedUpdateWorkingStateProjects[i])) {
                return true;
            }
        }
        return false;
    }

    private void updateWorkingState(boolean working) throws IOException {
        VLog.d(TAG, "updateWorkingState " + working);
        if (working) {
            writeFile(PROX_ACROSS_PATH, "1");
        } else {
            writeFile(PROX_ACROSS_PATH, "0");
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

    private boolean isSupportProximityAcross() {
        if (this.mSensorManager != null) {
            List<Sensor> allSensors = this.mSensorManager.getSensorList(-1);
            for (Sensor i : allSensors) {
                if (i.getName().equals("BBK-proxacross")) {
                    this.TYPE_PROXIMITY_ACROSS = i.getType();
                    return true;
                }
            }
            return false;
        }
        return false;
    }
}
