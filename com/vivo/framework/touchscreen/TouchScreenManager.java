package com.vivo.framework.touchscreen;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.touchscreen.AbsTouchScreenManager;
import vivo.app.touchscreen.ITouchScreen;

/* loaded from: classes.dex */
public class TouchScreenManager extends AbsTouchScreenManager {
    private static final String TAG = "TouchScreenManager";
    private static ITouchScreen sService = null;
    private static TouchScreenManager sInstance = null;

    public static TouchScreenManager getInstance() {
        if (sInstance == null) {
            sInstance = new TouchScreenManager();
        }
        return sInstance;
    }

    private static ITouchScreen getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("bbk_touch_screen_service");
        if (b == null) {
            return null;
        }
        sService = ITouchScreen.Stub.asInterface(b);
        return sService;
    }

    public void TouchscreenLcdBacklightStateSet(boolean isScreenOn) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.TouchscreenLcdBacklightStateSet(isScreenOn);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchscreenLcdBacklightStateSet exception", e);
        }
    }

    public void touchscreenForceNormalModeEnable(int displayId, boolean enable) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.TouchscreenForceNormalEnable(displayId, enable ? 1 : 0);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchscreenForceNormalModeEnable exception", e);
        }
    }

    public void TouchscreenLcdBacklightStateSet(String uniqueId, int state, int brightness) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.TouchscreenLcdBacklightStateSetEx(uniqueId, state, brightness);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchscreenLcdBacklightStateSet exception", e);
        }
    }

    public int TouchscreenSetFingerGestureSwitch(int state) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.TouchscreenSetFingerGestureSwitch(state);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchscreenSetFingerGestureSwitch exception", e);
            return 0;
        }
    }

    public void touchScreenSetFingerprint(boolean isSupport, int fingerUnlock) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.touchScreenSetFingerprint(isSupport, fingerUnlock);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenSetFingerprint exception", e);
        }
    }

    public void touchScreenEnterLeatherCoverMode(String PackageName, int enterMode) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.touchScreenEnterLeatherCoverMode(PackageName, enterMode);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenEnterLeatherCoverMode exception", e);
        }
    }

    public int touchScreenSupportHighRateMode() {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.e(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.touchScreenSupportHighRateMode();
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenSupportHighRateMode exception", e);
            return 0;
        }
    }

    public void touchScreenEnterHighRate(int enterHighRate) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.e(TAG, "service is NULL");
            return;
        }
        try {
            service.touchScreenEnterHighRate(enterHighRate);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenEnterHighRate exception", e);
        }
    }

    public String touchScreenGetHigtRateList() {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.e(TAG, "service is NULL");
            return "";
        }
        try {
            return service.touchScreenGetHigtRateList();
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenGetHigtRateList exception", e);
            return "";
        }
    }

    public void touchscreenAccStateSet(int isLandscape) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.TouchscreenAccStateSet(isLandscape);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchscreenAccStateSet exception", e);
        }
    }

    public int touchScreenCallingSwitch(int on) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.TouchScreenCallingSwitch(on);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchScreenCallingSwitch exception", e);
            return 0;
        }
    }

    public int touchScreenGlovesModeSwitch(int on) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.TouchScreenGlovesModeSwitch(on);
        } catch (RemoteException e) {
            VLog.e(TAG, "TouchScreenGlovesModeSwitch exception", e);
            return 0;
        }
    }

    public int touchScreenEdgeRejectZoneSet(int index, int flag, int[] coordinate, boolean enable) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.touchScreenEdgeRejectZoneSet(index, flag, coordinate, enable);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenEdgeRejectZoneSet exception", e);
            return 0;
        }
    }

    public int touchScreenClockZoneSet(int[] coordinate) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.touchScreenClockZoneSet(coordinate);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenClockZoneSet exception", e);
            return 0;
        }
    }

    public int touchScreenEdgeRejectionSceneGet() {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.touchScreenEdgeRejectionSceneGet();
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenEdgeRejectionSceneGet exception", e);
            return 0;
        }
    }

    public int touchScreenEdgeRejectionLyingGet() {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return 0;
        }
        try {
            return service.touchScreenEdgeRejectionLyingGet();
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenEdgeRejectionLyingGet exception", e);
            return 0;
        }
    }

    public void touchScreenPhoneStateSet(String state) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return;
        }
        try {
            service.touchScreenPhoneStateSet(state);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenClockZoneSet exception", e);
        }
    }

    public String touchServiceInformationGet(String cmd) {
        ITouchScreen service = getService();
        if (service == null) {
            VLog.d(TAG, "service is NULL");
            return null;
        }
        try {
            return service.touchServiceInformationGet(cmd);
        } catch (RemoteException e) {
            VLog.e(TAG, "touchScreenClockZoneSet exception", e);
            return null;
        }
    }

    private TouchScreenManager() {
        sService = getService();
    }
}
