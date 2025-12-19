package com.vivo.common.doubleinstance;

import android.app.ActivityManager;
import android.content.ContentValues;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.os.SystemProperties;
import java.util.List;
import vivo.app.epm.ExceptionPolicyManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public final class DoubleInstanceExceptionLogger {
    private static final int EVENT_ID = 10049;
    private static final String LEVEL_CRITICAL = "2";
    private static final String LEVEL_NORMAL = "1";
    private static final int MSG_DELETE_USER_BY_APPLICATION = 100;
    private static final int MSG_DELETE_USER_INVALID = 2;
    public static final int REASON_USER_DELETED = 1;
    private static final String SEPARATOR = "_";
    private static final int SUBTYPE_DELETE_USER_INVALID = 4;
    private static final String TAG = "DoubleInstanceExceptionLogger";
    private static final long recordDelayTime = 20000;
    private Handler mHandler;
    private HandlerThread mHandlerThread = new HandlerThread("DoubleInstanceLogger");
    private static final boolean isOverseaDevice = SystemProperties.get("ro.vivo.product.overseas", "no").equals("yes");
    private static volatile DoubleInstanceExceptionLogger DoubleInstanceERT = null;

    public static DoubleInstanceExceptionLogger getInstance() {
        if (DoubleInstanceERT == null) {
            synchronized (DoubleInstanceExceptionLogger.class) {
                if (DoubleInstanceERT == null) {
                    DoubleInstanceERT = new DoubleInstanceExceptionLogger();
                }
            }
        }
        return DoubleInstanceERT;
    }

    private DoubleInstanceExceptionLogger() {
        this.mHandlerThread.start();
        initHandler();
    }

    private void initHandler() {
        this.mHandler = new Handler(this.mHandlerThread.getLooper()) { // from class: com.vivo.common.doubleinstance.DoubleInstanceExceptionLogger.1
            @Override // android.os.Handler
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                int subtype = 0;
                String level = "1";
                String data = null;
                switch (msg.what) {
                    case 2:
                        subtype = 4;
                        level = "2";
                        data = (String) msg.obj;
                        break;
                    case 100:
                        subtype = 4;
                        level = "2";
                        data = DoubleInstanceExceptionLogger.this.getPackageNameFromPid(msg.arg2);
                        break;
                }
                DoubleInstanceExceptionLogger.this.logExceptionToEPM(subtype, msg.arg1, data, level);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getPackageNameFromPid(int pid) {
        List<ActivityManager.RunningAppProcessInfo> runningApps = null;
        try {
            runningApps = ActivityManager.getService().getRunningAppProcesses();
        } catch (RemoteException e) {
        }
        if (runningApps == null || runningApps.size() == 0) {
            return null;
        }
        for (ActivityManager.RunningAppProcessInfo app : runningApps) {
            if (app.pid == pid) {
                return app.processName;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logExceptionToEPM(int subType, int reason, String data, String level) {
        if ("com.vivo.doubleinstance:ui".equals(data)) {
            VSlog.d(TAG, "Clone User deleted by RESET");
            return;
        }
        ContentValues cv = new ContentValues();
        cv.put("subtype", "10049_" + subType);
        if (reason != 0) {
            cv.put("reason", "10049_" + subType + SEPARATOR + reason);
        }
        if (data != null) {
            cv.put("data1", data);
        }
        cv.put("level", level);
        cv.put("trouble", "1");
        ExceptionPolicyManager.getInstance().recordEvent(EVENT_ID, System.currentTimeMillis(), cv);
    }

    public void logCloneUserCleanupPartialUser() {
        if (isOverseaDevice) {
            return;
        }
        VSlog.e(TAG, "Clone User deleted invalid, delete by: cleanupPartialUsers");
        sendMessageDelayed(2, 1, "cleanupPartialUsers", -1, recordDelayTime);
    }

    public void logCloneUserDeletedInvalid(int uid, int pid) {
        if (isOverseaDevice) {
            return;
        }
        if (uid == 2000 || uid == 0) {
            VSlog.e(TAG, "Clone User deleted by shell");
            sendMessage(2, 1, "shell");
        } else {
            sendMessage(100, 1, pid);
        }
    }

    private void sendMessage(int msgType, int reason, String data) {
        sendMessageDelayed(msgType, reason, data, -1, 0L);
    }

    private void sendMessage(int msgType, int reason, int pid) {
        sendMessageDelayed(msgType, reason, null, pid, 0L);
    }

    private void sendMessageDelayed(int msgType, int reason, String data, int pid, long delay) {
        Message msg = this.mHandler.obtainMessage();
        msg.what = msgType;
        msg.arg1 = reason;
        if (pid != -1) {
            msg.arg2 = pid;
        }
        if (data != null) {
            msg.obj = data;
        }
        this.mHandler.sendMessageDelayed(msg, delay);
    }
}
