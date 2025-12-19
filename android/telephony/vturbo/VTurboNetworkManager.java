package android.telephony.vturbo;

import android.app.PendingIntent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.ServiceSpecificException;
import android.telephony.vturbo.IVTurboNetwork;
import android.telephony.vturbo.IVTurboNetworkInfoListener;
import android.util.Log;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/* loaded from: classes.dex */
public final class VTurboNetworkManager {
    private static final boolean DBG = true;
    private static final String TAG = "VTurboNetworkManager";
    private static final String VTURBO_NETWORK_SERVICE = "vturbo_network_service";
    private IVTurboNetwork mIVTurboNetwork;
    private final DeathRecipient mServiceDeath = new DeathRecipient();
    private final Object mCacheLock = new Object();
    private final Set<IVTurboNetworkInfoListenerStub> mRegisteredHandlerSet = new HashSet();

    private static final class Holder {
        private static final VTurboNetworkManager INSTANCE = new VTurboNetworkManager();

        private Holder() {
        }
    }

    static VTurboNetworkManager getInstance() {
        return Holder.INSTANCE;
    }

    public int checkVTurboNetworkAuthenticated(int licenses) {
        if ((licenses & 15) != licenses) {
            return VTurboNetworkConstants.RESULT_CODE_ERROR_PARAM_INVALID;
        }
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#checkAuthenticated licenses = " + licenses);
                return service.checkAuthenticated(licenses);
            }
            vloge("Error calling IVTurboNetwork#checkAuthenticated service null");
            return -101;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#checkAuthenticated err = " + err);
            return -100;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#checkAuthenticated e = " + e);
            return VTurboNetworkConstants.RESULT_CODE_ERROR_REMOTE_EXCEPTION;
        }
    }

    public String getVTurboNetworkVersion() {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#getVTurboNetworkVersion");
                return service.getVTurboNetworkVersion();
            }
            vloge("Error calling IVTurboNetwork#getVTurboNetworkVersion service null");
            return null;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkVersion e = " + e);
            return null;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkVersion err = " + err);
            return null;
        }
    }

    public int registerVTurboNetworkEvents(Handler handler, int events) {
        if (handler == null) {
            vloge("Error calling IVTurboNetwork#registerVTurboNetworkEvents handler null");
            return VTurboNetworkConstants.RESULT_CODE_ERROR_PARAM_INVALID;
        }
        if ((events & 7) != events) {
            vloge("Error calling IVTurboNetwork#registerVTurboNetworkEvents events = " + events + " not valid");
            return VTurboNetworkConstants.RESULT_CODE_ERROR_PARAM_INVALID;
        }
        synchronized (this.mCacheLock) {
            IVTurboNetworkInfoListenerStub registeredCallback = null;
            if (!this.mRegisteredHandlerSet.isEmpty()) {
                Iterator<IVTurboNetworkInfoListenerStub> it = this.mRegisteredHandlerSet.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    IVTurboNetworkInfoListenerStub listenerStub = it.next();
                    if (listenerStub.getHandler() == handler) {
                        registeredCallback = listenerStub;
                        break;
                    }
                }
            }
            if (registeredCallback != null && events == registeredCallback.getEvents()) {
                vloge("IVTurboNetwork#registerVTurboNetworkEvents handler already registered");
                return 0;
            }
            try {
                try {
                    IVTurboNetwork service = getIVTurboNetwork();
                    if (service != null) {
                        boolean isNewAdd = false;
                        if (registeredCallback == null) {
                            isNewAdd = true;
                            registeredCallback = new IVTurboNetworkInfoListenerStub(handler, events);
                        }
                        vlogd("calling IVTurboNetwork#registerVTurboNetworkEvents events = " + events + " isNewAdd = " + isNewAdd);
                        int result = service.listenWithEventList(events, registeredCallback);
                        if (result == 0) {
                            if (isNewAdd) {
                                this.mRegisteredHandlerSet.add(registeredCallback);
                            } else {
                                registeredCallback.updateEvents(events);
                            }
                        }
                        return result;
                    }
                    vloge("Error calling IVTurboNetwork#registerVTurboNetworkEvents service null");
                    return -101;
                } catch (ServiceSpecificException | RemoteException e) {
                    vloge("Error calling IVTurboNetwork#registerVTurboNetworkEvents e = " + e);
                    return VTurboNetworkConstants.RESULT_CODE_ERROR_REMOTE_EXCEPTION;
                }
            } catch (Exception err) {
                vloge("Error calling IVTurboNetwork#registerVTurboNetworkEvents err = " + err);
                return -100;
            }
        }
    }

    public int unregisterVTurboNetworkEvents(Handler handler) {
        if (handler == null) {
            vloge("Error calling IVTurboNetwork#unregisterVTurboNetworkEvents handler null");
            return VTurboNetworkConstants.RESULT_CODE_ERROR_PARAM_INVALID;
        }
        synchronized (this.mCacheLock) {
            if (this.mRegisteredHandlerSet.isEmpty()) {
                vloge("IVTurboNetwork#unregisterVTurboNetworkEvents register handler list null");
                return 0;
            }
            IVTurboNetworkInfoListenerStub registeredCallback = null;
            Iterator<IVTurboNetworkInfoListenerStub> it = this.mRegisteredHandlerSet.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                IVTurboNetworkInfoListenerStub listenerStub = it.next();
                if (listenerStub.getHandler() == handler) {
                    registeredCallback = listenerStub;
                    break;
                }
            }
            if (registeredCallback == null) {
                vloge("IVTurboNetwork#unregisterVTurboNetworkEvents handler not register");
                return 0;
            }
            try {
                try {
                    IVTurboNetwork service = getIVTurboNetwork();
                    if (service != null) {
                        vlogd("calling IVTurboNetwork#unregisterVTurboNetworkEvents");
                        int result = service.listenWithEventList(0, registeredCallback);
                        if (result == 0) {
                            this.mRegisteredHandlerSet.remove(registeredCallback);
                        }
                        return result;
                    }
                    vloge("Error calling IVTurboNetwork#unregisterVTurboNetworkEvents service null");
                    return -101;
                } catch (Exception err) {
                    vloge("Error calling IVTurboNetwork#unregisterVTurboNetworkEvents err = " + err);
                    return -100;
                }
            } catch (ServiceSpecificException | RemoteException e) {
                vloge("Error calling IVTurboNetwork#unregisterVTurboNetworkEvents e = " + e);
                return VTurboNetworkConstants.RESULT_CODE_ERROR_REMOTE_EXCEPTION;
            }
        }
    }

    public Bundle getVTurboNetworkQoEInfo() {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#getVTurboNetworkQoEInfo");
                return service.getNetworkQoEInfo();
            }
            vloge("Error calling IVTurboNetwork#getVTurboNetworkQoEInfo service null");
            return null;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkQoEInfo e = " + e);
            return null;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkQoEInfo err = " + err);
            return null;
        }
    }

    public Bundle getVTurboNetworkCarrierInfo() {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#getVTurboNetworkCarrierInfo");
                return service.getNetworkCarrierInfo();
            }
            vloge("Error calling IVTurboNetwork#getVTurboNetworkCarrierInfo service null");
            return null;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkCarrierInfo e = " + e);
            return null;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkCarrierInfo err = " + err);
            return null;
        }
    }

    public Bundle getVTurboNetworkSystemInfo() {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#getVTurboNetworkSystemInfo");
                return service.getNetworkSystemInfo();
            }
            vloge("Error calling IVTurboNetwork#getVTurboNetworkSystemInfo service null");
            return null;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkSystemInfo e = " + e);
            return null;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkSystemInfo err = " + err);
            return null;
        }
    }

    public int getVTurboNetworkCurProcDualDataUsable() {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#getVTurboNetworkCurProcDualDataUsable");
                return service.getCurProcDualDataUsable();
            }
            vloge("Error calling IVTurboNetwork#getVTurboNetworkCurProcDualDataUsable service null");
            return -101;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkCurProcDualDataUsable err = " + err);
            return -100;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#getVTurboNetworkCurProcDualDataUsable e = " + e);
            return VTurboNetworkConstants.RESULT_CODE_ERROR_REMOTE_EXCEPTION;
        }
    }

    public Bundle getVTurboSatelliteAvailability(int satelliteType) {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#getVTurboSatelliteAvailability");
                return service.getVTurboSatelliteAvailability(satelliteType);
            }
            vloge("Error calling IVTurboNetwork#getVTurboSatelliteAvailability service null");
            return null;
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#getVTurboSatelliteAvailability e = " + e);
            return null;
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#getVTurboSatelliteAvailability err = " + err);
            return null;
        }
    }

    public void sendBeidouMessage(String[] receiveMobileList, String text, double longitude, double latitude, PendingIntent sentIntent) {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#sendBeidouMessage");
                service.sendBeidouMessage(receiveMobileList, text, longitude, latitude, sentIntent);
            } else {
                vloge("Error calling IVTurboNetwork#sendBeidouMessage service null");
            }
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#sendBeidouMessage e = " + e);
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#sendBeidouMessage err = " + err);
        }
    }

    public void receiveBeidouMessage(String[] filterList, PendingIntent receiveIntent) {
        try {
            IVTurboNetwork service = getIVTurboNetwork();
            if (service != null) {
                vlogd("calling IVTurboNetwork#receiveBeidouMessage");
                service.receiveBeidouMessage(filterList, receiveIntent);
            } else {
                vloge("Error calling IVTurboNetwork#receiveBeidouMessage service null");
            }
        } catch (ServiceSpecificException | RemoteException e) {
            vloge("Error calling IVTurboNetwork#receiveBeidouMessage e = " + e);
        } catch (Exception err) {
            vloge("Error calling IVTurboNetwork#receiveBeidouMessage err = " + err);
        }
    }

    private IVTurboNetwork getIVTurboNetwork() {
        IBinder service;
        if (this.mIVTurboNetwork == null && (service = ServiceManager.getService(VTURBO_NETWORK_SERVICE)) != null) {
            IVTurboNetwork temp = IVTurboNetwork.Stub.asInterface(service);
            synchronized (this.mCacheLock) {
                if (this.mIVTurboNetwork == null && temp != null) {
                    try {
                        this.mIVTurboNetwork = temp;
                        this.mIVTurboNetwork.asBinder().linkToDeath(this.mServiceDeath, 0);
                    } catch (Exception e) {
                        vloge("getIVTurboNetwork linkToDeath err = " + e);
                        this.mIVTurboNetwork = null;
                    }
                }
            }
        }
        return this.mIVTurboNetwork;
    }

    private class DeathRecipient implements IBinder.DeathRecipient {
        private DeathRecipient() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            VTurboNetworkManager.this.resetServiceCache();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetServiceCache() {
        synchronized (this.mCacheLock) {
            if (this.mIVTurboNetwork != null) {
                try {
                    this.mIVTurboNetwork.asBinder().unlinkToDeath(this.mServiceDeath, 0);
                } catch (Exception e) {
                    vloge("resetServiceCache unlinkToDeath err = " + e);
                }
                this.mIVTurboNetwork = null;
                for (IVTurboNetworkInfoListenerStub listenerStub : this.mRegisteredHandlerSet) {
                    try {
                        listenerStub.getHandler().sendMessage(listenerStub.getHandler().obtainMessage(100));
                    } catch (Exception e2) {
                        vloge("resetServiceCache sendMessage err = " + e2);
                    }
                }
                this.mRegisteredHandlerSet.clear();
            }
        }
    }

    private static class IVTurboNetworkInfoListenerStub extends IVTurboNetworkInfoListener.Stub {
        private int mEvents;
        private final Handler mHandler;

        IVTurboNetworkInfoListenerStub(Handler handler, int events) {
            this.mHandler = handler;
            this.mEvents = events;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public Handler getHandler() {
            return this.mHandler;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public int getEvents() {
            return this.mEvents;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateEvents(int events) {
            this.mEvents = events;
        }

        @Override // android.telephony.vturbo.IVTurboNetworkInfoListener
        public void onVTurboNetworkInfoChanged(int msgId, Bundle networkInfo) {
            if (this.mHandler == null) {
                VTurboNetworkManager.vloge("onVTurboNetworkInfoChanged handler null");
                return;
            }
            VTurboNetworkManager.vlogd("onVTurboNetworkInfoChanged msgId = " + msgId + "[" + VTurboNetworkManager.msgIdToString(msgId) + "]");
            try {
                this.mHandler.sendMessage(this.mHandler.obtainMessage(msgId, networkInfo));
            } catch (Exception e) {
                VTurboNetworkManager.vloge("onVTurboNetworkInfoChanged sendMessage err = " + e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String msgIdToString(int msgId) {
        if (msgId == 101) {
            return "QOE_INFO_NOTIFY";
        }
        if (msgId == 102) {
            return "LAGS_PRELOAD_NOTIFY";
        }
        if (msgId == 103) {
            return "CARRIER_INFO_NOTIFY";
        }
        return "UNKNOWN";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void vlogd(String s) {
        Log.d(TAG, s);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void vloge(String s) {
        Log.e(TAG, s);
    }
}
