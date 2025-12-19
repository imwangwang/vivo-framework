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
import android.os.Vibrator;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;

/* loaded from: classes.dex */
public final class MessageRemindService implements IMotionRecognitionService {
    private static final int MSG_ACCELEROMETER_REGISTER = 5;
    private static final int MSG_ACCELEROMETER_UNREGISTER = 6;
    private static final int MSG_REMIND_ACTION_DET_START = 1;
    private static final int MSG_REMIND_ACTION_DET_START_SURE = 2;
    private static final int MSG_REMIND_ACTION_DET_STOP = 3;
    private static final int MSG_REMIND_ACTION_TRIGER = 9;
    private static final int MSG_REMIND_AMD_TRIGER = 4;
    private static final int MSG_REMIND_REGISTER_AMD = 7;
    private static final int MSG_REMIND_UNREGISTER_AMD = 8;
    private static final int SENSOR_TYPE_AMD = 33171006;
    private static final String TAG = "MessageRemindService";
    private MotionSensorEventListener mAMDListener;
    private MotionSensorEventListener mAcceleromererListener;
    private SensorManager mSensorManager;
    private static MessageRemindService singleMessageRemindService = new MessageRemindService();
    private static int makeSureStaticCnt = 10;
    private static String QCOM_PLATFORM = "QCOM";
    private static String MTK_PLATFORM = "MTK";
    private static String PLATFORM_TAG = "ro.vivo.product.solution";
    private static int registerstate = 0;
    private static int one_time_switch = 0;
    private static int AMD_last_value = 0;
    private static int amd_acc_count = 0;
    private boolean isMessageRemindServiceWorking = false;
    private boolean isMessageRemindServiceEintWorking = false;
    private boolean isMessageRemindServiceAMDWorking = false;
    private Handler mCallBackHandler = null;
    private Handler mServiceHandler = null;
    private Context mContext = null;
    private PowerManager pm = null;
    private PowerManager.WakeLock mAWakeLock = null;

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

