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
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public final class ShakeDetectService implements IMotionRecognitionService {
    private static final int DATA_NUM = 30;
    private static final int MM_NUM = 1;
    private static final float MM_THRESHOLD = 20.0f;
    private static final int MSG_SHAKE_DET_START = 1;
    private static final int MSG_SHAKE_DET_STOP = 3;
    private static final int MSG_SHAKE_DET_SWITCH = 2;
    private static final int MSG_SHAKE_DET_TRIGER = 4;
    private static final int STATIC_NUM = 60;
    private static final float STATIC_THRESHOLD = 5.0f;
    private static final String TAG = "ShakeDetectService";
    private static final float THRESHOLD = 8.0f;
    private SensorData[] mData;
    private SensorManager mSensorManager;
    private int snum;
    private int staticnum;
    private boolean staticstate;
    private static ShakeDetectService mSingleShakeDetectService = new ShakeDetectService();
    private static boolean DBG = true;
    private boolean isShakeModeWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private float lastXvalue = 6.0f;
    private float presentXvalue = 0.0f;
    private int tiltnum0 = 0;
    private int tiltnum1 = 0;
    private boolean tileflag = true;
    private boolean flagX = false;
    private boolean flag = false;
    private boolean numflag = true;
    private boolean judgeflag = true;
    private boolean timeMode = false;
    private boolean enableMode_0 = false;
    private boolean enableMode_1 = false;
    private int timeCount = 0;
    private long accTime = 0;
    private long accDataTime = 0;
    private SensorEventListener mAccelerometerListener = new SensorEventListener() { // from class: com.vivo.services.motion.ShakeDetectService.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if ((event.timestamp / 1000000) - ShakeDetectService.this.accDataTime > 18) {
                ShakeDetectService.this.WaveAnalysis(event.values[0], event.values[1], event.values[2]);
                ShakeDetectService.this.accDataTime = event.timestamp / 1000000;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private SensorEventListener mAccelerometerListener1 = new SensorEventListener() { // from class: com.vivo.services.motion.ShakeDetectService.2
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if ((event.timestamp / 1000000) - ShakeDetectService.this.accDataTime > 18) {
                ShakeDetectService.this.WaveAnalysis(event.values[0], event.values[1], event.values[2]);
                ShakeDetectService.this.accDataTime = event.timestamp / 1000000;
            }
            if ((event.timestamp / 1000000) - ShakeDetectService.this.accTime < 115) {
                ShakeDetectService.this.timeCount++;
            } else {
                ShakeDetectService.this.timeCount = 0;
            }
            if (ShakeDetectService.this.timeCount > 50) {
                ShakeDetectService.this.timeCount = 0;
                ShakeDetectService.this.timeMode = true;
            }
            ShakeDetectService.this.accTime = event.timestamp / 1000000;
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };
    private ShakeModeAnalyzer mShakeModeAnalyzer = new ShakeModeAnalyzer(30, 1, 20.0f, STATIC_THRESHOLD);

    private class SensorData {
        public long timestamp;
        public final float[] values;

        SensorData(int size) {
            this.values = new float[size];
        }
    }

    private class ShakeDetectServiceHandler extends Handler {
        public ShakeDetectServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 2:
                    VLog.d(ShakeDetectService.TAG, "MSG_SHAKE_DET_SWITCH");
                    if (!ShakeDetectService.this.enableMode_0) {
                        ShakeDetectService.this.enableAccelerometer(true, 0);
                        break;
                    }
                    break;
                case 3:
                    VLog.d(ShakeDetectService.TAG, "MSG_SHAKE_DET_STOP");
                    if (ShakeDetectService.this.enableMode_0) {
                        ShakeDetectService.this.enableAccelerometer(false, 0);
                    }
                    if (ShakeDetectService.this.enableMode_1) {
                        ShakeDetectService.this.enableAccelerometer(false, 1);
                        break;
                    }
                    break;
                case 4:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(7);
                    smsg.obj = IntegerActionType;
                    if (ShakeDetectService.this.mCallBackHandler != null) {
                        ShakeDetectService.this.mCallBackHandler.sendMessage(smsg);
                        break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void WaveAnalysis(float xValue, float yValue, float zValue) {
        if (!this.flag && !this.mShakeModeAnalyzer.wavestate) {
            this.flagX = xValue > this.lastXvalue + 8.0f || xValue < this.lastXvalue - 8.0f;
            if ((xValue > this.lastXvalue + 3.0d || xValue < this.lastXvalue - 3.0d) && !this.enableMode_1) {
                enableAccelerometer(true, 1);
            }
            if (this.timeMode) {
                this.timeMode = false;
                Message msg = Message.obtain();
                msg.what = 3;
                if (this.mServiceHandler != null) {
                    this.mServiceHandler.sendMessage(msg);
                }
                if (this.mServiceHandler != null) {
                    this.mServiceHandler.sendEmptyMessageDelayed(2, 100L);
                }
            }
        }
        if (this.flagX) {
            this.flag = true;
            this.flagX = false;
            VLog.d(TAG, "flag:" + this.flag + "flagX:" + this.flagX);
        }
        if (this.flag) {
            this.mShakeModeAnalyzer.eat(xValue);
            VLog.d(TAG, "xValue: " + xValue + " yValue: " + yValue + " zValue: " + zValue + " mShakeModeAnalyzer.xData[mShakeModeAnalyzer.dataNum-1]: " + this.mShakeModeAnalyzer.xData[this.mShakeModeAnalyzer.dataNum - 1]);
        }
        if (this.mShakeModeAnalyzer.wavestate) {
            VLog.d(TAG, "xValue1: " + xValue + " yValue: " + yValue);
            if (this.snum <= 60) {
                this.snum++;
                if (Math.abs(this.lastXvalue - xValue) < 3.0f && yValue > -8.0f) {
                    this.staticnum++;
                } else {
                    this.staticnum = 0;
                }
                if (xValue < -3.0f) {
                    this.tiltnum0++;
                }
                if (xValue > 3.0f) {
                    this.tiltnum1++;
                }
                VLog.d(TAG, "tiltnum0:" + this.tiltnum0 + "tiltnum1:" + this.tiltnum1);
                if (this.tiltnum0 >= 12 && this.tiltnum0 > this.tiltnum1 && this.tileflag) {
                    this.mShakeModeAnalyzer.value = 0;
                    this.tiltnum0 = 0;
                    this.tileflag = false;
                }
                if (this.tiltnum1 >= 12 && this.tiltnum1 > this.tiltnum0 && this.tileflag) {
                    this.mShakeModeAnalyzer.value = 1;
                    this.tiltnum1 = 0;
                    this.tileflag = false;
                }
                if (this.staticnum >= 5) {
                    this.staticstate = true;
                    this.snum = 0;
                    this.staticnum = 0;
                    this.tiltnum0 = 0;
                    this.tiltnum1 = 0;
                    this.tileflag = true;
                    VLog.d(TAG, "staticstate:" + this.staticstate + "mShakeModeAnalyzer.value:" + this.mShakeModeAnalyzer.value);
                    if (this.mShakeModeAnalyzer.value < 0) {
                        this.mShakeModeAnalyzer.value = 1;
                    }
                    if (Settings.System.getInt(this.mContext.getContentResolver(), "bbk_application_settings", 0) == 3) {
                        Intent intent = new Intent();
                        intent.setAction("android.action.multifloatingtask.showsmallwindowvalue");
                        intent.putExtra("showsmallwindowvalue", this.mShakeModeAnalyzer.value);
                        this.mContext.sendBroadcast(intent);
                        VLog.d(TAG, "++++++++++++++++value:" + this.mShakeModeAnalyzer.value);
                    }
                }
            } else {
                this.snum = 0;
                this.staticnum = 0;
                this.tiltnum0 = 0;
                this.tiltnum1 = 0;
                this.tileflag = true;
                this.mShakeModeAnalyzer.wavestate = false;
            }
        }
        this.lastXvalue = xValue;
        if (this.staticstate) {
            this.staticstate = false;
            this.mShakeModeAnalyzer.wavestate = false;
            Message msg2 = Message.obtain();
            msg2.what = 4;
            if (this.mServiceHandler != null) {
                this.mServiceHandler.sendMessage(msg2);
            }
            VLog.d(TAG, "staticstate:" + this.staticstate);
        }
        if (this.mShakeModeAnalyzer.xData[this.mShakeModeAnalyzer.dataNum - 1] != 0.0f) {
            this.mShakeModeAnalyzer.reset();
            this.flag = false;
        }
    }

    private class ShakeModeAnalyzer {
        private float befMaxData;
        private float befMinData;
        public int dataNum;
        private float firMaxData;
        private float firMinData;
        private float maxData;
        private float minData;
        private float minMaxData;
        private float minMinData;
        private int mmNum;
        private float mmThreshold;
        private float secMaxData;
        private float secMinData;
        private final float staticThreshold;
        public float[] xData;
        private int num1 = 0;
        private int num2 = 0;
        private int nummin = 0;
        private int nummax = 0;
        private int firNumMin = 0;
        private int firNumMax = 0;
        private int secNumMin = 0;
        private int secNumMax = 0;
        private int value = -1;
        public boolean wavestate = false;
        private Object o = new Object();
        private String QCOM_PLATFORM = "QCOM";
        private String MTK_PLATFORM = "MTK";
        private String PLATFORM_TAG = "ro.vivo.product.solution";

        public ShakeModeAnalyzer(int datanum, int mmnum, float mmthreshold, float staticthreshold) {
            this.mmThreshold = 0.0f;
            SystemProperties.get("ro.product.model.bbk", (String) null);
            SystemProperties.get(this.PLATFORM_TAG);
            if (!AllConfig.mIsArchADSP) {
                this.mmThreshold = 12.0f + mmthreshold;
            } else {
                this.mmThreshold = 12.0f + mmthreshold;
            }
            this.xData = new float[datanum];
            this.dataNum = datanum;
            this.mmNum = mmnum;
            this.staticThreshold = staticthreshold;
        }

        public void reset() {
            for (int i = 0; i < this.dataNum; i++) {
                this.xData[i] = 0.0f;
            }
            ShakeDetectService.this.timeCount = 0;
        }

        public void eat(float xvalue) {
            for (int i = this.dataNum - 1; i > 0; i--) {
                this.xData[i] = this.xData[i - 1];
            }
            this.xData[0] = xvalue;
            if (this.xData[this.dataNum - 1] != 0.0f) {
                wavejudge(this.xData);
            }
        }

        public void wavejudge(float[] mData) {
            int i;
            this.wavestate = false;
            this.minData = mData[mData.length - 1];
            this.maxData = mData[mData.length - 1];
            this.nummin = mData.length - 1;
            this.nummax = mData.length - 1;
            this.firMinData = mData[mData.length - 1];
            this.firMaxData = mData[mData.length - 1];
            this.secMinData = mData[mData.length - 1];
            this.secMaxData = mData[mData.length - 1];
            this.befMinData = mData[mData.length - 1];
            this.befMaxData = mData[mData.length - 1];
            this.firNumMin = mData.length - 1;
            this.firNumMax = mData.length - 1;
            this.secNumMin = mData.length - 1;
            this.secNumMax = mData.length - 1;
            ShakeDetectService.this.numflag = true;
            ShakeDetectService.this.judgeflag = true;
            for (int i2 = mData.length - 2; i2 >= 0; i2--) {
                if (mData[i2] < this.minData) {
                    this.minData = mData[i2];
                    this.nummin = i2;
                }
                if (mData[i2] > this.maxData) {
                    this.maxData = mData[i2];
                    this.nummax = i2;
                }
                VLog.d(ShakeDetectService.TAG, "+++++maxData -minData+++++: " + this.maxData + "," + this.minData);
                if (this.maxData - this.minData > this.mmThreshold) {
                    VLog.d(ShakeDetectService.TAG, "maxData -minData: " + (this.maxData - this.minData) + "," + this.maxData + "," + this.minData);
                    VLog.d(ShakeDetectService.TAG, "nummax: " + this.nummax + "nummin:" + this.nummin);
                    if (this.nummin > this.nummax) {
                        this.minData = this.maxData;
                    } else {
                        this.maxData = this.minData;
                    }
                    SystemProperties.get("ro.product.model.bbk", (String) null);
                    SystemProperties.get(this.PLATFORM_TAG);
                    if (AllConfig.mIsArchADSP) {
                        if (Math.abs(this.nummax - this.nummin) <= 20) {
                            this.num1++;
                        }
                    } else if (Math.abs(this.nummax - this.nummin) <= 12) {
                        this.num1++;
                    }
                }
                if (mData[i2] < this.firMinData) {
                    this.firMinData = mData[i2];
                    this.firNumMin = i2;
                }
                if (mData[i2] > this.firMaxData) {
                    this.firMaxData = mData[i2];
                    this.firNumMax = i2;
                }
            }
            VLog.d(ShakeDetectService.TAG, "num1:" + this.num1);
            if (this.num1 > this.mmNum) {
                this.wavestate = true;
                if (Settings.System.getInt(ShakeDetectService.this.mContext.getContentResolver(), "bbk_application_settings", 0) == 3) {
                    this.minMinData = mData[mData.length - 1] - this.firMinData;
                    this.minMaxData = this.firMaxData - mData[mData.length - 1];
                    if (this.num1 == 2) {
                        if (this.firNumMin > this.firNumMax) {
                            i = mData.length - 2;
                            while (i >= 15) {
                                if (i != this.firNumMin && i != this.firNumMax) {
                                    if ((i >= this.firNumMax + 2 || i <= this.firNumMax - 2) && ((i >= this.firNumMin + 2 || i <= this.firNumMin - 2) && mData[i] - this.firMinData < this.minMinData)) {
                                        this.minMinData = mData[i] - this.firMinData;
                                        this.secMinData = mData[i];
                                        this.secNumMin = i;
                                    }
                                    if ((i >= this.firNumMax + 2 || i <= this.firNumMax - 2) && ((i >= this.firNumMin + 2 || i <= this.firNumMin - 2) && this.firMaxData - mData[i] < this.minMaxData)) {
                                        this.minMaxData = this.firMaxData - mData[i];
                                        this.secMaxData = mData[i];
                                        this.secNumMax = i;
                                    }
                                }
                                i--;
                            }
                            if (this.secNumMax < this.firNumMin || this.secMinData > this.firNumMax) {
                                ShakeDetectService.this.judgeflag = false;
                            }
                        } else {
                            int i3 = mData.length;
                            i = i3 - 2;
                            while (i >= 15) {
                                if (i != this.firNumMin && i != this.firNumMax) {
                                    if ((i >= this.firNumMax + 2 || i <= this.firNumMax - 2) && ((i >= this.firNumMin + 2 || i <= this.firNumMin - 2) && mData[i] - this.firMinData < this.minMinData)) {
                                        this.minMinData = mData[i] - this.firMinData;
                                        this.secMinData = mData[i];
                                        this.secNumMin = i;
                                    }
                                    if ((i >= this.firNumMax + 2 || i <= this.firNumMax - 2) && ((i >= this.firNumMin + 2 || i <= this.firNumMin - 2) && this.firMaxData - mData[i] < this.minMaxData)) {
                                        this.minMaxData = this.firMaxData - mData[i];
                                        this.secMaxData = mData[i];
                                        this.secNumMax = i;
                                    }
                                }
                                i--;
                            }
                            if (this.secNumMin < this.firNumMax || this.secNumMax > this.firNumMin) {
                                ShakeDetectService.this.judgeflag = false;
                            }
                        }
                        VLog.d(ShakeDetectService.TAG, "firMaxData:" + this.firMaxData + "secMaxData:" + this.secMaxData + "firMinData:" + this.firMinData + "secMinData:" + this.secMinData + "judgeflag:" + ShakeDetectService.this.judgeflag);
                        VLog.d(ShakeDetectService.TAG, "(firMaxData + secMaxData - 2*firMinData):" + ((this.firMaxData + this.secMaxData) - (this.firMinData * 2.0f)));
                        VLog.d(ShakeDetectService.TAG, "(2*firMaxData - (firMinData + secMinData)):" + ((this.firMaxData * 2.0f) - (this.firMinData + this.secMinData)));
                        if (ShakeDetectService.this.judgeflag && (this.firMaxData + this.secMaxData) - (this.firMinData * 2.0f) > ((this.firMaxData * 2.0f) - (this.firMinData + this.secMinData)) + ShakeDetectService.STATIC_THRESHOLD) {
                            this.value = 1;
                        } else if (!ShakeDetectService.this.judgeflag || (this.firMaxData * 2.0f) - (this.firMinData + this.secMinData) <= ((this.firMaxData + this.secMaxData) - (this.firMinData * 2.0f)) + ShakeDetectService.STATIC_THRESHOLD) {
                            VLog.d(ShakeDetectService.TAG, "mData[mData.length-1]:" + mData[mData.length - 1]);
                            if (mData[mData.length - 1] > 15.0f || mData[mData.length - 2] > 15.0f) {
                                this.value = 0;
                            } else if (mData[mData.length - 1] < -15.0f || mData[mData.length - 2] < -15.0f) {
                                this.value = 1;
                            } else {
                                for (int i4 = mData.length - 2; i4 > 36; i4--) {
                                    if (mData[i4] < this.befMinData) {
                                        this.befMinData = mData[i4];
                                    }
                                    if (mData[i4] > this.befMaxData) {
                                        this.befMaxData = mData[i4];
                                    }
                                }
                                VLog.d(ShakeDetectService.TAG, "befMinData:" + this.befMinData + "befMaxData:" + this.befMaxData);
                                if (Math.abs(this.befMinData) > Math.abs(this.befMaxData)) {
                                    this.value = 0;
                                } else {
                                    this.value = 1;
                                }
                            }
                        } else {
                            this.value = 0;
                        }
                    } else if (mData[mData.length - 1] > 15.0f || mData[mData.length - 2] > 15.0f) {
                        this.value = 0;
                    } else if (mData[mData.length - 1] < -15.0f || mData[mData.length - 2] < -15.0f) {
                        this.value = 1;
                    } else {
                        for (int i5 = mData.length - 2; i5 >= 35; i5--) {
                            if (mData[i5] < this.befMinData) {
                                this.befMinData = mData[i5];
                            }
                            if (mData[i5] > this.befMaxData) {
                                this.befMaxData = mData[i5];
                            }
                        }
                        VLog.d(ShakeDetectService.TAG, "befMinData:" + this.befMinData + "befMaxData:" + this.befMaxData);
                        if (Math.abs(this.befMinData) > Math.abs(this.befMaxData)) {
                            this.value = 0;
                        } else {
                            this.value = 1;
                        }
                    }
                }
                VLog.d(ShakeDetectService.TAG, "++++++++++++++++wavestate:" + this.wavestate + "BBK_APPLICATION_SETTINGS:" + Settings.System.getInt(ShakeDetectService.this.mContext.getContentResolver(), "bbk_application_settings", 0) + "value:" + this.value);
            }
            this.num1 = 0;
            this.num2 = 0;
        }
    }

    public static ShakeDetectService getInstance() {
        return mSingleShakeDetectService;
    }

    private ShakeDetectService() {
        this.snum = 0;
        this.staticnum = 0;
        this.staticstate = false;
        this.snum = 0;
        this.staticnum = 0;
        this.staticstate = false;
        this.mShakeModeAnalyzer.reset();
        this.mShakeModeAnalyzer.wavestate = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void enableAccelerometer(boolean enable, int mode) {
        if (enable) {
            if (mode == 0) {
                if (this.mSensorManager != null) {
                    this.mSensorManager.registerListener(this.mAccelerometerListener, this.mSensorManager.getDefaultSensor(1), 66667, this.mServiceHandler);
                    this.enableMode_0 = true;
                    return;
                }
                return;
            }
            if (mode == 1 && this.mSensorManager != null) {
                this.mSensorManager.registerListener(this.mAccelerometerListener1, this.mSensorManager.getDefaultSensor(1), 25000, this.mServiceHandler);
                this.enableMode_1 = true;
                return;
            }
            return;
        }
        if (mode == 0) {
            if (this.mSensorManager != null) {
                this.mSensorManager.unregisterListener(this.mAccelerometerListener);
                this.enableMode_0 = false;
                return;
            }
            return;
        }
        if (mode == 1 && this.mSensorManager != null) {
            this.mSensorManager.unregisterListener(this.mAccelerometerListener1);
            this.enableMode_1 = false;
        }
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService ");
        if (!this.isShakeModeWorking) {
            this.mContext = context;
            this.isShakeModeWorking = true;
            this.mCallBackHandler = handler;
            this.mServiceHandler = new ShakeDetectServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mServiceHandler != null) {
                this.snum = 0;
                this.staticnum = 0;
                this.staticstate = false;
                this.mShakeModeAnalyzer.reset();
                this.mShakeModeAnalyzer.wavestate = false;
                if (!this.enableMode_0) {
                    enableAccelerometer(true, 0);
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
        VLog.d(TAG, "stopMotionRecognitionService " + this.isShakeModeWorking);
        if (this.isShakeModeWorking) {
            this.isShakeModeWorking = false;
            if (this.enableMode_0) {
                enableAccelerometer(false, 0);
            }
            if (this.enableMode_1) {
                enableAccelerometer(false, 1);
            }
            if (!this.enableMode_0 && !this.enableMode_1) {
                this.mSensorManager = null;
            } else if (this.enableMode_0) {
                enableAccelerometer(false, 0);
            }
            if (this.enableMode_1) {
                enableAccelerometer(false, 1);
            }
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            this.mSensorManager = null;
        }
        return true;
    }
}
