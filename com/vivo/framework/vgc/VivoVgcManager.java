package com.vivo.framework.vgc;

import android.content.ContentValues;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.util.Log;
import com.vivo.common.utils.VLog;
import java.util.List;
import vivo.app.vgc.AbsVivoVgcManager;
import vivo.app.vgc.IVgcBootPhaseListener;
import vivo.app.vgc.IVivoCbsService;
import vivo.app.vgc.IVivoVgcService;
import vivo.app.vgc.VgcParcelable;

/* loaded from: classes.dex */
public class VivoVgcManager extends AbsVivoVgcManager {
    private static final int DEFAUL_LEVEL = 0;
    private static final String DP_PROP = "ro.system.vivo.dp.level";
    private static final int FLAG_NONE_CARRIER = 0;
    public static final int LEVEL_100 = 100;
    public static final int LEVEL_90 = 90;
    private static final int SET_BOOTPHASE_LISTENER_FAIL = -1;
    private static IVivoVgcService sService = null;
    private static IVivoCbsService sCbsService = null;
    private static VivoVgcManager sInstance = null;
    private static String TAG = "VivoVgcManager";

    private VivoVgcManager() {
        sService = getService();
        sCbsService = getCbsService();
    }

    public static VivoVgcManager getInstance() {
        if (sInstance == null) {
            synchronized (VivoVgcManager.class) {
                if (sInstance == null) {
                    sInstance = new VivoVgcManager();
                }
            }
        }
        return sInstance;
    }

    private static IVivoVgcService getService() {
        IBinder b;
        if (sService != null) {
            return sService;
        }
        try {
            b = ServiceManager.getService("vgc_service");
        } catch (Exception e) {
            VLog.e(TAG, "get vgc_service exception !!");
        }
        if (b == null) {
            return null;
        }
        sService = IVivoVgcService.Stub.asInterface(b);
        return sService;
    }

    private static IVivoCbsService getCbsService() {
        IBinder b;
        if (sCbsService != null) {
            return sCbsService;
        }
        try {
            b = ServiceManager.getService(VivoCbsManager.CBS_SERVICE);
        } catch (Exception e) {
            VLog.e(TAG, "get cbs_service exception !!");
        }
        if (b == null) {
            return null;
        }
        sCbsService = IVivoCbsService.Stub.asInterface(b);
        return sCbsService;
    }

