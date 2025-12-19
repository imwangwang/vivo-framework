package com.vivo.clipboard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class VivoClipboardDebugConfig {
    public static boolean DEBUG = false;
    public static boolean DEBUG_CLIPBOARD = false;
    public static boolean DEBUG_DB = false;
    public static boolean DEBUG_GRID_CLIPBOARD = false;
    public static boolean DEBUG_MULTI_DEVICE = false;
    public static boolean DEBUG_PRIVACY_PROTECTION = false;
    private static final String TAG = "VivoClipboardDebugConfig";
    private static BbkLogChangedReceiver mBbkLogChangedReceiver;

    static {
        DEBUG_CLIPBOARD = DEBUG;
        DEBUG_DB = DEBUG;
        DEBUG_MULTI_DEVICE = DEBUG;
        DEBUG_GRID_CLIPBOARD = DEBUG;
        DEBUG_PRIVACY_PROTECTION = DEBUG;
        mBbkLogChangedReceiver = new BbkLogChangedReceiver();
    }

    public static void updateDebugConfig(boolean force) {
        boolean isEng = Build.TYPE.equals("branddebug") || Build.TYPE.equals("eng");
        boolean status = isEng || force;
        VLog.d(TAG, "update Debug Config status:" + status);
        DEBUG = status;
        DEBUG_CLIPBOARD = status;
        DEBUG_DB = status;
        DEBUG_MULTI_DEVICE = status;
        DEBUG_GRID_CLIPBOARD = status;
        DEBUG_PRIVACY_PROTECTION = status;
        VivoSupClipConstans.DEBUG = status;
    }

    public static void registerBbkLogReceiver(Context context) {
        IntentFilter bbklogFilter = new IntentFilter();
        bbklogFilter.addAction("android.vivo.bbklog.action.CHANGED");
        VLog.d(TAG, "register Bbklog receiver context:" + context);
        context.registerReceiver(mBbkLogChangedReceiver, bbklogFilter, 2);
    }

    public static void unregisterBbkLogReceiver(Context context) {
        VLog.d(TAG, "unregister Bbklog receiver context:" + context);
        context.unregisterReceiver(mBbkLogChangedReceiver);
    }

    private static class BbkLogChangedReceiver extends BroadcastReceiver {
        private BbkLogChangedReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            boolean status = "on".equals(intent.getStringExtra("adblog_status"));
            VLog.d(VivoClipboardDebugConfig.TAG, "on Receive Debug Config status:" + status);
            VivoClipboardDebugConfig.updateDebugConfig(status);
        }
    }
}
