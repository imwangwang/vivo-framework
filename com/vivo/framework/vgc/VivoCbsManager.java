package com.vivo.framework.vgc;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import vivo.app.vgc.IVivoCbsService;

/* loaded from: classes.dex */
public class VivoCbsManager {
    public static final String CBS_SERVICE = "cbs_service";
    public static final String COTA_STATE_DOWNLOAD_COMPLETED = "COTA_STATE_DOWNLOAD_COMPLETED";
    public static final String COTA_STATE_HAS_RESOURCE = "COTA_STATE_HAS_RESOURCE";
    public static final String COTA_STATE_NO_RESOURCE = "COTA_STATE_NO_RESOURCE";
    public static final int FLAG_BOTH_CARRIER = 17;
    public static final int FLAG_NONE_CARRIER = 0;
    public static final int FLAG_SIM1_CARRIER = 1;
    public static final int FLAG_SIM2_CARRIER = 16;
    public static final int MODE_DEBUG = 0;
    public static final int MODE_SIM = 1;
    public static final int SIM1 = 1;
    public static final int SIM2 = 2;
    public static final int SIM_STATE_ABSENT = 0;
    public static final int SIM_STATE_LOADED = 1;
    public static final int STATE_COTA_CHECKING = 4;
    public static final int STATE_COTA_CUSTOMIZED = 7;
    public static final int STATE_COTA_DOWNLOAD_COMPLETED = 6;
    public static final int STATE_COTA_HANDLE = 5;
    public static final int STATE_DEF = 1;
    public static final int STATE_OP = 2;
    public static final int STATE_ORIG = 0;
    public static final int STATE_SUB = 3;
    public static final int TRANSITION_DEF_TO_OP = 3;
    public static final int TRANSITION_DEF_TO_SUB = 7;
    public static final int TRANSITION_NONE = 0;
    public static final int TRANSITION_OP_TO_DEF = 5;
    public static final int TRANSITION_OP_TO_OP = 4;
    public static final int TRANSITION_ORIG_TO_DEF = 1;
    public static final int TRANSITION_ORIG_TO_OP = 2;
    public static final int TRANSITION_ORIG_TO_SUB = 6;
    private static final String sim1Gid1Property = "persist.radio.sim1.gid1";
    public static final String sim1IccidProperty = "persist.radio.sim1.iccid";
    public static final String sim1ImsiProperty = "persist.radio.sim1.imsi";
    private static final String sim1MccMncProperty = "persist.radio.sim1.plmn";
    private static final String sim1SpnProperty = "persist.radio.sim1.spn";
    private static final String sim2Gid1Property = "persist.radio.sim2.gid1";
    private static final String sim2MccMncProperty = "persist.radio.sim2.plmn";
    private static final String sim2SpnProperty = "persist.radio.sim2.spn";
    private static final String TAG = VivoCbsManager.class.getSimpleName();
    private static final VivoCbsManager sInstance = new VivoCbsManager();
    private static IVivoCbsService sService = null;

    public static String getMccMncbyCard(int card) {
        String property = String.format("persist.radio.sim%s.plmn", Integer.valueOf(card));
        return SystemProperties.get(property, "");
    }

    public static String getSpnbyCard(int card) {
        String property = String.format("persist.radio.sim%s.spn", Integer.valueOf(card));
        return SystemProperties.get(property, "");
    }

    public static String getGid1byCard(int card) {
        String property = String.format("persist.radio.sim%s.gid1", Integer.valueOf(card));
        return SystemProperties.get(property, "");
    }

    public static String getMccMncFromProperty(int mode, int maincard) {
        if (mode == 0) {
            return SystemProperties.get(sim1MccMncProperty, "");
        }
        if (mode == 1) {
            switch (maincard) {
                case 1:
                    return SystemProperties.get(sim1MccMncProperty, "");
                case 2:
                    return SystemProperties.get(sim2MccMncProperty, "");
            }
        }
        return SystemProperties.get(sim1MccMncProperty, "");
    }

    public static String getSpnFromProperty(int mode, int maincard) {
        if (mode == 0) {
            return SystemProperties.get(sim1SpnProperty, "");
        }
        if (mode == 1) {
            switch (maincard) {
                case 1:
                    return SystemProperties.get(sim1SpnProperty, "");
                case 2:
                    return SystemProperties.get(sim2SpnProperty, "");
            }
        }
        return SystemProperties.get(sim1SpnProperty, "");
    }

