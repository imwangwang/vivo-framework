package android.app.anr;

import android.content.Context;
import android.os.ServiceManager;
import android.text.TextUtils;
import com.vivo.app.anr.IANRManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class ANRManager {
    public static final String ANR_SERVICE = "vivo_anrmanager";
    public static final int MONITOR_ENABLED_LEVEL_FULLY = 3;
    public static final int MONITOR_ENABLED_LEVEL_NONE = 0;
    public static final int MONITOR_ENABLED_LEVEL_PARTIALLY = 1;
    private static final String TAG = "ANRManager";
    private static int sANRMonitorLevel = 0;
    private static ANRManager sManager;
    private String mPackageName;
    private final IANRManager mService;

    public static ANRManager getDefault(Context context) {
        if (sManager == null) {
            sManager = new ANRManager(context);
        }
        return sManager;
    }

    public static int getMonitorLevel(String name) {
        return resolveMonitorLevelWithApply(name, sANRMonitorLevel);
    }

    public static int resolveMonitorLevelWithApply(String name, int enableLevel) {
        if (TextUtils.isEmpty(name)) {
            return 0;
        }
        sANRMonitorLevel = enableLevel;
        return enableLevel;
    }

    private ANRManager(Context context) {
        this.mPackageName = context.getPackageName();
        if (this.mPackageName == null) {
            this.mPackageName = "unknown";
        }
        this.mService = IANRManager.Stub.asInterface(ServiceManager.getService(ANR_SERVICE));
    }

    public void requestDumpSelf(boolean hasBinderCall) {
        if (this.mService != null) {
            try {
                this.mService.requestDumpSelf(this.mPackageName, hasBinderCall);
            } catch (Exception e) {
                VSlog.e(TAG, "Exception requesting dump self", e);
            }
        }
    }

    public void setMonitorLevel(int level) {
        if (this.mService != null) {
            try {
                this.mService.setMonitorLevel(this.mPackageName, level);
            } catch (Exception e) {
                VSlog.e(TAG, "Exception recording state", e);
            }
        }
    }
}
