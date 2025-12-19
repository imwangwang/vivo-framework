package com.vivo.fingerprint.internal.util;

import android.os.RemoteException;
import android.view.IWindowManager;
import android.view.WindowManagerGlobal;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class SnapshotController {
    public static final int FLAG_UNLOCK_REMOVE_BLACK_WINDOW = 1;
    private static final int MODULE_SNAPSHOT_FINGERPRINT = 2;
    private static final String TAG = "F/SnapshotController";
    public static final int USE_GOOGLE = 2;
    public static final int USE_SNAPSHOT = 3;
    public static final int USE_VISIBLE = 1;
    private IWindowManager mIWindowManager = WindowManagerGlobal.getWindowManagerService();

    public void create() {
        try {
            this.mIWindowManager.createSnapshotWindow(2);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "createSnapshotWindow failed", e);
        }
    }

    public void setVisibility(boolean show) {
        try {
            this.mIWindowManager.setSnapshotVisibility(2, show);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "setSnapshotVisibility failed!", e);
        }
    }

    public int useSnapshotState() {
        try {
            return this.mIWindowManager.useSnapshotState(2);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "useSnapshotState failed!", e);
            return 0;
        }
    }

    public void setUnlockWay(boolean googleUnlock) {
        try {
            this.mIWindowManager.setUnlockWay(googleUnlock, 2);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "setUnlockWay failed!", e);
        }
    }

    public void setUnlockFlags(int flag) {
        try {
            this.mIWindowManager.setUnlockFlags(2, flag);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "setUnlockFlags failed!", e);
        }
    }

    public void hideNightClock(boolean hide) {
        try {
            this.mIWindowManager.hideNightClock(2, hide);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "hideNightClock failed!", e);
        }
    }

    public void setDialogInKeyguard(boolean inKeyguard) {
        try {
            this.mIWindowManager.setDialogInKeyguard(inKeyguard);
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(TAG, "setDialogInKeyguard failed!", e);
        }
    }
}
