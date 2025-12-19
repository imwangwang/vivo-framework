package com.vivo.sensor.sensoroperate;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
class FactoryManager {
    public static final int MSG_SEND_CMD = 1;
    public static final int MSG_SEND_CMD_V2 = 2;
    private static final String TAG = "FactoryManager";
    private static FactoryHandler mFactoryHandler;
    private static ContentResolver mFactoryResolver;
    private static FactoryManager mInstance = null;
    private static SettingsObserver mSettingObserver;
    private static HandlerThread thread;
    private Context mContext;
    private IntentFilter mIntentFilter;
    private LightOperation mLightOps;
    private ProximityOperation mProxOps;
    private final BroadcastReceiver mBroadcastReceiver = new FactoryReceiver();
    private VivoSensorTest mVivoSensorTest = VivoSensorTest.getInstance();

    public static synchronized FactoryManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new FactoryManager(context);
        }
        return mInstance;
    }

    private FactoryManager(Context context) {
        this.mContext = context;
        this.mProxOps = ProximityOperation.getInstance(this.mContext);
        this.mLightOps = LightOperation.getInstance(this.mContext);
        startHandler();
        registerBroadCast();
        registerSettingProvider();
    }

    private void startHandler() {
        thread = new HandlerThread(TAG);
        thread.start();
        mFactoryHandler = new FactoryHandler(thread.getLooper());
    }

    private void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction("android.intent.action.BOOT_COMPLETED");
        this.mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, 2);
    }

    private void registerSettingProvider() {
        mFactoryResolver = this.mContext.getContentResolver();
        mSettingObserver = new SettingsObserver(mFactoryHandler);
    }

    static Handler getHandler() {
        return mFactoryHandler;
    }

    static HandlerThread getThread() {
        return thread;
    }

    void sendFactoryData(FactoryData param, long delay) {
        Message msg = mFactoryHandler.obtainMessage(1);
        msg.obj = param;
        mFactoryHandler.sendMessageDelayed(msg, delay);
    }

    void sendFactoryDataV2(FactoryDataV2 param, long delay) {
        Message msg = mFactoryHandler.obtainMessage(2);
        msg.obj = param;
        mFactoryHandler.sendMessageDelayed(msg, delay);
    }

    private final class FactoryReceiver extends BroadcastReceiver {
        private FactoryReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            if (action.equals("android.intent.action.BOOT_COMPLETED")) {
                SElog.i(FactoryManager.TAG, "boot complete!");
                FactoryManager.this.mLightOps.notifyAlsCaliState();
                FactoryManager.this.mProxOps.notifyDisplayState(FactoryManager.this.mProxOps.mFrontDispalyState);
            }
        }
    }

    private final class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
        }
    }

    private class FactoryHandler extends Handler {
        public FactoryHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (msg.obj == null) {
            }
            switch (msg.what) {
                case 1:
                    FactoryData cmd = (FactoryData) msg.obj;
                    FactoryManager.this.sendFactoryCmd(cmd);
                    break;
                case 2:
                    FactoryDataV2 cmd2 = (FactoryDataV2) msg.obj;
                    FactoryManager.this.sendFactoryCmdV2(cmd2);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendFactoryCmd(FactoryData params) {
        int ret = -1;
        SElog.i(TAG, "VivoSensorTest type=0x" + Integer.toHexString(params.type) + "; cmd=" + params.cmd[0] + " , " + params.cmd[1] + " , " + params.cmd[2]);
        int i = 0;
        while (true) {
            if (i >= 3) {
                break;
            }
            try {
                ret = this.mVivoSensorTest.vivoSensorTest(params.type, params.result, params.cmd, params.length);
                if (ret < 0) {
                    i++;
                } else if (params.callback != null) {
                    params.callback.operateResult(params.result);
                }
            } catch (Exception e) {
                SElog.i(TAG, "MSG_SEND_CMD failed");
                return;
            }
        }
        if (ret < 0 && params.callback != null) {
            params.result.mTestVal[0] = -1.0f;
            params.callback.operateResult(params.result);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendFactoryCmdV2(FactoryDataV2 params) {
        SElog.i(TAG, "VivoSensorTestV2 type=0x" + Integer.toHexString(params.type) + "; cmd=" + params.cmd[0] + " , " + params.cmd[1] + " , " + params.cmd[2]);
        for (int i = 0; i < 3; i++) {
            try {
                int ret = this.mVivoSensorTest.vivoSensorTest(params.type, params.result, params.cmd, params.length);
                if (ret >= 0) {
                    if (params.callback != null) {
                        params.callback.operateResult(params.result);
                        return;
                    }
                    return;
                }
            } catch (Exception e) {
                SElog.i(TAG, "MSG_SEND_CMD failed");
                return;
            }
        }
    }
}
