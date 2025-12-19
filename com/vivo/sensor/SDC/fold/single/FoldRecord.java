package com.vivo.sensor.SDC.fold.single;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.common.provider.Calendar;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class FoldRecord {
    private static final String APPUSETIMELIST = "sdc_app_use_time_list";
    private static final String FOLDINFO = "sdc_fold_info";
    private static final int MSG_BOOT_COMPLETED = 3;
    private static final int MSG_INIT_FOLD_RECORD = 1;
    private static final int MSG_PUT_FOLD_VCODE = 5;
    private static final int MSG_RESET_FOLD_RECORD = 2;
    private static final int MSG_UPDATE_APP_USE_INFO = 4;
    private Context mContext;
    private SDCManager mVCD;
    private static String TAG = "FoldRecord";
    private static int[] mFoldInfo = {0, 0, 0, 0, 0, 0, 0, 0};
    private static final ArrayList<String> mCriticalKeys = new ArrayList<>(Arrays.asList("top1_apk", "top2_apk", "top3_apk", "top4_apk", "top5_apk"));
    private static FoldRecord sInstance = null;
    private HashMap<String, Long> mAppUseTimeList = new HashMap<>();
    private String mLastPkgName = "unknown";
    private long mLastPkgStatusTime = -1;
    private boolean mLastScreenOn = true;
    private FoldRecordHandler mHandler = new FoldRecordHandler(SDCImpl.getThread().getLooper());

    public static FoldRecord getInstance(Context context) {
        if (sInstance == null) {
            synchronized (FoldRecord.class) {
                if (sInstance == null) {
                    sInstance = new FoldRecord(context);
                }
            }
        }
        return sInstance;
    }

    private FoldRecord(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(context);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifyBootCompleted() {
        this.mHandler.sendEmptyMessage(3);
    }

    public void notifyScreenState(boolean screenOn) {
        if (CommonInfo.getDeviceState() == -1) {
            this.mLastScreenOn = screenOn;
            return;
        }
        if (!screenOn) {
            handleAppUseInfo();
        } else {
            this.mLastPkgStatusTime = SystemClock.elapsedRealtime() / 1000;
        }
        this.mLastScreenOn = screenOn;
    }

    public void onForegroundActivitiesChanged(String pkgName) {
        if (this.mLastPkgName.equals(pkgName) || !this.mLastScreenOn || CommonInfo.getDeviceState() == -1) {
            this.mLastPkgName = pkgName;
        } else {
            handleAppUseInfo();
            this.mLastPkgName = pkgName;
        }
    }

    public void handleAppUseInfo() {
        Message msg = this.mHandler.obtainMessage(4);
        msg.obj = this.mLastPkgName;
        this.mHandler.sendMessage(msg);
    }

    public void updateFoldStatusStatistics(int type, long internal, boolean change) {
        if (change) {
            int[] iArr = mFoldInfo;
            int i = (type * 2) - 2;
            iArr[i] = iArr[i] + 1;
        }
        mFoldInfo[(type * 2) - 1] = (int) (r0[r1] + internal);
        updateStatisticsToDataBase();
    }

    public void updateFoldExceptionStatistics(int type) {
        int[] iArr = mFoldInfo;
        int i = type + 5;
        iArr[i] = iArr[i] + 1;
        updateStatisticsToDataBase();
    }

    public void notifyRecordVcode() {
        this.mHandler.sendEmptyMessage(5);
    }

    private class FoldRecordHandler extends Handler {
        public FoldRecordHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException, NumberFormatException {
            switch (msg.what) {
                case 1:
                    FoldRecord.this.initFoldStatus();
                    break;
                case 2:
                    FoldRecord.this.resetFoldStatus();
                    break;
                case 3:
                    FoldRecord.this.handleBootCompleted();
                    break;
                case 4:
                    FoldRecord.this.updateAppUseInfo((String) msg.obj);
                    break;
                case 5:
                    FoldRecord.this.putFoldVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initFoldStatus() {
        try {
            String fold = Settings.System.getString(this.mContext.getContentResolver(), FOLDINFO);
            if (fold == null) {
                fold = "0-0-0-0-0-0-0-0-0";
            }
            String[] recordStr = fold.split("-");
            int len = mFoldInfo.length > recordStr.length ? recordStr.length : mFoldInfo.length;
            for (int index = 0; index < len; index++) {
                mFoldInfo[index] = Integer.parseInt(recordStr[index]);
            }
            for (int index2 = len; index2 < mFoldInfo.length; index2++) {
                mFoldInfo[index2] = 0;
            }
        } catch (Exception e) {
            SElog.e(TAG, "initFoldStatus error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetFoldStatus() {
        for (int i = 0; i < mFoldInfo.length; i++) {
            mFoldInfo[i] = 0;
        }
        updateStatisticsToDataBase();
    }

    private void updateStatisticsToDataBase() {
        try {
            String info = "" + mFoldInfo[0] + "-" + mFoldInfo[1] + "-" + mFoldInfo[2] + "-" + mFoldInfo[3] + "-" + mFoldInfo[4] + "-" + mFoldInfo[5] + "-" + mFoldInfo[6] + "-" + mFoldInfo[7];
            Settings.System.putString(this.mContext.getContentResolver(), FOLDINFO, info);
        } catch (Exception e) {
            SElog.e(TAG, "updateStatisticsToDataBase failed " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBootCompleted() throws NumberFormatException {
        try {
            this.mLastPkgName = CommonInfo.getTopAppPackage();
            this.mLastPkgStatusTime = SystemClock.elapsedRealtime() / 1000;
            int curFoldStatus = FoldStatus.getCurrentFoldStatus();
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), APPUSETIMELIST);
            if (jsonStr != null) {
                String[] recordStr = jsonStr.split("_");
                if (recordStr.length == 2) {
                    int foldStatus = Integer.parseInt(recordStr[0]);
                    this.mAppUseTimeList.putAll(jsonStringToMap(recordStr[1]));
                    if (foldStatus != curFoldStatus) {
                        putAppUseInfoVcode(foldStatus);
                        Settings.System.putString(this.mContext.getContentResolver(), APPUSETIMELIST, "");
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleBootCompleted failed " + e);
        }
    }

    private HashMap<String, Long> jsonStringToMap(String jsonStr) {
        HashMap<String, Long> map = new HashMap<>();
        try {
            JSONObject jObject = new JSONObject(jsonStr);
            Iterator<?> keys = jObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                map.put(key, Long.valueOf(Long.parseLong(jObject.getString(key))));
            }
        } catch (Exception e) {
            SElog.e(TAG, "error to jsonStringToMap " + e);
        }
        return map;
    }

    public void updateAppUseTimeList(int foldStatus) {
        try {
            if (foldStatus != FoldStatus.FOLD_STATUS_UNKNOWN) {
                updateAppUseInfo(this.mLastPkgName);
            }
            JSONObject obj = new JSONObject(this.mAppUseTimeList);
            String jsonStr = obj.toString();
            Settings.System.putString(this.mContext.getContentResolver(), APPUSETIMELIST, "" + foldStatus + "_" + jsonStr);
        } catch (Exception e) {
            SElog.e(TAG, "updateAppUseTimeList failed " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putFoldVcode() throws JSONException {
        putFoldCountAndTimeVcode();
        int curFoldStatus = FoldStatus.getCurrentFoldStatus();
        if (curFoldStatus != FoldStatus.FOLD_STATUS_UNKNOWN) {
            updateAppUseInfo(this.mLastPkgName);
            if (!this.mLastScreenOn) {
                this.mLastPkgStatusTime = -1L;
            }
            putAppUseInfoVcode(curFoldStatus);
        }
    }

    public void updateAppUseInfo(String pkgName) {
        try {
            if (!pkgName.equals("unknown") && this.mLastPkgStatusTime != -1) {
                long time = (SystemClock.elapsedRealtime() / 1000) - this.mLastPkgStatusTime;
                if (this.mAppUseTimeList.get(pkgName) != null) {
                    time += this.mAppUseTimeList.get(pkgName).longValue();
                }
                if (time > 0) {
                    this.mAppUseTimeList.put(pkgName, Long.valueOf(time));
                }
            }
            this.mLastPkgStatusTime = SystemClock.elapsedRealtime() / 1000;
            if (!this.mLastScreenOn) {
                this.mLastPkgStatusTime = -1L;
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateAppUseInfo error" + e);
        }
    }

    private void putFoldCountAndTimeVcode() throws JSONException {
        try {
            JSONObject json = new JSONObject();
            json.put("folded", String.valueOf(mFoldInfo[0]));
            json.put("foldedtime", String.valueOf(mFoldInfo[1]));
            json.put("unfold", String.valueOf(mFoldInfo[2]));
            json.put("unfoldtime", String.valueOf(mFoldInfo[3]));
            json.put("hover", String.valueOf(mFoldInfo[4]));
            json.put("hovertime", String.valueOf(mFoldInfo[5]));
            json.put("mainexception", String.valueOf(mFoldInfo[6]));
            json.put("secondexception", String.valueOf(mFoldInfo[7]));
            json.put("holster", String.valueOf(Holster.hasHolster()));
            handleDoubleLight(json);
            resetFoldStatus();
            HashMap<String, String> params = new HashMap<>();
            params.put("info", json.toString());
            this.mVCD.singleEvent(SDCManager.EventFoldStatus, System.currentTimeMillis(), 0L, params);
        } catch (Exception e) {
            SElog.e(TAG, "putFoldStausVcode error" + e);
        }
    }

    private void handleDoubleLight(JSONObject json) throws JSONException {
        try {
            String top = SystemProperties.get("persist.vivo.top.light.count", "0");
            String bottom = SystemProperties.get("persist.vivo.bottom.light.count", "0");
            if (!top.contains("-") && !bottom.contains("-")) {
                json.put("top", top);
                json.put("bottom", bottom);
                String topSection = SystemProperties.get("persist.vivo.top.section.count", "0,0,0,0,0,0");
                String bottomSection = SystemProperties.get("persist.vivo.bottom.section.count", "0,0,0,0,0,0");
                String topRatio = SystemProperties.get("persist.vivo.top.ratio.count", "0,0,0,0");
                String bottomRatio = SystemProperties.get("persist.vivo.bottom.ratio.count", "0,0,0,0");
                json.put("topSection", topSection);
                json.put("bottomSection", bottomSection);
                json.put("topRatio", topRatio);
                json.put("bottomRatio", bottomRatio);
                SystemProperties.set("persist.vivo.top.light.count", "-" + top);
                SystemProperties.set("persist.vivo.bottom.light.count", "-" + bottom);
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleDoubleLight error" + e);
        }
    }

    public void putAppUseInfoVcode(int status) {
        if (status == -1) {
            return;
        }
        try {
            List<Map.Entry<String, Long>> list = new ArrayList<>(this.mAppUseTimeList.entrySet());
            list.sort(new Comparator<Map.Entry<String, Long>>() { // from class: com.vivo.sensor.SDC.fold.single.FoldRecord.1
                @Override // java.util.Comparator
                public int compare(Map.Entry<String, Long> value1, Map.Entry<String, Long> value2) {
                    return (int) (value2.getValue().longValue() - value1.getValue().longValue());
                }
            });
            HashMap<String, String> params = new HashMap<>();
            params.put(Calendar.CalendarAlertsColumns.STATE, String.valueOf(status));
            for (int index = 0; index < mCriticalKeys.size() && index < list.size(); index++) {
                String value = list.get(index).getKey() + "," + list.get(index).getValue();
                params.put(mCriticalKeys.get(index), value);
            }
            this.mVCD.singleEvent(SDCManager.EventFoldUseScene, System.currentTimeMillis(), 0L, params);
            this.mAppUseTimeList.clear();
        } catch (Exception e) {
            SElog.e(TAG, "putAppUseInfoVcode error" + e);
        }
    }
}
