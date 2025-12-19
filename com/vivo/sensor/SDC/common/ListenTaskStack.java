package com.vivo.sensor.SDC.common;

import android.app.ActivityTaskManager;
import android.app.IActivityTaskManager;
import android.app.TaskStackListener;
import android.content.Context;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.SDC.brightness.scene.MultiMode;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class ListenTaskStack {
    private static final String TAG = "ListenTaskStack";
    private static ListenTaskStack sInstance = null;
    private Context mContext;
    private TaskStackListenerImpl mTaskStackListener = new TaskStackListenerImpl();

    public static ListenTaskStack getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ListenTaskStack.class) {
                if (sInstance == null) {
                    sInstance = new ListenTaskStack(context);
                }
            }
        }
        return sInstance;
    }

    private ListenTaskStack(Context context) {
        this.mContext = context;
    }

    public void registerTaskStackListener() {
        try {
            IActivityTaskManager atm = ActivityTaskManager.getService();
            atm.registerTaskStackListener(this.mTaskStackListener);
        } catch (Exception e) {
            SElog.e(TAG, "Failed to register TaskStackListener: " + e);
        }
    }

    private class TaskStackListenerImpl extends TaskStackListener {
        private TaskStackListenerImpl() {
        }

        public void onActivityPinned(String packageName, int userId, int taskId, int stackId) {
            if (BrightnessInfo.getPipMode() == 1) {
                return;
            }
            BrightnessInfo.setPipMode(1);
            MultiMode.getInstance(ListenTaskStack.this.mContext).notifyModeChanged(41);
        }

        public void onActivityUnpinned() {
            if (BrightnessInfo.getPipMode() == 0) {
                return;
            }
            BrightnessInfo.setPipMode(0);
            MultiMode.getInstance(ListenTaskStack.this.mContext).notifyModeChanged(42);
        }
    }
}
