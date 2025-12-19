package com.vivo.fingerprint.ui;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.view.Display;
import com.vivo.fingerprint.FingerprintConfig;
import com.vivo.fingerprint.Slog;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.IdentityHashMap;

/* loaded from: classes.dex */
public class DisplayStateFetcher {
    private float mBlockedBrightness;
    private Context mContext;
    private DisplayManager mDisplayManager;
    private Handler mHandler;
    private float mSdrBrightnessState;
    private static String TAG = "DisplayStateFetcher";
    private static int AUTO_RESTORE_DELAY_MILLISECONDS = DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS;
    private final Object mTempBrightnessLock = new Object();
    private IdentityHashMap<Long, IDisplayController> mControllers = new IdentityHashMap<>();
    private IdentityHashMap<String, IDisplayController> mControllersFromUniqueId = new IdentityHashMap<>();
    private IdentityHashMap<Long, Runnable> mAutoRestoreTask = new IdentityHashMap<>();
    private volatile boolean mShouldBlockBrightness = false;

    public interface IDisplayController {
        float getBrightness();

        int getState();

        boolean setBrightness(float f, float f2);
    }

    public DisplayStateFetcher(Context context, Handler handler) {
        this.mContext = context;
        this.mHandler = handler;
    }

    public void registerDisplayController(long displayId, IDisplayController controller) {
        Slog.info(TAG, "registerDisplayController displayId:" + displayId + " controller:" + controller);
        this.mControllers.put(Long.valueOf(displayId), controller);
    }

    public void registerDisplayController(String uniqueId, IDisplayController controller) {
        Slog.info(TAG, "registerDisplayController uniqueId:" + uniqueId + " controller:" + controller);
        this.mControllersFromUniqueId.put(uniqueId, controller);
    }

    private IDisplayController getDisplayControllerFromUniqueId(long displayId) {
        int curDisplayId = -1;
        String uniqueId = "";
        if (this.mDisplayManager == null) {
            this.mDisplayManager = (DisplayManager) this.mContext.getSystemService("display");
        }
        if (this.mDisplayManager != null) {
            Display[] displays = this.mDisplayManager.getDisplays();
            int length = displays.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    break;
                }
                Display display = displays[i];
                if (display != null) {
                    curDisplayId = display.getDisplayId();
                }
                if (curDisplayId != displayId) {
                    i++;
                } else {
                    uniqueId = display.getUniqueId();
                    break;
                }
            }
        }
        return this.mControllersFromUniqueId.get(uniqueId);
    }

    public IDisplayController getDisplayController(long displayId) {
        if (FingerprintConfig.isFoldableDevice()) {
            return getDisplayControllerFromUniqueId(displayId);
        }
        return this.mControllers.get(Long.valueOf(displayId));
    }

    public boolean setTempBrightness(long displayId, float brightnessState) {
        if (Float.isNaN(brightnessState)) {
            Slog.warning(TAG, "attempt to set %s isNaN brightness");
            return false;
        }
        IDisplayController controller = getDisplayController(displayId);
        if (controller == null) {
            return false;
        }
        Slog.info(TAG, "set temp brightnessState " + brightnessState + " at display " + displayId);
        synchronized (this.mTempBrightnessLock) {
            this.mShouldBlockBrightness = true;
            scheduleAutoRestore(displayId);
        }
        controller.setBrightness(brightnessState, this.mSdrBrightnessState);
        return true;
    }

    private void scheduleAutoRestore(final long displayId) {
        Runnable task = this.mAutoRestoreTask.get(Long.valueOf(displayId));
        if (task != null) {
            this.mHandler.removeCallbacks(task);
            this.mAutoRestoreTask.remove(Long.valueOf(displayId));
        }
        Runnable task2 = new Runnable() { // from class: com.vivo.fingerprint.ui.DisplayStateFetcher.1
            @Override // java.lang.Runnable
            public void run() {
                synchronized (DisplayStateFetcher.this) {
                    DisplayStateFetcher.this.restoreBrightness(displayId);
                }
            }
        };
        this.mAutoRestoreTask.put(Long.valueOf(displayId), task2);
        this.mHandler.postDelayed(task2, AUTO_RESTORE_DELAY_MILLISECONDS);
    }

    public void restoreBrightness(long displayId) {
        IDisplayController controller;
        boolean needRestore = false;
        float brightnessState = 0.0f;
        float sdrBrightnessState = 0.0f;
        synchronized (this.mTempBrightnessLock) {
            Runnable autoRestoreTask = this.mAutoRestoreTask.get(Long.valueOf(displayId));
            if (autoRestoreTask != null) {
                this.mAutoRestoreTask.remove(Long.valueOf(displayId));
                this.mHandler.removeCallbacks(autoRestoreTask);
            }
            if (this.mShouldBlockBrightness) {
                needRestore = true;
                brightnessState = this.mBlockedBrightness;
                sdrBrightnessState = this.mSdrBrightnessState;
                Slog.info(TAG, "restore brightness " + brightnessState + " at display " + displayId);
                this.mShouldBlockBrightness = false;
            }
        }
        if (needRestore && (controller = getDisplayController(displayId)) != null && brightnessState > 0.0f) {
            controller.setBrightness(brightnessState, sdrBrightnessState);
        }
    }

    public boolean shouldBlockBrightness(long displayId, float brightnessState, float sdrBrightnessState) {
        synchronized (this.mTempBrightnessLock) {
            this.mBlockedBrightness = brightnessState;
            this.mSdrBrightnessState = sdrBrightnessState;
            if (!this.mShouldBlockBrightness) {
                return false;
            }
            IDisplayController controller = this.mControllers.get(Long.valueOf(displayId));
            if (controller != null) {
                int state = controller.getState();
                if (!Display.isActiveState(state)) {
                    Slog.warning(TAG, "brightness will not block when display power off");
                    return false;
                }
                float lastBrightnessState = controller.getBrightness();
                if (lastBrightnessState > 0.0f && brightnessState > 0.0f) {
                    Slog.info(TAG, "block brightness!!!");
                    return true;
                }
                Slog.warning(TAG, "brightness will not block when brightness off");
            } else {
                Slog.warning(TAG, "no controller");
            }
            return false;
        }
    }

    public void unlockFastSetBrightness(int displayId, float brightnessState) {
        IDisplayController controller = getDisplayController(displayId);
        if (controller != null) {
            Slog.info(TAG, "unlockFastSetBrightness " + brightnessState + " at display " + displayId + " sdrBrightnessState " + this.mSdrBrightnessState);
            controller.setBrightness(brightnessState, brightnessState);
        }
    }
}
