package com.vivo.game;

import android.os.ServiceManager;
import android.view.InputEvent;
import android.view.MotionEvent;
import com.vivo.common.utils.VLog;
import com.vivo.game.IGameManager;

/* loaded from: classes.dex */
public final class GameManager {
    private static final String SERVICE_NAME = "game_manager";
    private static final String TAG = "GameManager";
    private final boolean mIsMEMCGlesWhitelistApp;
    private final boolean mIsMEMCVulkanWhitelistApp;
    private final boolean mIsVSRWhitelistApp;
    private ScreenCaptureDataAvailableListener mListener;
    private final Object mLock;
    private IGameManager mService;

    public interface ScreenCaptureDataAvailableListener {
        void onScreenCaptureDataAvailable(byte[] bArr, byte[] bArr2, int i, int i2);
    }

    private native void nativeInit();

    private native void onInputEventNative(int i);

    private static class Instance {
        private static final GameManager INSTANCE = new GameManager();

        private Instance() {
        }
    }

    public static GameManager getInstance() {
        return Instance.INSTANCE;
    }

    private GameManager() {
        this.mLock = new Object();
        this.mListener = null;
        checkService();
        nativeInit();
        this.mIsVSRWhitelistApp = isVSRWhitelistAppImpl();
        this.mIsMEMCGlesWhitelistApp = isMEMCGlesWhitelistAppImpl();
        this.mIsMEMCVulkanWhitelistApp = isMEMCVulkanWhitelistAppImpl();
    }

    private IGameManager checkService() {
        IGameManager iGameManager;
        synchronized (this.mLock) {
            if (this.mService == null) {
                this.mService = IGameManager.Stub.asInterface(ServiceManager.checkService(SERVICE_NAME));
            }
            iGameManager = this.mService;
        }
        return iGameManager;
    }

    public boolean isVSRWhitelistApp() {
        return this.mIsVSRWhitelistApp;
    }

    public boolean isMEMCGlesWhitelistApp() {
        return this.mIsMEMCGlesWhitelistApp;
    }

    public boolean isMEMCVulkanWhitelistApp() {
        return this.mIsMEMCVulkanWhitelistApp;
    }

    private boolean isVSRWhitelistAppImpl() {
        IGameManager service = checkService();
        if (service != null) {
            try {
                return service.isVSRWhitelistApp();
            } catch (Exception e) {
                VLog.e(TAG, e.getMessage());
                return false;
            }
        }
        return false;
    }

    private boolean isMEMCGlesWhitelistAppImpl() {
        IGameManager service = checkService();
        if (service != null) {
            try {
                return service.isMEMCGlesWhitelistApp();
            } catch (Exception e) {
                VLog.e(TAG, e.getMessage());
                return false;
            }
        }
        return false;
    }

    private boolean isMEMCVulkanWhitelistAppImpl() {
        IGameManager service = checkService();
        if (service != null) {
            try {
                return service.isMEMCVulkanWhitelistApp();
            } catch (Exception e) {
                VLog.e(TAG, e.getMessage());
                return false;
            }
        }
        return false;
    }

    public boolean registerScreenCaptureDataAvailableListener(ScreenCaptureDataAvailableListener listener) {
        synchronized (this.mLock) {
            if (listener != null) {
                if (this.mListener == null) {
                    this.mListener = listener;
                    return true;
                }
            }
            return false;
        }
    }

    public void onInputEvent(InputEvent event) {
        if ((this.mIsMEMCGlesWhitelistApp || this.mIsMEMCVulkanWhitelistApp) && (event instanceof MotionEvent)) {
            onInputEventNative(((MotionEvent) event).getAction());
        }
    }

    private void notifyScreenCaptureDataAvailable(byte[] header, byte[] data, int width, int height) {
        ScreenCaptureDataAvailableListener listener;
        if (header == null || header.length == 0 || data == null || data.length == 0 || width <= 0 || height <= 0) {
            return;
        }
        synchronized (this.mLock) {
            listener = this.mListener;
        }
        if (listener != null) {
            listener.onScreenCaptureDataAvailable(header, data, width, height);
        }
    }
}
