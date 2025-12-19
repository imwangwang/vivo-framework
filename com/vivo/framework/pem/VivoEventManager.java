package com.vivo.framework.pem;

import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import vivo.app.pem.AbsVivoEventManager;
import vivo.app.pem.IVivoEventCallback;
import vivo.app.pem.IVivoEventService;

/* loaded from: classes.dex */
public class VivoEventManager extends AbsVivoEventManager {
    private static final String TAG = "VivoEventManager";
    private final Context mContext;
    private static IVivoEventService sService = null;
    private static VivoEventManager sInstance = null;

    private VivoEventManager(Context context) {
        sService = getService();
        this.mContext = context;
    }

    public static VivoEventManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new VivoEventManager(context);
        }
        return sInstance;
    }

    private static IVivoEventService getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_event_service");
        if (b == null) {
            return null;
        }
        sService = IVivoEventService.Stub.asInterface(b);
        return sService;
    }

    public void registerEventsListener(String tag, String[] events, IVivoEventCallback callback) {
        try {
            sService.registerEventsListener(tag, events, callback);
        } catch (RemoteException e) {
            VLog.e(TAG, "registerEventsListener :", e);
        }
    }

    public void unregisterEventsListener(IVivoEventCallback callback) {
        try {
            sService.unregisterEventsListener(callback);
        } catch (RemoteException e) {
            VLog.e(TAG, "unregisterEventsListener :", e);
        }
    }

    public void getAllStats() {
        try {
            sService.getAllStats();
        } catch (RemoteException e) {
            VLog.e(TAG, "getAllStats :", e);
        }
    }

    public String getStats(String event) {
        try {
            return sService.getStats(event);
        } catch (RemoteException e) {
            VLog.e(TAG, "getAllStats :", e);
            return null;
        }
    }

    public void noteEvent(String event, String content) {
        getService();
        try {
            if (sService == null) {
                return;
            }
            sService.noteEvent(event, content);
        } catch (RemoteException e) {
            VLog.e(TAG, "noteEvent :", e);
        }
    }

    public void updateConfig(String module, Bundle bundle) {
        getService();
        try {
            if (sService == null) {
                return;
            }
            sService.updateConfig(module, bundle);
        } catch (RemoteException e) {
            VLog.e(TAG, "updateConfig :", e);
        }
    }
}
