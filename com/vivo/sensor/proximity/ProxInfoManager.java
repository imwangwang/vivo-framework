package com.vivo.sensor.proximity;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoManager;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class ProxInfoManager {
    private static final int MSG_HANDLE_APP_CHANGE = 3;
    private static final int MSG_REGISTER_BROADCAST = 1;
    private static final int MSG_REGISTER_SENSOR = 4;
    private static final int MSG_REGISTER_SETTINGS = 2;
    private static final int MSG_UNREGISTER_SENSOR = 5;
    private static final String PHONE_UI_STATE = "vivo_phone_app_ui_state";
    private static final String TAG = "ProxInfoManager";
    private static Context mContext;
    private static ProxInfoHandler mHandler;
    private static ProxInfoManager mInstance = null;
    private static ContentResolver mResolver;
    private static SettingsObserver mSettingObserver;
    private IntentFilter mIntentFilter;
    private ProxListener mSensorListener;
    private SensorManager mSensorManager;
    private Sensor mSmartProxSensor;
    private final BroadcastReceiver mBroadcastReceiver = new ProxInfoBroadCastReceiver();
    private int mCallState = 0;
    private boolean mSmartProxEnabled = false;
    private Map<Integer, String> mProxLockPkgMap = new HashMap();
    private boolean mProxDelayAppAudioPlay = false;

    public static ProxInfoManager getInstance(Context context) {
        if (mInstance == null) {
            synchronized (ProxInfoManager.class) {
                if (mInstance == null) {
                    mInstance = new ProxInfoManager(context);
                }
            }
        }
        return mInstance;
    }

    private ProxInfoManager(Context context) {
        mContext = context;
        startHandler();
        initBroadCast();
        initSensor();
        startSettingsObserver();
    }

    private void startHandler() {
        mHandler = new ProxInfoHandler(InfoManager.getThread().getLooper());
    }

    private void initBroadCast() {
        mHandler.removeMessages(1);
        mHandler.sendEmptyMessageDelayed(1, 0L);
    }

    private void initSensor() {
        if (ProxConfig.supportJsonDelayTime()) {
            this.mSensorListener = new ProxListener();
            this.mSensorManager = (SensorManager) mContext.getSystemService("sensor");
            this.mSmartProxSensor = this.mSensorManager.getDefaultSensor(66554, true);
        }
    }

    private void startSettingsObserver() {
        mHandler.removeMessages(2);
        mHandler.sendEmptyMessageDelayed(2, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
    }

    public void callingStateChanged(int state) {
        if (this.mCallState == state) {
            return;
        }
        this.mCallState = state;
        enableSmartProx();
        ProxDelayTime.callingStateChanged(this.mCallState);
        ProxStateController.getInstance().callingStateChanged(this.mCallState);
    }

    public void handleAcquireProxLock(int flags, String tag, String packageName, int uid, int pid, int lockHashCode) {
        if ((flags & 32) != 0) {
            this.mProxLockPkgMap.put(Integer.valueOf(lockHashCode), packageName);
            notifyProxLockChange();
            enableSmartProx();
            SElog.i(TAG, "handleAcquireProxLock mProxLockPkgList = " + this.mProxLockPkgMap.values());
        }
    }

    public void handleReleaseProxLock(int lockHashCode) {
        if (this.mProxLockPkgMap.containsKey(Integer.valueOf(lockHashCode))) {
            this.mProxLockPkgMap.remove(Integer.valueOf(lockHashCode));
            notifyProxLockChange();
            enableSmartProx();
            SElog.i(TAG, "handleReleaseProxLock mProxLockPkgList = " + this.mProxLockPkgMap.values());
        }
    }

    private void notifyProxLockChange() {
        ProxStateController.getInstance().handleProxLockChange(this.mProxLockPkgMap);
        ProxDelayTime.handleProxLockChange(this.mProxLockPkgMap);
    }

    public void handleGameModeChange(int mode) {
        ProxStateController.getInstance().handleGameModeChange(mode);
    }

    public void handleAppChange() {
        mHandler.removeMessages(3);
        mHandler.sendEmptyMessageDelayed(3, 500L);
    }

    private final class ProxInfoBroadCastReceiver extends BroadcastReceiver {
        private ProxInfoBroadCastReceiver() {
        }

        /* JADX WARN: Failed to find 'out' block for switch in B:12:0x0032. Please report as an issue. */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            if (intent == null) {
            }
            try {
                String action = intent.getAction();
                SElog.i(ProxInfoManager.TAG, "action = " + action);
                switch (action.hashCode()) {
                    case 798292259:
                        c = action.equals("android.intent.action.BOOT_COMPLETED") ? (char) 0 : (char) 65535;
                        switch (c) {
                        }
                    default:
                        switch (c) {
                        }
                }
            } catch (Exception e) {
                SElog.e(ProxInfoManager.TAG, "ProxInfoBroadCastReceiver onReceive failed = " + e);
            }
        }
    }

    private class ProxInfoHandler extends Handler {
        public ProxInfoHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    ProxInfoManager.this.registerBroadCast();
                    break;
                case 2:
                    ProxInfoManager.this.registerSettingsProvider();
                    break;
                case 3:
                    ProxInfoManager.this.getTopActivity();
                    break;
                case 4:
                    ProxInfoManager.this.registerSensor();
                    break;
                case 5:
                    ProxInfoManager.this.unregisterSensor();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, 2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSettingsProvider() {
        mResolver = mContext.getContentResolver();
        mSettingObserver = new SettingsObserver(mHandler);
        mResolver.registerContentObserver(Settings.Global.getUriFor(PHONE_UI_STATE), false, mSettingObserver, -1);
    }

    public void getTopActivity() {
        String topName = "unknown";
        int topWindowMode = -1;
        try {
            List<ActivityManager.RunningTaskInfo> tasks = ActivityTaskManager.getService().getTasks(1, false, false, -1);
            if (!tasks.isEmpty()) {
                topName = tasks.get(0).topActivity.getPackageName();
                topWindowMode = tasks.get(0).configuration.windowConfiguration.getWindowingMode();
            }
        } catch (Exception e) {
            SElog.e(TAG, "getTopActivity failed:" + e);
        }
        ProxStateController.getInstance().notifyAppChange(topName, topWindowMode);
        ProxDelayTime.notifyAppChange(topName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void registerSensor() {
        SElog.i(TAG, "registerSensor mSmartProxEnabled = " + this.mSmartProxEnabled);
        if (this.mSmartProxSensor != null) {
            if (!this.mSmartProxEnabled) {
                this.mSensorManager.registerListener(this.mSensorListener, this.mSmartProxSensor, 2, mHandler);
                this.mSmartProxEnabled = true;
                return;
            }
            return;
        }
        ProxDelayTime.handleSmartProx(-2, -2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unregisterSensor() {
        SElog.i(TAG, "unregisterSensor mSmartProxEnabled = " + this.mSmartProxEnabled);
        if (this.mSensorListener != null && this.mSmartProxEnabled) {
            this.mSensorManager.unregisterListener(this.mSensorListener);
            ProxDelayTime.handleSmartProx(-2, -2);
            this.mSmartProxEnabled = false;
        }
    }

    private final class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            try {
                if (Settings.Global.getUriFor(ProxInfoManager.PHONE_UI_STATE).equals(uri)) {
                    ProxInfoManager.this.handlePhoneUIState();
                }
            } catch (Exception e) {
                SElog.i(ProxInfoManager.TAG, "SettingsObserver failed: " + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlePhoneUIState() {
        try {
            int state = Settings.Global.getInt(mResolver, PHONE_UI_STATE, 0);
            ProxDelayTime.handlePhoneUIState(state);
        } catch (Exception e) {
            SElog.i(TAG, "handlePhoneUIState failed = " + e);
        }
    }

    private class ProxListener implements SensorEventListener {
        private ProxListener() {
        }

        @Override // android.hardware.SensorEventListener
        public void onSensorChanged(SensorEvent event) {
            switch (event.sensor.getType()) {
                case 66554:
                    ProxInfoManager.this.handleSmartProx(event);
                    break;
            }
        }

        @Override // android.hardware.SensorEventListener
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSmartProx(SensorEvent event) {
        int motion = (int) event.values[0];
        int gesture = (int) event.values[1];
        ProxDelayTime.handleSmartProx(motion, gesture);
    }

    public void audioTrackStateChanged(String useAudioApp, int playState) {
        checkProxDelayAppAudioState(useAudioApp, playState);
        enableSmartProx();
        SElog.i(TAG, "audioTrackStateChanged playState " + playState + ", useAudioApp " + useAudioApp + ", mProxDelayAppAudioPlay " + this.mProxDelayAppAudioPlay);
    }

    private void checkProxDelayAppAudioState(String useAudioApp, int playState) {
        if (playState == 1) {
            for (String proxDelayApp : ProxConfig.getProxDelayAppList()) {
                if (useAudioApp.contains(proxDelayApp)) {
                    this.mProxDelayAppAudioPlay = true;
                    return;
                }
            }
        }
        this.mProxDelayAppAudioPlay = false;
    }

    private void enableSmartProx() {
        if (mHandler != null && ((this.mCallState != 0 && this.mProxLockPkgMap.size() > 0) || this.mProxDelayAppAudioPlay)) {
            mHandler.removeMessages(5);
            mHandler.sendEmptyMessage(4);
        } else {
            mHandler.sendEmptyMessageDelayed(5, 200L);
        }
    }
}
