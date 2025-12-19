package com.vivo.vcodetransbase;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import com.vivo.vcodetransbase.eventctrl.EventTrackingCtrl;
import java.util.Map;

/* loaded from: classes.dex */
public class EventTransfer {
    private static final String ASM_NAME_SEPARATOR = "-";
    private static final int ASM_SIZE_MAX = 524288;
    private static final int ASM_SIZE_MIN = 131072;
    private static final int EVENT_ID_LEN_MAX = 64;
    private static final int ID_LEN_MIN = 2;
    private static final int MODULE_ID_LEN_MAX = 10;
    private static final String TAG = "VCode/EventTransfer";
    private IBinder mCacheEventTransfer;
    private IBinder.DeathRecipient mDeathRecipient;
    private final Object mLock;

    private EventTransfer() {
        this.mLock = new Object();
        this.mDeathRecipient = new IBinder.DeathRecipient() { // from class: com.vivo.vcodetransbase.EventTransfer.1
            @Override // android.os.IBinder.DeathRecipient
            public void binderDied() {
                synchronized (EventTransfer.this.mLock) {
                    if (EventTransfer.this.mCacheEventTransfer != null) {
                        EventTransfer.this.mCacheEventTransfer.unlinkToDeath(this, 0);
                        EventTransfer.this.mCacheEventTransfer = null;
                    }
                }
            }
        };
    }

    public static EventTransfer getInstance() {
        return Holder.INSTANCE;
    }

    private IEventTransfer getService() {
        synchronized (this.mLock) {
            if (this.mCacheEventTransfer == null) {
                this.mCacheEventTransfer = ServiceManager.checkService(IEventTransfer.VCODE_SERVICE);
                if (this.mCacheEventTransfer == null) {
                    VLog.e(TAG, "vcodenot found, maybe crash or upgrading");
                    return null;
                }
                try {
                    this.mCacheEventTransfer.linkToDeath(this.mDeathRecipient, 0);
                } catch (RemoteException e) {
                    this.mCacheEventTransfer = null;
                    VLog.e(TAG, "vcodelink to Death error");
                    return null;
                }
            }
            return EventTransferNative.asInterface(this.mCacheEventTransfer);
        }
    }

    public void singleEvent(String moduleId, String eventId, long startTime, long duration, Map params) throws IllegalArgumentException {
        checkId(moduleId, eventId);
        checkMap(params);
        IEventTransfer service = getService();
        if (service != null) {
            try {
                service.singleEvent(moduleId, eventId, startTime, duration, params);
            } catch (RemoteException e) {
                VLog.e(TAG, "", e);
            }
        }
    }

    public void traceEvent(String moduleId, String eventId, Map pierceParams, Map params) throws IllegalArgumentException {
        checkId(moduleId, eventId);
        checkMap(params);
        IEventTransfer service = getService();
        if (service != null) {
            try {
                service.traceEvent(moduleId, eventId, pierceParams, params);
            } catch (RemoteException e) {
                VLog.e(TAG, "", e);
            }
        }
    }

    public void dataEvent(String moduleId, String eventId, String fileName, byte[] data, int size) throws IllegalArgumentException {
        checkId(moduleId, eventId);
        if (fileName == null || size <= 0 || size > ASM_SIZE_MAX || data == null || data.length != size) {
            throw new IllegalArgumentException("illegal parameters");
        }
        IEventTransfer service = getService();
        if (service != null) {
            try {
                if (size <= 131072) {
                    service.dataEvent(moduleId, eventId, fileName, data, size);
                } else {
                    service.dataEventAShMem(moduleId, eventId, fileName, data, size);
                }
            } catch (RemoteException e) {
                VLog.e(TAG, "", e);
            }
        }
    }

    public void simpleEvent(String moduleId, String eventId, String params) throws IllegalArgumentException {
        checkId(moduleId, eventId);
        if (TextUtils.isEmpty(params)) {
            throw new IllegalArgumentException("params is a empty string");
        }
        IEventTransfer service = getService();
        if (service != null) {
            try {
                service.simpleEvent(moduleId, eventId, params);
            } catch (RemoteException e) {
                VLog.e(TAG, "", e);
            }
        }
    }

    public boolean isEventEnabled(String moduleId, String eventId, boolean defVal) throws IllegalArgumentException {
        checkId(moduleId, eventId);
        return EventTrackingCtrl.getInstance().isEventEnabled(moduleId, eventId, defVal);
    }

    public void dispatchEvent(String moduleId, String eventId, Map params) throws IllegalArgumentException {
        checkId(moduleId, eventId);
        checkMap(params);
        IEventTransfer service = getService();
        if (service != null) {
            try {
                service.dispatchEvent(moduleId, eventId, params);
            } catch (RemoteException e) {
                VLog.e(TAG, "", e);
            }
        }
    }

    private void checkMap(Map params) throws IllegalArgumentException {
        if (params == null) {
            throw new IllegalArgumentException("map is null");
        }
        if (params.size() < 1) {
            throw new IllegalArgumentException("map length illegal");
        }
    }

    private void checkId(String moduleId, String eventId) throws IllegalArgumentException {
        if (moduleId == null) {
            throw new IllegalArgumentException("moduleId is null");
        }
        if (eventId == null) {
            throw new IllegalArgumentException("eventId is null");
        }
        int mLen = moduleId.length();
        if (mLen > 10 || mLen < 2) {
            throw new IllegalArgumentException("moduleId length illegal");
        }
        int eLen = eventId.length();
        if (eLen > 64 || eLen < 2) {
            throw new IllegalArgumentException("eventId length illegal");
        }
    }

    public void traceActivityState(Bundle bundle) {
        IEventTransfer service = getService();
        if (service != null) {
            try {
                service.traceActivityState(bundle);
            } catch (RemoteException e) {
            }
        }
    }

    private static class Holder {
        private static final EventTransfer INSTANCE = new EventTransfer();

        private Holder() {
        }
    }
}
