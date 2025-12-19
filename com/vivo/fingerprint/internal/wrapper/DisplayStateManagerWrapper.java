package com.vivo.fingerprint.internal.wrapper;

import android.content.Context;
import android.hardware.display.VivoDisplayStateManager;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public final class DisplayStateManagerWrapper {
    private static final String TAG = "F/DisplayStateManager";
    private Context mContext;
    private VivoDisplayStateManager mDisplayStateManager;
    private int mModuleId = -1;

    public DisplayStateManagerWrapper(Context context) {
        this.mContext = context;
        checkVivoDisplayStateManager();
    }

    private VivoDisplayStateManager checkVivoDisplayStateManager() {
        if (this.mDisplayStateManager == null) {
            this.mDisplayStateManager = (VivoDisplayStateManager) this.mContext.getSystemService("vivo_display_state");
        }
        return this.mDisplayStateManager;
    }

    public boolean registerModule(String name) {
        VivoDisplayStateManager dsm = checkVivoDisplayStateManager();
        if (this.mModuleId != -1 || dsm == null) {
            debug("registerModule failed!!!");
            return false;
        }
        this.mModuleId = dsm.registerModule(0, name);
        return true;
    }

    public void notifyContentState(boolean visible) {
        VivoDisplayStateManager dsm = checkVivoDisplayStateManager();
        if (dsm == null) {
            debug("notifyContentState without manager.");
        } else {
            dsm.notifyContentState(0, this.mModuleId, visible);
        }
    }

    public void requestDisplayState(int state, int brightness) {
        VivoDisplayStateManager dsm = checkVivoDisplayStateManager();
        if (dsm == null) {
            debug("requestDisplayState without manager.");
        } else {
            dsm.requestDisplayState(0, this.mModuleId, state, brightness);
        }
    }

    public void requestOverlayState(boolean visible) {
        VivoDisplayStateManager dsm = checkVivoDisplayStateManager();
        if (dsm == null) {
            debug("requestOverlayState without manager");
        } else {
            dsm.requestOverlayState(0, this.mModuleId, visible);
        }
    }

    private static void debug(String msg) {
        VLog.d(TAG, msg);
    }

    private static void debug(String msg, Throwable tr) {
        VLog.d(TAG, msg, tr);
    }
}
