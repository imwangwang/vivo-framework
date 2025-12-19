package com.vivo.aod;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.FtFeature;
import android.util.Log;
import android.util.Singleton;
import com.vivo.aod.Constants;
import com.vivo.aod.IAodManager;

/* loaded from: classes.dex */
public final class AodManager {
    public static final String DESCRIPTION = "adsp_aod";
    private static final String TAG = "AodManager";
    private static final Singleton<IAodManager> mService = new Singleton<IAodManager>() { // from class: com.vivo.aod.AodManager.1
        /* JADX INFO: Access modifiers changed from: protected */
        /* renamed from: create, reason: merged with bridge method [inline-methods] */
        public IAodManager m331create() {
            IBinder binder = ServiceManager.getService(AodManager.DESCRIPTION);
            if (binder == null) {
                return null;
            }
            return IAodManager.Stub.asInterface(binder);
        }
    };
    static IBinder.DeathRecipient mServiceDeathRecipient = null;
    private static volatile AodManager INSTANCE = null;
    private static final boolean SUPPORT = FtFeature.isFeatureSupport("vivo.software.adspAod");

    static IAodManager getService() {
        final IAodManager manager = (IAodManager) mService.get();
        if (manager != null) {
            synchronized (IAodManager.class) {
                if (mServiceDeathRecipient == null) {
                    mServiceDeathRecipient = new IBinder.DeathRecipient() { // from class: com.vivo.aod.AodManager$$ExternalSyntheticLambda0
                        @Override // android.os.IBinder.DeathRecipient
                        public final void binderDied() {
                            AodManager.lambda$getService$0(manager);
                        }
                    };
                    try {
                        manager.asBinder().linkToDeath(mServiceDeathRecipient, 0);
                    } catch (RemoteException e) {
                        Log.e(TAG, e.toString());
                    }
                }
            }
        }
        return manager;
    }

    static /* synthetic */ void lambda$getService$0(IAodManager manager) {
        manager.asBinder().unlinkToDeath(mServiceDeathRecipient, 0);
        mServiceDeathRecipient = null;
    }

    public static AodManager getInstance() {
        if (INSTANCE == null) {
            synchronized (AodManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AodManager();
                }
            }
        }
        return INSTANCE;
    }

    private AodManager() {
        if (getService() == null) {
            Log.d(TAG, "AodManager get service null");
        }
    }

    public int getVersion() throws NumberFormatException {
        if (!SUPPORT || getService() == null) {
            return 0;
        }
        try {
            int version = Integer.parseInt(getService().getValue(Constants.Key.VERSION).trim());
            return version;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean isEnabled() {
        if (!SUPPORT || getService() == null) {
            return false;
        }
        try {
            boolean enabled = Boolean.parseBoolean(getService().getValue(Constants.Key.ENABLED));
            return enabled;
        } catch (Exception e) {
            return false;
        }
    }

    @Deprecated
    public boolean isRejected() {
        return false;
    }

    public int setEnabled(boolean enabled) {
        if (SUPPORT && getService() != null) {
            try {
                return getService().setValue(Constants.Key.ENABLED, String.valueOf(enabled));
            } catch (RemoteException e) {
                return -1;
            }
        }
        return -1;
    }

    public String readCrashNode() {
        if (SUPPORT && getService() != null) {
            try {
                return getService().getValue(Constants.Key.CRASH_NODE);
            } catch (RemoteException e) {
                return "unknown";
            }
        }
        return "unknown";
    }

    public int writeCrashNode(String value) {
        if (SUPPORT && getService() != null) {
            try {
                return getService().setValue(Constants.Key.CRASH_NODE, value);
            } catch (Exception e) {
                return -1;
            }
        }
        return -1;
    }

    public String readDurationNode() {
        if (SUPPORT && getService() != null) {
            try {
                return getService().getValue("duration");
            } catch (Exception e) {
                return "unknown";
            }
        }
        return "unknown";
    }

    public int writeDurationNode(String value) {
        if (SUPPORT && getService() != null) {
            try {
                return getService().setValue("duration", value);
            } catch (Exception e) {
                return -1;
            }
        }
        return -1;
    }

    public int setConfigs(Bundle configs) {
        if (SUPPORT && getService() != null) {
            try {
                return getService().setConfigs(configs);
            } catch (RemoteException e) {
                e.printStackTrace();
                return -1;
            }
        }
        return -1;
    }

    public int clearConfigs() {
        if (SUPPORT && getService() != null) {
            try {
                return getService().clearConfigs();
            } catch (RemoteException e) {
                e.printStackTrace();
                return -1;
            }
        }
        return -1;
    }

    public int setBitmap(Bundle header, Bitmap data) {
        if (SUPPORT && getService() != null) {
            try {
                return getService().setBitmap(header, data);
            } catch (RemoteException e) {
                e.printStackTrace();
                return -1;
            }
        }
        return -1;
    }

    public int setUdBitmap(Bundle header, Bitmap data) {
        if (SUPPORT && getService() != null) {
            try {
                return getService().setUdBitmap(header, data);
            } catch (RemoteException e) {
                e.printStackTrace();
                return -1;
            }
        }
        return -1;
    }

    public int clearBitmaps() {
        if (SUPPORT && getService() != null) {
            try {
                return getService().clearBitmaps();
            } catch (RemoteException e) {
                e.printStackTrace();
                return -1;
            }
        }
        return -1;
    }

    public int registerListener(EventListener listener) {
        if (SUPPORT && getService() != null) {
            return ListenerManager.registerListener(listener);
        }
        return -1;
    }

    public void unregisterListener(EventListener listener) {
        if (SUPPORT && getService() != null) {
            ListenerManager.unregisterListener(listener);
        }
    }
}
