package com.vivo.sensor.SDC.brightness.scene;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.common.SElog;
import java.util.Calendar;

/* loaded from: classes.dex */
public class CloseAutoModeListener extends BaseSceneRecord {
    private static final int MSG_INIT_BROADCAST_DATABASE = 1;
    private static final String TAG = "CloseAutoModeListener";
    private static CloseAutoModeListener sInstance = null;
    private ContentResolver mContentResolver;
    private Context mContext;
    private SettingsObserver mSettingObserver;
    private final BroadcastReceiver mBroadcastReceiver = new CloseAutoModeReceiver();
    private IntentFilter mIntentFilter = null;
    private int mAutomode = 0;
    private int mEasyShareState = 0;
    private int mMonth = -1;
    private boolean mEasyShareChangeAutoMode = false;
    private CloseAutoModeHandler mHandler = new CloseAutoModeHandler(SDCImpl.getThread().getLooper());

    public static CloseAutoModeListener getInstance(Context context) {
        if (sInstance == null) {
            synchronized (CloseAutoModeListener.class) {
                if (sInstance == null) {
                    sInstance = new CloseAutoModeListener(context);
                }
            }
        }
        return sInstance;
    }

    private CloseAutoModeListener(Context context) {
        this.mContext = context;
        this.mHandler.sendEmptyMessage(1);
    }

    private class CloseAutoModeHandler extends Handler {
        public CloseAutoModeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    CloseAutoModeListener.this.initBroadcastObserver();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initBroadcastObserver() {
        this.mSettingObserver = new SettingsObserver(this.mHandler);
        this.mContentResolver = this.mContext.getContentResolver();
        registerBroadCast();
        registerObserver();
    }

    private void registerBroadCast() {
        this.mIntentFilter = new IntentFilter();
        this.mIntentFilter.addAction("android.intent.action.TIME_SET");
        this.mIntentFilter.addAction("android.intent.action.DATE_CHANGED");
        this.mContext.registerReceiver(this.mBroadcastReceiver, this.mIntentFilter, null, this.mHandler, 2);
        this.mMonth = getCurrentMonth();
    }