    public static String getGid1FromProperty(int mode, int maincard) {
        if (mode == 0) {
            return SystemProperties.get(sim1Gid1Property, "");
        }
        if (mode == 1) {
            switch (maincard) {
                case 1:
                    return SystemProperties.get(sim1Gid1Property, "");
                case 2:
                    return SystemProperties.get(sim2Gid1Property, "");
            }
        }
        return SystemProperties.get(sim1Gid1Property, "");
    }

    public static String bytes2Hex(byte[] array) {
        StringBuffer sb = new StringBuffer();
        for (byte b : array) {
            String hexString = Integer.toHexString(b & 255);
            if (hexString.length() == 1) {
                sb.append("0");
            }
            sb.append(hexString.toUpperCase());
        }
        return sb.toString();
    }

    private VivoCbsManager() {
        getService();
    }

    public static VivoCbsManager getInstance() {
        return sInstance;
    }

    private static IVivoCbsService getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService(CBS_SERVICE);
        if (b == null) {
            return null;
        }
        sService = IVivoCbsService.Stub.asInterface(b);
        return sService;
    }

    @Deprecated
    public boolean isModuleNeedChange(String moduleId) {
        IVivoCbsService sService2 = getService();
        if (sService2 == null || TextUtils.isEmpty(moduleId)) {
            return false;
        }
        try {
            return sService2.isModuleNeedChange(moduleId);
        } catch (RemoteException e) {
            VLog.e(TAG, "isModuleNeedChange failed, moduleId=" + moduleId);
            return false;
        }
    }

    @Deprecated
    public void moduleChangeComplete(String moduleId) {
        IVivoCbsService sService2 = getService();
        if (sService2 == null || TextUtils.isEmpty(moduleId)) {
            return;
        }
        try {
            sService2.moduleChangeComplete(moduleId);
        } catch (RemoteException e) {
            VLog.e(TAG, "moduleChangeComplete failed, moduleId=" + moduleId);
        }
    }

    public String getRemotePostCustVersion() {
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getRemotePostCustVersion();
        } catch (RemoteException e) {
            VLog.e(TAG, "getRemotePostCustVersion exception !!");
            return null;
        }
    }

    public int getSimCardFlag() {
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return 0;
        }
        try {
            return sService2.getSimCardFlag();
        } catch (RemoteException e) {
            VLog.e(TAG, "getSimCardFlag failed");
            return 0;
        }
    }

    public int getTransition() {
        int transition = 0;
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return 0;
        }
        if (sService2 != null) {
            try {
                transition = sService2.getTransition();
            } catch (RemoteException e) {
                VLog.e(TAG, "getTransition() failed");
            }
        }
        VLog.d(TAG, "getTransition transition: " + transition);
        return transition;
    }

    public void updateResourceByMainCard(boolean isUpdate) {
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return;
        }
        if (sService2 != null) {
            try {
                sService2.updateResourceByMainCard(isUpdate);
            } catch (RemoteException e) {
                VLog.e(TAG, "updateResourceByMainCard() failed");
            }
        }
        VLog.d(TAG, "updateResourceByMainCard isUpdate: " + isUpdate);
    }

    public void setCurrentState(int state) {
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return;
        }
        if (sService2 != null) {
            try {
                sService2.setCurrentState(state);
            } catch (RemoteException e) {
                VLog.e(TAG, "setCurrentState() failed");
            }
        }
        VLog.d(TAG, "setCurrentState state: " + state);
    }

    public void setParam(String name, Bundle param) {
        IVivoCbsService sService2 = getService();
        if (sService2 != null) {
            try {
                sService2.setParam(name, param);
            } catch (RemoteException e) {
                VLog.e(TAG, "setParam failed name=" + name);
            }
        }
    }

    public Bundle getParam(String name, Bundle extParam) {
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return null;
        }
        try {
            return sService2.getParam(name, extParam);
        } catch (RemoteException e) {
            VLog.e(TAG, "getParam failed name=" + name);
            return null;
        }
    }

    public boolean hasParam(String name, Bundle extParam) {
        IVivoCbsService sService2 = getService();
        if (sService2 == null) {
            return false;
        }
        try {
            return sService2.hasParam(name, extParam);
        } catch (RemoteException e) {
            VLog.e(TAG, "hasParam failed name=" + name);
            return false;
        }
    }
}
