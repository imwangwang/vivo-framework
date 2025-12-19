package com.vivo.sensor.SDC.proximity.anti;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AntiProxStatus {
    private static final int MSG_INIT_ANTI_PROX_VALUE = 1;
    private static final int MSG_PUT_ANTI_VCODE = 6;
    private static final int MSG_RESET_ANTI_PROX_VALUE = 2;
    private static final int MSG_UPDATE_ANTI_BLOCKED_COUNT = 5;
    private static final int MSG_UPDATE_ANTI_CHANGE_COUNT = 3;
    private static final int MSG_UPDATE_ANTI_ENTER_COUNT = 4;
    private static final String TAG = "AntiProxStatus";
    private static AntiProxStatus sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private int mProxState = 0;
    private boolean mWakeLock = false;
    private int mProxStateChangeCount = 0;
    private int mEnterAntiCount = 0;
    private int mAntiBlockedCount = 0;
    private AntiProxStatusHandler mHandler = new AntiProxStatusHandler(SDCImpl.getThread().getLooper());

    public static AntiProxStatus getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AntiProxStatus.class) {
                if (sInstance == null) {
                    sInstance = new AntiProxStatus(context);
                }
            }
        }
        return sInstance;
    }

    private AntiProxStatus(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mContext = context;
        this.mHandler.sendEmptyMessage(1);
    }

    public void antiProxStateChanged(int status) {
        if (this.mProxState != status) {
            this.mProxState = status;
            if (this.mProxState == 0 && !this.mWakeLock) {
                this.mProxStateChangeCount++;
                this.mHandler.removeMessages(3);
                this.mHandler.sendEmptyMessage(3);
            }
        }
    }

    public void antiBlockWakeup(boolean enter, boolean blocked) {
        if (enter) {
            this.mHandler.removeMessages(4);
            this.mHandler.sendEmptyMessageDelayed(4, 500L);
        }
        if (blocked) {
            this.mHandler.removeMessages(5);
            this.mHandler.sendEmptyMessageDelayed(5, 500L);
        }
    }

    public void onChangeWakeLock(boolean wakeLock) {
        this.mWakeLock = wakeLock;
    }

    public void setAntiMode() {
        this.mHandler.sendEmptyMessage(6);
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(2);
    }

    private class AntiProxStatusHandler extends Handler {
        public AntiProxStatusHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    AntiProxStatus.this.initProxValue();
                    break;
                case 2:
                    AntiProxStatus.this.resetProxCount();
                    break;
                case 3:
                    AntiProxStatus.this.updateProxValue();
                    break;
                case 4:
                    AntiProxStatus.this.mEnterAntiCount++;
                    AntiProxStatus.this.updateProxValue();
                    break;
                case 5:
                    AntiProxStatus.this.mAntiBlockedCount++;
                    AntiProxStatus.this.updateProxValue();
                    break;
                case 6:
                    AntiProxStatus.this.putAntiVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initProxValue() {
        try {
            String value = SystemProperties.get("persist.vivo.sdc.anti.proximity", "unknown");
            if (!value.equals("unknown")) {
                String[] status = value.split("_");
                if (status.length >= 3) {
                    this.mProxStateChangeCount = Integer.parseInt(status[0]);
                    this.mEnterAntiCount = Integer.parseInt(status[1]);
                    this.mAntiBlockedCount = Integer.parseInt(status[2]);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "init anti prox value fail.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetProxCount() {
        this.mProxStateChangeCount = 0;
        this.mEnterAntiCount = 0;
        this.mAntiBlockedCount = 0;
        updateProxValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateProxValue() {
        try {
            String value = "" + this.mProxStateChangeCount + "_" + this.mEnterAntiCount + "_" + this.mAntiBlockedCount;
            SystemProperties.set("persist.vivo.sdc.anti.proximity", value);
        } catch (Exception e) {
            SElog.e(TAG, "update anti proxi value fail.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putAntiVcode() throws JSONException {
        try {
            if (this.mProxStateChangeCount == 0 && this.mEnterAntiCount == 0) {
                return;
            }
            HashMap<String, String> params = new HashMap<>();
            JSONObject json = new JSONObject();
            json.put("change", String.valueOf(this.mProxStateChangeCount));
            json.put("enter", String.valueOf(this.mEnterAntiCount));
            json.put("blocked", String.valueOf(this.mAntiBlockedCount));
            params.put("status", json.toString());
            this.mVCD.singleEvent(SDCManager.EventCallingStatus, System.currentTimeMillis(), 0L, params);
            resetProxCount();
        } catch (Exception e) {
            SElog.e(TAG, "put anti event exception: " + e);
        }
    }
}
