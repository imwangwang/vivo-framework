package com.vivo.sensor.NetworkConfig;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.common.SElog;
import java.io.IOException;
import org.json.JSONException;

/* loaded from: classes.dex */
public class ConfigUpdateManager {
    private static final String ABE_BROADCAST_STRING = "com.vivo.daemonService.unifiedconfig.update_finish_broadcast";
    private static final String INTENT_UPDATE_FILE = "com.vivo.daemonService.unifiedconfig.update_finish_broadcast_SensorUpdateFile";
    private static final String INTENT_UPDATE_LIST = "com.vivo.daemonService.unifiedconfig.update_finish_broadcast_SensorUpdateList";
    private static final String INTENT_UPDATE_NV = "com.vivo.daemonService.unifiedconfig.update_finish_broadcast_SensorUpdateNv";
    private static final String INTENT_UPDATE_PERSIST = "com.vivo.daemonService.unifiedconfig.update_finish_broadcast_SensorUpdatePersist";
    private static final int MSG_START_UPDATE_FILE = 0;
    private static final int MSG_START_UPDATE_LIST = 1;
    private static final int MSG_START_UPDATE_NV = 2;
    private static final int MSG_START_UPDATE_PERSIST = 3;
    private static final String TAG = "Network_ConfigUpdateManager";
    private static Context mContext;
    private static ConfigUpdateManager mInstance = null;
    private static Looper mLooper;
    private final BroadcastReceiver mBroadcastReceiver = new ConfigUpdateBroadCastReceiver();
    private FileUpdate mFileUpdate;
    private ConfigUpdateHandler mHandler;
    private IntentFilter mIntentFilter;
    private ListUpdate mListUpdate;
    private NvUpdate mNvUpdate;
    private PersistUpdate mPersistUpdate;

    public static ConfigUpdateManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ConfigUpdateManager(context);
        }
        return mInstance;
    }

    private ConfigUpdateManager(Context context) {
        this.mHandler = null;
        mContext = context;
        mLooper = AutomaticBrightnessController.getInfoThread().getLooper();
        this.mHandler = new ConfigUpdateHandler(mLooper);
        this.mFileUpdate = FileUpdate.getInstance(mContext);
        this.mListUpdate = ListUpdate.getInstance(mContext);
        this.mNvUpdate = NvUpdate.getInstance(mContext);
        this.mPersistUpdate = PersistUpdate.getInstance(mContext);
        registerAllReceiver();
    }

    private void registerAllReceiver() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction(INTENT_UPDATE_FILE);
        this.mIntentFilter.addAction(INTENT_UPDATE_NV);
        this.mIntentFilter.addAction(INTENT_UPDATE_LIST);
        this.mIntentFilter.addAction(INTENT_UPDATE_PERSIST);
        mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, 2);
    }

    private final class ConfigUpdateBroadCastReceiver extends BroadcastReceiver {
        private ConfigUpdateBroadCastReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            try {
                String action = intent.getAction();
                SElog.i(ConfigUpdateManager.TAG, "action = " + action);
                if (ConfigUpdateManager.INTENT_UPDATE_FILE.equals(action)) {
                    ConfigUpdateManager.this.mHandler.sendEmptyMessage(0);
                } else if (ConfigUpdateManager.INTENT_UPDATE_LIST.equals(action)) {
                    ConfigUpdateManager.this.mHandler.sendEmptyMessage(1);
                } else if (ConfigUpdateManager.INTENT_UPDATE_NV.equals(action)) {
                    ConfigUpdateManager.this.mHandler.sendEmptyMessage(2);
                } else if (ConfigUpdateManager.INTENT_UPDATE_PERSIST.equals(action)) {
                    ConfigUpdateManager.this.mHandler.sendEmptyMessage(3);
                }
            } catch (Exception e) {
                SElog.e(ConfigUpdateManager.TAG, "ConfigUpdateBroadCastReceiver onReceive failed : " + e);
            }
        }
    }

    private class ConfigUpdateHandler extends Handler {
        public ConfigUpdateHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException, IOException {
            switch (msg.what) {
                case 0:
                    FileUpdate unused = ConfigUpdateManager.this.mFileUpdate;
                    FileUpdate.startUpdateFile();
                    break;
                case 1:
                    ListUpdate unused2 = ConfigUpdateManager.this.mListUpdate;
                    ListUpdate.startUpdateList();
                    break;
                case 2:
                    NvUpdate unused3 = ConfigUpdateManager.this.mNvUpdate;
                    NvUpdate.startUpdateNv();
                    break;
                case 3:
                    PersistUpdate unused4 = ConfigUpdateManager.this.mPersistUpdate;
                    PersistUpdate.startUpdatePersist();
                    break;
            }
        }
    }
}
