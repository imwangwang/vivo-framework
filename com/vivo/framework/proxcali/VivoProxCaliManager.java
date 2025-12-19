package com.vivo.framework.proxcali;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import java.util.List;
import java.util.Map;
import vivo.app.proxcali.AbsVivoProxCaliManager;
import vivo.app.proxcali.IVivoProxCali;

/* loaded from: classes.dex */
public class VivoProxCaliManager extends AbsVivoProxCaliManager {
    private static final String TAG = "VivoProxCaliManager";
    private static IVivoProxCali sService = null;
    private static VivoProxCaliManager sInstance = null;

    private VivoProxCaliManager() {
        sService = getService();
    }

    public static VivoProxCaliManager getInstance() {
        if (sInstance == null) {
            sInstance = new VivoProxCaliManager();
        }
        return sInstance;
    }

    private static IVivoProxCali getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_prox_cali_service");
        if (b == null) {
            VLog.e(TAG, "getService vivo_prox_cali_service return null");
            return null;
        }
        sService = IVivoProxCali.Stub.asInterface(b);
        return sService;
    }

    public void startCalibration(int type) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "startCalibration service = null");
            return;
        }
        try {
            service.startCalibration(type);
        } catch (RemoteException e) {
            VLog.e(TAG, "startCalibration failed", e);
        }
    }

    public void setCrystalAnimStatus(boolean isCrystalAnim) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setCrystalAnimStatus service = null");
            return;
        }
        try {
            service.setCrystalAnimStatus(isCrystalAnim);
        } catch (RemoteException e) {
            VLog.e(TAG, "setCrystalAnimStatus failed", e);
        }
    }

    public void onDirectCall(long timestamp) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setCrystalAnimStatus service = null");
            return;
        }
        try {
            service.onDirectCall(timestamp);
        } catch (RemoteException e) {
            VLog.e(TAG, "onDirectCall failed", e);
        }
    }

    public void changeProximityParam(boolean change, int state) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setCrystalAnimStatus service = null");
            return;
        }
        try {
            service.changeProximityParam(change, state);
        } catch (RemoteException e) {
            VLog.e(TAG, "changeProximityParam failed", e);
        }
    }

    public void setPhoneVideoCallState(String callId, int videoState, int callOldState, int callNewState) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setCrystalAnimStatus service = null");
            return;
        }
        try {
            service.setPhoneVideoCallState(callId, videoState, callOldState, callNewState);
        } catch (RemoteException e) {
            VLog.e(TAG, "changeProximityParam failed", e);
        }
    }

    public void setVersion(int version) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setVersion service = null");
            return;
        }
        try {
            service.setVersion(version);
        } catch (RemoteException e) {
            VLog.e(TAG, "setVersion failed", e);
        }
    }

    public void setNormalFilterValue(float filterValue) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setNormalFilterValue service = null");
            return;
        }
        try {
            service.setNormalFilterValue(filterValue);
        } catch (RemoteException e) {
            VLog.e(TAG, "setNormalFilterValue failed", e);
        }
    }

    public void setAccFilterDuration(int filterDuration) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setAccFilterDuration service = null");
            return;
        }
        try {
            service.setAccFilterDuration(filterDuration);
        } catch (RemoteException e) {
            VLog.e(TAG, "setAccFilterDuration failed", e);
        }
    }

    public void setAccWhiteList(List<String> list) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setAccWhiteList service = null");
            return;
        }
        try {
            service.setAccWhiteList(list);
        } catch (RemoteException e) {
            VLog.e(TAG, "setAccWhiteList failed", e);
        }
    }

    public void setAccBlackMap(Map<String, String> map) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setAccBlackMap service = null");
            return;
        }
        try {
            service.setAccBlackMap(map);
        } catch (RemoteException e) {
            VLog.e(TAG, "setAccBlackMap failed", e);
        }
    }

    public int getAccFilterDuration() {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getAccFilterDuration service = null");
            return -1;
        }
        try {
            return service.getAccFilterDuration();
        } catch (RemoteException e) {
            VLog.e(TAG, "getAccFilterDuration failed", e);
            return -1;
        }
    }

    public float getFilterCoef(String pkg) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getFilterCoef service = null");
            return 0.0f;
        }
        try {
            return service.getFilterCoef(pkg);
        } catch (RemoteException e) {
            VLog.e(TAG, "getFilterCoef failed", e);
            return 0.0f;
        }
    }

    public boolean getIsNeedFilter(String pkg) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getIsNeedFilter service = null");
            return false;
        }
        try {
            return service.getIsNeedFilter(pkg);
        } catch (RemoteException e) {
            VLog.e(TAG, "getIsNeedFilter failed", e);
            return false;
        }
    }

    public double get255ToNit(int br) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "get255ToNit service = null");
            return -1.0d;
        }
        try {
            return service.get255ToNit(br);
        } catch (Exception e) {
            VLog.e(TAG, "get255ToNit failed", e);
            return -1.0d;
        }
    }

    public int nit2Lcm(double br) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "nit2Lcm service = null");
            return -1;
        }
        try {
            return service.nit2Lcm(br);
        } catch (Exception e) {
            VLog.e(TAG, "nit2Lcm failed", e);
            return -1;
        }
    }

    public float lcm2Algo(int brightInt) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "lcm2Algo service = null");
            return -1.0f;
        }
        try {
            return service.lcm2Algo(brightInt);
        } catch (Exception e) {
            VLog.e(TAG, "lcm2Algo failed", e);
            return -1.0f;
        }
    }

    public double getMaxNit() {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getMaxNit service = null");
            return -1.0d;
        }
        try {
            return service.getMaxNit();
        } catch (RemoteException e) {
            VLog.e(TAG, "getMaxNit failed", e);
            return -1.0d;
        }
    }

    public float getNitToAlgo(double nit) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getNitToAlgo service = null");
            return -1.0f;
        }
        try {
            return service.getNitToAlgo(nit);
        } catch (RemoteException e) {
            VLog.e(TAG, "getNitToAlgo failed", e);
            return -1.0f;
        }
    }

    public int getNitToRealLcm(double nit) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getNitToRealLcm service = null");
            return -1;
        }
        try {
            return service.getNitToRealLcm(nit);
        } catch (RemoteException e) {
            VLog.e(TAG, "getNitToRealLcm failed", e);
            return -1;
        }
    }

    public boolean getIsGravityNeedRotation() {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "getIsGravityNeedRotation service = null");
            return false;
        }
        try {
            return service.getIsGravityNeedRotation();
        } catch (Exception e) {
            VLog.e(TAG, "getIsGravityNeedRotation failed", e);
            return false;
        }
    }

    public void setDeviceStateCallback(IVivoProxCali.IDeviceStateCallback callback) {
        IVivoProxCali service = getService();
        if (service == null) {
            VLog.e(TAG, "setDeviceStateCallback service = null");
            return;
        }
        try {
            service.setDeviceStateCallback(callback);
        } catch (Exception e) {
            VLog.e(TAG, "setDeviceStateCallback failed", e);
        }
    }
}
