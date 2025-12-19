package com.vivo.sensor.SDC.stability;

import android.content.Context;
import android.hardware.Sensor;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.common.SDCManager;
import java.util.HashMap;
import java.util.List;

/* loaded from: classes.dex */
public class SensorAlive {
    private static final int MSG_ALIVE_SENSOR = 4;
    private static final int MSG_SET_ALIVE_SENSOR = 5;
    private static final String TAG = "SensorAlive";
    private static SensorAlive sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private int mProxType = 0;
    private boolean mIsCalling = false;
    private SensorAliveHandler mHandler = new SensorAliveHandler(SDCImpl.getThread().getLooper());

    public static SensorAlive getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SensorAlive.class) {
                if (sInstance == null) {
                    sInstance = new SensorAlive(context);
                }
            }
        }
        return sInstance;
    }

    private SensorAlive(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
    }

    public void getAliveSensor() {
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessage(4);
    }

    public void notifyProxType(int type) {
        this.mProxType = type;
    }

    private class SensorAliveHandler extends Handler {
        public SensorAliveHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 4:
                    SensorAlive.this.getAliveSensorCount();
                    break;
                case 5:
                    SensorAlive.this.setAliveSensorCount(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAliveSensorCount() {
        int[] sensorType = {1, 4, 2, 5, 8, CommonInfo.getSensorType("TYPE_PROXIMITY_A"), CommonInfo.getSensorType("TYPE_PROXIMITY_B")};
        int alive_sensor = 0;
        List<Sensor> fullList = RegisterSensor.getInstance(this.mContext).getSensorList();
        for (int i = 0; i < fullList.size(); i++) {
            for (int j = 0; j < sensorType.length; j++) {
                if (fullList.get(i).getType() == sensorType[j]) {
                    alive_sensor |= 1 << j;
                }
            }
        }
        this.mHandler.removeMessages(5);
        Message msg = this.mHandler.obtainMessage(5);
        msg.arg1 = alive_sensor;
        this.mHandler.sendMessage(msg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAliveSensorCount(int aliveSensor) {
        HashMap<String, String> params = new HashMap<>();
        String[] sensorName = {"acceleration", "gyroscope", "compass", "light", "infrared", "infrared_a", "infrared_b"};
        for (int i = 0; i < sensorName.length; i++) {
            if ((!sensorName[i].equals("infrared_a") || this.mProxType != 0) && (!sensorName[i].equals("infrared_b") || this.mProxType == 2)) {
                params.put(sensorName[i], String.valueOf((aliveSensor >> i) & 1));
            }
        }
        this.mVCD.singleEvent(SDCManager.EventAlive, System.currentTimeMillis(), 0L, params);
    }
}
