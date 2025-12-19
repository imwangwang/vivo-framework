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
import java.util.List;

/* loaded from: classes.dex */
public final class PhonePickUpService implements IMotionRecognitionService {
    private static final int GYRO_DATA_BUF = 25;
    private static final int MSG_PHONE_PICK_UP_DET_START = 1;
    private static final int MSG_PHONE_PICK_UP_DET_STOP = 2;
    private static final int MSG_PHONE_PICK_UP_DET_TRIGER = 3;
    private static final String TAG = "PhonePickUpService";
    private static PhonePickUpService mSinglePhonePickUpService = new PhonePickUpService();
    private MotionSensorEventListener accelerometerListener;
    private MotionSensorEventListener gyroscopeListener;
    private SensorManager mSensorManager;
    private boolean filterFlag = true;
    private boolean isSensorOn = false;
    private boolean isPhonePickUpWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private float[] gravityValues = new float[3];
    private final float alpha = 0.99f;
    private float[][] gyroDataBuf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 4, 25);
    private PhonePickUpAnalyzer mPhonePickUpAnalyzer = new PhonePickUpAnalyzer();

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == 4) {
                PhonePickUpService.this.mPhonePickUpAnalyzer.gyroSensorJudge(event.values[0], event.values[1], event.values[2]);
                return;
            }
            if (event.sensor.getType() == 1) {
                if (PhonePickUpService.this.filterFlag) {
                    PhonePickUpService.this.gravityValues[0] = event.values[0];
                    PhonePickUpService.this.gravityValues[1] = event.values[1];
                    PhonePickUpService.this.gravityValues[2] = event.values[2];
                    PhonePickUpService.this.filterFlag = false;
                }
                PhonePickUpService.this.gravityValues[0] = (PhonePickUpService.this.gravityValues[0] * 0.99f) + (event.values[0] * 0.00999999f);
                PhonePickUpService.this.gravityValues[1] = (PhonePickUpService.this.gravityValues[1] * 0.99f) + (event.values[1] * 0.00999999f);
                PhonePickUpService.this.gravityValues[2] = (PhonePickUpService.this.gravityValues[2] * 0.99f) + (event.values[2] * 0.00999999f);
                VLog.d(PhonePickUpService.TAG, " gravityValues[0]: " + PhonePickUpService.this.gravityValues[0] + " gravityValues[1]: " + PhonePickUpService.this.gravityValues[1] + " gravityValues[2]: " + PhonePickUpService.this.gravityValues[2]);
                PhonePickUpService.this.mPhonePickUpAnalyzer.gSensorJudge(PhonePickUpService.this.gravityValues[0], PhonePickUpService.this.gravityValues[1], PhonePickUpService.this.gravityValues[2]);
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class PhonePickUpServiceHandler extends Handler {
        public PhonePickUpServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    VLog.d(PhonePickUpService.TAG, "MSG_PHONE_PICK_UP_DET_START");
                    break;
                case 2:
                    VLog.d(PhonePickUpService.TAG, "MSG_PHONE_PICK_UP_DET_STOP");
                    break;
                case 3:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(20);
                    smsg.obj = IntegerActionType;
                    if (PhonePickUpService.this.mCallBackHandler != null) {
                        PhonePickUpService.this.mCallBackHandler.sendMessage(smsg);
                        VLog.d(PhonePickUpService.TAG, "MSG_PHONE_PICK_UP_DET_TRIGER");
                    }
                    if (PhonePickUpService.this.mServiceHandler != null) {
                        PhonePickUpService.this.mServiceHandler.removeMessages(2);
                        PhonePickUpService.this.mServiceHandler.sendEmptyMessage(2);
                        break;
                    }
                    break;
            }
        }
    }

    private class PhonePickUpAnalyzer {
        private static final int INTERVAL_NUM = 10;
        private static final int SAMPLE_NUM = 3;
        private int countNum = 0;
        private int phone_pick_up_count = 0;
        private boolean dataFlag = true;
        private boolean trigerFlag = true;
        private float[] dataSum = new float[3];
        private float[] dataAve = new float[3];
        private float[] dataLasAve = new float[3];
        private float[][] dataBuf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 3, 3);

        public PhonePickUpAnalyzer() {
        }

        public void reset() {
            this.countNum = 0;
            this.dataFlag = true;
            this.trigerFlag = true;
            this.phone_pick_up_count = 0;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void gyroSensorJudge(float x, float y, float z) {
            if (Math.abs(x) > 10.0d || Math.abs(y) > 10.0d || Math.abs(z) > 10.0d) {
                this.phone_pick_up_count = 0;
                VLog.d(PhonePickUpService.TAG, "gyroscope data error.");
            }
            VLog.d(PhonePickUpService.TAG, "gyro_x:" + x + " gyro_y:" + y + " gyro_z:" + z + " phone_pick_up_count:" + this.phone_pick_up_count);
            if (Math.abs(x) > 1.2d || Math.abs(y) > 1.0d || Math.abs(z) > 1.0d) {
                this.phone_pick_up_count++;
            } else {
                this.phone_pick_up_count = 0;
            }
            if (this.phone_pick_up_count > 3 && PhonePickUpService.this.mServiceHandler != null) {
                this.phone_pick_up_count = 0;
                PhonePickUpService.this.mServiceHandler.sendEmptyMessage(3);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void gSensorJudge(float x, float y, float z) {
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
            VLog.d(PhonePickUpService.TAG, " Math.abs(dataAve[0] - dataLasAve[0]): " + Math.abs(this.dataAve[0] - this.dataLasAve[0]) + " Math.abs(dataAve[1] - dataLasAve[1]): " + Math.abs(this.dataAve[1] - this.dataLasAve[1]) + " Math.abs(dataAve[2] - dataLasAve[2]): " + Math.abs(this.dataAve[2] - this.dataLasAve[2]));
            if (Math.abs(this.dataAve[2] - this.dataLasAve[2]) > 0.35d && (Math.abs(this.dataAve[0] - this.dataLasAve[0]) > 0.4d || Math.abs(this.dataAve[1] - this.dataLasAve[1]) > 0.4d)) {
                reset();
                VLog.d(PhonePickUpService.TAG, " trigerFlag: " + this.trigerFlag);
                if (PhonePickUpService.this.mServiceHandler != null && this.trigerFlag) {
                    PhonePickUpService.this.mServiceHandler.sendEmptyMessage(3);
                    this.trigerFlag = false;
                }
                this.countNum = 0;
                this.dataLasAve[0] = this.dataAve[0];
                this.dataLasAve[1] = this.dataAve[1];
                this.dataLasAve[2] = this.dataAve[2];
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

    public static PhonePickUpService getInstance() {
        return mSinglePhonePickUpService;
    }

    private PhonePickUpService() {
        this.gyroscopeListener = new MotionSensorEventListener();
        this.accelerometerListener = new MotionSensorEventListener();
    }

    public static boolean isAccelerometerSupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(1);
        return sensors.size() > 0;
    }

    public static boolean isGyroscopeSupported(Context context) {
        SensorManager sm = (SensorManager) context.getSystemService("sensor");
        List<Sensor> sensors = sm.getSensorList(4);
        return sensors.size() > 0;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService ");
        if (!this.isPhonePickUpWorking) {
            this.mContext = context;
            this.filterFlag = true;
            this.isPhonePickUpWorking = true;
            this.mCallBackHandler = handler;
            this.mPhonePickUpAnalyzer.reset();
            this.mServiceHandler = new PhonePickUpServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mSensorManager != null) {
                if (isGyroscopeSupported(this.mContext)) {
                    this.mSensorManager.registerListener(this.gyroscopeListener, this.mSensorManager.getDefaultSensor(4), 1, this.mServiceHandler);
                    this.isSensorOn = true;
                } else if (isAccelerometerSupported(this.mContext)) {
                    this.mSensorManager.registerListener(this.accelerometerListener, this.mSensorManager.getDefaultSensor(1), 1, this.mServiceHandler);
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
        Message msg = Message.obtain();
        msg.what = 2;
        if (this.mServiceHandler != null) {
            this.mServiceHandler.sendMessage(msg);
        }
        VLog.d(TAG, "stopMotionRecognitionService " + this.isPhonePickUpWorking);
        if (this.isPhonePickUpWorking) {
            this.filterFlag = false;
            this.isPhonePickUpWorking = false;
            this.mServiceHandler.removeMessages(2);
            if (this.mSensorManager != null) {
                if (this.isSensorOn) {
                    if (isGyroscopeSupported(this.mContext)) {
                        this.mSensorManager.unregisterListener(this.gyroscopeListener);
                        this.isSensorOn = false;
                    } else if (isAccelerometerSupported(this.mContext)) {
                        this.mSensorManager.unregisterListener(this.accelerometerListener);
                        this.isSensorOn = false;
                    }
                }
                this.mSensorManager = null;
            }
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
        }
        return true;
    }
}
