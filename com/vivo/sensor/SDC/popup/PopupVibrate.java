package com.vivo.sensor.SDC.popup;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Iterator;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PopupVibrate {
    private static final String KEY_DROP_CLOSE_COUNT = "dcc";
    private static final String KEY_POP_JAM_COUNT = "pojc";
    private static final String KEY_POP_OK_COUNT = "pooc";
    private static final String KEY_PRESS_COUNT = "psc";
    private static final String KEY_PUSH_JAM_COUNT = "pujc";
    private static final String KEY_PUSH_OK_COUNT = "puoc";
    private static final String KEY_VIB_WORKED_COUNT = "vwc";
    private static final int MSG_INIT_VIB_USED_STATS = 4;
    private static final int MSG_RESET_VALUES = 2;
    private static final int MSG_SINGLE_EVENT = 1;
    private static final int MSG_UPDATE_DATABASE = 3;
    static final int POLL_STATUS_POPUP_JAMMED = 4;
    static final int POLL_STATUS_POPUP_OK = 2;
    static final int POLL_STATUS_PRESSED = 5;
    static final int POLL_STATUS_PUSH_JAMMED = 3;
    static final int POLL_STATUS_PUSH_OK = 1;
    private static final String POPUP_CAMERA_VIBRATOR_USED_STATS = "pcvb_ustats";
    private static final String TAG = "PopupVibrate";
    static final int TAKE_BACK_FRONT_CAMERA_FOR_DROP = 18;
    private static PopupVibrate mInstance = null;
    private static Object mLock = new Object();
    private static PopupVibrate sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private HashMap<String, Integer> mVibUsedStatsMap;
    private int mPushOkCount = 0;
    private int mPopupOkCount = 0;
    private int mPushJammedCount = 0;
    private int mPopupJammedCount = 0;
    private int mPressedCount = 0;
    private int mDropCloseCount = 0;
    private int mStatusTotalCount = 0;
    private int mVibWorkCount = 0;
    private boolean isBootCompleted = false;
    private long mStartCollectTime = -1;
    private HashMap<String, String> mVibMapForVcode = new HashMap<>();
    private PopupVibrateHandler mHandler = new PopupVibrateHandler(SDCImpl.getThread().getLooper());

    public static PopupVibrate getInstance(Context context) {
        if (sInstance == null) {
            synchronized (PopupVibrate.class) {
                if (sInstance == null) {
                    sInstance = new PopupVibrate(context);
                }
            }
        }
        return sInstance;
    }

    private PopupVibrate(Context context) {
        this.mVCD = null;
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        resetStatusMap();
    }

    private void resetStatusMap() {
        this.mVibUsedStatsMap = new HashMap<>();
        this.mVibUsedStatsMap.put(KEY_PUSH_OK_COUNT, 0);
        this.mVibUsedStatsMap.put(KEY_POP_OK_COUNT, 0);
        this.mVibUsedStatsMap.put(KEY_PUSH_JAM_COUNT, 0);
        this.mVibUsedStatsMap.put(KEY_POP_JAM_COUNT, 0);
        this.mVibUsedStatsMap.put(KEY_PRESS_COUNT, 0);
        this.mVibUsedStatsMap.put(KEY_DROP_CLOSE_COUNT, 0);
        this.mVibUsedStatsMap.put(KEY_VIB_WORKED_COUNT, 0);
        this.mStartCollectTime = SystemClock.elapsedRealtime();
    }

    public void gatherCounts(int type) {
        switch (type) {
            case 1:
                this.mPushOkCount++;
                this.mVibWorkCount++;
                break;
            case 2:
                this.mPopupOkCount++;
                this.mVibWorkCount++;
                break;
            case 3:
                this.mPushJammedCount++;
                this.mVibWorkCount += 3;
                break;
            case 4:
                this.mPopupJammedCount++;
                this.mVibWorkCount += 3;
                break;
            case 5:
                this.mPressedCount++;
                break;
            case 18:
                this.mDropCloseCount++;
                break;
        }
        setVibSnap();
    }

    private void setVibSnap() {
        if (setVibCountOnTime() && this.mHandler != null) {
            this.mHandler.sendEmptyMessage(3);
            this.mHandler.sendEmptyMessage(1);
        }
    }

    private boolean setVibCountOnTime() {
        long current = SystemClock.elapsedRealtime();
        this.mStatusTotalCount++;
        if (this.mStatusTotalCount >= 20 || current - this.mStartCollectTime > 1000) {
            this.mStartCollectTime = SystemClock.elapsedRealtime();
            return true;
        }
        return false;
    }

    public void notifyShutdownBroadcast() {
        if (this.isBootCompleted && this.mHandler != null) {
            this.mHandler.sendEmptyMessage(3);
        }
    }

    public void notifyBootCompletedBroadcast() {
        if (this.mHandler != null) {
            this.mHandler.sendEmptyMessage(4);
        }
        this.isBootCompleted = true;
    }

    class PopupVibrateHandler extends Handler {
        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    PopupVibrate.this.updateVcodeMap();
                    break;
                case 2:
                    PopupVibrate.this.resetValues();
                    break;
                case 3:
                    PopupVibrate.this.updateVibUsedStatsToDataBase();
                    break;
                case 4:
                    PopupVibrate.this.initVibUsedStats();
                    break;
            }
        }

        PopupVibrateHandler(Looper looper) {
            super(looper);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVcodeMap() {
        this.mVibMapForVcode.put(KEY_PUSH_OK_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_PUSH_OK_COUNT)));
        this.mVibMapForVcode.put(KEY_POP_OK_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_POP_OK_COUNT)));
        this.mVibMapForVcode.put(KEY_PUSH_JAM_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_PUSH_JAM_COUNT)));
        this.mVibMapForVcode.put(KEY_POP_JAM_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_POP_JAM_COUNT)));
        this.mVibMapForVcode.put(KEY_PRESS_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_PRESS_COUNT)));
        this.mVibMapForVcode.put(KEY_DROP_CLOSE_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_DROP_CLOSE_COUNT)));
        this.mVibMapForVcode.put(KEY_VIB_WORKED_COUNT, String.valueOf(this.mVibUsedStatsMap.get(KEY_VIB_WORKED_COUNT)));
        this.mVibMapForVcode.put("camera_record", "-1");
        this.mVCD.singleEvent(SDCManager.EventCameraWorkState, System.currentTimeMillis(), 0L, this.mVibMapForVcode);
        this.mHandler.sendEmptyMessageDelayed(2, 3000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetValues() {
        this.mPushOkCount = 0;
        this.mPopupOkCount = 0;
        this.mPushJammedCount = 0;
        this.mPopupJammedCount = 0;
        this.mPressedCount = 0;
        this.mDropCloseCount = 0;
        this.mStatusTotalCount = 0;
        this.mVibWorkCount = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateVibUsedStatsToDataBase() {
        updateCounts();
        JSONObject obj = new JSONObject(this.mVibUsedStatsMap);
        String jsonStr = obj.toString();
        if (jsonStr != null && !"".equals(jsonStr)) {
            Settings.System.putString(this.mContext.getContentResolver(), POPUP_CAMERA_VIBRATOR_USED_STATS, jsonStr);
        }
    }

    private void updateCounts() {
        String str;
        int tmpPushOkCount = this.mVibUsedStatsMap.get(KEY_PUSH_OK_COUNT).intValue();
        int tmpPopupOkCount = this.mVibUsedStatsMap.get(KEY_POP_OK_COUNT).intValue();
        int tmpPushJammedCount = this.mVibUsedStatsMap.get(KEY_PUSH_JAM_COUNT).intValue();
        int tmpPopupJammedCount = this.mVibUsedStatsMap.get(KEY_POP_JAM_COUNT).intValue();
        int tmpPressCount = this.mVibUsedStatsMap.get(KEY_PRESS_COUNT).intValue();
        int tmpDropCloseCount = this.mVibUsedStatsMap.get(KEY_DROP_CLOSE_COUNT).intValue();
        int tmpVibWorkCount = this.mVibUsedStatsMap.get(KEY_VIB_WORKED_COUNT).intValue();
        if (this.mPushOkCount == 0) {
            str = KEY_VIB_WORKED_COUNT;
        } else {
            int tmpPushOkCount2 = tmpPushOkCount + this.mPushOkCount;
            HashMap<String, Integer> map = this.mVibUsedStatsMap;
            str = KEY_VIB_WORKED_COUNT;
            map.put(KEY_PUSH_OK_COUNT, Integer.valueOf(tmpPushOkCount2));
        }
        if (this.mPopupOkCount != 0) {
            this.mVibUsedStatsMap.put(KEY_POP_OK_COUNT, Integer.valueOf(tmpPopupOkCount + this.mPopupOkCount));
        }
        if (this.mPushJammedCount != 0) {
            this.mVibUsedStatsMap.put(KEY_PUSH_JAM_COUNT, Integer.valueOf(tmpPushJammedCount + this.mPushJammedCount));
        }
        if (this.mPopupJammedCount != 0) {
            this.mVibUsedStatsMap.put(KEY_POP_JAM_COUNT, Integer.valueOf(tmpPopupJammedCount + this.mPopupJammedCount));
        }
        if (this.mPressedCount != 0) {
            this.mVibUsedStatsMap.put(KEY_PRESS_COUNT, Integer.valueOf(tmpPressCount + this.mPressedCount));
        }
        if (this.mDropCloseCount != 0) {
            this.mVibUsedStatsMap.put(KEY_DROP_CLOSE_COUNT, Integer.valueOf(tmpDropCloseCount + this.mDropCloseCount));
        }
        if (this.mVibWorkCount != 0) {
            String str2 = str;
            this.mVibUsedStatsMap.put(str2, Integer.valueOf(tmpVibWorkCount + this.mVibWorkCount));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initVibUsedStats() throws JSONException {
        String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), POPUP_CAMERA_VIBRATOR_USED_STATS);
        if (jsonStr != null && !"".equals(jsonStr)) {
            try {
                JSONObject jObject = new JSONObject(jsonStr);
                Iterator<?> keys = jObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    int value = jObject.getInt(key);
                    this.mVibUsedStatsMap.put(key, Integer.valueOf(value));
                }
            } catch (JSONException e) {
                SElog.e(TAG, "jsonStringToMap falied = " + e);
            }
        }
    }
}
