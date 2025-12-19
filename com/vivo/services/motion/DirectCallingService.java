package com.vivo.services.motion;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.FingerprintConstants;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.services.cipher.utils.Contants;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;
import vivo.app.VivoFrameworkFactory;
import vivo.app.proxcali.AbsVivoProxCaliManager;

/* loaded from: classes.dex */
public final class DirectCallingService implements IMotionRecognitionService {
    private static final int INIT_STATE_DATA_THRESHOLD = 10;
    private static final String KEY_MAX_CREST_CNT = "MaxCrestCnt";
    private static final String KEY_MAX_MOTION_IDX = "MaxMotionIdx";
    private static final String KEY_MOTION_MAX = "MontionMax";
    private static final String KEY_MOTION_MIN = "MontionMin";
    private static final String KEY_WIN_RESAMPLE = "WinReSample";
    private static final int MAG_VIBRATOR_STATIC_THRESHOLD = 3;
    private static final int MOTION_DET_SAMPLE_TOTAL = 64;
    private static final int MOTION_DET_STATE_ANALIST = 2;
    private static final int MOTION_DET_STATE_GETDATA = 1;
    private static final int MOTION_DET_STATE_IDLE = 0;
    private static final int MOTION_DET_STATE_RECOVER = 3;
    private static final int MSG_CONVER_STATE_TO_ANALIST = 2;
    private static final int MSG_CONVER_STATE_TO_GETDATA = 1;
    private static final int MSG_CONVER_STATE_TO_IDLE = 0;
    private static final int MSG_CONVER_STATE_TO_RECOVER = 3;
    private static final int MSG_GYRO_RATE_SWITCH_TO_HIGH = 20;
    private static final int MSG_GYRO_RATE_SWITCH_TO_LOW = 10;
    private static final int MSG_GYRO_STOP = 15;
    private static final int MSG_PICK_UP_ACTION_TRIGER = 4;
    private static final int MSG_PROXIMITY_PARAM_DISABLE = 6;
    private static final int MSG_PROXIMITY_PARAM_ENABLE = 5;
    private static final String TAG = "DirectCallingService";
    private static final float TYPICAL_PROXIMITY_THRESHOLD = 5.0f;
    private static final String mConfigFile = "/etc/motion_recognition.conf";
    private SensorManager MotionDetSensorManager;
    private MotionSensorEventListener VivoMotionListener;
    private Handler mProximityDataHandler;
    private HandlerThread mProximityDataThread;
    private Sensor mProximitySensor;
    private AbsVivoProxCaliManager mVivoProxCaliManager;
    private static DirectCallingService singleDirectCallingService = new DirectCallingService();
    private static int mProxyCloseThreshold = 230;
    private static final Object mDataLock = new Object();
    private static final Object mHandleLock = new Object();
    private static float[] last_mag_data = new float[3];
    private static int gyroRate = -1;
    private static long recordGyroTime = -1;
    private static int accRate = -1;
    private static long recordAccTime = -1;
    private boolean isDirectCallingServiceWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private AudioManager mAudioManager = null;
    int callVibrateSetting = 0;
    int ringLevel = -1;
    private int MotionDetState = 0;
    private boolean mEnabled = false;
    private Context mContext = null;
    private int MAX_CREST_CNT = 15;
    private int MAX_CREST_CNT_1222 = 25;
    private int MAX_MOTION_IDX = 5;
    private int MAX_MOTION_IDX_1222 = 3;
    private float MOTION_MIN = 1.2f;
    private float MOTION_MIN_1222 = 1.5f;
    private float MOTION_MIN_X_1222 = 2.0f;
    private float MOTION_MIN_Y_1222 = 0.5f;
    private float MOTION_MAX = 25.0f;
    private float MOTION_MAX_AKM = 30.0f;
    private float WIN_RESAMPLE = 3.0f;
    private float prox_close_acc_x = 0.0f;
    private float prox_close_acc_y = 0.0f;
    private float prox_close_acc_z = 0.0f;
    private float MOTION_AKM_MAX = 10.0f;
    private int VibratorState = 0;
    private int VibratorStateCount = 0;
    private int VibratorStaticCount = 0;
    private int ProximitState = -1;
    private int pick_up_cnt_threshhold = -1;
    private int pick_up_cnt_motion = -1;
    float[] degreeSumCall = new float[3];
    private boolean mDataOperate = false;
    private long pick_up_count = 0;
    private long pick_up_time = 0;
    private long prox_away_time = 0;
    private long[] time_buf = new long[100];
    private float[][] gyro_data_buf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 100, 3);
    private int gyroCount = 0;
    private boolean gyroHighFlag = false;
    private int pick_hand = 0;
    private int data_abandon = 0;
    private boolean first_flag = false;
    private boolean mag_vibrator_state = false;
    private int mag_vibrator_counter = 0;
    private int mag_ab = 0;
    private boolean proxSensorEnabled = false;
    private MotionAngDevPara MotionAngDevParaX = new MotionAngDevPara();
    private MotionAngDevPara MotionAngDevParaY = new MotionAngDevPara();
    private MotionAngDevPara MotionAngDevParaZ = new MotionAngDevPara();
    private MotionAccPara MotionAccDevParaX = new MotionAccPara();
    private MotionAccPara MotionAccDevParaY = new MotionAccPara();
    private MotionAccPara MotionAccDevParaZ = new MotionAccPara();
    private MotionSensorEventListener acceleromererListener = new MotionSensorEventListener();
    private MotionSensorEventListener MagneticListener = new MotionSensorEventListener();
    private MotionSensorEventListener GproScopeListener = new MotionSensorEventListener();
    private MotionSensorEventListener RotationVectorListener = new MotionSensorEventListener();
    private MotionSensorEventListener ProximityListener = new MotionSensorEventListener();

    private class MotionSensorEventListener implements SensorEventListener {
        public float[][] count_gather_buf;
        public int count_gather_idx;
        private long current;
        private int data_ab;
        private long last;
        private int last_prox;
        private int pick_up_cnt;
        public int stable_cnt;

        private MotionSensorEventListener() {
            this.count_gather_buf = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 64, 3);
            this.count_gather_idx = 0;
            this.stable_cnt = 0;
            this.last_prox = -1;
            this.pick_up_cnt = 0;
            this.current = 0L;
            this.last = 0L;
            this.data_ab = 0;
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            float mProximityThreshold;
            if (DirectCallingService.this.MotionDetState != 1 && DirectCallingService.this.MotionDetState != 2 && ((!AllConfig.mIsAKMVirtGryo || this.data_ab % 2 != 0) && ((!DirectCallingService.this.first_flag || event.sensor.getType() != 4) && event.sensor.getType() == 4 && SystemClock.elapsedRealtime() - DirectCallingService.recordGyroTime > DirectCallingService.gyroRate * 9.0E-4d))) {
                for (int m = 63; m > 0; m--) {
                    for (int n = 0; n < 3; n++) {
                        this.count_gather_buf[m][n] = this.count_gather_buf[m - 1][n];
                    }
                }
                this.count_gather_buf[0][0] = event.values[0];
                this.count_gather_buf[0][1] = event.values[1];
                this.count_gather_buf[0][2] = event.values[2];
                this.count_gather_idx++;
                if (this.count_gather_idx == 64) {
                    this.count_gather_idx = 0;
                }
                DirectCallingService.recordGyroTime = SystemClock.elapsedRealtime();
            }
            switch (event.sensor.getType()) {
                case 1:
                    if (DirectCallingService.this.MotionDetState != 1 && DirectCallingService.this.MotionDetState != 2 && SystemClock.elapsedRealtime() - DirectCallingService.recordAccTime >= DirectCallingService.accRate * 9.0E-4d) {
                        DirectCallingService.recordAccTime = SystemClock.elapsedRealtime();
                        if (AllConfig.mIsAKMVirtGryo && DirectCallingService.this.callVibrateSetting == 1) {
                            if (3.5f < Math.abs(event.values[1]) && 9.0f < Math.abs(event.values[2]) && 10.6f > Math.abs(event.values[2])) {
                                DirectCallingService.this.VibratorStateCount++;
                                if (DirectCallingService.this.VibratorStateCount > 0) {
                                    DirectCallingService.this.VibratorState = DirectCallingService.this.VibratorStateCount;
                                }
                                DirectCallingService.this.VibratorStaticCount = 0;
                            } else {
                                DirectCallingService.this.VibratorStateCount = 0;
                                DirectCallingService.this.VibratorStaticCount++;
                                if (3 < DirectCallingService.this.VibratorStaticCount) {
                                    DirectCallingService.this.VibratorState = 0;
                                }
                            }
                        }
                        if ((AllConfig.mIsYASVirtGryo || AllConfig.mIsADSPAKMVirtGryo) && DirectCallingService.this.callVibrateSetting == 1) {
                            if (8.5f < Math.abs(event.values[2]) && 11.0f > Math.abs(event.values[2])) {
                                DirectCallingService.this.VibratorStateCount++;
                                if (DirectCallingService.this.VibratorStateCount > 0) {
                                    DirectCallingService.this.VibratorState = DirectCallingService.this.VibratorStateCount;
                                }
                                DirectCallingService.this.VibratorStaticCount = 0;
                            } else {
                                DirectCallingService.this.VibratorStateCount = 0;
                                DirectCallingService.this.VibratorStaticCount++;
                                if (3 < DirectCallingService.this.VibratorStaticCount) {
                                    DirectCallingService.this.VibratorState = 0;
                                }
                            }
                        }
                        if (!AllConfig.mIsAKMVirtGryo || this.data_ab % 4 != 0) {
                            DirectCallingService.this.MotionAccDevParaX.curr_device_Acc = event.values[0];
                            DirectCallingService.this.MotionAccDevParaY.curr_device_Acc = event.values[1];
                            DirectCallingService.this.MotionAccDevParaZ.curr_device_Acc = event.values[2];
                            float diff_acc_x = Math.abs(DirectCallingService.this.MotionAccDevParaX.curr_device_Acc - DirectCallingService.this.MotionAccDevParaX.tem_device_Acc);
                            float diff_acc_y = Math.abs(DirectCallingService.this.MotionAccDevParaY.curr_device_Acc - DirectCallingService.this.MotionAccDevParaY.tem_device_Acc);
                            float diff_acc_z = Math.abs(DirectCallingService.this.MotionAccDevParaZ.curr_device_Acc - DirectCallingService.this.MotionAccDevParaZ.tem_device_Acc);
                            if (diff_acc_x > 2.0f || diff_acc_y > 2.0d || diff_acc_z > 2.0d) {
                                DirectCallingService.this.MotionAccDevParaX.tem_device_Acc = DirectCallingService.this.MotionAccDevParaX.curr_device_Acc;
                                DirectCallingService.this.MotionAccDevParaY.tem_device_Acc = DirectCallingService.this.MotionAccDevParaY.curr_device_Acc;
                                DirectCallingService.this.MotionAccDevParaZ.tem_device_Acc = DirectCallingService.this.MotionAccDevParaZ.curr_device_Acc;
                                this.stable_cnt = 0;
                            } else {
                                this.stable_cnt++;
                            }
                            if (this.stable_cnt >= 5) {
                                DirectCallingService.this.MotionAccDevParaX.old_device_Acc = DirectCallingService.this.MotionAccDevParaX.curr_device_Acc;
                                DirectCallingService.this.MotionAccDevParaY.old_device_Acc = DirectCallingService.this.MotionAccDevParaY.curr_device_Acc;
                                DirectCallingService.this.MotionAccDevParaZ.old_device_Acc = DirectCallingService.this.MotionAccDevParaZ.curr_device_Acc;
                                this.stable_cnt = 0;
                            }
                            DirectCallingService.this.prox_close_acc_x = event.values[0];
                            DirectCallingService.this.prox_close_acc_y = event.values[1];
                            DirectCallingService.this.prox_close_acc_z = event.values[2];
                            break;
                        }
                    }
                    break;
                case 2:
                    if (10 > DirectCallingService.this.mag_ab) {
                        DirectCallingService.this.mag_ab++;
                        VLog.d(DirectCallingService.TAG, " TYPE_MAG test 1");
                        DirectCallingService.this.mag_vibrator_state = true;
                    }
                    if (10 == DirectCallingService.this.mag_ab) {
                        DirectCallingService.last_mag_data[0] = event.values[0];
                        DirectCallingService.last_mag_data[1] = event.values[1];
                        DirectCallingService.last_mag_data[2] = event.values[2];
                        DirectCallingService.this.mag_ab++;
                        VLog.d(DirectCallingService.TAG, " TYPE_MAG test 2 last_mag_data[0]:" + DirectCallingService.last_mag_data[0] + ",last_mag_data[1]:" + DirectCallingService.last_mag_data[1] + ",last_mag_data[2]:" + DirectCallingService.last_mag_data[2]);
                    }
                    if (10 < DirectCallingService.this.mag_ab) {
                        float[] mag_data_delta = {Math.abs(event.values[0] - DirectCallingService.last_mag_data[0]), Math.abs(event.values[1] - DirectCallingService.last_mag_data[1]), Math.abs(event.values[2] - DirectCallingService.last_mag_data[2])};
                        if (mag_data_delta[0] < 2.0f && mag_data_delta[1] < 2.0f && mag_data_delta[2] < 8.0f) {
                            DirectCallingService.this.mag_vibrator_counter++;
                            if (3 < DirectCallingService.this.mag_vibrator_counter) {
                                DirectCallingService.this.mag_vibrator_state = true;
                                break;
                            }
                        } else {
                            DirectCallingService.this.mag_vibrator_state = false;
                            DirectCallingService.this.mag_vibrator_counter = 0;
                            break;
                        }
                    }
                    break;
                case 4:
                    SystemProperties.get("ro.product.model.bbk", (String) null);
                    if (!DirectCallingService.this.first_flag) {
                        this.current = event.timestamp / 1000000;
                        if ((!AllConfig.mIsYASVirtGryo || this.current - this.last >= 15) && (!AllConfig.mIsAKMVirtGryo || this.data_ab % 2 != 0)) {
                            if (!DirectCallingService.this.mDataOperate && SystemClock.elapsedRealtime() - DirectCallingService.recordGyroTime < 2) {
                                synchronized (DirectCallingService.mDataLock) {
                                    for (int m2 = 99; m2 > 0; m2--) {
                                        for (int n2 = 0; n2 < 3; n2++) {
                                            DirectCallingService.this.gyro_data_buf[m2][n2] = DirectCallingService.this.gyro_data_buf[m2 - 1][n2];
                                        }
                                        DirectCallingService.this.time_buf[m2] = DirectCallingService.this.time_buf[m2 - 1];
                                    }
                                    if (AllConfig.mIsAKMVirtGryo) {
                                        for (int n3 = 0; n3 < 3; n3++) {
                                            float data_temp = event.values[n3] - DirectCallingService.this.gyro_data_buf[1][n3];
                                            if (DirectCallingService.this.MOTION_AKM_MAX <= data_temp) {
                                                DirectCallingService.this.gyro_data_buf[0][n3] = DirectCallingService.this.gyro_data_buf[1][n3] + DirectCallingService.this.MOTION_AKM_MAX;
                                            } else if ((-DirectCallingService.this.MOTION_AKM_MAX) >= data_temp) {
                                                DirectCallingService.this.gyro_data_buf[0][n3] = DirectCallingService.this.gyro_data_buf[1][n3] - DirectCallingService.this.MOTION_AKM_MAX;
                                            } else {
                                                DirectCallingService.this.gyro_data_buf[0][n3] = event.values[n3];
                                            }
                                        }
                                    } else {
                                        DirectCallingService.this.gyro_data_buf[0][0] = event.values[0];
                                        DirectCallingService.this.gyro_data_buf[0][1] = event.values[1];
                                        DirectCallingService.this.gyro_data_buf[0][2] = event.values[2];
                                    }
                                    DirectCallingService.this.time_buf[0] = event.timestamp / 1000000;
                                }
                            }
                            if (this.current - this.last > 150 && this.current - this.last < 250) {
                                VLog.d(DirectCallingService.TAG, " PG need to regiseter  gyro again");
                                DirectCallingService.this.MotionDetSensorManager.unregisterListener(DirectCallingService.this.GproScopeListener);
                                DirectCallingService.this.first_flag = true;
                                if (AllConfig.mIsAKMVirtGryo) {
                                    DirectCallingService.gyroRate = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
                                    DirectCallingService.this.MotionDetSensorManager.registerListener(DirectCallingService.this.GproScopeListener, DirectCallingService.this.MotionDetSensorManager.getDefaultSensor(4), DirectCallingService.gyroRate, DirectCallingService.this.mCallBackHandler);
                                } else {
                                    DirectCallingService.gyroRate = 20000;
                                    DirectCallingService.this.MotionDetSensorManager.registerListener(DirectCallingService.this.GproScopeListener, DirectCallingService.this.MotionDetSensorManager.getDefaultSensor(4), DirectCallingService.gyroRate, DirectCallingService.this.mCallBackHandler);
                                }
                            }
                            if (!AllConfig.mIsAKMVirtGryo || (DirectCallingService.this.callVibrateSetting != 1 && (!AllConfig.mIsDoubleloudspeaker || DirectCallingService.this.ringLevel <= 5))) {
                                if ((AllConfig.mIsYASVirtGryo || AllConfig.mIsADSPAKMVirtGryo) && DirectCallingService.this.callVibrateSetting == 1) {
                                    if (Math.abs(event.values[0]) > 0.8d && Math.abs(event.values[2]) > 1.0d && Math.abs(event.values[1]) > 0.4d) {
                                        VLog.d(DirectCallingService.TAG, "[PG_Data]" + Math.abs(event.values[0]) + ":" + Math.abs(event.values[2]) + ":" + Math.abs(event.values[1]) + ":pick_cnt" + this.pick_up_cnt + "mag_vibrator_state: " + DirectCallingService.this.mag_vibrator_state + "VibratorState: " + DirectCallingService.this.VibratorState);
                                        if (4 > DirectCallingService.this.VibratorState && !DirectCallingService.this.mag_vibrator_state && 1 == DirectCallingService.this.ProximitState) {
                                            this.pick_up_cnt++;
                                            DirectCallingService.this.pick_up_cnt_motion = this.pick_up_cnt;
                                        }
                                    } else {
                                        DirectCallingService directCallingService = DirectCallingService.this;
                                        this.pick_up_cnt = 0;
                                        directCallingService.pick_up_cnt_motion = 0;
                                    }
                                } else if (AllConfig.mIsADSPAKMVirtGryo && DirectCallingService.this.callVibrateSetting == 1) {
                                    if (Math.abs(event.values[0]) > 0.5d && Math.abs(event.values[2]) > 0.5d && Math.abs(event.values[1]) > 0.4d) {
                                        VLog.d(DirectCallingService.TAG, "[PG_Data]" + Math.abs(event.values[0]) + ":" + Math.abs(event.values[2]) + ":" + Math.abs(event.values[1]) + ":pick_cnt" + this.pick_up_cnt + "mag_vibrator_state: " + DirectCallingService.this.mag_vibrator_state + "VibratorState: " + DirectCallingService.this.VibratorState);
                                        if (4 > DirectCallingService.this.VibratorState && !DirectCallingService.this.mag_vibrator_state && 1 == DirectCallingService.this.ProximitState) {
                                            this.pick_up_cnt++;
                                            DirectCallingService.this.pick_up_cnt_motion = this.pick_up_cnt;
                                        }
                                    } else {
                                        DirectCallingService directCallingService2 = DirectCallingService.this;
                                        this.pick_up_cnt = 0;
                                        directCallingService2.pick_up_cnt_motion = 0;
                                    }
                                } else if (Math.abs(event.values[0]) > 0.8d && Math.abs(event.values[2]) > 0.5d && Math.abs(event.values[1]) > 0.4d) {
                                    VLog.d(DirectCallingService.TAG, "[PG_Data]" + Math.abs(event.values[0]) + ":" + Math.abs(event.values[2]) + ":" + Math.abs(event.values[1]) + ":pick_cnt" + this.pick_up_cnt);
                                    if (DirectCallingService.this.ProximitState == 1) {
                                        this.pick_up_cnt++;
                                    }
                                    DirectCallingService.this.pick_up_cnt_motion = this.pick_up_cnt;
                                } else {
                                    DirectCallingService directCallingService3 = DirectCallingService.this;
                                    this.pick_up_cnt = 0;
                                    directCallingService3.pick_up_cnt_motion = 0;
                                }
                            } else if ((Math.abs(event.values[0]) > 1.5d && Math.abs(event.values[2]) > 1.5d && Math.abs(event.values[1]) > 0.4d) || Math.abs(event.values[0]) + Math.abs(event.values[2]) + Math.abs(event.values[1]) > 3.0d) {
                                VLog.d(DirectCallingService.TAG, "[PG_Data]" + Math.abs(event.values[0]) + ":" + Math.abs(event.values[2]) + ":" + Math.abs(event.values[1]) + ":pick_cnt" + this.pick_up_cnt + "callVibrateSetting " + DirectCallingService.this.callVibrateSetting + " VibratorState:" + DirectCallingService.this.VibratorState + " mag_vibrator_state:" + DirectCallingService.this.mag_vibrator_state);
                                if (5 > DirectCallingService.this.VibratorState && !DirectCallingService.this.mag_vibrator_state && 1 == DirectCallingService.this.ProximitState) {
                                    this.pick_up_cnt++;
                                    DirectCallingService.this.pick_up_cnt_motion = this.pick_up_cnt;
                                }
                            } else {
                                DirectCallingService directCallingService4 = DirectCallingService.this;
                                this.pick_up_cnt = 0;
                                directCallingService4.pick_up_cnt_motion = 0;
                            }
                            if (Math.abs(event.values[0]) > 10.0d || Math.abs(event.values[1]) > 10.0d || Math.abs(event.values[2]) > 12.0d) {
                                DirectCallingService directCallingService5 = DirectCallingService.this;
                                this.pick_up_cnt = 0;
                                directCallingService5.pick_up_cnt_motion = 0;
                                VLog.w(DirectCallingService.TAG, "GYROSCOPE DATA ERROR");
                            }
                            if (this.pick_up_cnt >= DirectCallingService.this.pick_up_cnt_threshhold && DirectCallingService.this.mServiceHandler != null) {
                                DirectCallingService.this.pick_up_count++;
                                DirectCallingService.this.pick_up_time = event.timestamp / 1000000;
                                if (DirectCallingService.this.pickupDegreeAnalist()) {
                                    DirectCallingService directCallingService6 = DirectCallingService.this;
                                    this.pick_up_cnt = 0;
                                    directCallingService6.pick_up_cnt_motion = 0;
                                    if (AllConfig.mVibrate_badly) {
                                        VLog.d(DirectCallingService.TAG, "vibrate_badly_project pick up phone");
                                        if (DirectCallingService.this.prox_close_acc_y > 3.5d || Math.abs(DirectCallingService.this.prox_close_acc_x) > 2.5d) {
                                            synchronized (DirectCallingService.mHandleLock) {
                                                if (DirectCallingService.this.mServiceHandler != null) {
                                                    DirectCallingService.this.mServiceHandler.sendEmptyMessage(4);
                                                }
                                            }
                                            VLog.d(DirectCallingService.TAG, "vibrate_badly_project the acc value is x: " + DirectCallingService.this.prox_close_acc_x + " y: " + DirectCallingService.this.prox_close_acc_y + " z: " + DirectCallingService.this.prox_close_acc_z);
                                        } else {
                                            VLog.d(DirectCallingService.TAG, "vibrate_badly_project wrong judge, real x: " + DirectCallingService.this.prox_close_acc_x + " y: " + DirectCallingService.this.prox_close_acc_y + " z: " + DirectCallingService.this.prox_close_acc_z);
                                        }
                                    } else {
                                        VLog.d(DirectCallingService.TAG, "normal_project pick up phone");
                                        synchronized (DirectCallingService.mHandleLock) {
                                            if (DirectCallingService.this.mServiceHandler != null) {
                                                DirectCallingService.this.mServiceHandler.sendEmptyMessage(4);
                                            }
                                        }
                                    }
                                }
                            }
                            this.last = this.current;
                            break;
                        }
                    } else {
                        DirectCallingService.this.data_abandon++;
                        if (3 <= DirectCallingService.this.data_abandon) {
                            DirectCallingService.this.first_flag = false;
                            DirectCallingService.this.data_abandon = 0;
                            break;
                        }
                    }
                    break;
                case 8:
                case 32:
                    if (DirectCallingService.this.MotionDetSensorManager == null && DirectCallingService.this.mContext != null) {
                        DirectCallingService.this.MotionDetSensorManager = (SensorManager) DirectCallingService.this.mContext.getSystemService("sensor");
                    }
                    if (DirectCallingService.this.MotionDetSensorManager != null) {
                        DirectCallingService.this.mProximitySensor = DirectCallingService.this.MotionDetSensorManager.getDefaultSensor(8);
                    }
                    if (DirectCallingService.this.mProximitySensor == null) {
                        mProximityThreshold = 0.0f;
                    } else {
                        float mProximityThreshold2 = Math.min(DirectCallingService.this.mProximitySensor.getMaximumRange(), DirectCallingService.TYPICAL_PROXIMITY_THRESHOLD);
                        mProximityThreshold = mProximityThreshold2;
                    }
                    DirectCallingService directCallingService7 = DirectCallingService.this;
                    int i = (event.values[0] < 0.0f || event.values[0] >= mProximityThreshold) ? 1 : 0;
                    int logic_value = i;
                    directCallingService7.ProximitState = i;
                    VLog.d(DirectCallingService.TAG, "logic_value: " + logic_value + " last_prox: " + this.last_prox);
                    if (this.last_prox == logic_value) {
                        return;
                    }
                    if (logic_value == 0 && this.last_prox == 1) {
                        synchronized (DirectCallingService.mHandleLock) {
                            if (DirectCallingService.this.mServiceHandler != null) {
                                DirectCallingService.this.mServiceHandler.sendEmptyMessageDelayed(1, 200L);
                                DirectCallingService.this.prox_away_time = event.timestamp / 1000000;
                            }
                        }
                    } else if (logic_value == 1 && this.last_prox == 0) {
                        synchronized (DirectCallingService.mHandleLock) {
                            if (DirectCallingService.this.mServiceHandler != null) {
                                DirectCallingService.this.mServiceHandler.removeMessages(3);
                                DirectCallingService.this.mServiceHandler.sendEmptyMessage(3);
                            }
                        }
                    }
                    this.last_prox = logic_value;
                    break;
                    break;
                case 11:
                    if (DirectCallingService.this.MotionDetState != 1 && DirectCallingService.this.MotionDetState != 2) {
                        DirectCallingService.this.MotionAngDevParaX.curr_device_Ang = event.values[0];
                        DirectCallingService.this.MotionAngDevParaY.curr_device_Ang = event.values[1];
                        DirectCallingService.this.MotionAngDevParaZ.curr_device_Ang = event.values[2];
                        float diff_ang_x = Math.abs(DirectCallingService.this.MotionAngDevParaX.curr_device_Ang - DirectCallingService.this.MotionAngDevParaX.tem_device_Ang);
                        float diff_ang_x2 = diff_ang_x <= 1.0f ? diff_ang_x : 2.0f - diff_ang_x;
                        float diff_ang_y = Math.abs(DirectCallingService.this.MotionAngDevParaY.curr_device_Ang - DirectCallingService.this.MotionAngDevParaY.tem_device_Ang);
                        float diff_ang_y2 = diff_ang_y <= 1.0f ? diff_ang_y : 2.0f - diff_ang_y;
                        float diff_ang_z = Math.abs(DirectCallingService.this.MotionAngDevParaZ.curr_device_Ang - DirectCallingService.this.MotionAngDevParaZ.tem_device_Ang);
                        float diff_ang_z2 = diff_ang_z <= 1.0f ? diff_ang_z : 2.0f - diff_ang_z;
                        if (diff_ang_x2 > 0.02f || diff_ang_y2 > 0.02f || diff_ang_z2 > 0.02f) {
                            DirectCallingService.this.MotionAngDevParaX.tem_device_Ang = DirectCallingService.this.MotionAngDevParaX.curr_device_Ang;
                            DirectCallingService.this.MotionAngDevParaY.tem_device_Ang = DirectCallingService.this.MotionAngDevParaY.curr_device_Ang;
                            DirectCallingService.this.MotionAngDevParaZ.tem_device_Ang = DirectCallingService.this.MotionAngDevParaZ.curr_device_Ang;
                            this.stable_cnt = 0;
                        } else {
                            this.stable_cnt++;
                        }
                        if (this.stable_cnt >= 5) {
                            DirectCallingService.this.MotionAngDevParaX.old_device_Ang = DirectCallingService.this.MotionAngDevParaX.curr_device_Ang;
                            DirectCallingService.this.MotionAngDevParaY.old_device_Ang = DirectCallingService.this.MotionAngDevParaY.curr_device_Ang;
                            DirectCallingService.this.MotionAngDevParaZ.old_device_Ang = DirectCallingService.this.MotionAngDevParaZ.curr_device_Ang;
                            this.stable_cnt = 0;
                            break;
                        }
                    }
                    break;
                case 66540:
                    if (event.values[0] == 1.0f) {
                        if (DirectCallingService.this.proxSensorEnabled) {
                            VLog.d("MotionDet", "VIVOMOTION still, unregister proximity sensor");
                            DirectCallingService.this.MotionDetSensorManager.unregisterListener(DirectCallingService.this.ProximityListener);
                            DirectCallingService.this.proxSensorEnabled = false;
                            break;
                        }
                    } else if (event.values[0] == 2.0f && !DirectCallingService.this.proxSensorEnabled) {
                        VLog.d("MotionDet", "VIVOMOTION moving, register proximity sensor");
                        DirectCallingService.this.MotionDetSensorManager.registerListener(DirectCallingService.this.ProximityListener, DirectCallingService.this.MotionDetSensorManager.getDefaultSensor(8), 20000, DirectCallingService.this.mProximityDataHandler);
                        DirectCallingService.this.proxSensorEnabled = true;
                        break;
                    }
                    break;
            }
            this.data_ab++;
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }

        public void resetDataBuf() {
            for (int tem_idx = 0; tem_idx < 64; tem_idx++) {
                this.count_gather_buf[tem_idx][0] = 0.0f;
                this.count_gather_buf[tem_idx][1] = 0.0f;
                this.count_gather_buf[tem_idx][2] = 0.0f;
            }
            this.count_gather_idx = 0;
            VLog.d(DirectCallingService.TAG, "resetDataBuf");
        }
    }

    private void resetAllDataBuf() {
        this.acceleromererListener.resetDataBuf();
        this.GproScopeListener.resetDataBuf();
        this.RotationVectorListener.resetDataBuf();
        this.ProximityListener.resetDataBuf();
        this.MagneticListener.resetDataBuf();
    }

    private void clearGyrdata() {
        for (int m = 0; m < 64; m++) {
            for (int n = 0; n < 3; n++) {
                this.gyro_data_buf[m][n] = 0.0f;
            }
            this.time_buf[m] = 0;
        }
        float[] fArr = last_mag_data;
        float[] fArr2 = last_mag_data;
        last_mag_data[2] = 0.0f;
        fArr2[1] = 0.0f;
        fArr[0] = 0.0f;
    }

    private class MotionAngVerPara {
        int gpro_idx;
        float gpro_value;

        private MotionAngVerPara() {
            this.gpro_value = 0.0f;
            this.gpro_idx = 0;
        }
    }

    private class MotionAccPara {
        int acc_idx;
        float acc_value;
        float curr_device_Acc;
        float old_device_Acc;
        float tem_device_Acc;

        private MotionAccPara() {
            this.acc_value = 0.0f;
            this.acc_idx = 0;
            this.curr_device_Acc = 0.0f;
            this.old_device_Acc = 0.0f;
            this.tem_device_Acc = 0.0f;
        }
    }

    boolean subMotionAccDevAnalist() {
        boolean result = true;
        float accx = this.prox_close_acc_x;
        float DiffAccX = Math.abs(this.MotionAccDevParaX.curr_device_Acc - this.MotionAccDevParaX.old_device_Acc);
        float DiffAccY = Math.abs(this.MotionAccDevParaY.curr_device_Acc - this.MotionAccDevParaY.old_device_Acc);
        float DiffAccZ = Math.abs(this.MotionAccDevParaZ.curr_device_Acc - this.MotionAccDevParaZ.old_device_Acc);
        VLog.d("MotionDet_3", "Perhapse acc diff_data:" + DiffAccX + "," + DiffAccY + "," + DiffAccZ);
        VLog.d("MotionDet_3", "Perhapse acc curr_data:" + this.MotionAccDevParaX.curr_device_Acc + "," + this.MotionAccDevParaY.curr_device_Acc + "," + this.MotionAccDevParaZ.curr_device_Acc);
        if (DiffAccX < 4.0f && DiffAccY < 4.0f && DiffAccZ < 4.0f && Math.abs(this.MotionAccDevParaX.curr_device_Acc) < 4.0f && Math.abs(this.MotionAccDevParaY.curr_device_Acc) < 4.0f && Math.abs(this.MotionAccDevParaZ.curr_device_Acc) > TYPICAL_PROXIMITY_THRESHOLD) {
            VLog.d("MotionDet_3", "Motion Direct FLAT-----");
            result = false;
        }
        SystemProperties.get("ro.product.model.bbk", (String) null);
        if ((this.MotionAccDevParaY.curr_device_Acc < -5.0f || this.MotionAccDevParaZ.curr_device_Acc < -8.0f) && (DiffAccX > 0.0f || DiffAccY > 0.0f || DiffAccZ > 0.0f)) {
            VLog.d("MotionDet_3", "Motion Direct Down  FLAT-----");
            result = false;
        }
        if (AllConfig.mIsYASVirtGryo || AllConfig.mIsADSPAKMVirtGryo) {
            if (this.MotionAccDevParaY.curr_device_Acc > 11.8f) {
                VLog.d("MotionDet_acc", "acc_y not satisfy motion");
                result = false;
            }
        } else if (this.MotionAccDevParaY.curr_device_Acc > 15.0f) {
            VLog.d("MotionDet_acc", "acc_y not satisfy motion");
            result = false;
        }
        if ((8.0f < Math.abs(this.MotionAccDevParaX.curr_device_Acc) || 6.0f < Math.abs(this.MotionAccDevParaZ.curr_device_Acc)) && -1.5f > this.MotionAccDevParaY.curr_device_Acc) {
            VLog.d("MotionDet_acc", "phone is xz big");
            result = false;
        }
        if (this.prox_close_acc_z < -8.0f && this.prox_close_acc_z > -12.0f && this.prox_close_acc_x < 1.0f && this.prox_close_acc_x > -1.0f && this.prox_close_acc_y < 1.0f && this.prox_close_acc_y > -1.0f) {
            VLog.d("MotionDet_acc", "phone is over turn not triger");
            result = false;
        }
        if (this.prox_close_acc_y < -6.0f && this.prox_close_acc_y > -12.0f) {
            VLog.d("MotionDet_acc", "phone is head down not triger");
            result = false;
        }
        float accsq = (this.prox_close_acc_x * this.prox_close_acc_x) + (this.prox_close_acc_y * this.prox_close_acc_y) + (this.prox_close_acc_z * this.prox_close_acc_z);
        if (16.0f > accsq || 260.0f < accsq) {
            VLog.d("MotionDet_acc", "phone move");
            result = false;
        }
        if (result) {
            if (0.0f < accx) {
                this.pick_hand = 1;
            }
            if (0.0f > accx) {
                this.pick_hand = 2;
            }
        }
        VLog.d("MotionDet_acc", "prox_close_acc_x:" + this.prox_close_acc_x + "prox_close_acc_y:" + this.prox_close_acc_y + "prox_close_acc_z:" + this.prox_close_acc_z + "accsq " + accsq);
        return result;
    }

    /* JADX WARN: Removed duplicated region for block: B:233:0x072b  */
    /* JADX WARN: Removed duplicated region for block: B:238:0x074c  */
    /* JADX WARN: Removed duplicated region for block: B:251:0x07f9  */
    /* JADX WARN: Removed duplicated region for block: B:253:0x0800  */
    /* JADX WARN: Removed duplicated region for block: B:254:0x0818  */
    /* JADX WARN: Removed duplicated region for block: B:257:0x0830  */
    /* JADX WARN: Removed duplicated region for block: B:279:0x0896  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    boolean subMotionAngVerAnalist() {
        /*
            Method dump skipped, instructions count: 2492
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.DirectCallingService.subMotionAngVerAnalist():boolean");
    }

    boolean pickupDegreeAnalist() {
        long timeDelta;
        char c;
        int integral_count;
        int i = 3;
        float[] degreeSum = new float[3];
        long timeSum = 0;
        if (AllConfig.mIsAKMVirtGryo || AllConfig.mIsALPSVirtGryo || AllConfig.mIsYASVirtGryo || AllConfig.mIsADSPAKMVirtGryo) {
            timeDelta = 20;
        } else {
            timeDelta = 40;
        }
        VLog.d(TAG, "GYRO_SUM_PICK , pick_up_cnt_motion : " + this.pick_up_cnt_motion + "," + this.pick_up_cnt_threshhold);
        if (this.pick_up_cnt_motion == this.pick_up_cnt_threshhold) {
            if (AllConfig.mIsAKMVirtGryo || AllConfig.mIsALPSVirtGryo || AllConfig.mIsYASVirtGryo || AllConfig.mIsADSPAKMVirtGryo) {
                int integral_count2 = this.pick_up_cnt_motion;
                integral_count = integral_count2 + 10;
            } else {
                integral_count = this.pick_up_cnt_motion + 5;
            }
            for (int n = 0; n < 3; n++) {
                this.degreeSumCall[n] = 0.0f;
            }
            int m = 0;
            while (m < integral_count) {
                if (m > 0) {
                    timeDelta = this.time_buf[m - 1] - this.time_buf[m];
                }
                int n2 = 0;
                while (n2 < i) {
                    float[] fArr = this.degreeSumCall;
                    float f = degreeSum[n2] + (this.gyro_data_buf[m][n2] * timeDelta);
                    degreeSum[n2] = f;
                    fArr[n2] = f;
                    n2++;
                    i = 3;
                }
                VLog.d(TAG, "GYRO_SUM_PICK , raw_data : " + this.gyro_data_buf[m][0] + "," + this.gyro_data_buf[m][1] + "," + this.gyro_data_buf[m][2] + "," + timeDelta + "," + m);
                timeSum += timeDelta;
                if (timeSum > 1500) {
                    break;
                }
                m++;
                i = 3;
            }
            c = 0;
        } else {
            for (int n3 = 0; n3 < 3; n3++) {
                float[] fArr2 = this.degreeSumCall;
                float f2 = this.degreeSumCall[n3] + (this.gyro_data_buf[0][n3] * timeDelta);
                fArr2[n3] = f2;
                degreeSum[n3] = f2;
            }
            c = 0;
            VLog.d(TAG, "GYRO_SUM_PICK , raw_data : " + this.gyro_data_buf[0][0] + "," + this.gyro_data_buf[0][1] + "," + this.gyro_data_buf[0][2] + "," + timeDelta + ",0");
        }
        degreeSum[c] = (degreeSum[c] * 180.0f) / 3140.0f;
        degreeSum[1] = (degreeSum[1] * 180.0f) / 3140.0f;
        degreeSum[2] = (degreeSum[2] * 180.0f) / 3140.0f;
        VLog.d(TAG, "pickup_degreeSum[0]:" + degreeSum[0] + "degreeSum[1]:" + degreeSum[1] + "degreeSum[2]:" + degreeSum[2]);
        return (Math.abs(degreeSum[0]) > 20.0f && Math.abs(degreeSum[1]) > 16.0f) || (Math.abs(degreeSum[0]) > 20.0f && Math.abs(degreeSum[2]) > 17.0f) || (Math.abs(degreeSum[1]) > 16.0f && Math.abs(degreeSum[2]) > 20.0f);
    }

    /* JADX WARN: Removed duplicated region for block: B:135:0x0355  */
    /* JADX WARN: Removed duplicated region for block: B:357:0x0945  */
    /* JADX WARN: Removed duplicated region for block: B:384:0x09d8  */
    /* JADX WARN: Removed duplicated region for block: B:390:0x09ee  */
    /* JADX WARN: Removed duplicated region for block: B:416:0x0a8d  */
    /* JADX WARN: Removed duplicated region for block: B:442:0x0b65  */
    /* JADX WARN: Removed duplicated region for block: B:475:0x0cc4  */
    /* JADX WARN: Removed duplicated region for block: B:507:0x0d6e  */
    /* JADX WARN: Removed duplicated region for block: B:571:0x00b7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:580:0x0159 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0102 A[Catch: all -> 0x0363, TryCatch #1 {all -> 0x0363, blocks: (B:79:0x015d, B:84:0x0167, B:85:0x01cd, B:87:0x01d1, B:89:0x01d5, B:91:0x01d9, B:96:0x01e4, B:100:0x021d, B:102:0x0276, B:104:0x027a, B:106:0x027e, B:108:0x0282, B:113:0x0291, B:99:0x0204, B:54:0x00ec, B:56:0x00f2, B:58:0x00f6, B:60:0x00fa, B:62:0x00fe, B:73:0x013d, B:64:0x0102, B:66:0x010c, B:70:0x012b, B:67:0x011a), top: B:551:0x015d }] */
    /* JADX WARN: Removed duplicated region for block: B:66:0x010c A[Catch: all -> 0x0363, TryCatch #1 {all -> 0x0363, blocks: (B:79:0x015d, B:84:0x0167, B:85:0x01cd, B:87:0x01d1, B:89:0x01d5, B:91:0x01d9, B:96:0x01e4, B:100:0x021d, B:102:0x0276, B:104:0x027a, B:106:0x027e, B:108:0x0282, B:113:0x0291, B:99:0x0204, B:54:0x00ec, B:56:0x00f2, B:58:0x00f6, B:60:0x00fa, B:62:0x00fe, B:73:0x013d, B:64:0x0102, B:66:0x010c, B:70:0x012b, B:67:0x011a), top: B:551:0x015d }] */
    /* JADX WARN: Removed duplicated region for block: B:67:0x011a A[Catch: all -> 0x0363, TryCatch #1 {all -> 0x0363, blocks: (B:79:0x015d, B:84:0x0167, B:85:0x01cd, B:87:0x01d1, B:89:0x01d5, B:91:0x01d9, B:96:0x01e4, B:100:0x021d, B:102:0x0276, B:104:0x027a, B:106:0x027e, B:108:0x0282, B:113:0x0291, B:99:0x0204, B:54:0x00ec, B:56:0x00f2, B:58:0x00f6, B:60:0x00fa, B:62:0x00fe, B:73:0x013d, B:64:0x0102, B:66:0x010c, B:70:0x012b, B:67:0x011a), top: B:551:0x015d }] */
    /* JADX WARN: Removed duplicated region for block: B:97:0x01fe  */
    /* JADX WARN: Removed duplicated region for block: B:99:0x0204 A[Catch: all -> 0x0363, TryCatch #1 {all -> 0x0363, blocks: (B:79:0x015d, B:84:0x0167, B:85:0x01cd, B:87:0x01d1, B:89:0x01d5, B:91:0x01d9, B:96:0x01e4, B:100:0x021d, B:102:0x0276, B:104:0x027a, B:106:0x027e, B:108:0x0282, B:113:0x0291, B:99:0x0204, B:54:0x00ec, B:56:0x00f2, B:58:0x00f6, B:60:0x00fa, B:62:0x00fe, B:73:0x013d, B:64:0x0102, B:66:0x010c, B:70:0x012b, B:67:0x011a), top: B:551:0x015d }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    boolean degreeAnalist() throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 3588
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.DirectCallingService.degreeAnalist():boolean");
    }

    /* JADX WARN: Removed duplicated region for block: B:135:0x03bf  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    boolean degreeAnalist_2() throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 1550
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.motion.DirectCallingService.degreeAnalist_2():boolean");
    }

    private class MotionAngDevPara {
        float curr_device_Ang;
        float old_device_Ang;
        float tem_device_Ang;

        private MotionAngDevPara() {
            this.curr_device_Ang = 0.0f;
            this.old_device_Ang = 0.0f;
            this.tem_device_Ang = 0.0f;
        }
    }

    private void readConfigFile() throws IOException {
        String line;
        File file = new File(mConfigFile);
        VLog.d(TAG, "readConfigFile/etc/motion_recognition.conf");
        if (!file.exists()) {
            return;
        }
        VLog.d(TAG, "readConfigFile OK");
        try {
            BufferedReader fin = new BufferedReader(new FileReader(file));
            do {
                line = fin.readLine();
                VLog.d(TAG, "readline " + line);
                if (line == null) {
                    break;
                } else if (!line.startsWith("#") && line != "") {
                    getValueOfLine(line);
                }
            } while (line != null);
            fin.close();
        } catch (Exception e) {
            VLog.e(TAG, "fin >> " + e);
        }
    }

    private void getValueOfLine(String line) {
        String key;
        int index = line.indexOf(Contants.QSTRING_EQUAL);
        if (index < 0 || (key = line.substring(0, index).trim()) == null || key.equals("")) {
            return;
        }
        String value = line.substring(index + 1).trim();
        if (value.startsWith("0x") || value.startsWith("0X")) {
            value = value.substring(2);
        }
        VLog.d(TAG, "handle = " + key + "; value = " + value);
        if (KEY_MAX_CREST_CNT.equals(key)) {
            this.MAX_CREST_CNT = Integer.valueOf(value).intValue();
            return;
        }
        if (KEY_MAX_MOTION_IDX.equals(key)) {
            this.MAX_MOTION_IDX = Integer.valueOf(value).intValue();
            return;
        }
        if (KEY_MOTION_MIN.equals(key)) {
            this.MOTION_MIN = Float.valueOf(value).floatValue();
            return;
        }
        if (KEY_MOTION_MAX.equals(key)) {
            this.MOTION_MAX = Float.valueOf(value).floatValue();
        } else if (KEY_WIN_RESAMPLE.equals(key)) {
            this.WIN_RESAMPLE = Float.valueOf(value).floatValue();
        } else {
            VLog.d(TAG, "unhandled: " + key);
        }
    }

    boolean MotionDetectAnalist() throws Throwable {
        boolean DegreeResult;
        readConfigFile();
        boolean AngVerResult = subMotionAngVerAnalist();
        boolean AccDevResult = subMotionAccDevAnalist();
        if (this.prox_away_time - this.pick_up_time >= 1000 || this.pick_up_count > 1) {
        }
        this.pick_up_count = 0L;
        this.mDataOperate = true;
        if (AllConfig.mIsYASVirtGryo) {
            DegreeResult = degreeAnalist_2();
        } else {
            DegreeResult = degreeAnalist();
        }
        this.mDataOperate = false;
        VLog.d(TAG, "AngVerResult: " + AngVerResult + "AccDevResult: " + AccDevResult + "DegreeResult: " + DegreeResult);
        if (AngVerResult && AccDevResult && DegreeResult) {
            return true;
        }
        return false;
    }

    private void MotionDetectPickupTriger() {
        Message msg = Message.obtain();
        msg.what = 16;
        Integer IntegerActionType = new Integer(5);
        msg.obj = IntegerActionType;
        VLog.d(TAG, "MotionDetectPickupTriger");
        synchronized (mHandleLock) {
            if (this.mCallBackHandler != null) {
                this.mCallBackHandler.sendMessage(msg);
            }
        }
    }

    void MotionDetectIdleStateProcess(int msg_what) {
        Message msg = Message.obtain();
        switch (msg_what) {
            case 0:
            case 2:
            case 3:
            default:
                return;
            case 1:
                this.MotionDetState = 1;
                recordGyroTime = -1L;
                synchronized (mHandleLock) {
                    if (this.mServiceHandler != null) {
                        msg.what = 2;
                        this.mServiceHandler.sendMessage(msg);
                    }
                }
                VLog.d(TAG, "MotionDetectIdleStateProcess");
                return;
            case 4:
                MotionDetectPickupTriger();
                return;
            case 5:
                AllConfig.changeProximityParam(true, 2);
                return;
            case 6:
                AllConfig.changeProximityParam(false, 2);
                return;
        }
    }

    void MotionDetectGetDataStateProcess(int msg_what) {
        Message msg = Message.obtain();
        switch (msg_what) {
            case 0:
            case 1:
            default:
                return;
            case 2:
                this.MotionDetState = 2;
                recordGyroTime = -1L;
                if (MotionDetectAnalist()) {
                    msg.what = 16;
                    Integer IntegerActionType = new Integer(1);
                    msg.obj = IntegerActionType;
                    synchronized (mHandleLock) {
                        if (this.mCallBackHandler != null) {
                            try {
                                if (this.mVivoProxCaliManager != null) {
                                    this.mVivoProxCaliManager.onDirectCall(System.currentTimeMillis());
                                }
                            } catch (Exception e) {
                                VLog.e(TAG, "MotionDetectGetDataStateProcess onDirectCall", e);
                            }
                            this.mCallBackHandler.sendMessage(msg);
                        }
                    }
                    return;
                }
                resetAllDataBuf();
                this.MotionDetState = 0;
                VLog.d(TAG, "====MotionDetState = MOTION_DET_STATE_IDLE====");
                VLog.d(TAG, "====MotionDetState = MOTION_DET_STATE_IDLE==== delay:1");
                return;
            case 3:
                this.MotionDetState = 3;
                synchronized (mHandleLock) {
                    if (this.mServiceHandler != null) {
                        this.mServiceHandler.sendEmptyMessageDelayed(0, 300L);
                    }
                }
                return;
        }
    }

    void MotionDetectAnalistStateProcess(int msg_what) {
        switch (msg_what) {
            case 0:
            case 1:
            case 2:
            default:
                return;
            case 3:
                this.MotionDetState = 3;
                synchronized (mHandleLock) {
                    if (this.mServiceHandler != null) {
                        this.mServiceHandler.sendEmptyMessageDelayed(0, 300L);
                    }
                }
                return;
        }
    }

    void MotionDetectRecoverStateProcess(int msg_what) {
        switch (msg_what) {
            case 0:
                resetAllDataBuf();
                this.MotionDetState = 0;
                break;
            case 4:
                MotionDetectPickupTriger();
                break;
        }
    }

    private class DirectCallingServiceHandler extends Handler {
        public DirectCallingServiceHandler(Looper mLooper) {
            super(mLooper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            VLog.d(DirectCallingService.TAG, "MotionDet State " + DirectCallingService.this.MotionDetState + " msg " + msg.what);
            switch (DirectCallingService.this.MotionDetState) {
                case 0:
                    VLog.d(DirectCallingService.TAG, "MOTION_DET_STATE_IDLE");
                    DirectCallingService.this.MotionDetectIdleStateProcess(msg.what);
                    break;
                case 1:
                    VLog.d(DirectCallingService.TAG, "MOTION_DET_STATE_GETDATA");
                    DirectCallingService.this.MotionDetectGetDataStateProcess(msg.what);
                    break;
                case 2:
                    VLog.d(DirectCallingService.TAG, "MOTION_DET_STATE_ANALIST");
                    DirectCallingService.this.MotionDetectAnalistStateProcess(msg.what);
                    break;
                case 3:
                    VLog.d(DirectCallingService.TAG, "MOTION_DET_STATE_RECOVER");
                    DirectCallingService.this.MotionDetectRecoverStateProcess(msg.what);
                    break;
                case 10:
                    VLog.d(DirectCallingService.TAG, "MSG_GYRO_RATE_SWITCH_TO_LOW");
                    if (DirectCallingService.this.MotionDetSensorManager != null) {
                        DirectCallingService.this.first_flag = true;
                        DirectCallingService.gyroRate = 66667;
                        DirectCallingService.this.MotionDetSensorManager.registerListener(DirectCallingService.this.GproScopeListener, DirectCallingService.this.MotionDetSensorManager.getDefaultSensor(4), DirectCallingService.gyroRate);
                        break;
                    }
                    break;
                case 15:
                    VLog.d(DirectCallingService.TAG, "MSG_GYRO_STOP");
                    if (DirectCallingService.this.MotionDetSensorManager != null) {
                        DirectCallingService.this.MotionDetSensorManager.unregisterListener(DirectCallingService.this.GproScopeListener);
                        break;
                    }
                    break;
                case 20:
                    VLog.d(DirectCallingService.TAG, "MSG_GYRO_RATE_SWITCH_TO_HIGH");
                    DirectCallingService.this.gyroHighFlag = true;
                    if (DirectCallingService.this.MotionDetSensorManager != null) {
                        DirectCallingService.this.first_flag = true;
                        DirectCallingService.gyroRate = 20000;
                        DirectCallingService.this.MotionDetSensorManager.registerListener(DirectCallingService.this.GproScopeListener, DirectCallingService.this.MotionDetSensorManager.getDefaultSensor(4), DirectCallingService.gyroRate);
                        break;
                    }
                    break;
            }
        }
    }

    public static DirectCallingService getInstance() {
        return singleDirectCallingService;
    }

    private DirectCallingService() {
        byte b = 0;
        this.mVivoProxCaliManager = null;
        if (SensorConfig.isEllipseUltra()) {
            this.VivoMotionListener = new MotionSensorEventListener();
        }
        this.mVivoProxCaliManager = VivoFrameworkFactory.getFrameworkFactoryImpl().getVivoProxCaliManager();
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        VLog.d(TAG, "startMotionRecognitionService.");
        if (!this.isDirectCallingServiceWorking) {
            this.isDirectCallingServiceWorking = true;
            resetAllDataBuf();
            clearGyrdata();
            this.MotionDetState = 0;
            this.mCallBackHandler = handler;
            this.mContext = context;
            this.mServiceHandler = new DirectCallingServiceHandler(handler.getLooper());
            this.MotionDetSensorManager = (SensorManager) context.getSystemService("sensor");
            String prop = SystemProperties.get("ro.product.model.bbk", (String) null);
            this.mProximityDataThread = new HandlerThread("DirectCallingPro");
            this.mProximityDataThread.start();
            this.mProximityDataHandler = new Handler(this.mProximityDataThread.getLooper());
            this.mAudioManager = (AudioManager) this.mContext.getSystemService("audio");
            this.callVibrateSetting = this.mAudioManager.getVibrateSetting(0);
            Sensor GyroSensor = this.MotionDetSensorManager.getDefaultSensor(4);
            String GyroName = "";
            if (GyroSensor == null) {
                VLog.d("MotionDet", "GyroSensor is null!");
            } else {
                GyroName = GyroSensor.getName();
            }
            VLog.d("MotionDet", "name " + GyroName);
            VLog.d("MotionDet", "tag" + AllConfig.mIsPhyGryo);
            if (GyroName.equals("akm8963-pseudo-gyro") || GyroName.equals("AK8963 Gyroscope") || GyroName.equals("akm09911-pseudo-gyro") || GyroName.equals("AK09911-pseudo-gyro") || GyroName.equals("akm09912-pseudo-gyro") || GyroName.equals("MMC3630KJ-pseudo-gyro") || GyroName.equals("AK09918-pseudo-gyro") || GyroName.equals("pseudo_gyroscope")) {
                if (AllConfig.mIsArchADSP) {
                    AllConfig.mIsAKMVirtGryo = true;
                } else {
                    AllConfig.mIsAKMVirtGryo = true;
                }
                VLog.d("MotionDet", "akm pseudo-gyro");
            } else if (GyroName.equals("hscdtd007a-pseudo-gyro")) {
                AllConfig.mIsALPSVirtGryo = true;
                VLog.d("MotionDet", "hscdtd007a-pseudo-gyro");
            } else if (GyroName.equals("lsm330_gyr")) {
                AllConfig.mIsPhyGryo = true;
                VLog.d("MotionDet", "lsm330_gyr");
            } else if (GyroName.equals("LSM6DS0 Gyroscope") || GyroName.equals("LSM6DS3 Gyroscope") || GyroName.contains("BMI160")) {
                AllConfig.mIsPhyGryo = true;
                VLog.d("MotionDet", "physical Gyroscope");
            } else if (GyroName.equals("YAS533 Gyroscope") || GyroName.equals("yas533-pseudo-gyro") || GyroName.equals("yas537-pseudo-gyro") || GyroName.equals("YAS537-pseudo-gyro") || GyroName.equals("YAS533-pseudo-gyro")) {
                if (prop.contains("PD1613")) {
                    AllConfig.mIsAKMVirtGryo = true;
                    VLog.d("MotionDet", "yas pseudo-gyro PD1613 force set mIsAKMVirtGryo true");
                } else {
                    AllConfig.mIsYASVirtGryo = true;
                    VLog.d("MotionDet", "yas pseudo-gyro");
                }
            } else if (GyroName.contains("pseudo")) {
                AllConfig.mIsAKMVirtGryo = true;
                VLog.d("MotionDet", "other pseudo-gyro");
            } else {
                AllConfig.mIsPhyGryo = true;
                VLog.d("MotionDet", "physical Gyroscope");
            }
            float[] fArr = last_mag_data;
            float[] fArr2 = last_mag_data;
            last_mag_data[2] = 0.0f;
            fArr2[1] = 0.0f;
            fArr[0] = 0.0f;
            this.mag_ab = 0;
            if (AllConfig.mNeedMag) {
                this.mag_vibrator_state = true;
            } else {
                this.mag_vibrator_state = false;
            }
            this.mag_vibrator_counter = 0;
            VLog.d("MotionDet", "tage22222" + AllConfig.mIsPhyGryo);
            if (AllConfig.mIsAKMVirtGryo || AllConfig.mIsYASVirtGryo) {
                this.pick_up_cnt_threshhold = 4;
                this.VibratorState = 0;
                this.VibratorStateCount = 0;
                this.VibratorStaticCount = 0;
            } else {
                this.pick_up_cnt_threshhold = 3;
            }
            this.first_flag = true;
            VLog.d("MotionDet", "first_flag " + this.first_flag);
            this.acceleromererListener.last_prox = -1;
            this.MagneticListener.last_prox = -1;
            this.GproScopeListener.last_prox = -1;
            this.RotationVectorListener.last_prox = -1;
            this.ProximityListener.last_prox = -1;
            VLog.d("MotionDet", "set init proximity value while regiseter");
            this.mServiceHandler.removeMessages(5);
            this.mServiceHandler.sendMessage(this.mServiceHandler.obtainMessage(5));
            if (AllConfig.mIsArchADSP) {
                if (AllConfig.mIsADSPAKMVirtGryo) {
                    accRate = 25000;
                    this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                    if (AllConfig.mNeedMag) {
                        this.MotionDetSensorManager.registerListener(this.MagneticListener, this.MotionDetSensorManager.getDefaultSensor(2), 1, handler);
                    }
                    gyroRate = 20000;
                    this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                    this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
                    VLog.d("MotionDet", "mIsADSPAKMVirtGryo");
                } else if (AllConfig.mIsAKMVirtGryo) {
                    accRate = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
                    this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                    this.MotionDetSensorManager.registerListener(this.MagneticListener, this.MotionDetSensorManager.getDefaultSensor(2), 1, handler);
                    gyroRate = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
                    this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                    this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
                } else if (AllConfig.mIsYASVirtGryo) {
                    accRate = 25000;
                    this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                    this.MotionDetSensorManager.registerListener(this.MagneticListener, this.MotionDetSensorManager.getDefaultSensor(2), 1, handler);
                    gyroRate = 20000;
                    this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                    this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
                    VLog.d("MotionDet", "is ADSP Arch mIsYASVirtGryo");
                } else {
                    accRate = 25000;
                    this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                    gyroRate = FingerprintConstants.CMD_TEST_ULTRASONIC_VIRTUAL_PRESS;
                    this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                    this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
                }
            } else if (AllConfig.mIsAKMVirtGryo) {
                accRate = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
                this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                this.MotionDetSensorManager.registerListener(this.MagneticListener, this.MotionDetSensorManager.getDefaultSensor(2), 1, handler);
                gyroRate = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
                this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
            } else if (AllConfig.mIsYASVirtGryo) {
                accRate = 25000;
                this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                this.MotionDetSensorManager.registerListener(this.MagneticListener, this.MotionDetSensorManager.getDefaultSensor(2), 1, handler);
                gyroRate = 20000;
                this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
                VLog.d("MotionDet", "mIsYASVirtGryo");
            } else if (AllConfig.mIsALPSVirtGryo) {
                accRate = 25000;
                this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                gyroRate = 20000;
                this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
            } else {
                accRate = 25000;
                this.MotionDetSensorManager.registerListener(this.acceleromererListener, this.MotionDetSensorManager.getDefaultSensor(1), accRate, handler);
                gyroRate = FingerprintConstants.CMD_TEST_ULTRASONIC_VIRTUAL_PRESS;
                this.MotionDetSensorManager.registerListener(this.GproScopeListener, this.MotionDetSensorManager.getDefaultSensor(4), gyroRate, handler);
                this.MotionDetSensorManager.registerListener(this.ProximityListener, this.MotionDetSensorManager.getDefaultSensor(8), 20000, this.mProximityDataHandler);
            }
            if (SensorConfig.isEllipseUltra()) {
                this.proxSensorEnabled = true;
                Sensor vivoMotionSensor = this.MotionDetSensorManager.getDefaultSensor(66540);
                if (vivoMotionSensor != null) {
                    this.MotionDetSensorManager.registerListener(this.VivoMotionListener, vivoMotionSensor, 20000, this.mProximityDataHandler);
                }
            }
            Settings.System.putInt(this.mContext.getContentResolver(), "motion_direct_prox", 1);
        }
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        VLog.d("TAG", "stopMotionRecognitionService, isWorking " + this.isDirectCallingServiceWorking);
        if (this.isDirectCallingServiceWorking) {
            this.MotionDetSensorManager.unregisterListener(this.acceleromererListener);
            this.MotionDetSensorManager.unregisterListener(this.GproScopeListener);
            if (AllConfig.mIsYASVirtGryo || AllConfig.mIsAKMVirtGryo || AllConfig.mIsADSPAKMVirtGryo) {
                this.MotionDetSensorManager.unregisterListener(this.MagneticListener);
            }
            if (SensorConfig.isEllipseUltra()) {
                if (this.proxSensorEnabled) {
                    this.MotionDetSensorManager.unregisterListener(this.ProximityListener);
                    this.proxSensorEnabled = false;
                }
                this.MotionDetSensorManager.unregisterListener(this.VivoMotionListener);
            } else {
                this.MotionDetSensorManager.unregisterListener(this.ProximityListener);
            }
            Settings.System.putInt(this.mContext.getContentResolver(), "motion_direct_prox", 0);
            if (this.mServiceHandler != null) {
                this.mServiceHandler.removeMessages(6);
                this.mServiceHandler.sendMessage(this.mServiceHandler.obtainMessage(6));
            }
            this.isDirectCallingServiceWorking = false;
            if (this.mProximityDataThread != null) {
                this.mProximityDataThread.quit();
            }
            synchronized (mHandleLock) {
                this.mCallBackHandler = null;
                this.mServiceHandler = null;
                this.mProximityDataHandler = null;
                this.mProximityDataThread = null;
            }
        }
        return true;
    }
}
