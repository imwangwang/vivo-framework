package android.app;

import android.app.NotificationManager;
import android.content.pm.ParceledListSlice;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.TextUtils;
import java.util.List;

/* loaded from: classes.dex */
public class VivoNotificationManagerImpl implements IVivoNotificationManager {
    static final String TAG = "VivoNotificationManagerImpl";

    public void requestNotificationPermission(String pkg) {
        INotificationManager service = NotificationManager.getService();
        if (service != null) {
            try {
                service.requestNotificationPermission(pkg);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public List<NotificationManager.Policy> getAllFocusMode() {
        INotificationManager service = NotificationManager.getService();
        try {
            ParceledListSlice<NotificationManager.Policy> allFocusMode = service.getAllFocusMode();
            return allFocusMode.getList();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public NotificationManager.Policy getFocusModePolicyById(int focusId) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.getFocusModePolicyById(focusId);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setFocusModePolicy(NotificationManager.Policy policy, int focusMode) {
        INotificationManager service = NotificationManager.getService();
        try {
            mayFixPolicy(policy, focusMode);
            return service.setFocusModePolicy(policy, focusMode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    private void mayFixPolicy(NotificationManager.Policy policy, int focusMode) {
        if (policy != null) {
            if (policy.getFocusMode() != focusMode && focusMode >= 0) {
                policy.setFocusMode(focusMode);
            }
            if (policy.getIcon() == -1 && focusMode < 4) {
                policy.setIcon(focusMode);
            }
            if (TextUtils.isEmpty(policy.getName()) && focusMode < 4) {
                policy.setName("temp");
            }
        }
    }

    public boolean deleteFocusMode(int focusMode) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.deleteFocusMode(focusMode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean addPackagesAllowInFocusMode(List<String> pkgs, int[] uids, int focusMode) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.addPackagesAllowInFocusMode(pkgs, uids, focusMode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public List<String> getPackagesAllowedInFocusMode(int focusMode) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.getPackagesAllowedInFocusMode(focusMode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean removePackageInFocusMode(String pkg, int uid, int focusMode) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.removePackageInFocusMode(pkg, uid, focusMode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setInterruptionFilterForFocusMode(String pkg, int interruptionFilter, int focusMode, boolean isShowIsland) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.setInterruptionFilterForFocusMode(pkg, interruptionFilter, focusMode, isShowIsland);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean requestSecondlyInquiry(String pkg, int uid, long messageId) {
        INotificationManager service = NotificationManager.getService();
        if (service != null) {
            try {
                return service.requestSecondlyInquiry(pkg, uid, messageId);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public void setSecondlyInquirySettled(String pkg, int uid) {
        INotificationManager service = NotificationManager.getService();
        if (service != null) {
            try {
                service.setSecondlyInquirySettled(pkg, uid);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
    }

    public long getLatestManualTimeStamp() {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.getLatestManualTimeStamp();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void setLatestManualTimeStamp(long watchTimeStamp) {
        INotificationManager service = NotificationManager.getService();
        try {
            service.setLatestManualTimeStamp(watchTimeStamp);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setWatchFocusMode(Bundle data) {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.setWatchFocusMode(data);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getLatestFocusModeSwitch() {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.getLatestFocusModeSwitch();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getLatestManualRuleId() {
        INotificationManager service = NotificationManager.getService();
        try {
            return service.getLatestManualRuleId();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean hasOngoingNotification(String pkgName, int uid) {
        INotificationManager service = NotificationManager.getService();
        if (service != null) {
            try {
                return service.hasOngoingNotification(pkgName, uid);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public boolean isNotificationOpen(String pkgName, int uid) {
        INotificationManager service = NotificationManager.getService();
        if (service != null) {
            try {
                return service.areNotificationsEnabledForPackage(pkgName, uid);
            } catch (RemoteException e) {
                throw e.rethrowFromSystemServer();
            }
        }
        return false;
    }
}
