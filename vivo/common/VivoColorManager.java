package vivo.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import java.util.ArrayList;
import java.util.List;
import vivo.common.IVivoColorManager;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoColorManager extends AbsVivoColorManager {
    private static final String TAG = "VivoColorManager";
    private static IVivoColorManager mService = null;

    public VivoColorManager() {
        if (mService == null) {
            IBinder mBinder = ServiceManager.getService("vivo_color_manager_service");
            if (mBinder == null) {
                VSlog.e(TAG, "fail to get vivo_color_manager_service");
            } else {
                mService = IVivoColorManager.Stub.asInterface(mBinder);
                VSlog.d(TAG, "get vivo_color_manager_service ok");
            }
        }
    }

    public boolean setEyeProtection(int temperature) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setEyeProtection: " + temperature);
            return mService.setEyeProtection(temperature);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getEyeProtection() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return -1;
        }
        try {
            int temperature = mService.getEyeProtection();
            VSlog.d(TAG, "getEyeProtection: " + temperature);
            return temperature;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setColorTemperature(int temperature) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setColorTemperature: " + temperature);
            return mService.setColorTemperature(temperature);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getColorTemperature() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return -1;
        }
        try {
            int temperature = mService.getColorTemperature();
            VSlog.d(TAG, "getColorTemperature: " + temperature);
            return temperature;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setEyeProtectionPreview(int temperature, boolean previewing) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setEyeProtectionPreview: previewing=" + previewing + ", temperature=" + temperature);
            return mService.setEyeProtectionPreview(temperature, previewing);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setEyeProtectionEnabled(boolean enable) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setEyeProtectionEnabled: " + enable);
            return mService.setEyeProtectionEnabled(enable);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setVicoSleepTempEnabled(boolean enable) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setVicoSleepTempEnabled: " + enable);
            return mService.setVicoSleepTempEnabled(enable);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setVicoTempMode(int vicomode) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setVicoTempMode: " + vicomode);
            return mService.setVicoTempMode(vicomode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean isVicoSleepTempEnabled() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            boolean enable = mService.isVicoSleepTempEnabled();
            VSlog.d(TAG, "isVicoSleepTempEnabled: " + enable);
            return enable;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean isVicoSleepTempEffect() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            boolean enable = mService.isVicoSleepTempEffect();
            VSlog.d(TAG, "isVicoSleepTempEffect: " + enable);
            return enable;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getVicoTempMode() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return -1;
        }
        try {
            int vicomode = mService.getVicoTempMode();
            VSlog.d(TAG, "getVicoTempMode: " + vicomode);
            return vicomode;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setColorMode(int colorMode, int from) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setColorMode: mode=" + colorMode + ", from=" + from);
            return mService.setColorMode(colorMode, from);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getColorMode() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return -1;
        }
        try {
            int colorMode = mService.getColorMode();
            VSlog.d(TAG, "getColorMode: " + colorMode);
            return colorMode;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setDisplayColor(int color, int compositionColorMode) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            VSlog.d(TAG, "setDisplayColor: color=" + color + ", compositionColorMode=" + compositionColorMode);
            return mService.setDisplayColor(color, compositionColorMode);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public float getWindowBrightness(String name) {
        if (mService == null) {
            return 1.0f;
        }
        try {
            return mService.getWindowBrightness(name);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void setWindowBrightness(String name, float brightness, int duration, int animationId, IWindowBrightnessCallback callback) {
        if (mService == null) {
            return;
        }
        try {
            mService.setWindowBrightness(name, brightness, duration, animationId, callback);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void cancelWindowBrightnessAnimation(String name) {
        if (mService == null) {
            return;
        }
        try {
            mService.cancelWindowBrightnessAnimation(name);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public void endWindowBrightnessAnimation(String name) {
        if (mService == null) {
            return;
        }
        try {
            mService.endWindowBrightnessAnimation(name);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setColorTemperatureCoordinate(float x, float y) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            return mService.setColorTemperatureCoordinate(x, y);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public float[] getColorTemperatureCoordinate() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            float[] coordinate = {-1.0f, -1.0f};
            return coordinate;
        }
        try {
            return mService.getColorTemperatureCoordinate();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setColorTemperatureType(int type) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            return mService.setColorTemperatureType(type);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int getColorTemperatureType() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return -1;
        }
        try {
            return mService.getColorTemperatureType();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean isWideColorGamutSupport() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            return mService.isWideColorGamutSupport();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean setPanelStateFromSDA(int state) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            return mService.setPanelStateFromSDA(state);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean isVdsColorManagementSupport() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return false;
        }
        try {
            return mService.isVdsColorManagementSupport();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public ArrayList<String> getColorManagerWhiteList() {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            return null;
        }
        try {
            List<String> colorManagerWhiteList = mService.getColorManagerWhiteList();
            ArrayList<String> packagelist = new ArrayList<>();
            if (colorManagerWhiteList != null) {
                packagelist.addAll(colorManagerWhiteList);
            }
            return packagelist;
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public int[] getPersonalBrightnessTestPic(int testResult) {
        if (mService == null) {
            VSlog.e(TAG, "vivo_color_manager_service is null");
            int[] ret = {-1, -1};
            return ret;
        }
        try {
            return mService.getPersonalBrightnessTestPic(testResult);
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }
}
