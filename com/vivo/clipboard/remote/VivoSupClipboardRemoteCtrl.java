package com.vivo.clipboard.remote;

import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.widget.IVigourTierConfig;
import com.vivo.clipboard.VivoSupClipConstans;
import com.vivo.clipboard.VivoSupClipboardManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoSupClipboardRemoteCtrl {
    private static final String BUNDLE_KEY_CONNECT_BASE_PERMISSION = "key_connect_base_permission";
    private static final int CLIPBOARD_NO_WAKEUP = 0;
    private static final String CLIPBOARD_REMOTE_ENABLE_TEST = "com_vivo_clipboard_remote_test_enable";
    private static final String CLIPBOARD_REMOTE_SUPPORT = "com_vivo_clipboard_remote";
    private static final String CLIPBOARD_SETTINGS_KEY = "shadow_wakeup_clipboard";
    private static final int CLIPBOARD_WAKEUP = 1;
    private static final String COLUMN_ENABLE = "enable";
    private static final String KEY_CLIPBOARD = "handoff_clipboard";
    private static final String KEY_HANDOFF_APP = "hoffsetting_app";
    private static final String TAG = "VivoSupClipboardRemoteCtrl";
    private static final int VALUE_ON = 1;
    private Context mContext;
    private Handler mHandler;
    private VivoSupClipboardManager mVivoSupClipboardManager;
    private static final String AUTHORITIES = "com.vivo.handoff.settings";
    private static final String QUERY_HANDOFF_SETTING_URI = String.format("content://%s/handoff_setting", AUTHORITIES);

    public VivoSupClipboardRemoteCtrl(Context context, Handler handler) {
        this.mContext = context;
        this.mHandler = handler;
        Settings.Global.putInt(this.mContext.getContentResolver(), CLIPBOARD_REMOTE_SUPPORT, 1);
    }

    public void registerClipboardRemoteObserver(VivoSupClipboardManager manager) {
        this.mVivoSupClipboardManager = manager;
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "register clipboard remote observer context:" + this.mContext + " handler:" + this.mHandler);
        }
        if (this.mContext != null && this.mHandler != null) {
            VivoSupClipboardRemoteObserver supClipboardRemoteObserver = new VivoSupClipboardRemoteObserver(this.mHandler);
            this.mContext.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(CLIPBOARD_SETTINGS_KEY), true, supClipboardRemoteObserver);
        }
    }

    private static boolean isHandOffEnable(Context context) {
        return queryHandOffSettingEnable(context, KEY_HANDOFF_APP);
    }

    public static boolean isClipboardEnable(Context context) {
        if (!IVigourTierConfig.S_FOS) {
            return false;
        }
        boolean clipboardRemoteEnable = queryHandOffSettingEnable(context, KEY_CLIPBOARD) && isHandOffEnable(context);
        boolean clipboardRemoteEnableTest = Settings.Secure.getInt(context.getContentResolver(), CLIPBOARD_REMOTE_ENABLE_TEST, 0) == 1;
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "isClipboardEnable clipboardRemoteEnable:" + clipboardRemoteEnable + " clipboardRemoteEnableTest:" + clipboardRemoteEnableTest);
        }
        return clipboardRemoteEnable;
    }

    private static boolean queryHandOffSettingEnable(Context context, String settingKey) {
        boolean enable = false;
        String uriString = String.format("%s/%s", QUERY_HANDOFF_SETTING_URI, settingKey);
        Uri uri = Uri.parse(uriString);
        try {
            Cursor cursor = context.getApplicationContext().getContentResolver().query(uri, null, null, null, null);
            if (cursor != null) {
                try {
                    if (cursor.moveToNext()) {
                        boolean z = false;
                        boolean connectBaseHasPermission = cursor.getExtras().getBoolean(BUNDLE_KEY_CONNECT_BASE_PERMISSION, false);
                        if ((cursor.getInt(cursor.getColumnIndex(COLUMN_ENABLE)) == 1) && connectBaseHasPermission) {
                            z = true;
                        }
                        enable = z;
                    }
                } finally {
                }
            }
            if (cursor != null) {
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return enable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void wakeupClipboardRemote() {
        int wakeup = Settings.Secure.getInt(this.mContext.getContentResolver(), CLIPBOARD_SETTINGS_KEY, 0);
        boolean clipboardRemoteEnable = isClipboardEnable(this.mContext);
        if (VivoSupClipConstans.DEBUG) {
            VLog.d(TAG, "wakeupClipboardRemote wakeup:" + wakeup + " manager:" + this.mVivoSupClipboardManager);
        }
        if (this.mVivoSupClipboardManager != null && clipboardRemoteEnable) {
            this.mVivoSupClipboardManager.wakeupClipboardRemote(0);
        }
    }

    private class VivoSupClipboardRemoteObserver extends ContentObserver {
        public VivoSupClipboardRemoteObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            if (VivoSupClipConstans.DEBUG) {
                VLog.d(VivoSupClipboardRemoteCtrl.TAG, "Clipboard Remote Observer  onChange selfChange:" + selfChange);
            }
            VivoSupClipboardRemoteCtrl.this.wakeupClipboardRemote();
        }
    }
}
