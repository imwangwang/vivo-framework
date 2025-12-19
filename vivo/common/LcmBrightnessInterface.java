package vivo.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import vivo.common.ILcmBrightnessInterface;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class LcmBrightnessInterface extends AbsLcmBrightnessInterface {
    private static final String TAG = "LcmBrightnessInterface";
    private static ILcmBrightnessInterface mService = null;

    private void getLcmBrightnessInterfaceService() {
        IBinder mBinder = ServiceManager.getService("vivo_lcm_brightness_service");
        if (mBinder == null) {
            VSlog.e(TAG, "fail to get lcm_brightness_service");
        } else {
            mService = ILcmBrightnessInterface.Stub.asInterface(mBinder);
            VSlog.d(TAG, "get lcm_brightness_service ok");
        }
    }

    public LcmBrightnessInterface() {
        if (mService == null) {
            getLcmBrightnessInterfaceService();
        }
    }

    public boolean setIrisStateForUD(boolean bEnable, int brightness) {
        if (mService == null) {
            return false;
        }
        try {
            return mService.setIrisStateForUD(bEnable, brightness);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setSmoothBrightnessState:" + e);
            return false;
        }
    }

    public boolean setIrisBrightness(int brightness, int brightnessMode) {
        if (mService == null) {
            return false;
        }
        try {
            return mService.setIrisBrightness(brightness, brightnessMode);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setIrisBrightness:" + e);
            return false;
        }
    }

    public boolean setIrisBrightnessV2(int brightness, int brightnessMode) {
        if (mService == null) {
            return false;
        }
        try {
            return mService.setIrisBrightnessV2(brightness, brightnessMode);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setIrisBrightnessV2:" + e);
            return false;
        }
    }

    public int mapToLcmBrightness(int brightness) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.mapToLcmBrightness(brightness);
        } catch (RemoteException e) {
            VSlog.e(TAG, "mapToLcmBrightness:" + e);
            return -1;
        }
    }

    public int mapToIrisBrightness(int brightness) {
        if (mService == null) {
            return -1;
        }
        try {
            return mService.mapToIrisBrightness(brightness);
        } catch (RemoteException e) {
            VSlog.e(TAG, "mapToIrisBrightness:" + e);
            return -1;
        }
    }

    public int mapSmoothBrightnessToRealBrightness(int brightness) {
        if (mService == null) {
            VSlog.e(TAG, "Service is null ");
            return -1;
        }
        try {
            return mService.mapSmoothBrightnessToRealBrightness(brightness);
        } catch (RemoteException e) {
            VSlog.e(TAG, "mapSmoothBrightnessToRealBrightness:" + e);
            return -1;
        }
    }

    public void setSmoothBrightnessEnable(boolean enable, int brightness) {
        if (mService == null) {
            VSlog.e(TAG, "Service is null ");
            return;
        }
        try {
            mService.setSmoothBrightnessEnable(enable, brightness);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setSmoothBrightnessEnable:" + e);
        }
    }

    public boolean setBrightnessPolicyLimitPercent(float limitPercent) {
        if (mService == null) {
            VSlog.e(TAG, "Service is null ");
            return false;
        }
        try {
            return mService.setBrightnessPolicyLimitPercent(limitPercent);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setBrightnessPolicyLimitPercent:" + e);
            return false;
        }
    }

    public boolean setBrightnessPolicyLimitPercentV2(float limitPercent, String rules) {
        if (mService == null) {
            VSlog.e(TAG, "Service is null ");
            return false;
        }
        try {
            return mService.setBrightnessPolicyLimitPercentV2(limitPercent, rules);
        } catch (RemoteException e) {
            VSlog.e(TAG, "setBrightnessPolicyLimitPercentV2:" + e);
            return false;
        }
    }

    public int getBrightnessPolicyPercent(int brightnessNit, int envLux) {
        if (mService == null) {
            getLcmBrightnessInterfaceService();
            if (mService == null) {
                VSlog.e(TAG, "Service is null ");
                return 0;
            }
        }
        try {
            return mService.getBrightnessPolicyPercent(brightnessNit, envLux);
        } catch (RemoteException e) {
            VSlog.e(TAG, "getBrightnessPolicyPercent:" + e);
            return 0;
        }
    }
}
