package com.vivo.fingerprint.internal.wrapper;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IVivoProcessObserver;
import android.content.ComponentName;
import android.os.RemoteException;

/* loaded from: classes.dex */
public class VivoProcessObserverWrapper {
    public static final int TYPE_ACTIVITY = 1;
    public static final int TYPE_CREATED = 8;
    public static final int TYPE_DIE = 4;
    public static final int TYPE_SERVICE = 2;
    protected final IActivityManager mActivityManager = ActivityManager.getService();
    private final Observer mObserver = new Observer();

    public void register(int type) {
        try {
            this.mActivityManager.registerVivoProcessObserver(this.mObserver, type);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void register(int type, String[] pkgs) {
        try {
            this.mActivityManager.registerVivoProcessObserverWithPkg(this.mObserver, type, pkgs);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void unregister() {
        try {
            this.mActivityManager.unregisterVivoProcessObserver(this.mObserver);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities, String packageName, String processName, ComponentName cpn) {
    }

    public void onForegroundServicesChanged(int pid, int uid, int serviceTypes, String packageName, String processName) {
    }

    public void onProcessDied(int pid, int uid, String packageName, String processName) {
    }

    public void onProcessCreated(int pid, int uid, String packageName, String processName) {
    }

    private class Observer extends IVivoProcessObserver.Stub {
        private Observer() {
        }

        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities, String packageName, String processName, ComponentName cpn) {
            VivoProcessObserverWrapper.this.onForegroundActivitiesChanged(pid, uid, foregroundActivities, packageName, processName, cpn);
        }

        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes, String packageName, String processName) {
            VivoProcessObserverWrapper.this.onForegroundServicesChanged(pid, uid, serviceTypes, packageName, processName);
        }

        public void onProcessDied(int pid, int uid, String packageName, String processName) {
            VivoProcessObserverWrapper.this.onProcessDied(pid, uid, packageName, processName);
        }

        public void onProcessCreated(int pid, int uid, String packageName, String processName) {
            VivoProcessObserverWrapper.this.onProcessCreated(pid, uid, packageName, processName);
        }
    }
}
