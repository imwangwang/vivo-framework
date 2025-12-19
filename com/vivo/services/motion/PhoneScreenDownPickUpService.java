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
public final class PhoneScreenDownPickUpService implements IMotionRecognitionService {
    private static final int MSG_PHONE_SCREEN_DOWN_PICK_UP_DET_START = 1;
    private static final int MSG_PHONE_SCREEN_DOWN_PICK_UP_DET_STOP = 2;
    private static final int MSG_PHONE_SCREEN_DOWN_PICK_UP_DET_TRIGER = 3;
    private static final String TAG = "PhoneScreenDownPickUpService";
    private static PhoneScreenDownPickUpService mSinglePhoneScreenDownPickUpService = new PhoneScreenDownPickUpService();
    private SensorManager mSensorManager;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private boolean isIdle = true;
    private boolean isPhoneScreenDownPickUpWorking = false;
    private MotionSensorEventListener gyroScopeListener = new MotionSensorEventListener();
    private PhonePickUpAnalyzer mPhonePickUpAnalyzer = new PhonePickUpAnalyzer();

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            if (event.sensor.getType() == 4 && PhoneScreenDownPickUpService.this.isIdle) {
                PhoneScreenDownPickUpService.this.isIdle = false;
                PhoneScreenDownPickUpService.this.isIdle = PhoneScreenDownPickUpService.this.mPhonePickUpAnalyzer.judge(event);
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    private class PhoneScreenDownPickUpServiceHandler extends Handler {
        public PhoneScreenDownPickUpServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    VLog.d(PhoneScreenDownPickUpService.TAG, "MSG_PHONE_SCREEN_DOWN_PICK_UP_DET_START");
                    break;
                case 2:
                    VLog.d(PhoneScreenDownPickUpService.TAG, "MSG_PHONE_SCREEN_DOWN_PICK_UP_DET_STOP");
                    break;
                case 3:
                    Message smsg = Message.obtain();
                    smsg.what = 16;
                    Integer IntegerActionType = new Integer(24);
                    smsg.obj = IntegerActionType;
                    if (PhoneScreenDownPickUpService.this.mCallBackHandler != null) {
                        PhoneScreenDownPickUpService.this.mCallBackHandler.sendMessage(smsg);
                        VLog.d(PhoneScreenDownPickUpService.TAG, "MSG_PHONE_SCREEN_DOWN_PICK_UP_DET_TRIGER");
                    }
                    if (PhoneScreenDownPickUpService.this.mServiceHandler != null) {
                        PhoneScreenDownPickUpService.this.mServiceHandler.removeMessages(2);
                        PhoneScreenDownPickUpService.this.mServiceHandler.sendEmptyMessage(2);
                        break;
                    }
                    break;
            }
        }
    }

    private class PhonePickUpAnalyzer {
        private static final int DISCARDED_NUM = 5;
        private static final int PICK_UP_ANGLE = 30;
        private static final int SAME_TIME_NUM = 10;
        private static final int SAMPLE_NUM = 600;
        private static final int SAMPLE_TIME = 3000;
        private float last_time = 0.0f;
        private float current_time = 0.0f;
        private float time_sum = 0.0f;
        private float pick_up_x_left_angle = 0.0f;
        private float pick_up_y_left_angle = 0.0f;
        private int log_count = 0;
        private int same_time_count = 0;
        private int sample_count = 0;
        private int analysis_num = 0;
        private boolean triger_flag = false;
        private boolean pick_up_flag = false;
        private float[] gyro_data_time_buf = new float[600];
        private float[] angle_sum = new float[3];
        private float[][] gyro_data_buf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 600, 3);

        public PhonePickUpAnalyzer() {
        }

        public void reset() {
            this.last_time = 0.0f;
            this.log_count = 0;
            this.same_time_count = 0;
            this.sample_count = 0;
            this.analysis_num = 0;
            this.triger_flag = false;
            this.pick_up_flag = false;
            for (int m = 0; m < 600; m++) {
                for (int n = 0; n < 3; n++) {
                    this.gyro_data_buf[m][n] = 0.0f;
                }
                this.gyro_data_time_buf[m] = 0.0f;
            }
            this.pick_up_x_left_angle = AllConfig.SWITCH_ANGLE - AllConfig.POSTURE_Y_ANGLE;
            if (this.pick_up_x_left_angle < 5.0f) {
                this.pick_up_x_left_angle += 5.0f;
            }
            this.pick_up_y_left_angle = AllConfig.SWITCH_ANGLE - AllConfig.POSTURE_X_ANGLE;
            if (this.pick_up_y_left_angle < 5.0f) {
                this.pick_up_y_left_angle += 5.0f;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean judge(SensorEvent event) {
            if (this.triger_flag) {
                return true;
            }
            this.current_time = event.timestamp / 1000000;
            if (this.current_time - this.last_time < 5.0f) {
                if (this.last_time == this.current_time) {
                    this.same_time_count++;
                    VLog.d(PhoneScreenDownPickUpService.TAG, "last_time is same as current_time.");
                } else {
                    this.same_time_count = 0;
                }
                if (this.last_time > this.current_time) {
                    this.last_time = this.current_time;
                    VLog.d(PhoneScreenDownPickUpService.TAG, "last_time is bigger than current_time.");
                }
                if (this.same_time_count < 10) {
                    return true;
                }
                this.same_time_count = 11;
            }
            this.last_time = this.current_time;
            for (int m = 599; m > 0; m--) {
                for (int n = 0; n < 3; n++) {
                    this.gyro_data_buf[m][n] = this.gyro_data_buf[m - 1][n];
                    this.gyro_data_time_buf[m] = this.gyro_data_time_buf[m - 1];
                }
            }
            this.gyro_data_buf[0][0] = (event.values[0] * 180.0f) / 3.1415925f;
            this.gyro_data_buf[0][1] = (event.values[1] * 180.0f) / 3.1415925f;
            this.gyro_data_buf[0][2] = (event.values[2] * 180.0f) / 3.1415925f;
            this.gyro_data_time_buf[0] = this.current_time;
            if (this.log_count == 0 || this.log_count > 10) {
                this.log_count = 0;
                VLog.d(PhoneScreenDownPickUpService.TAG, " x:" + this.gyro_data_buf[0][0] + " y:" + this.gyro_data_buf[0][1] + " z:" + this.gyro_data_buf[0][2]);
            }
            this.log_count++;
            this.sample_count++;
            if (this.sample_count > 600) {
                this.sample_count = 600;
            }
            if (this.sample_count > 5) {
                this.analysis_num = this.sample_count - 5;
            } else {
                this.analysis_num = 0;
            }
            for (int k = 0; k < 3; k++) {
                this.angle_sum[k] = 0.0f;
            }
            this.time_sum = 0.0f;
            int i = 0;
            while (true) {
                if (i >= this.analysis_num) {
                    break;
                }
                for (int j = 0; j < 3; j++) {
                    if (this.same_time_count < 10) {
                        this.angle_sum[j] = this.angle_sum[j] + ((this.gyro_data_buf[i][j] * (this.gyro_data_time_buf[i] - this.gyro_data_time_buf[i + 1])) / 1000.0f);
                    } else {
                        this.angle_sum[j] = this.angle_sum[j] + ((this.gyro_data_buf[i][j] * 10.0f) / 1000.0f);
                    }
                }
                if (Math.abs(this.angle_sum[0]) > this.pick_up_x_left_angle) {
                    this.pick_up_flag = true;
                    VLog.d(PhoneScreenDownPickUpService.TAG, "x_axis angle_sum[0]:" + this.angle_sum[0]);
                    break;
                }
                if (Math.abs(this.angle_sum[1]) > this.pick_up_y_left_angle) {
                    this.pick_up_flag = true;
                    VLog.d(PhoneScreenDownPickUpService.TAG, "y_axis angle_sum[1]:" + this.angle_sum[1]);
                    break;
                }
                if (this.same_time_count < 10) {
                    this.time_sum = (this.time_sum + this.gyro_data_time_buf[i]) - this.gyro_data_time_buf[i + 1];
                } else {
                    this.time_sum += 10.0f;
                }
                if (this.time_sum > 3000.0f) {
                    break;
                }
                i++;
            }
            if (!this.pick_up_flag || PhoneScreenDownPickUpService.this.mServiceHandler == null) {
                return true;
            }
            PhoneScreenDownPickUpService.this.mServiceHandler.sendEmptyMessage(3);
            this.triger_flag = true;
            VLog.d(PhoneScreenDownPickUpService.TAG, "phone screen down pick up analysis finish.");
            return true;
        }
    }

    public static PhoneScreenDownPickUpService getInstance() {
        return mSinglePhoneScreenDownPickUpService;
    }

    private PhoneScreenDownPickUpService() {
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService");
        if (!this.isPhoneScreenDownPickUpWorking) {
            this.mContext = context;
            this.isPhoneScreenDownPickUpWorking = true;
            this.mCallBackHandler = handler;
            this.mPhonePickUpAnalyzer.reset();
            this.mServiceHandler = new PhoneScreenDownPickUpServiceHandler(handler.getLooper());
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mSensorManager != null) {
                this.mSensorManager.registerListener(this.gyroScopeListener, this.mSensorManager.getDefaultSensor(4), 0, this.mServiceHandler);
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
        VLog.d(TAG, "stopMotionRecognitionService " + this.isPhoneScreenDownPickUpWorking);
        if (this.isPhoneScreenDownPickUpWorking) {
            this.isPhoneScreenDownPickUpWorking = false;
            this.mServiceHandler.removeMessages(2);
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
            if (this.mSensorManager != null) {
                this.mSensorManager.unregisterListener(this.gyroScopeListener);
            }
            this.mSensorManager = null;
        }
        return true;
    }
}
