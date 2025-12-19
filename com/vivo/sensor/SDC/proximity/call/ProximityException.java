package com.vivo.sensor.SDC.proximity.call;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.Settings;
import android.view.KeyEvent;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.SDC.proximity.scene.ProxSceneInfo;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.HashSet;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ProximityException {
    private static final int CALL_STATE_DIALING = 2;
    private static final int CALL_STATE_IDLE = 0;
    private static final int CALL_STATE_OFFHOOK = 3;
    private static final int CALL_STATE_RINGING = 1;
    private static final int MSG_CHECK_PHONE_LOCK_USE = 8;
    private static final int MSG_CHECK_WECHAT_LOCK_USE = 9;
    private static final int MSG_CUT_OTHER_CALLS = 2;
    private static final int MSG_INIT_CALL_PROXI_VALUE = 3;
    private static final int MSG_PUT_VECODE = 1;
    private static final int MSG_RESET_USED_TIME = 7;
    private static final int MSG_SCREEN_NOT_OFF_WHEN_ANSWER_CALL = 6;
    private static final int MSG_UPDATE_CALL_PROXI_VALUE = 4;
    private static final int MSG_WAIT_SCREEN_ON_TIME = 10;
    private static final int MSG_WAIT_WAKEKEY_AFTER_CALL = 5;
    private static final String TAG = "ProximityException";
    private Context mContext;
    private CallStatusHandler mHandler;
    private SDCManager mVCD;
    private static final String[] PHYSIC_KEYS = {"WakeKey", "WakeKey", "FingerPrint", "POWER"};
    private static int[] mCount = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private static int mPhoneState = 0;
    private static ProximityException sInstance = null;
    private int mPhoneAppState = 0;
    private HashSet<Integer> mWechatLocks = new HashSet<>();
    private boolean mScreenOnAfter10s = false;
    private boolean mWakeLock = false;
    private boolean mScreenOn = true;
    private boolean mWaitWakeKeyAfterCall = false;
    private boolean mAlreadyHandleNotOffInOneCall = false;
    private boolean mAlwaysScreenOn = false;
    private boolean mActiveOver10s = false;
    private boolean mWechatRunning = false;
    private boolean mAlreadyRecordSleepOff = false;
    private String mForegroundPkg = "unknown";
    private String mScreenOnPkg = "unknown";

    public static ProximityException getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ProximityException.class) {
                if (sInstance == null) {
                    sInstance = new ProximityException(context);
                }
            }
        }
        return sInstance;
    }

    private ProximityException(Context context) {
        this.mHandler = null;
        this.mVCD = null;
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        this.mHandler = new CallStatusHandler(SDCImpl.getThread().getLooper());
        this.mHandler.sendEmptyMessage(3);
    }

    public void onForegroundActivitiesChanged(String pkgName) {
        this.mForegroundPkg = pkgName;
    }

    public void onChangeWakeLock(boolean wakeLock) {
        if (wakeLock == this.mWakeLock) {
            return;
        }
        if (!wakeLock && this.mWakeLock) {
            this.mHandler.sendEmptyMessageDelayed(2, 500L);
            this.mHandler.removeMessages(10);
            this.mAlreadyRecordSleepOff = false;
        } else {
            if (mPhoneState == 1) {
                int[] iArr = mCount;
                iArr[2] = iArr[2] + 1;
            }
            sendUpdateMessage();
            this.mHandler.sendEmptyMessageDelayed(10, 10000L);
        }
        this.mWakeLock = wakeLock;
    }

    public void onChangeWechatLock(int lockHashCode, boolean acquired) {
        synchronized (this.mWechatLocks) {
            if (acquired) {
                this.mWechatLocks.add(Integer.valueOf(lockHashCode));
            } else {
                this.mWechatLocks.remove(Integer.valueOf(lockHashCode));
                ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("releaseWakeLock");
            }
        }
    }

    public void notifyAudioTrackPkg(String pkg) {
        if (CommonInfo.getAudioState() == 0 || !VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(pkg)) {
            notifyAudioStatusChange(false);
        } else {
            notifyAudioStatusChange(true);
        }
    }

    public void notifyAudioState(int device, int state) {
        if (state == 0 || !VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(CommonInfo.getAudioTrackPkg())) {
            notifyAudioStatusChange(false);
        } else {
            notifyAudioStatusChange(true);
        }
    }

    private void notifyAudioStatusChange(boolean wechat) {
        if (this.mWechatRunning == wechat) {
            return;
        }
        if (wechat) {
            this.mHandler.removeMessages(9);
        } else {
            this.mHandler.sendEmptyMessageDelayed(9, 10000L);
        }
        this.mWechatRunning = wechat;
    }

    public void onScreenStateChanged(boolean on) {
        this.mScreenOn = on;
        if (mPhoneState != 0 && !on) {
            this.mAlwaysScreenOn = false;
        }
        if (!on) {
            this.mHandler.removeMessages(10);
        }
    }

    public void onKeyEvent(KeyEvent event, boolean showing) {
        int keyCode = event.getKeyCode();
        int action = event.getAction();
        if (keyCode != 26 || action != 0 || this.mScreenOn) {
            return;
        }
        onWakeupKeyPressd("WakeKey");
    }

    public void onWakeupKeyPressd(String key) {
        if (mPhoneState == 0 && isPhysicKey(key) && this.mWaitWakeKeyAfterCall && RegisterSensor.getInstance(this.mContext).isProximityNear()) {
            int[] iArr = mCount;
            iArr[7] = iArr[7] + 1;
            sendUpdateMessage();
            ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("callendon");
        }
        if (this.mWakeLock && mPhoneState == 1 && isPhysicKey(key) && RegisterSensor.getInstance(this.mContext).isProximityNear()) {
            int[] iArr2 = mCount;
            iArr2[6] = iArr2[6] + 1;
            sendUpdateMessage();
            ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("incomingon");
        }
        if (this.mWakeLock && isPhysicKey(key) && RegisterSensor.getInstance(this.mContext).isProximityNear()) {
            ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("wakeByKey");
            if (mPhoneState != 0) {
                int[] iArr3 = mCount;
                iArr3[13] = iArr3[13] + 1;
                sendUpdateMessage();
            }
        }
    }

    private boolean isPhysicKey(String key) {
        if (key == null) {
            return false;
        }
        for (String k : PHYSIC_KEYS) {
            if (k.equals(key) || key.toUpperCase().contains(k)) {
                return true;
            }
        }
        return false;
    }

    public void onPhoneStateChanged(int state) {
        Gesture.getInstance(this.mContext).onPhoneStateChanged(state);
        if (mPhoneState == state) {
            return;
        }
        if (mPhoneState == 0 && state != 0) {
            this.mAlreadyHandleNotOffInOneCall = false;
            this.mActiveOver10s = false;
            this.mAlwaysScreenOn = false;
            this.mPhoneAppState = 0;
            int[] iArr = mCount;
            iArr[0] = iArr[0] + 1;
        }
        if (mPhoneState != 0 && state == 0) {
            handleDisconnectCall();
        }
        if (mPhoneState != 0 && state == 3) {
            handleActiveCall();
        } else {
            Gesture.getInstance(this.mContext).notifyCallIdle();
        }
        sendUpdateMessage();
        mPhoneState = state;
    }

    private void handleDisconnectCall() {
        this.mWaitWakeKeyAfterCall = true;
        this.mHandler.removeMessages(5);
        this.mHandler.sendEmptyMessageDelayed(5, 3000L);
        this.mHandler.removeMessages(8);
        this.mHandler.sendEmptyMessageDelayed(8, 10000L);
        this.mAlreadyHandleNotOffInOneCall = false;
    }

    private void handleActiveCall() {
        if (this.mScreenOn) {
            this.mAlwaysScreenOn = true;
        }
        Gesture.getInstance(this.mContext).notifyCallActive();
        this.mHandler.removeMessages(6);
        this.mHandler.sendEmptyMessageDelayed(6, 10000L);
    }

    public void onGotoSleep(int reason) {
        if (!this.mAlreadyHandleNotOffInOneCall && mPhoneState == 3 && reason == 2 && this.mWakeLock && RegisterSensor.getInstance(this.mContext).isProximityFar()) {
            int[] iArr = mCount;
            iArr[5] = iArr[5] + 1;
            this.mAlreadyHandleNotOffInOneCall = true;
            sendUpdateMessage();
            ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("sleepTimeOut");
        }
        if (!this.mAlreadyRecordSleepOff && reason == 2 && this.mWakeLock && RegisterSensor.getInstance(this.mContext).isProximityFar()) {
            ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("sleepTimeOut");
            this.mAlreadyRecordSleepOff = true;
        }
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(7);
    }

    public void notifyRecordVcode() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessage(1);
    }

    private class CallStatusHandler extends Handler {
        public CallStatusHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    ProximityException.this.putCallStatusVcode();
                    break;
                case 2:
                    ProximityException.this.screenOnActiveTime();
                    break;
                case 3:
                    ProximityException.this.initCallProxiValue();
                    break;
                case 4:
                    ProximityException.this.updateCallProxiValue();
                    break;
                case 5:
                    ProximityException.this.mWaitWakeKeyAfterCall = false;
                    break;
                case 6:
                    ProximityException.this.dealWithScreenNotOff();
                    break;
                case 7:
                    ProximityException.this.resetCallCount();
                    break;
                case 8:
                    ProximityException.this.checkPhoneLockUse();
                    break;
                case 9:
                    ProximityException.this.checkWechatLockUse();
                    break;
                case 10:
                    ProximityException.this.handleScreenOver10s();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putCallStatusVcode() throws JSONException {
        try {
            if (mCount[0] == 0) {
                return;
            }
            HashMap<String, String> map = new HashMap<>();
            map.put("totalcount", "" + mCount[0]);
            map.put("totalActiveCount", "" + mCount[1]);
            map.put("totalRingCount", "" + mCount[2]);
            map.put("totalDisconnectCount", "" + mCount[3]);
            map.put("connecton", "" + mCount[4]);
            map.put("connectoff", "" + mCount[5]);
            map.put("incomingon", "" + mCount[6]);
            map.put("callendon", "" + mCount[7]);
            JSONObject json = new JSONObject();
            json.put("alwayson", String.valueOf(mCount[8]));
            json.put("foregroundConnecton", String.valueOf(mCount[9]));
            json.put("floatingWindowConnecton", String.valueOf(mCount[10]));
            json.put("phoneLock", String.valueOf(mCount[11]));
            json.put("wechatLock", String.valueOf(mCount[12]));
            json.put("powerkeyon", String.valueOf(mCount[13]));
            map.put("status", json.toString());
            this.mVCD.singleEvent(SDCManager.EventCallingStatus, System.currentTimeMillis(), 0L, map);
            resetCallCount();
        } catch (Exception e) {
            SElog.e(TAG, "put call event exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetCallCount() {
        for (int i = 0; i < mCount.length; i++) {
            mCount[i] = 0;
        }
        updateCallProxiValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void screenOnActiveTime() {
        if (this.mVCD.isDebug()) {
            SElog.i(TAG, "screenOnActiveTime mPhoneState = " + mPhoneState + "; mScreenOnAfter10s = " + this.mScreenOnAfter10s + "; mAlwaysScreenOn = " + this.mAlwaysScreenOn);
        }
        if (mPhoneState == 0) {
            int[] iArr = mCount;
            iArr[3] = iArr[3] + 1;
            if (this.mAlwaysScreenOn && this.mActiveOver10s) {
                int[] iArr2 = mCount;
                iArr2[8] = iArr2[8] + 1;
                this.mAlwaysScreenOn = false;
                this.mActiveOver10s = false;
            }
            if (this.mScreenOnAfter10s && !Gesture.getInstance(this.mContext).isHorizontal()) {
                int[] iArr3 = mCount;
                iArr3[4] = iArr3[4] + 1;
                ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("connecton");
                if (1 == this.mPhoneAppState) {
                    int[] iArr4 = mCount;
                    iArr4[10] = iArr4[10] + 1;
                } else if ("com.android.incallui".equals(this.mScreenOnPkg)) {
                    int[] iArr5 = mCount;
                    iArr5[9] = iArr5[9] + 1;
                }
                putPkgNameVcode();
            }
        }
        sendUpdateMessage();
        this.mScreenOnAfter10s = false;
    }

    private void putPkgNameVcode() {
        HashMap<String, String> map = new HashMap<>();
        map.put("pkgName", this.mScreenOnPkg);
        this.mVCD.singleEvent(SDCManager.EventCallingStatus, System.currentTimeMillis(), 0L, map);
        this.mScreenOnPkg = "unknown";
        this.mPhoneAppState = 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initCallProxiValue() {
        try {
            String value = SystemProperties.get("persist.vivo.sdc.call.proximity", "unknown");
            if (!value.equals("unknown")) {
                String[] callStatus = value.split("_");
                if (callStatus.length >= 8) {
                    for (int i = 0; i < 8; i++) {
                        mCount[i] = Integer.parseInt(callStatus[i]);
                    }
                    int i2 = callStatus.length;
                    if (i2 >= 9) {
                        mCount[8] = Integer.parseInt(callStatus[8]);
                    }
                    if (callStatus.length >= 10) {
                        mCount[9] = Integer.parseInt(callStatus[9]);
                    }
                    if (callStatus.length >= 13) {
                        mCount[10] = Integer.parseInt(callStatus[10]);
                        mCount[11] = Integer.parseInt(callStatus[11]);
                        mCount[12] = Integer.parseInt(callStatus[12]);
                    }
                    if (callStatus.length >= 14) {
                        mCount[13] = Integer.parseInt(callStatus[13]);
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "init call proxi value fail." + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCallProxiValue() {
        try {
            String value = "" + mCount[0];
            for (int i = 1; i < mCount.length; i++) {
                value = value + "_" + mCount[i];
            }
            SystemProperties.set("persist.vivo.sdc.call.proximity", value);
        } catch (Exception e) {
            SElog.e(TAG, "update call proxi value fail.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dealWithScreenNotOff() {
        if (this.mWakeLock && mPhoneState == 3) {
            if (this.mAlwaysScreenOn) {
                this.mScreenOnAfter10s = true;
                this.mScreenOnPkg = this.mForegroundPkg;
                this.mAlreadyHandleNotOffInOneCall = true;
                this.mPhoneAppState = Settings.Global.getInt(this.mContext.getContentResolver(), "vivo_phone_app_ui_state", 0);
            }
            Gesture.getInstance(this.mContext).checkPhoneStatus();
            if (Gesture.getInstance(this.mContext).isHorizontal()) {
                return;
            }
            int[] iArr = mCount;
            iArr[1] = iArr[1] + 1;
            this.mActiveOver10s = true;
            sendUpdateMessage();
        }
        Gesture.getInstance(this.mContext).notifyCallIdle();
    }

    private void sendUpdateMessage() {
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessageDelayed(4, 1000L);
    }

    public boolean hasWakeLock() {
        return this.mWakeLock;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkPhoneLockUse() {
        if (mPhoneState == 0 && this.mWakeLock) {
            int[] iArr = mCount;
            iArr[11] = iArr[11] + 1;
            updateCallProxiValue();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkWechatLockUse() {
        synchronized (this.mWechatLocks) {
            if (this.mWechatLocks.size() > 0) {
                int[] iArr = mCount;
                iArr[12] = iArr[12] + 1;
                updateCallProxiValue();
                this.mWechatLocks.clear();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenOver10s() {
        ProxSceneInfo.getInstance(this.mContext).handleProxSceneInfo("screenOnOver10s");
    }
}