    private void registerObserver() {
        this.mContentResolver.registerContentObserver(Settings.System.getUriFor("screen_brightness_mode"), true, this.mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Global.getUriFor("easy_share_exchange_state"), true, this.mSettingObserver, -1);
        this.mContentResolver.registerContentObserver(Settings.Secure.getUriFor("user_setup_complete"), true, this.mSettingObserver, -1);
        this.mAutomode = Settings.System.getIntForUser(this.mContentResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
        this.mEasyShareState = Settings.Global.getInt(this.mContentResolver, "easy_share_exchange_state", 0);
    }

    private final class CloseAutoModeReceiver extends BroadcastReceiver {
        private CloseAutoModeReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            String action = intent.getAction();
            if ("android.intent.action.TIME_SET".equals(action)) {
                CloseAutoModeListener.this.handleTimeChanged();
            } else if ("android.intent.action.DATE_CHANGED".equals(action)) {
                CloseAutoModeListener.this.handleDateChanged();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTimeChanged() {
        if (0 != Settings.System.getLongForUser(this.mContentResolver, "start_phone_time_sdc", 0L, ActivityManager.getCurrentUser())) {
            Settings.System.putLongForUser(this.mContentResolver, "start_phone_time_sdc", System.currentTimeMillis(), ActivityManager.getCurrentUser());
        }
        this.mMonth = getCurrentMonth();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDateChanged() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        int month = calendar.get(2) + 1;
        if (Math.abs(this.mMonth - month) == 1) {
            String closereason = Settings.System.getStringForUser(this.mContentResolver, "close_auto_reason", ActivityManager.getCurrentUser());
            if ("mannual".equals(closereason) || "easyshare".equals(closereason)) {
                new SceneRecordInfo();
                SceneRecordInfo.ScreenBrightnessInfo info = getNitAndLcm();
                int tiggerreason = "mannual".equals(closereason) ? 59 : 58;
                SceneRecordInfo record = getSceneRecordInfo(tiggerreason, info);
                record.time.tigger = (System.currentTimeMillis() / 1000) - 1800;
                BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(record);
            }
        }
        this.mMonth = month;
    }

    private int getCurrentMonth() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        return calendar.get(2) + 1;
    }

    private final class SettingsObserver extends ContentObserver {
        public SettingsObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            if (Settings.System.getUriFor("screen_brightness_mode").equals(uri)) {
                CloseAutoModeListener.this.handleScreenBrightnessModeChange();
            } else if (Settings.Global.getUriFor("easy_share_exchange_state").equals(uri)) {
                CloseAutoModeListener.this.handleEasyShareChanged();
            } else if (Settings.Secure.getUriFor("user_setup_complete").equals(uri)) {
                CloseAutoModeListener.this.handleUserSetupChanged();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenBrightnessModeChange() {
        try {
            int mode = Settings.System.getIntForUser(this.mContentResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
            String offBy = Settings.System.getStringForUser(this.mContentResolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
            int state = Settings.Global.getInt(this.mContentResolver, "easy_share_exchange_state", 0);
            String reason = Settings.System.getStringForUser(this.mContentResolver, "close_auto_reason", ActivityManager.getCurrentUser());
            if (reason != null && BrightnessInfo.isStatusBarOrSetting(offBy)) {
                Settings.System.putStringForUser(this.mContentResolver, "close_auto_reason", "reset", ActivityManager.getCurrentUser());
            }
            handleEasyShareChangeMode(offBy, mode, state);
            handleMannualCloseMode(offBy, mode, state);
            this.mAutomode = mode;
        } catch (Exception e) {
            SElog.e(TAG, "handleScreenBrightnessModeChange exception: " + e);
        }
    }

    private void handleEasyShareChangeMode(String offBy, int mode, int state) {
        if ("com.android.settings".equals(offBy) && state == 4) {
            if (this.mAutomode == 0 && mode == 1) {
                Settings.System.putStringForUser(this.mContentResolver, "close_auto_reason", "reset", ActivityManager.getCurrentUser());
                this.mEasyShareChangeAutoMode = true;
                handleSceneChange(this.mContext, 54, getNitAndLcm());
            } else if (this.mAutomode == 1 && mode == 0) {
                Settings.System.putStringForUser(this.mContentResolver, "close_auto_reason", "easyshare", ActivityManager.getCurrentUser());
                this.mEasyShareChangeAutoMode = true;
                handleSceneChange(this.mContext, 55, getNitAndLcm());
            }
        }
    }

    private void handleMannualCloseMode(String offBy, int mode, int state) {
        String reason = Settings.System.getStringForUser(this.mContentResolver, "close_auto_reason", ActivityManager.getCurrentUser());
        if (reason == null && BrightnessInfo.isStatusBarOrSetting(offBy) && state == 0) {
            if (this.mAutomode == 1 && mode == 0) {
                long time = Settings.System.getLongForUser(this.mContentResolver, "start_phone_time_sdc", 0L, ActivityManager.getCurrentUser());
                if (time != 0) {
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    long internal = time > 0 ? jCurrentTimeMillis - time : jCurrentTimeMillis + time;
                    if (internal > 0 && internal < 86400000) {
                        Settings.System.putStringForUser(this.mContentResolver, "close_auto_reason", "mannual", ActivityManager.getCurrentUser());
                        handleSceneChange(this.mContext, 57, getNitAndLcm());
                        return;
                    }
                    return;
                }
                return;
            }
            if (this.mAutomode == 0 && mode == 1) {
                Settings.System.putStringForUser(this.mContentResolver, "close_auto_reason", "reset", ActivityManager.getCurrentUser());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleEasyShareChanged() {
        try {
            int state = Settings.Global.getInt(this.mContentResolver, "easy_share_exchange_state", 0);
            if (state == 5 && this.mEasyShareState == 4) {
                if (!this.mEasyShareChangeAutoMode) {
                    handleSceneChange(this.mContext, 56, getNitAndLcm());
                }
                this.mEasyShareChangeAutoMode = false;
            }
            this.mEasyShareState = state;
        } catch (Exception e) {
            SElog.e(TAG, "handleEasyShareChanged exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleUserSetupChanged() {
        try {
            int state = Settings.Secure.getIntForUser(this.mContentResolver, "user_setup_complete", 0, ActivityManager.getCurrentUser());
            if (state == 1) {
                if ("com.vivo.setupwizard".equals(CommonInfo.getLastPkg()) || "com.vivo.setupwizard".equals(CommonInfo.getCurrentPkg())) {
                    Settings.System.putLongForUser(this.mContentResolver, "start_phone_time_sdc", 0 - System.currentTimeMillis(), ActivityManager.getCurrentUser());
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleUserSetupChanged exception: " + e);
        }
    }
}
