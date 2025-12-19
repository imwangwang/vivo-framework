package android.hardware.display;

import android.content.Context;
import android.hardware.display.IVivoDisplayStateService;
import android.hardware.display.IVivoDisplayStateServiceCallback;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public final class VivoDisplayStateManager {
    private static boolean DEBUG = SystemProperties.get("persist.sys.log.ctrl", "no").equals("yes");
    public static final int MODULE_ID_FROM_ADSC = 3;
    public static final int MODULE_ID_FROM_FOLD = 4;
    public static final int MODULE_ID_FROM_PMS = 2;
    public static final int MODULE_ID_OFF_SHOW = 1;
    private static final String PROP_VIVO_LOG_CTRL = "persist.sys.log.ctrl";
    private static final String TAG = "VivoDisplayStateManager";
    private VivoDisplayStateServiceCallback mCallback;
    private Context mContext;
    private Handler mHandler;
    private IVivoDisplayStateService mService;
    private IBinder mToken = new Binder();
    private final ArrayList<DisplayContentListener> mDisplayContentListeners = new ArrayList<>();

    public interface DisplayContentListener {
        void onDisplayContentChanged(int i, boolean z, String str, boolean z2);

        void onListenerRegistered(List<VivoDisplayModule> list, List<VivoDisplayModule> list2);
    }

    public VivoDisplayStateManager(Context context, Handler handler) {
        this.mContext = context;
        this.mHandler = handler;
    }

    private IVivoDisplayStateService getService() {
        if (this.mService != null) {
            return this.mService;
        }
        IBinder binder = ServiceManager.getService("vivo_display_state");
        this.mService = IVivoDisplayStateService.Stub.asInterface(binder);
        return this.mService;
    }

    public int registerDisplayModule(int displayId, VivoDisplayModule displayModule) {
        if (getService() == null) {
            VLog.w(TAG, "registerModule denied/service not acquired");
            return -1;
        }
        if (displayModule == null) {
            throw new IllegalArgumentException("vivo display module must not be null");
        }
        try {
            int moduleId = getService().registerDisplayModule(this.mToken, displayId, displayModule);
            return moduleId;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int registerModule(int displayId, String module) {
        if (getService() == null) {
            VLog.w(TAG, "registerModule denied/service not acquired");
            return -1;
        }
        try {
            int moduleId = getService().registerModule(this.mToken, displayId, module);
            return moduleId;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void notifyContentState(int displayId, int moduleId, boolean visible) {
        if (getService() == null) {
            VLog.w(TAG, "notifyContentState denied/service not acquired");
            return;
        }
        try {
            getService().notifyContentState(displayId, moduleId, visible);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void requestDisplayState(int displayId, int moduleId, int state, int brightness) {
        if (getService() == null) {
            VLog.w(TAG, "requestDisplayState denied/service not acquired");
            return;
        }
        try {
            getService().requestDisplayState(displayId, moduleId, state, brightness);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public VivoDisplayModule getVivoDisplayModuleInfo(int displayId, int moduleId, String moduleStr) {
        if (getService() == null) {
            VLog.w(TAG, "getVivoDisplayModuleInfo denied/service not acquired");
            return null;
        }
        try {
            VivoDisplayModule displayModule = getService().getVivoDisplayModuleInfo(displayId, moduleId, moduleStr);
            return displayModule;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    private void registerCallbackIfNeededLocked() {
        if (this.mCallback == null) {
            this.mCallback = new VivoDisplayStateServiceCallback();
            try {
                getService().registerCallback(this.mCallback);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public void registerDisplayContentListener(DisplayContentListener listener) {
        if (getService() == null) {
            VLog.w(TAG, "registerDisplayContentListener denied/service not acquired");
            return;
        }
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        synchronized (this) {
            int index = findDisplayContentListenerLocked(listener);
            if (index < 0) {
                this.mDisplayContentListeners.add(listener);
                registerCallbackIfNeededLocked();
            }
        }
    }

    public void unregisterDisplayContentListener(DisplayContentListener listener) {
        if (getService() == null) {
            VLog.w(TAG, "unregisterDisplayContentListener denied/service not acquired");
        } else {
            if (listener == null) {
                throw new IllegalArgumentException("listener must not be null");
            }
            synchronized (this) {
                int index = findDisplayContentListenerLocked(listener);
                if (index >= 0) {
                    this.mDisplayContentListeners.remove(index);
                }
            }
        }
    }

    public void requestOverlayState(int displayId, int moduleId, boolean show) {
        if (getService() == null) {
            VLog.w(TAG, "requestOverlayState denied/service not acquired");
            return;
        }
        try {
            getService().requestOverlayState(displayId, moduleId, show);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    private int findDisplayContentListenerLocked(DisplayContentListener listener) {
        int numListeners = this.mDisplayContentListeners.size();
        for (int i = 0; i < numListeners; i++) {
            if (this.mDisplayContentListeners.get(i) == listener) {
                return i;
            }
        }
        return -1;
    }

    private final class VivoDisplayStateServiceCallback extends IVivoDisplayStateServiceCallback.Stub {
        private VivoDisplayStateServiceCallback() {
        }

        public void onDisplayContentEvent(int displayId, boolean globalVisible, String module, boolean moduleVisible) {
            VivoDisplayStateManager.this.notifyDisplayContentEvent(displayId, globalVisible, module, moduleVisible);
        }

        public void onListenerRegistered(List<VivoDisplayModule> primaryDisplayContent, List<VivoDisplayModule> secondaryDisplayContent) {
            VivoDisplayStateManager.this.notifyListenerRegistered(primaryDisplayContent, secondaryDisplayContent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyDisplayContentEvent(int displayId, boolean globalVisible, String module, boolean moduleVisible) {
        if (DEBUG) {
            String displayStr = displayId == 0 ? "primary-display" : "secondary-display";
            VLog.d(TAG, "notifyDisplayContentEvent: " + displayStr + " globale-visible: " + globalVisible + " module: " + module + " module-visible: " + moduleVisible);
        }
        synchronized (this) {
            int numListeners = this.mDisplayContentListeners.size();
            for (int i = 0; i < numListeners; i++) {
                this.mDisplayContentListeners.get(i).onDisplayContentChanged(displayId, globalVisible, module, moduleVisible);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyListenerRegistered(List<VivoDisplayModule> primaryDisplayContent, List<VivoDisplayModule> secondaryDisplayContent) {
        synchronized (this) {
            int numListeners = this.mDisplayContentListeners.size();
            for (int i = 0; i < numListeners; i++) {
                this.mDisplayContentListeners.get(i).onListenerRegistered(primaryDisplayContent, secondaryDisplayContent);
            }
        }
    }
}