    public String getVgcVersion() {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getVgcVersion();
        } catch (RemoteException e) {
            VLog.e(TAG, "getVgcVersion exception !!");
            return null;
        }
    }

    public boolean isVgcActivated() {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return false;
        }
        try {
            return sService2.isVgcActivated();
        } catch (RemoteException e) {
            VLog.e(TAG, "isVgcActivated exception !!");
            return false;
        }
    }

    public String getString(String name, String defaultStr) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultStr;
        }
        try {
            return sService2.getString(name, defaultStr);
        } catch (RemoteException e) {
            VLog.e(TAG, "getString exception !!");
            return defaultStr;
        }
    }

    public boolean getBool(String name, boolean defaultBool) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultBool;
        }
        try {
            return sService2.getBool(name, defaultBool);
        } catch (RemoteException e) {
            VLog.e(TAG, "getString exception !!");
            return defaultBool;
        }
    }

    public int getInt(String name, int defaultValue) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultValue;
        }
        try {
            return sService2.getInt(name, defaultValue);
        } catch (RemoteException e) {
            VLog.e(TAG, "getInt exception !!");
            return defaultValue;
        }
    }

    public List<String> getStringList(String name, List<String> defaultList) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultList;
        }
        try {
            return sService2.getStringList(name, defaultList);
        } catch (RemoteException e) {
            VLog.e(TAG, "getStringList exception !!");
            return defaultList;
        }
    }

    public ContentValues getContentValues(String name, ContentValues defValues) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defValues;
        }
        try {
            return sService2.getContentValues(name, defValues);
        } catch (RemoteException e) {
            VLog.e(TAG, "getContentValues exception !!");
            return defValues;
        }
    }

    public String getFile(String name, String defaultStr) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultStr;
        }
        try {
            return sService2.getFile(name, defaultStr);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFile exception !!");
            return defaultStr;
        }
    }

    public List<String> getFileList(String name, List<String> defaultList) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultList;
        }
        try {
            return sService2.getFileList(name, defaultList);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFileList exception !!");
            return defaultList;
        }
    }

    @Deprecated
    public boolean isModuleNeedChange(String moduleId) {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return false;
        }
        try {
            return cbsService.isModuleNeedChange(moduleId);
        } catch (RemoteException e) {
            VLog.e(TAG, "isModuleNeedChange exception !!");
            return false;
        }
    }

    @Deprecated
    public void moduleChangeComplete(String moduleId) {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return;
        }
        try {
            cbsService.moduleChangeComplete(moduleId);
        } catch (RemoteException e) {
            VLog.e(TAG, "moduleChangeComplete exception !!");
        }
    }

    public String getRemotePostCustVersion() {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return null;
        }
        try {
            return cbsService.getRemotePostCustVersion();
        } catch (RemoteException e) {
            VLog.e(TAG, "getRemotePostCustVersion exception !!");
            return null;
        }
    }

    public int getSimCardFlag() {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return 0;
        }
        try {
            return cbsService.getSimCardFlag();
        } catch (RemoteException e) {
            VLog.e(TAG, "moduleChangeComplete exception !!");
            return 0;
        }
    }

    public int setOnBootPhaseListener(IVgcBootPhaseListener listener) {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return -1;
        }
        try {
            return cbsService.setOnBootPhaseListener(listener);
        } catch (RemoteException e) {
            VLog.e(TAG, "setOnBootPhaseListener exception !!");
            return -1;
        }
    }

    public void setParam(String name, Bundle param) {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return;
        }
        try {
            cbsService.setParam(name, param);
        } catch (RemoteException e) {
            VLog.e(TAG, "setParam exception !!");
        }
    }

    public Bundle getParam(String name, Bundle param) {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return new Bundle();
        }
        try {
            return cbsService.getParam(name, param);
        } catch (RemoteException e) {
            VLog.e(TAG, "getParam exception !!");
            return new Bundle();
        }
    }

    public boolean hasParam(String name, Bundle extParam) {
        IVivoCbsService cbsService = getCbsService();
        if (cbsService == null) {
            return false;
        }
        try {
            return cbsService.hasParam(name, extParam);
        } catch (RemoteException e) {
            VLog.e(TAG, "hasParam exception !!");
            return false;
        }
    }

    public VgcParcelable getValueAidl(String name, VgcParcelable defValue) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defValue;
        }
        if (defValue.getValue() == null) {
            Log.w(TAG, "default value should not be null in generic type invoke, return default value.");
            return defValue;
        }
        try {
            return sService2.getValueAidl(name, defValue);
        } catch (RemoteException e) {
            VLog.e(TAG, "getValueAidl exception !!");
            return defValue;
        }
    }

    public VgcParcelable getValueBySubIdAidl(String name, int subId, VgcParcelable defValue) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defValue;
        }
        if (defValue.getValue() == null) {
            Log.w(TAG, "default value should not null in generic type invoke, return default value.");
            return defValue;
        }
        try {
            return sService2.getValueBySubIdAidl(name, subId, defValue);
        } catch (RemoteException e) {
            VLog.e(TAG, "getValueBySubIdAidl exception !!");
            return defValue;
        }
    }

    public VgcParcelable getValueBySlotIdAidl(String name, int slotId, VgcParcelable defValue) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defValue;
        }
        if (defValue.getValue() == null) {
            Log.w(TAG, "default value should not null in generic type invoke, return default value.");
            return defValue;
        }
        try {
            return sService2.getValueBySlotIdAidl(name, slotId, defValue);
        } catch (RemoteException e) {
            VLog.e(TAG, "getValueBySlotIdAidl exception !!");
            return defValue;
        }
    }

    public String getFileBySlotId(String name, int slotId, String defFilePath) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defFilePath;
        }
        try {
            return sService2.getFileBySlotId(name, slotId, defFilePath);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFileBySlotId exception !!");
            return defFilePath;
        }
    }

    public String getFileBySubId(String name, int subId, String defFilePath) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defFilePath;
        }
        try {
            return sService2.getFileBySubId(name, subId, defFilePath);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFileBySubId exception !!");
            return defFilePath;
        }
    }

    public List<String> getFileListBySlotId(String name, int slotId, List<String> defaultList) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultList;
        }
        try {
            return sService2.getFileListBySlotId(name, slotId, defaultList);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFileListBySlotId exception !!");
            return defaultList;
        }
    }

    public List<String> getFileListBySubId(String name, int subId, List<String> defaultList) {
        IVivoVgcService sService2 = getService();
        if (sService2 == null) {
            return defaultList;
        }
        try {
            return sService2.getFileListBySubId(name, subId, defaultList);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFileListBySubId exception !!");
            return defaultList;
        }
    }

    public int getDPlevel() {
        return SystemProperties.getInt(DP_PROP, 0);
    }
}