    public static String readFile(String fileName) throws IOException {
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

    private class MotionSensorEventListener implements SensorEventListener {
        private MotionSensorEventListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            VLog.d(MessageRemindService.TAG, " onSensorChanged: type=" + event.sensor.getType() + ", value=" + event.values[0] + "," + event.values[1] + "," + event.values[2]);
            switch (event.sensor.getType()) {
                case 1:
                    MessageRemindService.this.getPhoneGesture(event);
                    break;
                case MessageRemindService.SENSOR_TYPE_AMD /* 33171006 */:
                    if (event.values[0] == 2.0f && MessageRemindService.AMD_last_value == 1 && MessageRemindService.this.isMessageRemindServiceWorking) {
                        Message msg = Message.obtain();
                        msg.what = 4;
                        if (MessageRemindService.this.mServiceHandler != null) {
                            MessageRemindService.this.mServiceHandler.sendMessage(msg);
                        }
                    }
                    MessageRemindService.AMD_last_value = (int) event.values[0];
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPhoneGesture(SensorEvent event) {
        amd_acc_count++;
        if (amd_acc_count > 25) {
            VLog.d(TAG, "gesture not match, not trigger");
            amd_acc_count = 0;
            try {
                this.mServiceHandler.sendEmptyMessage(6);
                return;
            } catch (Exception e) {
                VLog.e(TAG, "has exception " + e);
                return;
            }
        }
        if (Math.abs(event.values[0]) > 2.0d || Math.abs(event.values[1]) > 2.0d) {
            VLog.d(TAG, "gesture match, Motion trigger");
            try {
                this.mServiceHandler.sendEmptyMessage(9);
            } catch (Exception e2) {
                VLog.e(TAG, "has exception " + e2);
            }
            amd_acc_count = 0;
        }
    }

    private class MessageRemindServiceHandler extends Handler {
        PowerManager pm;
        PowerManager.WakeLock wl;

        public MessageRemindServiceHandler(Looper mLooper) {
            super(mLooper);
            Context context = MessageRemindService.this.mContext;
            Context unused = MessageRemindService.this.mContext;
            this.pm = (PowerManager) context.getSystemService("power");
            this.wl = this.pm.newWakeLock(1, "SmartRemind");
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            VLog.d(MessageRemindService.TAG, "Message type" + msg.what);
            switch (msg.what) {
                case 4:
                    try {
                        MessageRemindService.this.mServiceHandler.sendEmptyMessage(5);
                        break;
                    } catch (Exception e) {
                        VLog.e(MessageRemindService.TAG, "has exception " + e);
                    }
                case 5:
                    if (MessageRemindService.this.mSensorManager != null && MessageRemindService.registerstate == 0) {
                        MessageRemindService.this.mSensorManager.registerListener(MessageRemindService.this.mAcceleromererListener, MessageRemindService.this.mSensorManager.getDefaultSensor(1), 20000, MessageRemindService.this.mServiceHandler);
                        MessageRemindService.registerstate = 1;
                        break;
                    }
                    break;
                case 6:
                    if (MessageRemindService.this.mSensorManager != null && MessageRemindService.registerstate == 1) {
                        MessageRemindService.this.mSensorManager.unregisterListener(MessageRemindService.this.mAcceleromererListener);
                        MessageRemindService.registerstate = 0;
                        break;
                    }
                    break;
                case 7:
                    MessageRemindService.this.mSensorManager.registerListener(MessageRemindService.this.mAMDListener, MessageRemindService.this.mSensorManager.getDefaultSensor(MessageRemindService.SENSOR_TYPE_AMD), 20000, MessageRemindService.this.mServiceHandler);
                    MessageRemindService.this.isMessageRemindServiceAMDWorking = true;
                    break;
                case 8:
                    if (MessageRemindService.this.mSensorManager != null && MessageRemindService.this.isMessageRemindServiceAMDWorking) {
                        MessageRemindService.this.mSensorManager.unregisterListener(MessageRemindService.this.mAMDListener);
                        MessageRemindService.this.isMessageRemindServiceAMDWorking = false;
                        break;
                    }
                    break;
                case 9:
                    MessageRemindService.this.actionTrigger();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void actionTrigger() {
        VLog.i(TAG, "MSG_REMIND_ACTION_TRIGER+++");
        Message smsg = Message.obtain();
        smsg.what = 16;
        Integer IntegerActionType = new Integer(2);
        smsg.obj = IntegerActionType;
        if (this.mCallBackHandler != null) {
            this.mCallBackHandler.sendMessage(smsg);
            Vibrator mVibrator = (Vibrator) this.mContext.getSystemService("vibrator");
            mVibrator.vibrate(new long[]{1000, 150, 100, 150}, -1);
            VLog.i(TAG, "MSG_REMIND_ACTION_TRIGER---");
        }
        try {
            this.mServiceHandler.sendEmptyMessage(6);
            this.mServiceHandler.sendEmptyMessage(8);
        } catch (Exception e) {
            VLog.e(TAG, "has exception " + e);
        }
    }

    public static MessageRemindService getInstance() {
        return singleMessageRemindService;
    }

    private MessageRemindService() {
        this.mAcceleromererListener = new MotionSensorEventListener();
        this.mAMDListener = new MotionSensorEventListener();
        VLog.d(TAG, "MessageRemindService Creat");
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean startMotionRecognitionService(Context context, Handler handler) {
        if (!this.isMessageRemindServiceWorking) {
            this.mContext = context;
            this.isMessageRemindServiceWorking = true;
            this.isMessageRemindServiceAMDWorking = false;
            this.mCallBackHandler = handler;
            this.mServiceHandler = new MessageRemindServiceHandler(handler.getLooper());
            registerstate = 0;
            one_time_switch = 0;
            AMD_last_value = 0;
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            this.pm = (PowerManager) this.mContext.getSystemService("power");
            this.mAWakeLock = this.pm.newWakeLock(1, TAG);
        }
        VLog.d(TAG, "startMotionRecognitionService");
        this.mAWakeLock.acquire(VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
        VLog.d(TAG, "mAWakeLock success");
        this.mServiceHandler.sendEmptyMessage(7);
        return true;
    }

    @Override // com.vivo.services.motion.IMotionRecognitionService
    public boolean stopMotionRecognitionService() {
        VLog.d(TAG, "stopMotionRecognitionService");
        AMD_last_value = 0;
        try {
            this.mServiceHandler.removeMessages(2);
            this.mServiceHandler.removeMessages(7);
            this.mServiceHandler.sendEmptyMessage(6);
            this.mServiceHandler.sendEmptyMessage(8);
        } catch (Exception e) {
            VLog.e(TAG, "has exception " + e);
        }
        if (this.isMessageRemindServiceWorking) {
            this.isMessageRemindServiceWorking = false;
            this.mCallBackHandler = null;
            this.mServiceHandler = null;
        }
        return true;
    }
}
