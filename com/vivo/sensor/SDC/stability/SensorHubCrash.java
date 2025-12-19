package com.vivo.sensor.SDC.stability;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.os.UEventObserver;
import com.vivo.common.VivoCloudData;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SensorHubCrash {
    private static final long DELAY_REPORT = 20000;
    private static final String EVENT_ID = "00119|012";
    private static final int MODULE_ID = 3300;
    private static final int MSG_INIT = 1;
    private static final int MSG_PUT_CRASHCOUNT_VCODE = 2;
    private static final int MSG_REPORT_CLOUD_DATA = 4;
    private static final int MSG_RESET_USED_TIME = 3;
    private static final String PROP_SENSOR_CRASH = "persist.vivo.sensor.crash_count";
    private static final String PROP_SENSOR_LAST_CRASH = "persist.vivo.sensor.last_crash_count";
    private static final long REPORT_PERIOD = 600000;
    private static final String SENSOR_SUB_UEVENT_FIRMWARE = "FIRMWARE=";
    private static final String SENSOR_SUB_UEVENT_MATCH = "DEVPATH=/devices/virtual/sensorhub/monitor";
    private SensorhubCrashHandler mHandler;
    private SDCManager mVCD;
    private VivoCloudData mVivoCloudData;
    private static String TAG = "SensorHubCrash";
    private static final boolean QCOMPLAT = SystemProperties.get("ro.vivo.product.solution", "unkown").toLowerCase().equals("qcom");
    private static final String PLATFORM = SystemProperties.get("ro.vivo.product.platform", "unkown").toLowerCase();
    private static int mCrashInit = 0;
    private static String mCrashCount = "null";
    private static String mLastCrashCount = "null";
    private static SensorHubCrash sInstance = null;
    long lastTime = -1;
    private UEventObserver mSensorHubObserver = new UEventObserver() { // from class: com.vivo.sensor.SDC.stability.SensorHubCrash.1
        public void onUEvent(UEventObserver.UEvent event) {
            try {
                String state = event.get("SENSOR_HUB_STATE");
                String firmware = event.get("FIRMWARE");
                String action = event.get("ACTION");
                if (SensorHubCrash.this.needUpdateCrashCount(state, firmware, action)) {
                    int crash = SensorHubCrash.mCrashCount.equals("null") ? 1 : 1 + Integer.parseInt(SensorHubCrash.mCrashCount);
                    SensorHubCrash.mCrashCount = String.valueOf(crash);
                    SystemProperties.set(SensorHubCrash.PROP_SENSOR_CRASH, SensorHubCrash.mCrashCount);
                }
            } catch (Exception e) {
                SElog.e(SensorHubCrash.TAG, "onUEvent e:" + e);
            }
        }
    };

    public static SensorHubCrash getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SensorHubCrash.class) {
                if (sInstance == null) {
                    sInstance = new SensorHubCrash(context);
                }
            }
        }
        return sInstance;
    }

    private SensorHubCrash(Context context) {
        this.mVivoCloudData = null;
        this.mVCD = SDCManager.getInstance(context);
        this.mVivoCloudData = VivoCloudData.getInstance(context);
        startHandler();
        this.mHandler.sendEmptyMessage(1);
    }

    private void startHandler() {
        this.mHandler = new SensorhubCrashHandler(SDCImpl.getThread().getLooper());
    }

    public void setCrashCount() {
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(3);
    }

    private class SensorhubCrashHandler extends Handler {
        public SensorhubCrashHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    SensorHubCrash.this.initCrachCount();
                    break;
                case 2:
                    SensorHubCrash.this.putCrashCountVcode();
                    break;
                case 3:
                    SensorHubCrash.this.resetUsedTime();
                    break;
                case 4:
                    SensorHubCrash.this.reportCrashEventToCloudEvent();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initCrachCount() {
        mCrashInit = SystemProperties.getInt(PROP_SENSOR_CRASH, 0);
        mLastCrashCount = String.valueOf(SystemProperties.getInt(PROP_SENSOR_LAST_CRASH, 0));
        mCrashCount = String.valueOf(mCrashInit);
        if (!QCOMPLAT) {
            this.mSensorHubObserver.startObserving(SENSOR_SUB_UEVENT_MATCH);
        } else {
            this.mSensorHubObserver.startObserving(SENSOR_SUB_UEVENT_FIRMWARE);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putCrashCountVcode() {
        int crash = getReportCount();
        if (crash == 0) {
            return;
        }
        HashMap<String, String> params = new HashMap<>();
        params.put("crash_count", String.valueOf(crash));
        this.mVCD.singleEvent(SDCManager.EventSensorHubCrash, System.currentTimeMillis(), 0L, params);
        mLastCrashCount = mCrashCount;
        SystemProperties.set(PROP_SENSOR_LAST_CRASH, mLastCrashCount);
    }

    private int getReportCount() {
        int lastCrash;
        int crash;
        try {
            if (mLastCrashCount.equals("null")) {
                lastCrash = 0;
            } else {
                lastCrash = Integer.valueOf(mLastCrashCount.trim()).intValue();
            }
            if (mCrashCount.equals("null")) {
                crash = 0;
            } else {
                crash = Integer.valueOf(mCrashCount.trim()).intValue();
            }
            return crash - lastCrash;
        } catch (Exception e) {
            SElog.e(TAG, "getReportCount fail = " + e);
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean needUpdateCrashCount(String state, String firmware, String action) {
        if (("on".equals(state) || "ready".equals(state)) && !QCOMPLAT) {
            this.mHandler.sendMessageAtTime(this.mHandler.obtainMessage(4), SystemClock.elapsedRealtime() + DELAY_REPORT);
            return true;
        }
        if ("add".equals(action) && QCOMPLAT) {
            if ("slpi.mdt".equals(firmware) && PLATFORM.contains("sm8")) {
                return true;
            }
            if ("adsp.mdt".equals(firmware) && !PLATFORM.contains("sm8")) {
                return true;
            }
            if ("adsp_dtb.mdt".equals(firmware) && (PLATFORM.equals("sm8550") || PLATFORM.equals("sm8650") || PLATFORM.equals("sm8750"))) {
                return true;
            }
            return "adsp2.mdt".equals(firmware) && PLATFORM.equals("sm6450");
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportCrashEventToCloudEvent() {
        long currentTime = SystemClock.elapsedRealtime();
        if (currentTime - this.lastTime > REPORT_PERIOD) {
            this.lastTime = currentTime;
            try {
                ArrayList<String> datalist = new ArrayList<>();
                reportMtkCrashData(datalist);
                if (this.mVivoCloudData != null) {
                    this.mVivoCloudData.sendData(MODULE_ID, datalist);
                }
            } catch (Exception e) {
                SElog.e(TAG, "reportCrashEventToCloudEvent e:" + e);
            }
        }
    }

    private void reportMtkCrashData(ArrayList<String> data) throws JSONException {
        try {
            JSONObject dt = new JSONObject();
            dt.put("EE", "db.00.EE");
            dt.put("time", System.currentTimeMillis());
            dt.put("crashcount", mCrashCount);
            data.add(VivoCloudData.initOneData(EVENT_ID, dt));
        } catch (JSONException e) {
            SElog.e(TAG, "repportMtkCrashData e:" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetUsedTime() {
        try {
            mCrashInit = 0;
            mCrashCount = "null";
            mLastCrashCount = "null";
            SystemProperties.set(PROP_SENSOR_CRASH, mCrashCount);
            SystemProperties.set(PROP_SENSOR_LAST_CRASH, mLastCrashCount);
        } catch (Exception e) {
            SElog.e(TAG, "resetUsedTime error" + e);
        }
    }
}
