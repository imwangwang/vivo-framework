package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class BrightnessAdjust extends BaseSceneRecord {
    private static final int DEFAULT_RATE = 0;
    private static final int DIM_RATE = 600;
    private static final int FAST_RATE = 200;
    private static final int MSG_ADJUST_BRIGHTNESS = 2;
    private static final int MSG_ADJUST_END = 3;
    private static final int MSG_DIRECT_BRIGHTNESS = 5;
    private static final int MSG_INIT_RECORD = 1;
    private static final int MSG_SCREEN_ON = 4;
    private static final int MSG_UNREGISTER_ACC = 6;
    private static final int SLOW_RATE = 40;
    private static final String TAG = "BrightnessAdjust";
    private static final int WINDOW_RATE = 550;
    private static BrightnessAdjust sInstance = null;
    private Context mContext;
    private boolean mAdjusting = false;
    private long mEnterAdjustTime = -1;
    private ArrayList<SceneRecordInfo> mAdjustList = new ArrayList<>();
    private ConcurrentHashMap<String, String> mAdjustRecord = new ConcurrentHashMap<>();
    private BrightnessAdjustHandler mHandler = new BrightnessAdjustHandler(SDCImpl.getThread().getLooper());

    public static BrightnessAdjust getInstance(Context context) {
        if (sInstance == null) {
            synchronized (BrightnessAdjust.class) {
                if (sInstance == null) {
                    sInstance = new BrightnessAdjust(context);
                }
            }
        }
        return sInstance;
    }

    private BrightnessAdjust(Context context) {
        this.mContext = context;
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyAutoAdjustEnd() {
        this.mHandler.removeMessages(3);
        this.mHandler.sendEmptyMessage(3);
    }

    public void notifyAdjustBrightness(int lastLcm, int lcm, int lastNit, int nit, int rate, int reason) {
        if ((reason < 64 || reason > 67) && reason != 27) {
            try {
                if (!CommonInfo.isBootCompleted()) {
                    return;
                }
                if (rate != 200 && rate != 40 && rate != WINDOW_RATE) {
                    return;
                }
            } catch (Exception e) {
                SElog.e(TAG, "notifyAdjustBrightness exception " + e);
                return;
            }
        }
        if (reason == 27) {
            lastLcm = BrightnessInfo.getLcmBrightness();
            lastNit = BrightnessInfo.getCurrentNit();
        }
        HighTemperature.getInstance(this.mContext).ignorePemChange();
        boolean z = true;
        if (!this.mAdjusting) {
            this.mAdjusting = true;
            this.mEnterAdjustTime = SystemClock.elapsedRealtime();
        }
        if (lcm <= lastLcm) {
            z = false;
        }
        boolean adjustHigh = z;
        if (adjustHigh && lastNit == 0) {
            reason = 3;
        }
        if (reason == 7) {
            if (!adjustHigh) {
                reason = 8;
            }
            if (lcm == lastLcm) {
                return;
            }
        } else if (reason == -1) {
            reason = adjustHigh ? 5 : 6;
            if (lcm == lastLcm) {
                return;
            }
        }
        CommonInfo.resetCurAccData();
        RegisterSensor.getInstance(this.mContext).registerAcc();
        this.mHandler.sendEmptyMessageDelayed(6, 1000L);
        Message msg = this.mHandler.obtainMessage(2);
        if (reason >= 64 && reason <= 67) {
            msg = this.mHandler.obtainMessage(5);
        }
        msg.arg1 = rate;
        msg.arg2 = reason;
        Bundle bundle = new Bundle();
        bundle.putString("preNit", String.valueOf(lastNit));
        bundle.putString("nit", String.valueOf(nit));
        bundle.putString("preLcm", String.valueOf(lastLcm));
        bundle.putString("lcm", String.valueOf(lcm));
        msg.setData(bundle);
        this.mHandler.sendMessageDelayed(msg, 200L);
    }

    public void notifyScreenState(boolean screenOn) {
        if (screenOn) {
            this.mHandler.removeMessages(4);
            this.mHandler.sendEmptyMessage(4);
        }
    }

    private class BrightnessAdjustHandler extends Handler {
        public BrightnessAdjustHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    BrightnessAdjust.this.initRecord();
                    break;
                case 2:
                    BrightnessAdjust.this.handleAdjustBrightness(msg.arg1, msg.arg2, msg.getData());
                    break;
                case 3:
                    BrightnessAdjust.this.handleAdjustEnd();
                    break;
                case 4:
                    BrightnessAdjust.this.handleScreenOn();
                    break;
                case 5:
                    BrightnessAdjust.this.handleDirectBrightness(msg.arg2, msg.getData());
                    break;
                case 6:
                    RegisterSensor.getInstance(BrightnessAdjust.this.mContext).unregisterAcc();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initRecord() throws JSONException {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "adjust_brightness_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mAdjustRecord.clear();
                if (jsonStr.length() > 30720) {
                    Settings.System.putString(this.mContext.getContentResolver(), "adjust_brightness_sdc", "");
                    return;
                }
                JSONObject jObject = new JSONObject(jsonStr);
                Iterator<?> keys = jObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    String value = jObject.getString(key);
                    this.mAdjustRecord.put(key, value);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecord error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdjustBrightness(int rate, int reason, Bundle bundle) {
        try {
            SceneRecordInfo record = new SceneRecordInfo();
            Objects.requireNonNull(record);
            SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
            String preLcm = bundle.getString("preLcm");
            String lcm = bundle.getString("lcm");
            info.setNitAndLcm(bundle.getString("preNit"), bundle.getString("nit"), preLcm, lcm);
            SceneRecordInfo record2 = getSceneRecordInfo(reason, info);
            record2.screenBrightness.rate = rate;
            int i = 1;
            record2.screenBrightness.animate = 1;
            handleOpenMode(record2);
            record2.deviceStatus.vedio = BrightnessInfo.getWindowBrightnessVedio();
            this.mAdjustList.add(record2);
            if (!CommonInfo.isVedio()) {
                i = 0;
            }
            BrightnessInfo.setWindowBrightnessVedio(i);
            if (preLcm.equals(lcm)) {
                handleAdjustEnd();
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleAdjustBrightness exception " + e);
        }
    }

    private void handleOpenMode(SceneRecordInfo record) {
        if (record.reason == 3) {
            record.progressBar.offby = AppList.getPkgIndex(BrightnessInfo.getModeOffBy());
            if (!BrightnessInfo.isStatusBarOrSetting(BrightnessInfo.getModeOffBy())) {
                record.reason = 47;
            }
        }
    }

    @Override // com.vivo.sensor.SDC.brightness.scene.BaseSceneRecord
    protected void handleTimeInfo(SceneRecordInfo record) {
        long currentTime = SystemClock.elapsedRealtime();
        long screenOnTime = CommonInfo.getScreenOnTime() != -1 ? (currentTime - CommonInfo.getScreenOnTime()) / 1000 : -1L;
        long autoOpenTime = BrightnessInfo.getOpenAutoTime() != -1 ? (currentTime - BrightnessInfo.getOpenAutoTime()) / 1000 : -1L;
        long autoAdjustEndTime = BrightnessInfo.getAdjustEndTime() != -1 ? (currentTime - BrightnessInfo.getAdjustEndTime()) / 1000 : -1L;
        record.time.tigger = System.currentTimeMillis() / 1000;
        record.time.screenOn = screenOnTime;
        record.time.openAutoMode = autoOpenTime;
        record.time.autoAdjust = autoAdjustEndTime;
        record.time.appChange = CommonInfo.getPkgChangeTime() != -1 ? (currentTime - CommonInfo.getPkgChangeTime()) / 1000 : -1L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAdjustEnd() {
        int arraySize = this.mAdjustList.size();
        if (arraySize <= 0) {
            return;
        }
        long currentTime = SystemClock.elapsedRealtime();
        for (int index = 0; index < arraySize && this.mAdjusting; index++) {
            this.mAdjustList.get(index).time.autoAdjust = (currentTime - this.mEnterAdjustTime) / 1000;
            this.mAdjustList.get(index).progressBar.adjustcount = arraySize;
        }
        this.mAdjusting = false;
        this.mEnterAdjustTime = -1L;
        for (int index2 = 0; index2 < this.mAdjustList.size(); index2++) {
            this.mAdjustRecord.put(String.valueOf(this.mAdjustList.get(index2).time.tigger * 1000), this.mAdjustList.get(index2).toString());
        }
        this.mAdjustList.clear();
        handleAdjustRecord();
        updateRecordToDatabase();
    }

    private void handleAdjustRecord() {
        try {
            Object[] keys = this.mAdjustRecord.keySet().toArray();
            Arrays.sort(keys);
            for (int i = 0; i < keys.length - 1; i++) {
                SceneRecordInfo curRecord = new SceneRecordInfo(this.mAdjustRecord.get(keys[i]));
                boolean lowhigh = false;
                int low = Integer.parseInt(curRecord.screenBrightness.pLcm) - Integer.parseInt(curRecord.screenBrightness.lcm);
                int j = i + 1;
                while (true) {
                    if (j < keys.length) {
                        SceneRecordInfo nextRecord = new SceneRecordInfo(this.mAdjustRecord.get(keys[j]));
                        int high = Integer.parseInt(nextRecord.screenBrightness.lcm) - Integer.parseInt(nextRecord.screenBrightness.pLcm);
                        if ((low < 0 && high < 0) || (low > 0 && high > 0)) {
                            lowhigh = true;
                        }
                        long internal = nextRecord.time.tigger - curRecord.time.tigger;
                        if (lowhigh && internal <= 180) {
                            handleAdjustStatus(internal, curRecord, nextRecord);
                        }
                        this.mAdjustRecord.put((String) keys[i], curRecord.toString());
                        this.mAdjustRecord.put((String) keys[j], nextRecord.toString());
                        if (internal <= 180) {
                            j++;
                        } else {
                            BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(curRecord);
                            this.mAdjustRecord.remove(keys[i]);
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleAdjustRecord exception " + e);
        }
    }

    private void handleAdjustStatus(long internal, SceneRecordInfo curRecord, SceneRecordInfo nextRecord) {
        curRecord.adjustStatus.three = curRecord.adjustStatus.three == 0 ? 2 : curRecord.adjustStatus.three;
        nextRecord.adjustStatus.three = 1;
        if (internal <= 120) {
            curRecord.adjustStatus.two = curRecord.adjustStatus.two == 0 ? 2 : curRecord.adjustStatus.two;
            nextRecord.adjustStatus.two = 1;
            if (internal <= 60) {
                curRecord.adjustStatus.one = curRecord.adjustStatus.one == 0 ? 2 : curRecord.adjustStatus.one;
                nextRecord.adjustStatus.one = 1;
                if (internal <= 30) {
                    curRecord.adjustStatus.half = curRecord.adjustStatus.half == 0 ? 2 : curRecord.adjustStatus.half;
                    nextRecord.adjustStatus.half = 1;
                    if (internal <= 10) {
                        curRecord.adjustStatus.ten = curRecord.adjustStatus.ten == 0 ? 2 : curRecord.adjustStatus.ten;
                        nextRecord.adjustStatus.ten = 1;
                        if (internal <= 5) {
                            curRecord.adjustStatus.five = curRecord.adjustStatus.five != 0 ? curRecord.adjustStatus.five : 2;
                            nextRecord.adjustStatus.five = 1;
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenOn() {
        try {
            long curTime = System.currentTimeMillis() / 1000;
            boolean modify = false;
            Iterator<Map.Entry<String, String>> iter = this.mAdjustRecord.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, String> entry = iter.next();
                long internal = curTime - (Long.parseLong(entry.getKey()) / 1000);
                SceneRecordInfo record = new SceneRecordInfo(entry.getValue());
                if (internal > 180) {
                    BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(record);
                    iter.remove();
                    modify = true;
                }
            }
            if (modify) {
                updateRecordToDatabase();
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleScreenOn exception " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDirectBrightness(int reason, Bundle bundle) {
        SceneRecordInfo record = new SceneRecordInfo();
        Objects.requireNonNull(record);
        SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
        info.setNitAndLcm(bundle.getString("preNit"), bundle.getString("nit"), bundle.getString("preLcm"), bundle.getString("lcm"));
        handleSceneChange(this.mContext, reason, info);
    }

    private void updateRecordToDatabase() {
        try {
            JSONObject obj = new JSONObject(this.mAdjustRecord);
            String jsonStr = obj.toString();
            if (jsonStr.length() > 30720) {
                this.mAdjustRecord.clear();
                Settings.System.putString(this.mContext.getContentResolver(), "adjust_brightness_sdc", "");
            } else {
                Settings.System.putString(this.mContext.getContentResolver(), "adjust_brightness_sdc", jsonStr);
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateRecordToDatabase exception " + e);
        }
    }
}
