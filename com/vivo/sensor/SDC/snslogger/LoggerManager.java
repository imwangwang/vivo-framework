package com.vivo.sensor.SDC.snslogger;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.snslogger.acc.AccDiagnose;
import com.vivo.sensor.SDC.snslogger.als.AlsDiagnose;
import com.vivo.sensor.SDC.snslogger.gyro.GyroDiagnose;
import com.vivo.sensor.SDC.snslogger.gyro.calibration.GameCameraMap;
import com.vivo.sensor.SDC.snslogger.gyro.calibration.GyroNormalCali;
import com.vivo.sensor.SDC.snslogger.mag.MagDiagnose;
import com.vivo.sensor.SDC.snslogger.prox.ProxDiagnose;
import com.vivo.sensor.SDC.snslogger.step.StepDiagnose;
import com.vivo.services.cipher.utils.Contants;

/* loaded from: classes.dex */
public class LoggerManager {
    private static final int MSG_PUT_LOGGER_VCODE = 3;
    private static final int MSG_REGISTER_VIVOLOGGER = 1;
    private static final int MSG_UNREGISTER_VIVOLOGGER = 2;
    private static final String TAG = "LoggerManager";
    private static boolean needRecordVcode = false;
    private static LoggerManager sInstance = null;
    private AccDiagnose mAccDiagnose;
    private AlsDiagnose mAlsDiagnose;
    private Context mContext;
    private GameCameraMap mGameCameraMap;
    private GyroNormalCali mGyroCaliNormal;
    private GyroDiagnose mGyroDiagnose;
    private Sensor mLoggerSensor;
    private MagDiagnose mMagDiagnose;
    private ProxDiagnose mProxDiagnose;
    private SensorManager mSensorManager;
    private SensorhubInfo mSensorhubInfo;
    private StepDiagnose mStepDiagnose;
    private LoggerManagerListener mSensorListener = new LoggerManagerListener();
    private LoggerManagerHandler mHandler = new LoggerManagerHandler(SDCImpl.getThread().getLooper());

    public static LoggerManager getInstance(Context context) {
        if (sInstance == null) {
            synchronized (LoggerManager.class) {
                if (sInstance == null) {
                    sInstance = new LoggerManager(context);
                }
            }
        }
        return sInstance;
    }

    private LoggerManager(Context context) {
        this.mContext = context;
        this.mGyroCaliNormal = GyroNormalCali.getInstance(context);
        this.mGameCameraMap = GameCameraMap.getInstance(context);
        this.mAccDiagnose = AccDiagnose.getInstance(context);
        this.mGyroDiagnose = GyroDiagnose.getInstance(context);
        this.mAlsDiagnose = AlsDiagnose.getInstance(context);
        this.mMagDiagnose = MagDiagnose.getInstance(context);
        this.mProxDiagnose = ProxDiagnose.getInstance(context);
        this.mStepDiagnose = StepDiagnose.getInstance(context);
        this.mSensorhubInfo = SensorhubInfo.getInstance(context);
        this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
    }

    public void notifyNeedRecordVcode() {
        needRecordVcode = true;
        this.mGameCameraMap.putRecordVcode();
    }

    public void notifyBootCompleted() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessage(1);
        this.mGyroCaliNormal.notifyBootCompleted();
    }

    public void notifyScreenOn() {
        if (needRecordVcode) {
            needRecordVcode = false;
            this.mHandler.removeMessages(2);
            this.mHandler.sendEmptyMessage(2);
            this.mHandler.removeMessages(3);
            this.mHandler.sendEmptyMessage(3);
            this.mHandler.removeMessages(1);
            Message bmsg = this.mHandler.obtainMessage(1);
            this.mHandler.sendMessageDelayed(bmsg, Contants.UPDATE_KEY_EXPIRE_TIME);
        }
    }

    public void onForegroundActivitiesChanged(String pkg) {
        this.mGameCameraMap.onForegroundActivitiesChanged(pkg);
    }

    public void notifyGameModeChanged(int mode) {
        this.mGameCameraMap.notifyGameModeChanged(mode);
    }

    private class LoggerManagerHandler extends Handler {
        public LoggerManagerHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    LoggerManager.this.registerVivoLogger();
                    break;
                case 2:
                    LoggerManager.this.unregisterVivoLogger();
                    break;
                case 3:
                    LoggerManager.this.putLoggerVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerVivoLogger() {
        if (this.mSensorManager != null) {
            if (this.mLoggerSensor == null) {
                this.mLoggerSensor = this.mSensorManager.getDefaultSensor(66566);
            }
            if (this.mLoggerSensor != null) {
                this.mSensorManager.registerListener(this.mSensorListener, this.mLoggerSensor, 1, this.mHandler);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterVivoLogger() {
        if (this.mSensorManager != null && this.mSensorListener != null) {
            this.mSensorManager.unregisterListener(this.mSensorListener);
            this.mGyroCaliNormal.notifyRecordGyroCaliData(false);
        }
    }

    private class LoggerManagerListener implements SensorEventListener {
        private LoggerManagerListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() != 66566) {
                return;
            }
            int type = (int) event.values[0];
            if (type >= 2 && type < 10) {
                LoggerManager.this.mGyroCaliNormal.notifyRecordGyroCaliData(true);
            }
            if (type == 2) {
                LoggerManager.this.mAccDiagnose.handleAccInfo(event);
                return;
            }
            if (type == 3) {
                LoggerManager.this.mMagDiagnose.handleMagInfo(event);
                return;
            }
            if (type == 4) {
                LoggerManager.this.mProxDiagnose.handleProxInfo(event);
                return;
            }
            if (type == 5) {
                LoggerManager.this.mAlsDiagnose.handleAlsInfo(event);
                return;
            }
            if (type == 6) {
                LoggerManager.this.mGyroDiagnose.handleGyroInfo(event);
                return;
            }
            if (type == 7) {
                LoggerManager.this.mProxDiagnose.handleTS3701(event);
                return;
            }
            if (type == 8) {
                LoggerManager.this.mStepDiagnose.handleStepInfo(event);
                return;
            }
            if (type == 9) {
                LoggerManager.this.mMagDiagnose.handleMagLib(event);
            } else if (type == 10) {
                LoggerManager.this.mGyroCaliNormal.handleGyroCaliData(event);
            } else if (type >= 100000) {
                LoggerManager.this.mSensorhubInfo.handleSensorhubInfo(event);
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putLoggerVcode() {
        this.mGyroCaliNormal.putRecordVcode();
        this.mAccDiagnose.putRecordVcode();
        this.mGyroDiagnose.putRecordVcode();
        this.mAlsDiagnose.putRecordVcode();
        this.mMagDiagnose.putRecordVcode();
        this.mProxDiagnose.putRecordVcode();
        this.mStepDiagnose.putRecordVcode();
    }
}
