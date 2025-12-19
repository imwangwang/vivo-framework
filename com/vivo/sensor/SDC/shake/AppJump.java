package com.vivo.sensor.SDC.shake;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterConnectionList;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AppJump {
    private static final int LIMITSIZE = 16384;
    private static final int MSG_HANDLE_ACTIVE_INFO = 2;
    private static final int MSG_HANDLE_APP_JUMP = 5;
    private static final int MSG_HANDLE_REGISTER_INFO = 3;
    private static final int MSG_HANDLE_REMOVE_RECORD = 4;
    private static final int MSG_INIT_APP_JUMP = 1;
    private static final int MSG_PUT_VECODE = 6;
    private static final String TAG = "AppJump";
    private static AppJump sInstance = null;
    private Context mContext;
    private RegisterConnectionList mRegisterAccList;
    private SDCManager mVCD;
    private long mTouchHappenedTime = -1;
    private long mAppChangeTime = -1;
    private long mGestureHappenedTime = -1;
    private ArrayList<String> mRecordList = new ArrayList<>();
    private HashMap<String, String> mAppJumpList = new HashMap<>();
    private AppJumpHandler mHandler = new AppJumpHandler(SDCImpl.getThread().getLooper());

    public static AppJump getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AppJump.class) {
                if (sInstance == null) {
                    sInstance = new AppJump(context);
                }
            }
        }
        return sInstance;
    }

    private AppJump(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(context);
        this.mRegisterAccList = new RegisterConnectionList(context);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifySensorActiveInfo(int type, int enable) {
        if (type != 1) {
            return;
        }
        Message msg = this.mHandler.obtainMessage(2);
        msg.arg1 = enable;
        this.mHandler.sendMessage(msg);
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        if (type != 1) {
            return;
        }
        Message msg = this.mHandler.obtainMessage(3);
        msg.arg1 = type;
        msg.arg2 = enable;
        msg.obj = pkg;
        this.mHandler.sendMessage(msg);
    }

    public void onForegroundActivitiesChanged(String prePkg, String pkg) {
        if (pkg == null || pkg.contains("launcher") || CommonInfo.getLastPkg().contains("launcher") || this.mGestureHappenedTime > this.mAppChangeTime) {
            long appInternal = SystemClock.elapsedRealtime();
            this.mAppChangeTime = appInternal;
            return;
        }
        long appInternal2 = SystemClock.elapsedRealtime() - this.mAppChangeTime;
        this.mAppChangeTime = SystemClock.elapsedRealtime();
        if (appInternal2 > 8000) {
            return;
        }
        long internal = SystemClock.elapsedRealtime() - this.mTouchHappenedTime;
        Message msg = this.mHandler.obtainMessage(5);
        msg.arg1 = (int) internal;
        this.mHandler.sendMessage(msg);
    }

    public void notifyTouchHappened() {
        this.mTouchHappenedTime = SystemClock.elapsedRealtime();
    }

    public void notifyGestureHappened() {
        this.mGestureHappenedTime = SystemClock.elapsedRealtime();
    }

    public void notifyRecordVcode() {
        this.mHandler.removeMessages(6);
        this.mHandler.sendEmptyMessage(6);
    }

    private class AppJumpHandler extends Handler {
        public AppJumpHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    AppJump.this.initAppJump();
                    break;
                case 2:
                    AppJump.this.handleAccActiveInfo(msg.arg1);
                    break;
                case 3:
                    AppJump.this.handleAccRegisterInfo((String) msg.obj, msg.arg1, msg.arg2);
                    break;
                case 4:
                    AppJump.this.handleRemoveRecord((String) msg.obj);
                    break;
                case 5:
                    AppJump.this.handleAppJump(msg.arg1);
                    break;
                case 6:
                    AppJump.this.putAppJumpVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initAppJump() {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "sdc_app_jump");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mAppJumpList.putAll(CommonInfo.jsonStringToMap(jsonStr));
            }
        } catch (Exception e) {
            SElog.e(TAG, "initAppJump error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAccActiveInfo(int enable) {
        if (enable == 0) {
            this.mRegisterAccList.clear();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAccRegisterInfo(String pkg, int type, int enable) {
        if (1 == enable) {
            this.mRegisterAccList.enable(pkg, type);
            return;
        }
        if (enable == 0) {
            boolean result = this.mRegisterAccList.containsKey(pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type);
            this.mRegisterAccList.disable(pkg, type);
            if (result && !this.mRegisterAccList.containsKey(pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type)) {
                if (!this.mRecordList.contains(pkg)) {
                    this.mRecordList.add(pkg);
                }
                Message msg = this.mHandler.obtainMessage(4);
                msg.obj = pkg;
                this.mHandler.sendMessageDelayed(msg, 1000L);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRemoveRecord(String pkg) {
        this.mRecordList.remove(pkg);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAppJump(int internal) {
        try {
            String key = CommonInfo.getLastPkg() + "*" + CommonInfo.getCurrentPkg();
            AppJumpInfo info = new AppJumpInfo(this.mAppJumpList.get(key));
            info.totalCount++;
            boolean result = this.mRegisterAccList.containsKey(CommonInfo.getLastPkg() + VivoRemoteClipConstans.UNIX_SEPARATOR + 1);
            if (result || this.mRecordList.contains(CommonInfo.getLastPkg())) {
                info.shakeCount++;
                info.shakeTimeList.add(String.valueOf(System.currentTimeMillis() / 1000));
            } else if (internal < 1000) {
                info.touchCount++;
                info.touchTimeList.add(String.valueOf(System.currentTimeMillis() / 1000));
            }
            this.mAppJumpList.put(key, info.toString());
            JSONObject obj = new JSONObject(this.mAppJumpList);
            String jsonStr = obj.toString();
            Settings.System.putString(this.mContext.getContentResolver(), "sdc_app_jump", jsonStr);
            if (jsonStr.length() > 16384) {
                putAppJumpVcode();
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleAppJump error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putAppJumpVcode() {
        if (this.mAppJumpList.size() == 0) {
            return;
        }
        try {
            new HashMap();
            String result = "";
            int index = 1;
            for (Map.Entry<String, String> entry : this.mAppJumpList.entrySet()) {
                int index2 = index + 1;
                if (index == 1) {
                    result = result + entry.getValue() + "*" + entry.getKey();
                } else {
                    result = result + "," + entry.getValue() + "*" + entry.getKey();
                }
                index = index2;
            }
            this.mAppJumpList.clear();
            Settings.System.putString(this.mContext.getContentResolver(), "sdc_app_jump", "");
            if (result.length() > 0) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result);
                this.mVCD.singleEvent(SDCManager.EventAppJump, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putAllDisturbVcode error" + e);
        }
    }

    class AppJumpInfo {
        private int shakeCount;
        private ArrayList<String> shakeTimeList;
        private int totalCount;
        private int touchCount;
        private ArrayList<String> touchTimeList;

        public AppJumpInfo() {
            this.totalCount = 0;
            this.touchTimeList = new ArrayList<>();
            this.touchCount = 0;
            this.shakeTimeList = new ArrayList<>();
            this.shakeCount = 0;
            reset();
        }

        public AppJumpInfo(String value) {
            this.totalCount = 0;
            this.touchTimeList = new ArrayList<>();
            this.touchCount = 0;
            this.shakeTimeList = new ArrayList<>();
            this.shakeCount = 0;
            try {
                String[] values = value.split("\\*");
                this.totalCount = Integer.parseInt(values[0]);
                this.touchTimeList = new ArrayList<>(Arrays.asList(values[1].split("_")));
                this.touchCount = Integer.parseInt(values[2]);
                this.shakeTimeList = new ArrayList<>(Arrays.asList(values[3].split("_")));
                this.shakeCount = Integer.parseInt(values[4]);
            } catch (Exception e) {
                SElog.e(AppJump.TAG, "AppJumpInfo error" + e);
                reset();
            }
        }

        private void reset() {
            this.totalCount = 0;
            this.touchTimeList.clear();
            this.touchCount = 0;
            this.shakeTimeList.clear();
            this.shakeCount = 0;
        }

        public String toString() {
            try {
                String result = this.totalCount + "*" + arrayListToString(this.touchTimeList) + "*" + this.touchCount + "*" + arrayListToString(this.shakeTimeList) + "*" + this.shakeCount;
                return result;
            } catch (Exception e) {
                SElog.e(AppJump.TAG, "toString error" + e);
                return "0*0*0*0*0";
            }
        }

        private String arrayListToString(ArrayList<String> values) {
            String result = "";
            int index = 1;
            Iterator<String> it = values.iterator();
            while (it.hasNext()) {
                String value = it.next();
                if (value != null && value.length() != 0) {
                    int index2 = index + 1;
                    if (index == 1) {
                        result = result + value;
                    } else {
                        result = result + "_" + value;
                    }
                    index = index2;
                }
            }
            return result;
        }
    }
}
