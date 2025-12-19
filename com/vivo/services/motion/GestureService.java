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
import com.vivo.services.motion.gesture.GestureDetectCustom;
import com.vivo.services.motion.gesture.GestureDetector;
import com.vivo.services.motion.gesture.MotionDetect;
import com.vivo.services.motion.gesture.MotionTestView;

/* loaded from: classes.dex */
public class GestureService implements IMotionRecognitionService {
    private static final int DETECT_TYPE_ANDROID = 2;
    private static final int DETECT_TYPE_CUSTOM = 1;
    private static final int MAX_AUTOSTOP_CNT = 10;
    private static final int MAX_SAMPLE = 1000;
    private static final int MSG_GESTURE_ERROR_TRIGER = 0;
    private static final int MSG_GESTURE_M_TRIGER = 1;
    private static final int MSG_GESTURE_S_TRIGER = 2;
    private static final int MSG_GESTURE_V_TRIGER = 3;
    private static final String TAG = "GestureService";
    private static final int TYPE_AIRWAKE_VECTOR = 21;
    private static final float TYPE_AIRWAKE_VECTOR_END = 99.0f;
    private static final float TYPE_AIRWAKE_VECTOR_ERROR = 88.0f;
    private MotionSensorEventListener mLinearAcceleration;
    private MotionSensorEventListener mRotationVector;
    private SensorManager mSensorManager;
    private static GestureService mSingleGestureService = new GestureService();
    private static Handler mCallBackHandler = null;
    private static int letterNum = 0;
    private static MotionTestView mTestView = null;
    private static MotionDetect mDetect = null;
    private static GestureDetectCustom mGestureDetectCustom = null;
    private static GestureDetector mGestureDetector = null;
    private static int detectType = 2;
    private boolean mCapturing = false;
    private boolean isGestureServiceWorking = false;
    private boolean mAutoStopOn = false;
    private int mAutoStopCnt = 0;
    private Context mContext = null;
    private Handler mServiceHandler = null;
    private MotionSensorEventListener mAirWakeVector = new MotionSensorEventListener();

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 10:
                case 11:
                case 21:
                    if (GestureService.this.mCapturing) {
                        if (!GestureService.this.mAutoStopOn) {
                            GestureService.mDetect.onSensorChanged(event);
                            break;
                        } else if (event.values[3] != GestureService.TYPE_AIRWAKE_VECTOR_END && event.values[7] != GestureService.TYPE_AIRWAKE_VECTOR_END && event.values[11] != GestureService.TYPE_AIRWAKE_VECTOR_END && event.values[15] != GestureService.TYPE_AIRWAKE_VECTOR_END) {
                            if (event.values[3] == GestureService.TYPE_AIRWAKE_VECTOR_ERROR && event.values[7] == GestureService.TYPE_AIRWAKE_VECTOR_ERROR && event.values[11] == GestureService.TYPE_AIRWAKE_VECTOR_ERROR && event.values[15] == GestureService.TYPE_AIRWAKE_VECTOR_ERROR) {
                                GestureService.this.mAutoStopCnt++;
                                if (GestureService.this.mAutoStopCnt > 10) {
                                    VLog.d(GestureService.TAG, "auto stop time out");
                                    GestureService.this.stopMotionRecognitionServiceInternel();
                                    break;
                                }
                            } else {
                                GestureService.mDetect.onSensorChanged(event);
                                break;
                            }
                        } else {
                            VLog.d(GestureService.TAG, "auto stop nomal");
                            GestureService.this.stopMotionRecognitionServiceInternel();
                            break;
                        }
                    }
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class GestureServiceHandler extends Handler {
        public GestureServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            Message smsg = Message.obtain();
            smsg.what = 16;
            switch (msg.what) {
                case 1:
                    Integer IntegerGestureType = new Integer(81);
                    smsg.obj = IntegerGestureType;
                    if (GestureService.mCallBackHandler != null) {
                        GestureService.mCallBackHandler.sendMessage(smsg);
                    }
                    VLog.d(GestureService.TAG, "GESTIRE_TYPE_M");
                    break;
                case 2:
                    Integer IntegerGestureType2 = new Integer(82);
                    smsg.obj = IntegerGestureType2;
                    if (GestureService.mCallBackHandler != null) {
                        GestureService.mCallBackHandler.sendMessage(smsg);
                    }
                    VLog.d(GestureService.TAG, "GESTIRE_TYPE_S");
                    break;
                case 3:
                    Integer IntegerGestureType3 = new Integer(83);
                    smsg.obj = IntegerGestureType3;
                    if (GestureService.mCallBackHandler != null) {
                        GestureService.mCallBackHandler.sendMessage(smsg);
                    }
                    VLog.d(GestureService.TAG, "GESTIRE_TYPE_V");
                    break;
                default:
                    Integer IntegerGestureType4 = new Integer(84);
                    smsg.obj = IntegerGestureType4;
                    if (GestureService.mCallBackHandler != null) {
                        GestureService.mCallBackHandler.sendMessage(smsg);
                    }
                    VLog.d(GestureService.TAG, "GESTURE_TYPE_ERROR");
                    break;
            }
        }
    }

    private void setCapturing(boolean paramBoolean) {
        VLog.i(TAG, "setCapturing " + paramBoolean + ":" + this.mCapturing);
        if (this.mCapturing == paramBoolean) {
            return;
        }
        this.mCapturing = paramBoolean;
        if (this.mCapturing) {
            mDetect.start();
            return;
        }
        mDetect.stop();
        mDetect.result();
        mTestView.mPath2d = mDetect.mPathBuffer2D;
        mTestView.mPath3d = mDetect.mPathBuffer3D;
        mTestView.mNormal = mDetect.mNormalVectors;
    }

    private int gestureResult() {
        setCapturing(false);
        if (detectType == 1) {
            mGestureDetectCustom.reset();
            mTestView.normalsize();
            if (mTestView.mPath2dNomal != null && mTestView.mPath2d.size() > 10) {
                for (int i = 0; i < mTestView.mPath2dNomal.length; i++) {
                    VLog.d(TAG, " mTestView.mPath2dNomal[i].getX(): " + mTestView.mPath2dNomal[i].getX() + " mTestView.mPath2dNomal[i].getY(): " + mTestView.mPath2dNomal[i].getY());
                    mGestureDetectCustom.path2dData(mTestView.mPath2dNomal[i].getX(), mTestView.mPath2dNomal[i].getY(), i);
                }
                letterNum = mGestureDetectCustom.recognition();
            } else {
                VLog.d(TAG, "+++++gesture trace too short,return+++++" + letterNum);
                return letterNum;
            }
        } else {
            mGestureDetector.process(mDetect.mPathBuffer2D);
            letterNum = mGestureDetector.recognition();
        }
        return letterNum;
    }

    public static void loadGestureLib() {
        GestureDetector.loadGestureLib();
    }

    public static GestureService getInstance() {
        return mSingleGestureService;
    }

    private GestureService() {
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService " + this.isGestureServiceWorking);
        letterNum = 0;
        this.mAutoStopCnt = 0;
        this.mAutoStopOn = false;
        if (mTestView == null) {
            mTestView = MotionTestView.getInstance(context);
        }
        if (mDetect == null) {
            mDetect = MotionDetect.getInstance(context);
        }
        if (mGestureDetectCustom == null) {
            mGestureDetectCustom = GestureDetectCustom.getInstance(context);
        }
        if (mGestureDetector == null) {
            mGestureDetector = GestureDetector.getInstance(context);
        }
        if (this.mSensorManager == null && context != null) {
            this.mSensorManager = (SensorManager) context.getSystemService("sensor");
        }
        if (!this.isGestureServiceWorking) {
            this.mContext = context;
            mCallBackHandler = handler;
            this.mServiceHandler = new GestureServiceHandler(handler.getLooper());
            this.isGestureServiceWorking = true;
            if (this.mSensorManager != null) {
                this.mSensorManager.registerListener(this.mAirWakeVector, this.mSensorManager.getDefaultSensor(21), 5000);
            }
            setCapturing(true);
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean stopMotionRecognitionServiceInternel() {
        Message msg = Message.obtain();
        VLog.d(TAG, "stopMotionRecognitionServiceInternel working:" + this.isGestureServiceWorking + " total num:" + mDetect.sample_num);
        this.mAutoStopCnt = 0;
        this.mAutoStopOn = true;
        if (this.isGestureServiceWorking) {
            letterNum = gestureResult();
            if (mDetect.sample_num > 1000) {
                letterNum = 0;
            }
            VLog.d(TAG, "letterNum: " + letterNum);
            if (letterNum == 1) {
                msg.what = 1;
            } else if (letterNum == 2) {
                msg.what = 2;
            } else if (letterNum == 3) {
                msg.what = 3;
            } else if (letterNum == 0) {
                msg.what = 0;
            }
            if (this.mServiceHandler != null) {
                this.mServiceHandler.sendMessage(msg);
            }
            this.isGestureServiceWorking = false;
            if (this.mSensorManager != null) {
                this.mSensorManager.unregisterListener(this.mAirWakeVector);
                VLog.d(TAG, "sensor unregisterListener");
            }
        }
        this.mSensorManager = null;
        this.mServiceHandler = null;
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        VLog.d(TAG, "stopMotionRecognitionService");
        if (mDetect.sample_num == 0) {
            stopMotionRecognitionServiceInternel();
        } else {
            this.mAutoStopOn = true;
        }
        return true;
    }
}
