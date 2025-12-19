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
public final class PhoneScreenDownService implements IMotionRecognitionService {
    private static final double EARTH_GRAVITY = -9.801d;
    private static final float LENGTH_SIDE_ANGLE = 15.0f;
    private static final int MSG_PHONE_POSTURE_DET_START = 1;
    private static final int MSG_PHONE_POSTURE_DET_STOP = 2;
    private static final int MSG_PHONE_POSTURE_DET_TRIGER_NO = 4;
    private static final int MSG_PHONE_POSTURE_DET_TRIGER_YES = 3;
    private static final String TAG = "PhoneScreenDownService";
    private static final float WIDTH_SIDE_ANGLE = 15.0f;
    private static PhoneScreenDownService mSinglePhoneScreenDownService = new PhoneScreenDownService();
    private SensorManager mSensorManager;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private boolean isIdle = true;
    private boolean isPhoneScreenDownWorking = false;
    private MotionSensorEventListener accelerometerListener = new MotionSensorEventListener();
    private PhonePostureAnalyzer mPhonePostureAnalyzer = new PhonePostureAnalyzer();

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == 1 && PhoneScreenDownService.this.isIdle) {
                PhoneScreenDownService.this.isIdle = false;
                PhoneScreenDownService.this.isIdle = PhoneScreenDownService.this.mPhonePostureAnalyzer.judge(event);
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class PhoneScreenDownServiceHandler extends Handler {
        public PhoneScreenDownServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    VLog.d(PhoneScreenDownService.TAG, "MSG_PHONE_POSTURE_DET_START");
                    break;
                case 2:
                    VLog.d(PhoneScreenDownService.TAG, "MSG_PHONE_POSTURE_DET_STOP");
                    break;
                case 3:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(22);
                    smsg.obj = IntegerActionType;
                    if (PhoneScreenDownService.this.mCallBackHandler != null) {
                        PhoneScreenDownService.this.mCallBackHandler.sendMessage(smsg);
                        VLog.d(PhoneScreenDownService.TAG, "MSG_PHONE_POSTURE_DET_TRIGER");
                    }
                    if (PhoneScreenDownService.this.mServiceHandler != null) {
                        try {
                            PhoneScreenDownService.this.mServiceHandler.removeMessages(2);
                            PhoneScreenDownService.this.mServiceHandler.sendEmptyMessage(2);
                            break;
                        } catch (Exception e) {
                            return;
                        }
                    }
                    break;
                case 4:
                    Message smsg2 = Message.obtain();
                    smsg2.what = 16;
                    Integer IntegerActionType2 = new Integer(23);
                    smsg2.obj = IntegerActionType2;
                    if (PhoneScreenDownService.this.mCallBackHandler != null) {
                        PhoneScreenDownService.this.mCallBackHandler.sendMessage(smsg2);
                        VLog.d(PhoneScreenDownService.TAG, "MSG_PHONE_POSTURE_DET_TRIGER");
                    }
                    if (PhoneScreenDownService.this.mServiceHandler != null) {
                        try {
                            PhoneScreenDownService.this.mServiceHandler.removeMessages(2);
                            PhoneScreenDownService.this.mServiceHandler.sendEmptyMessage(2);
                            break;
                        } catch (Exception e2) {
                            return;
                        }
                    }
                    break;
            }
        }
    }

    private class PhonePostureAnalyzer {
        private static final int ANALYSIS_NUM = 5;
        private static final int DISCARDED_NUM = 3;
        private static final int SAMPLE_NUM = 20;
        private static final int SAMPLE_TIME = 150;
        private float[][] cali_data_buf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 20, 3);
        private boolean start_flag = true;
        private boolean state_flag = false;
        private boolean static_flag = false;
        private boolean triger_flag = false;
        private int sample_count = 0;
        private long start_time = 0;
        private long last_time = 0;
        private long current_time = 0;
        private float z_th = 0.0f;
        private float width_y_th = 0.0f;
        private float width_z_th = 0.0f;
        private float length_x_th = 0.0f;
        private float length_z_th = 0.0f;

        public PhonePostureAnalyzer() {
        }

        public void reset() {
            this.start_flag = true;
            this.triger_flag = false;
            this.sample_count = 0;
            this.last_time = 0L;
            this.width_y_th = ((float) Math.sin((AllConfig.REMIND_ANGLE * 3.1415926d) / 180.0d)) * (-9.801f);
            this.length_x_th = ((float) Math.sin((AllConfig.REMIND_ANGLE * 3.1415926d) / 180.0d)) * (-9.801f);
            this.z_th = ((float) Math.cos((AllConfig.REMIND_ANGLE * 3.1415926d) / 180.0d)) * (-9.801f) * ((float) Math.cos((AllConfig.REMIND_ANGLE * 3.1415926d) / 180.0d));
            for (int m = 0; m < 20; m++) {
                for (int n = 0; n < 3; n++) {
                    this.cali_data_buf[m][n] = 0.0f;
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean judge(SensorEvent event) {
            float[] analysis_posture_x_angle;
            PhonePostureAnalyzer phonePostureAnalyzer = this;
            float[] analysis_max = new float[3];
            float[] analysis_min = new float[3];
            float[] analysis_sum = new float[3];
            float[] analysis_abs_max = new float[3];
            float[] analysis_posture_x_angle2 = new float[5];
            float[] analysis_posture_y_angle = new float[5];
            if (phonePostureAnalyzer.triger_flag) {
                return true;
            }
            phonePostureAnalyzer.state_flag = false;
            phonePostureAnalyzer.static_flag = false;
            if (!phonePostureAnalyzer.start_flag) {
                analysis_posture_x_angle = analysis_posture_x_angle2;
            } else {
                analysis_posture_x_angle = analysis_posture_x_angle2;
                phonePostureAnalyzer.start_time = event.timestamp / 1000000;
                phonePostureAnalyzer.start_flag = false;
            }
            phonePostureAnalyzer.current_time = event.timestamp / 1000000;
            if (phonePostureAnalyzer.current_time - phonePostureAnalyzer.last_time < 5) {
                if (phonePostureAnalyzer.last_time > phonePostureAnalyzer.current_time) {
                    phonePostureAnalyzer.last_time = phonePostureAnalyzer.current_time;
                    VLog.d(PhoneScreenDownService.TAG, "last_time is bigger than current_time.");
                }
                return true;
            }
            phonePostureAnalyzer.last_time = phonePostureAnalyzer.current_time;
            for (int m = 19; m > 0; m--) {
                for (int n = 0; n < 3; n++) {
                    phonePostureAnalyzer.cali_data_buf[m][n] = phonePostureAnalyzer.cali_data_buf[m - 1][n];
                }
            }
            phonePostureAnalyzer.cali_data_buf[0][0] = event.values[0];
            phonePostureAnalyzer.cali_data_buf[0][1] = event.values[1];
            phonePostureAnalyzer.cali_data_buf[0][2] = event.values[2];
            phonePostureAnalyzer.sample_count++;
            if (phonePostureAnalyzer.current_time - phonePostureAnalyzer.start_time > 150 && PhoneScreenDownService.this.mServiceHandler != null) {
                try {
                    PhoneScreenDownService.this.mServiceHandler.sendEmptyMessage(4);
                } catch (Exception e) {
                }
                phonePostureAnalyzer.triger_flag = true;
                VLog.d(PhoneScreenDownService.TAG, "time is out of threshold");
                return true;
            }
            if (phonePostureAnalyzer.sample_count > 20) {
                if (PhoneScreenDownService.this.mServiceHandler != null) {
                    try {
                        PhoneScreenDownService.this.mServiceHandler.sendEmptyMessage(4);
                    } catch (Exception e2) {
                    }
                    phonePostureAnalyzer.triger_flag = true;
                    VLog.d(PhoneScreenDownService.TAG, "sample number is out of threshold");
                    return true;
                }
            } else if (phonePostureAnalyzer.sample_count < 8) {
                return true;
            }
            for (int j = 0; j < 3; j++) {
                analysis_max[j] = phonePostureAnalyzer.cali_data_buf[0][j];
                analysis_min[j] = phonePostureAnalyzer.cali_data_buf[0][j];
                analysis_sum[j] = phonePostureAnalyzer.cali_data_buf[0][j];
                for (int i = 1; i < 5; i++) {
                    if (analysis_max[j] < phonePostureAnalyzer.cali_data_buf[i][j]) {
                        analysis_max[j] = phonePostureAnalyzer.cali_data_buf[i][j];
                    }
                    if (analysis_min[j] > phonePostureAnalyzer.cali_data_buf[i][j]) {
                        analysis_min[j] = phonePostureAnalyzer.cali_data_buf[i][j];
                    }
                    analysis_sum[j] = analysis_sum[j] + phonePostureAnalyzer.cali_data_buf[0][j];
                }
            }
            if (Math.abs(analysis_max[0] - analysis_min[0]) < 0.5d && Math.abs(analysis_max[1] - analysis_min[1]) < 0.5d && Math.abs(analysis_max[2] - analysis_min[2]) < 1.0f) {
                phonePostureAnalyzer.static_flag = true;
            }
            if (!phonePostureAnalyzer.static_flag) {
                if (Math.abs(analysis_max[0]) > Math.abs(analysis_min[0])) {
                    analysis_abs_max[0] = Math.abs(analysis_max[0]);
                } else {
                    analysis_abs_max[0] = Math.abs(analysis_min[0]);
                }
                if (Math.abs(analysis_max[1]) > Math.abs(analysis_min[1])) {
                    analysis_abs_max[1] = Math.abs(analysis_max[1]);
                } else {
                    analysis_abs_max[1] = Math.abs(analysis_min[1]);
                }
                if (Math.abs(analysis_max[2]) > Math.abs(analysis_min[2])) {
                    analysis_abs_max[2] = analysis_max[2];
                } else {
                    analysis_abs_max[2] = analysis_min[2];
                }
                if (analysis_abs_max[0] < Math.abs(phonePostureAnalyzer.length_x_th) && analysis_abs_max[1] < Math.abs(phonePostureAnalyzer.width_y_th) && analysis_abs_max[2] < phonePostureAnalyzer.z_th) {
                    for (int a = 0; a < 5; a++) {
                        analysis_posture_x_angle[a] = (float) ((Math.abs(Math.asin(phonePostureAnalyzer.cali_data_buf[a][0] / phonePostureAnalyzer.cali_data_buf[a][2])) * 180.0d) / 3.1415926d);
                        analysis_posture_y_angle[a] = (float) ((Math.abs(Math.asin(phonePostureAnalyzer.cali_data_buf[a][1] / phonePostureAnalyzer.cali_data_buf[a][2])) * 180.0d) / 3.1415926d);
                    }
                    AllConfig.POSTURE_X_ANGLE = analysis_posture_x_angle[0];
                    AllConfig.POSTURE_Y_ANGLE = analysis_posture_y_angle[0];
                    for (int b = 1; b < 5; b++) {
                        if (AllConfig.POSTURE_X_ANGLE < analysis_posture_x_angle[b]) {
                            AllConfig.POSTURE_X_ANGLE = analysis_posture_x_angle[b];
                        }
                        if (AllConfig.POSTURE_Y_ANGLE < analysis_posture_y_angle[b]) {
                            AllConfig.POSTURE_Y_ANGLE = analysis_posture_y_angle[b];
                        }
                    }
                    if (AllConfig.POSTURE_X_ANGLE > AllConfig.REMIND_ANGLE || AllConfig.POSTURE_Y_ANGLE > AllConfig.REMIND_ANGLE) {
                        phonePostureAnalyzer.state_flag = false;
                    } else {
                        phonePostureAnalyzer.state_flag = true;
                    }
                    VLog.d(PhoneScreenDownService.TAG, "AllConfig.POSTURE_X_ANGLE: " + AllConfig.POSTURE_X_ANGLE + "AllConfig.POSTURE_Y_ANGLE: " + AllConfig.POSTURE_Y_ANGLE + " state_flag:" + phonePostureAnalyzer.static_flag);
                }
            } else if (Math.abs(analysis_sum[0] / 5.0f) < Math.abs(phonePostureAnalyzer.length_x_th) && Math.abs(analysis_sum[1] / 5.0f) < Math.abs(phonePostureAnalyzer.width_y_th) && analysis_sum[2] / 5.0f < phonePostureAnalyzer.z_th) {
                AllConfig.POSTURE_X_ANGLE = (float) ((Math.abs(Math.asin(analysis_sum[0] / analysis_sum[2])) * 180.0d) / 3.1415926d);
                AllConfig.POSTURE_Y_ANGLE = (float) ((Math.abs(Math.asin(analysis_sum[1] / analysis_sum[2])) * 180.0d) / 3.1415926d);
                if (AllConfig.POSTURE_X_ANGLE > AllConfig.REMIND_ANGLE || AllConfig.POSTURE_Y_ANGLE > AllConfig.REMIND_ANGLE) {
                    phonePostureAnalyzer = this;
                    phonePostureAnalyzer.state_flag = false;
                    VLog.d(PhoneScreenDownService.TAG, " AllConfig.POSTURE_X_ANGLE:" + AllConfig.POSTURE_X_ANGLE + " AllConfig.POSTURE_Y_ANGLE:" + AllConfig.POSTURE_Y_ANGLE + " state_flag:" + phonePostureAnalyzer.static_flag);
                } else {
                    phonePostureAnalyzer = this;
                    phonePostureAnalyzer.state_flag = true;
                    VLog.d(PhoneScreenDownService.TAG, " AllConfig.POSTURE_X_ANGLE:" + AllConfig.POSTURE_X_ANGLE + " AllConfig.POSTURE_Y_ANGLE:" + AllConfig.POSTURE_Y_ANGLE + " state_flag:" + phonePostureAnalyzer.static_flag);
                }
            }
            if (!phonePostureAnalyzer.state_flag || PhoneScreenDownService.this.mServiceHandler == null) {
                return true;
            }
            try {
                PhoneScreenDownService.this.mServiceHandler.sendEmptyMessage(3);
            } catch (Exception e3) {
            }
            phonePostureAnalyzer.triger_flag = true;
            VLog.d(PhoneScreenDownService.TAG, "phone posture analysis finish.");
            return true;
        }
    }

    public static PhoneScreenDownService getInstance() {
        return mSinglePhoneScreenDownService;
    }

    private PhoneScreenDownService() {
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService");
        if (!this.isPhoneScreenDownWorking) {
            this.mContext = context;
            this.isPhoneScreenDownWorking = true;
            this.mCallBackHandler = handler;
            this.mPhonePostureAnalyzer.reset();
            this.mServiceHandler = new PhoneScreenDownServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mSensorManager != null) {
                this.mSensorManager.registerListener(this.accelerometerListener, this.mSensorManager.getDefaultSensor(1), 0, this.mServiceHandler);
            }
        }
        Message msg = Message.obtain();
        msg.what = 1;
        if (this.mServiceHandler != null) {
            try {
                this.mServiceHandler.sendMessage(msg);
            } catch (Exception e) {
            }
        }
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        Message msg = Message.obtain();
        msg.what = 2;
        if (this.mServiceHandler != null) {
            try {
                this.mServiceHandler.sendMessage(msg);
            } catch (Exception e) {
            }
        }
        VLog.d(TAG, "stopMotionRecognitionService " + this.isPhoneScreenDownWorking);
        if (this.isPhoneScreenDownWorking) {
            this.isPhoneScreenDownWorking = false;
            this.mServiceHandler.removeMessages(2);
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            if (this.mSensorManager != null) {
                this.mSensorManager.unregisterListener(this.accelerometerListener);
            }
            this.mSensorManager = null;
        }
        return true;
    }
}
