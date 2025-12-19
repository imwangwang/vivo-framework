package com.vivo.fingerprint.ui;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.DisplayInfo;
import com.vivo.fingerprint.ui.IFingerprintUiManager;
import java.util.List;

/* loaded from: classes.dex */
public class FingerprintUiManager {
    private IFingerprintUiManager mService;

    public FingerprintUiManager(Context context, IBinder binder) {
        this.mService = IFingerprintUiManager.Stub.asInterface(binder);
    }

    public void registerFingerprintUi(IFingerprintUi callback) {
        if (this.mService != null) {
            try {
                this.mService.registerFingerprintUi(callback);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public void registerDisplayStateListener(IDisplayStateListener listener) {
        if (this.mService != null) {
            try {
                this.mService.registerDisplayStateListener(listener);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public void unregisterDisplayStateListener(IDisplayStateListener listener) {
        if (this.mService != null) {
            try {
                this.mService.unregisterDisplayStateListener(listener);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public void registerSystemKeyListener(ISystemKeyListener listener) {
        if (this.mService != null) {
            try {
                this.mService.registerSystemKeyListener(listener);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public void unregisterSystemKeyListener(ISystemKeyListener listener) {
        if (this.mService != null) {
            try {
                this.mService.unregisterSystemKeyListener(listener);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public int getCurrentLcmBrightness() {
        if (this.mService != null) {
            try {
                return this.mService.getCurrentLcmBrightness();
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
        return -1;
    }

    public int brightnessFloatToInt(float brightnessState) {
        if (this.mService != null) {
            try {
                this.mService.brightnessFloatToInt(brightnessState);
                return -1;
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
        return -1;
    }

    public float brightnessIntToFloat(int brightness) {
        if (this.mService != null) {
            try {
                this.mService.brightnessIntToFloat(brightness);
                return Float.NaN;
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
        return Float.NaN;
    }

    public boolean setTempBrightness(long displayId, float brightnessState) {
        if (this.mService != null) {
            try {
                return this.mService.setTempBrightness(displayId, brightnessState);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
        return false;
    }

    public void restoreBrightness(long displayId) {
        if (this.mService != null) {
            try {
                this.mService.restoreBrightness(displayId);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public List<WindowStatus> getWindowList() {
        if (this.mService != null) {
            try {
                return this.mService.getWindowList();
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public DisplayInfo getRealDisplayInfo(int displayId) {
        if (this.mService != null) {
            try {
                return this.mService.getRealDisplayInfo(displayId);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
        return null;
    }

    public void updateDoubleFingerprintVerifyApps(String[] doubleFingerprintVerifyApps) {
        try {
            if (this.mService != null) {
                this.mService.updateDoubleFingerprintVerifyApps(doubleFingerprintVerifyApps);
            }
        } catch (RemoteException ex) {
            throw ex.rethrowFromSystemServer();
        }
    }

    public void sendHbmStateForSensor(boolean state, boolean isScreenOn) {
        if (this.mService != null) {
            try {
                this.mService.sendHbmStateForSensor(state, isScreenOn);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    public void sendMessageForSensor(int type, int value) {
        if (this.mService != null) {
            try {
                this.mService.sendMessageForSensor(type, value);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }
}
