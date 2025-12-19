package com.vivo.vdragdrop.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.util.Log;
import com.vivo.vdragdrop.util.ReflectUtils;

/* loaded from: classes.dex */
public class Logger {
    private static final String KEY_SYSTEM_LOG_CTRL = "persist.sys.log.ctrl";
    private static final String TAG = "DragDropSdk-";
    private static final String TOGGLE_ON = "yes";
    private static final String TOGGLE_OFF = "no";
    public static boolean IS_SYSTEM_LOG_ON = TOGGLE_ON.equals(ReflectUtils.SystemProperties.get("persist.sys.log.ctrl", TOGGLE_OFF));
    private static final BroadcastReceiver sBroadcastReceiver = new BroadcastReceiver() { // from class: com.vivo.vdragdrop.util.Logger.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Removed duplicated region for block: B:14:0x003e  */
        @Override // android.content.BroadcastReceiver
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void onReceive(android.content.Context r6, android.content.Intent r7) {
            /*
                r5 = this;
                if (r7 == 0) goto La3
                java.lang.String r0 = r7.getAction()
                java.lang.StringBuilder r1 = new java.lang.StringBuilder
                r1.<init>()
                java.lang.String r2 = "[onReceive] action is "
                java.lang.StringBuilder r1 = r1.append(r2)
                java.lang.StringBuilder r1 = r1.append(r0)
                java.lang.String r1 = r1.toString()
                java.lang.String r2 = "DragDropSdk-"
                com.vivo.vdragdrop.util.Logger.w(r2, r1)
                if (r0 == 0) goto L8b
                int r1 = r0.hashCode()
                r3 = 1
                r4 = 0
                switch(r1) {
                    case -937104416: goto L34;
                    case 820825422: goto L2a;
                    default: goto L29;
                }
            L29:
                goto L3e
            L2a:
                java.lang.String r1 = "android.vivo.bbklog.action.CHANGED"
                boolean r1 = r0.equals(r1)
                if (r1 == 0) goto L29
                r1 = r4
                goto L3f
            L34:
                java.lang.String r1 = "com.mediatek.mtklogger.intent.action.LOG_STATE_CHANGED"
                boolean r1 = r0.equals(r1)
                if (r1 == 0) goto L29
                r1 = r3
                goto L3f
            L3e:
                r1 = -1
            L3f:
                switch(r1) {
                    case 0: goto L66;
                    case 1: goto L43;
                    default: goto L42;
                }
            L42:
                goto L8b
            L43:
                java.lang.String r1 = "log_new_state"
                int r1 = r7.getIntExtra(r1, r4)
                if (r1 <= 0) goto L4c
                goto L4d
            L4c:
                r3 = r4
            L4d:
                com.vivo.vdragdrop.util.Logger.IS_SYSTEM_LOG_ON = r3
                java.lang.StringBuilder r3 = new java.lang.StringBuilder
                r3.<init>()
                java.lang.String r4 = "[onReceive] log_new_state is "
                java.lang.StringBuilder r3 = r3.append(r4)
                java.lang.StringBuilder r3 = r3.append(r1)
                java.lang.String r3 = r3.toString()
                android.util.Log.d(r2, r3)
                goto L8b
            L66:
                java.lang.String r1 = "adblog_status"
                java.lang.String r1 = r7.getStringExtra(r1)
                java.lang.String r3 = "on"
                boolean r3 = r3.equals(r1)
                com.vivo.vdragdrop.util.Logger.IS_SYSTEM_LOG_ON = r3
                java.lang.StringBuilder r3 = new java.lang.StringBuilder
                r3.<init>()
                java.lang.String r4 = "[onReceive] status is "
                java.lang.StringBuilder r3 = r3.append(r4)
                java.lang.StringBuilder r3 = r3.append(r1)
                java.lang.String r3 = r3.toString()
                android.util.Log.d(r2, r3)
            L8b:
                java.lang.StringBuilder r1 = new java.lang.StringBuilder
                r1.<init>()
                java.lang.String r3 = "[onReceive] log final switch is "
                java.lang.StringBuilder r1 = r1.append(r3)
                boolean r3 = com.vivo.vdragdrop.util.Logger.IS_SYSTEM_LOG_ON
                java.lang.StringBuilder r1 = r1.append(r3)
                java.lang.String r1 = r1.toString()
                android.util.Log.d(r2, r1)
            La3:
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vivo.vdragdrop.util.Logger.AnonymousClass1.onReceive(android.content.Context, android.content.Intent):void");
        }
    };

    private Logger() {
    }

    public static void d(String LocalTag, String LogInfo) {
        if (IS_SYSTEM_LOG_ON) {
            Log.d(TAG + LocalTag, LogInfo);
        }
    }

    public static void d(String LocalTag, String LogInfo, Throwable e) {
        if (IS_SYSTEM_LOG_ON) {
            Log.d(TAG + LocalTag, LogInfo, e);
        }
    }

    public static void i(String LocalTag, String LogInfo) {
        if (IS_SYSTEM_LOG_ON) {
            Log.i(TAG + LocalTag, LogInfo);
        }
    }

    public static void i(String LocalTag, String LogInfo, Throwable ex) {
        if (IS_SYSTEM_LOG_ON) {
            Log.i(TAG + LocalTag, LogInfo, ex);
        }
    }

    public static void w(String LocalTag, String LogInfo) {
        if (IS_SYSTEM_LOG_ON) {
            Log.w(TAG + LocalTag, LogInfo);
        }
    }

    public static void w(String LocalTag, String LogInfo, Throwable ex) {
        if (IS_SYSTEM_LOG_ON) {
            Log.w(TAG + LocalTag, LogInfo, ex);
        }
    }

    public static void e(String LocalTag, String LogInfo) {
        if (IS_SYSTEM_LOG_ON) {
            Log.e(TAG + LocalTag, LogInfo);
        }
    }

    public static void e(String LocalTag, String LogInfo, Throwable e) {
        if (IS_SYSTEM_LOG_ON) {
            Log.e(TAG + LocalTag, LogInfo, e);
        }
    }

    public static void registerLogSwitchReceiver(Context context) {
        try {
            Log.d(TAG, "[registerLogSwitchReceiver] start");
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.vivo.bbklog.action.CHANGED");
            intentFilter.addAction("com.mediatek.mtklogger.intent.action.LOG_STATE_CHANGED");
            context.registerReceiver(sBroadcastReceiver, intentFilter, 2);
        } catch (Exception e) {
            Log.e(TAG, "[registerLogSwitchReceiver] exception is " + e);
        }
    }

    public static void unregisterLogSwitchReceiver(Context context) {
        try {
            Log.d(TAG, "[unregisterLogSwitchReceiver] start");
            context.unregisterReceiver(sBroadcastReceiver);
        } catch (Exception e) {
            Log.e(TAG, "[unregisterLogSwitchReceiver] exception is " + e);
        }
    }
}
