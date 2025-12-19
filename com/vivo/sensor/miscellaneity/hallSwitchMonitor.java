package com.vivo.sensor.miscellaneity;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.util.FtDeviceInfo;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoManager;

/* loaded from: classes.dex */
public class hallSwitchMonitor {
    private static final int UPDATE_HALL_STATE = 1;
    private Context mContext;
    private Handler mHallMonitorHandler;
    private Sensor mHallSwitch;
    private SDCImpl mSDCImpl;
    private SensorManager mSensorManager;
    private final String TAG = "hallSwitchMonitor";
    private final String foldScreen = "foldable";
    private int lastHallSwitchState = -1;
    private SensorEventListener mHallSwitchListener = new SensorEventListener() { // from class: com.vivo.sensor.miscellaneity.hallSwitchMonitor.1
        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            int hallSwitchState = (int) event.values[0];
            if (hallSwitchMonitor.this.mSDCImpl != null) {
                hallSwitchMonitor.this.mSDCImpl.notifyHolsterHallState(hallSwitchState);
            }
            hallSwitchMonitor.this.mHallMonitorHandler.removeMessages(1);
            Message message = hallSwitchMonitor.this.mHallMonitorHandler.obtainMessage(1);
            message.arg1 = hallSwitchState;
            hallSwitchMonitor.this.mHallMonitorHandler.sendMessage(message);
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    };

    public hallSwitchMonitor(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        this.mSDCImpl = SDCImpl.getInstance(context);
        if ("foldable".equals(FtDeviceInfo.getDeviceType())) {
            initialize();
        }
    }

    private void initialize() {
        try {
            SystemProperties.set("sys.vivo.phone_holster_state", "0");
            this.mSensorManager = (SensorManager) this.mContext.getSystemService("sensor");
            if (this.mSensorManager == null) {
                SElog.d("hallSwitchMonitor", "mSensorManager null");
            } else {
                this.mHallSwitch = this.mSensorManager.getDefaultSensor(66586, true);
            }
            if (this.mHallSwitch == null) {
                SElog.d("hallSwitchMonitor", "hallSwitchMonitor hall switch null");
            } else {
                this.mHallMonitorHandler = new HallMonitorHandler(InfoManager.getThread().getLooper());
                this.mSensorManager.registerListener(this.mHallSwitchListener, this.mHallSwitch, 3, this.mHallMonitorHandler);
            }
        } catch (Exception e) {
            SElog.e("hallSwitchMonitor", "get slientHall sensor fialed", e);
        }
    }

    private class HallMonitorHandler extends Handler {
        public HallMonitorHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    SElog.d("hallSwitchMonitor", "current hall state  = " + msg.arg1 + ", lastHallSwitchState = " + hallSwitchMonitor.this.lastHallSwitchState);
                    if (msg.arg1 != hallSwitchMonitor.this.lastHallSwitchState) {
                        SystemProperties.set("sys.vivo.phone_holster_state", msg.arg1 == 0 ? "1" : "0");
                    }
                    hallSwitchMonitor.this.lastHallSwitchState = msg.arg1;
                    break;
            }
        }
    }
}
