package vivo.app.vivofreeform;

import android.app.ActivityTaskManager;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Singleton;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class VivoFreeformManager extends AbsVivoFreeformManager {
    private static final String TAG = "VivoFreeformManager";
    public static final int WINDOWING_MODE_VIVO_FREEFORM = 106;
    private static final Singleton<IVivoFreeformManager> sIVivoFreeformManagerSingleton = new Singleton<IVivoFreeformManager>() { // from class: vivo.app.vivofreeform.VivoFreeformManager.1
        /* JADX INFO: Access modifiers changed from: protected */
        public IVivoFreeformManager create() {
            try {
                return ActivityTaskManager.getService().getVivoFreeformManagerService();
            } catch (RemoteException e) {
                VLog.e(VivoFreeformManager.TAG, "get VivoFreeformManagerService null!");
                return null;
            }
        }
    };
    private static VivoFreeformManager sInstance;

    private VivoFreeformManager() {
    }

    public static IVivoFreeformManager getService() {
        return (IVivoFreeformManager) sIVivoFreeformManagerSingleton.get();
    }

    public static VivoFreeformManager getInstance() {
        if (sInstance == null) {
            synchronized (VivoFreeformManager.class) {
                if (sInstance == null) {
                    sInstance = new VivoFreeformManager();
                }
            }
        }
        return sInstance;
    }

    public void onVivoFreeformEvent(VivoFreeformEventInfo eventInfo) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.onVivoFreeformEvent(eventInfo);
            } catch (RemoteException e) {
                waringMessage(e, "onVivoFreeformEvent");
            }
        }
    }

    public void registerVivoFreeformCallback(IVivoFreeformCallback callback) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.registerVivoFreeformCallback(callback);
            } catch (RemoteException e) {
                waringMessage(e, "registerVivoFreeformCallback");
            }
        }
    }

    public void unRegisterVivoFreeformCallback(IVivoFreeformCallback callback) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.unRegisterVivoFreeformCallback(callback);
            } catch (RemoteException e) {
                waringMessage(e, "unRegisterVivoFreeformCallback");
            }
        }
    }

    public List<String> getVivoFreeformConfigList(int type) {
        IVivoFreeformManager service = getService();
        List<String> configList = new ArrayList<>();
        if (service != null) {
            try {
                List<String> configList2 = service.getVivoFreeformConfigList(type);
                return configList2;
            } catch (RemoteException e) {
                waringMessage(e, "getVivoFreeformConfigList");
            }
        }
        return configList;
    }

    public boolean isInVivoFreeformMode(IBinder token) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isInVivoFreeformMode(token);
            } catch (RemoteException e) {
                waringMessage(e, "isInVivoFreeformMode");
                return false;
            }
        }
        return false;
    }

    public void updateVivoFreeformConfig(Map configsMap) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.updateVivoFreeformConfig(configsMap);
            } catch (RemoteException e) {
                waringMessage(e, "updateVivoFreeformConfig");
            }
        }
    }

    public void enableVivoFreeformRuntime(boolean enable, int pendingType, float pendingFreeformScale) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.enableVivoFreeformRuntime(enable, pendingType, pendingFreeformScale);
            } catch (RemoteException e) {
                waringMessage(e, "enableVivoFreeformRuntime");
            }
        }
    }

    public boolean isVivoFreeformSupportBlackList() {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isVivoFreeformSupportBlackList();
            } catch (RemoteException e) {
                waringMessage(e, "isVivoFreeformSupportBlackList");
                return false;
            }
        }
        return false;
    }

    public boolean isOverlayLandscapeAppWithoutChanel(String packageName) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isOverlayLandscapeAppWithoutChanel(packageName);
            } catch (RemoteException e) {
                waringMessage(e, "isOverlayLandscapeAppWithoutChanel");
                return false;
            }
        }
        return false;
    }

    public boolean isVivoFreeformMiniWindowMode(IBinder token) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isVivoFreeformMiniWindowMode(token);
            } catch (RemoteException e) {
                waringMessage(e, "isVivoFreeformMiniWindowMode");
                return false;
            }
        }
        return false;
    }

    public void setVivoFreeformMiniWindowMode(IBinder token, String activityName, String packageName, int taskId, boolean freeformMiniWindowMode) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.setVivoFreeformMiniWindowMode(token, activityName, packageName, taskId, freeformMiniWindowMode);
            } catch (RemoteException e) {
                waringMessage(e, "setVivoFreeformMiniWindowMode");
            }
        }
    }

    public Bundle getVivoFreeformMiniWindowGuideInfo(IBinder token) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                Bundle info = service.getVivoFreeformMiniWindowGuideInfo(token);
                return info;
            } catch (RemoteException e) {
                waringMessage(e, "getVivoFreeformMiniWindowGuideInfo");
                return null;
            }
        }
        return null;
    }

    public void setVivoFreeformMiniWindowGuideInfo(IBinder token, Bundle bundle) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.setVivoFreeformMiniWindowGuideInfo(token, bundle);
            } catch (RemoteException e) {
                waringMessage(e, "setVivoFreeformMiniWindowGuideInfo");
            }
        }
    }

    public void updateFreeFormScaleFromPending(int taskId) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.updateFreeFormScaleFromPending(taskId);
            } catch (RemoteException e) {
                waringMessage(e, "updateFreeFormScaleFromPending");
            }
        }
    }

    public boolean isPinnedTaskExists() {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isPinnedTaskExists();
            } catch (RemoteException e) {
                waringMessage(e, "isPinnedTaskExists");
                return false;
            }
        }
        return false;
    }

    public boolean isVivoFreeFormSupportsApp(String packageName) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isVivoFreeFormSupportsApp(packageName);
            } catch (RemoteException e) {
                waringMessage(e, "isVivoFreeFormSupportsApp");
                return false;
            }
        }
        return false;
    }

    public boolean isUnMinimizedVivoFreeformFromLauncher(int taskId) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isUnMinimizedVivoFreeformFromLauncher(taskId);
            } catch (RemoteException e) {
                waringMessage(e, "isUnMinimizedVivoFreeformFromLauncher");
                return false;
            }
        }
        return false;
    }

    public void setUnMinimizedVivoFreeformFromLauncher(int taskId, boolean isFromLauncher) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.setUnMinimizedVivoFreeformFromLauncher(taskId, isFromLauncher);
            } catch (RemoteException e) {
                waringMessage(e, "setUnMinimizedVivoFreeformFromLauncher");
            }
        }
    }

    public Rect getCurFocusWindowVisibleFrame() {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.getCurFocusWindowVisibleFrame();
            } catch (RemoteException e) {
                waringMessage(e, "getCurFocusWindowVisibleFrame");
                return null;
            }
        }
        return null;
    }

    public boolean isAdjustedForLeftNavBar() {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isAdjustedForLeftNavBar();
            } catch (RemoteException e) {
                waringMessage(e, "isAdjustedForLeftNavBar");
                return false;
            }
        }
        return false;
    }

    public boolean isNavigationbarVisible() {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isNavigationbarVisible();
            } catch (RemoteException e) {
                waringMessage(e, "isNavigationbarVisible");
                return false;
            }
        }
        return false;
    }

    public void setFreeformDragResizeGuideState(boolean shown) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.setFreeformDragResizeGuideState(shown);
            } catch (RemoteException e) {
                waringMessage(e, "setFreeformDragResizeGuideState");
            }
        }
    }

    public void setPendingMiniWindowMode(boolean miniWindowMode) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.setPendingMiniWindowMode(miniWindowMode);
            } catch (RemoteException e) {
                waringMessage(e, "setPendingMiniWindowMode");
            }
        }
    }

    public boolean isFreeformWindowVisible() {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isFreeformWindowVisible();
            } catch (RemoteException e) {
                waringMessage(e, "isFreeformWindowVisible");
                return false;
            }
        }
        return false;
    }

    public void updateGameCubeDataFreeform(List<String> gameCubeList) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.updateGameCubeDataFreeform(gameCubeList);
            } catch (RemoteException e) {
                waringMessage(e, "updateGameCubeDataFreeform");
            }
        }
    }

    public Bundle getVivoFreeformStatus(VivoFreeformEventInfo eventInfo) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                Bundle status = service.getVivoFreeformStatus(eventInfo);
                return status;
            } catch (RemoteException e) {
                waringMessage(e, "getVivoFreeformStatus");
                return null;
            }
        }
        return null;
    }

    private void waringMessage(Exception e, String method) {
        VLog.e(TAG, method + " : " + e.getMessage());
    }

    public boolean isVivoFreeFormSupportsTask(int taskId) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.isVivoFreeFormSupportsTask(taskId);
            } catch (RemoteException e) {
                waringMessage(e, "isVivoFreeFormSupportsTask");
                return false;
            }
        }
        return false;
    }

    public void getVivoFreeFormPendingInfo(Bundle bundle) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                service.getVivoFreeFormPendingInfo(bundle);
            } catch (RemoteException e) {
                waringMessage(e, "getVivoFreeFormPendingInfo");
            }
        }
    }

    public List<Bundle> getVisibleFreeFormDefaultInfo(Bundle bundle) {
        IVivoFreeformManager service = getService();
        if (service != null) {
            try {
                return service.getVisibleFreeFormDefaultInfo(bundle);
            } catch (RemoteException e) {
                waringMessage(e, "getVisibleFreeFormDefaultInfo");
                return null;
            }
        }
        return null;
    }
}
