package com.vivo.fingerprint.internal.util;

import android.app.AppGlobals;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.IPackageManager;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.hardware.input.InputManager;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemClock;
import android.os.SystemVibrator;
import android.os.UserManager;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.DisplayInfo;
import android.view.KeyEvent;
import android.view.WindowManagerGlobal;
import android.view.blur.BlurMaterial;
import android.window.ScreenCapture;
import com.android.internal.app.IBatteryStats;
import com.android.internal.widget.LockPatternUtils;
import com.vivo.common.utils.VLog;
import com.vivo.fingerprint.ui.FingerprintUiManager;
import com.vivo.framework.vperf.VivoPerfManager;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.implement.SensorConfig;
import vivo.app.VivoFrameworkFactory;
import vivo.app.epm.ExceptionPolicyManager;
import vivo.common.AbsLcmBrightnessInterface;

/* loaded from: classes.dex */
public final class InternalUtils {
    public static final int STRONG_AUTH_REQUIRED_AFTER_CONVENIENCE_LEVEL_TIMEOUT = 8192;
    public static final int STRONG_AUTH_REQUIRED_AFTER_VERIFY_CREDENTIAL_SUCCESSFULLY = 4096;
    private static final String TAG = "F/InternalUtils";
    public static final boolean IS_DEBUGGABLE = Build.IS_DEBUGGABLE;
    private static final VibrationAttributes FINGERPRINT_SONFICATION_ATTRIBUTES = VibrationAttributes.createForUsage(65);

    public static void setTouchGestureState(int state) {
        VivoFrameworkFactory vf = VivoFrameworkFactory.getFrameworkFactoryImpl();
        if (vf != null) {
            vf.getTouchScreenManager().TouchscreenSetFingerGestureSwitch(state);
        }
    }

    public static void setTouchScreenForFingerprint(boolean supportUD, int fingerprintUnlockEnabled) {
        VivoFrameworkFactory vf = VivoFrameworkFactory.getFrameworkFactoryImpl();
        if (vf != null) {
            vf.getTouchScreenManager().touchScreenSetFingerprint(supportUD, fingerprintUnlockEnabled);
        }
    }

    public static void reportKey(int keyCode) {
        InputManager im = InputManager.getInstance();
        long now = SystemClock.uptimeMillis();
        KeyEvent downEvent = new KeyEvent(now, now, 0, keyCode, 0, 0, -1, 0, 8, BlurMaterial.COMMON_WIDGET_MATERIAL_DARK_7);
        KeyEvent upEvent = KeyEvent.changeAction(downEvent, 1);
        im.injectInputEvent(downEvent, 0);
        im.injectInputEvent(upEvent, 0);
    }

    public static int setPerfInLowPowerMode(int what, int action) {
        IBinder batteryService = ServiceManager.getService("batterystats");
        if (batteryService == null) {
            VLog.w(TAG, "no battery service!");
            return -1;
        }
        IBatteryStats batteryStats = IBatteryStats.Stub.asInterface(batteryService);
        try {
            int ret = batteryStats.notePem(what, action, 504);
            return ret;
        } catch (RemoteException e) {
            VLog.w(TAG, "notePem failed: ", e);
            return -1;
        }
    }

    public static boolean setFingerprintIconRect(int left, int top, int right, int bottom) {
        try {
            WindowManagerGlobal.getWindowManagerService().setFingerprintIconRect(left, top, right, bottom);
            return true;
        } catch (RemoteException e) {
            VLog.w(TAG, "setFingerprintIconRect failed!", e);
            return false;
        }
    }

    public static void noLongerRequireStrongAuth(LockPatternUtils lpu, int flag, int userId) {
        lpu.noLongerRequireStrongAuth(flag, userId);
    }

    public static int getDoubleAppUserId(Context context) {
        UserManager userManager = (UserManager) context.getSystemService("user");
        return userManager.getDoubleAppUserId();
    }

    public static Object perfLockAcquire(int duration, int[] params) {
        VivoPerfManager handle = new VivoPerfManager();
        handle.perfLockAcquire(duration, params);
        return handle;
    }

    public static void perfLockRelease(Object handle) throws RemoteException {
        if (handle instanceof VivoPerfManager) {
            ((VivoPerfManager) handle).perfLockRelease();
        }
    }

    public static DisplayInfo getRealDisplayInfo(Context context, int displayId) {
        FingerprintUiManager fuim = (FingerprintUiManager) context.getSystemService(FingerprintUiManager.class);
        if (fuim != null) {
            return fuim.getRealDisplayInfo(displayId);
        }
        return null;
    }

    public static int getMaxBrightness() {
        return BrightnessImpl.maxLcmBrightness();
    }

    public static float lcm2Algo(int lcmBacklight) {
        return SensorConfig.lcm2Algo(lcmBacklight);
    }

    public static int mapToLcmBrightness(int backlight) {
        return AbsLcmBrightnessInterface.getInstance().mapToLcmBrightness(backlight);
    }

    public static void enableIrisStates(boolean enable, int backlight) {
        AbsLcmBrightnessInterface.getInstance().setIrisStateForUD(enable, backlight);
    }

    public static int mapSmoothBrightnessToRealBrightness(int backlight) {
        return AbsLcmBrightnessInterface.getInstance().mapSmoothBrightnessToRealBrightness(backlight);
    }

    public static void setSmoothBrightnessEnable(boolean enable, int backlight) {
        AbsLcmBrightnessInterface.getInstance().setSmoothBrightnessEnable(enable, backlight);
    }

    public static Bitmap snapshotCap(int x, int y, int w, int h) {
        ScreenCapture.CaptureArgs captureArgs = new ScreenCapture.CaptureArgs.Builder().setSourceCrop(new Rect(x, y, w, h)).setFrameScale(1.0f, 1.0f).setCaptureSecureLayers(true).setAllowProtected(true).build();
        ScreenCapture.SynchronousScreenCaptureListener syncCaptureListener = ScreenCapture.createSyncCaptureListener();
        try {
            WindowManagerGlobal.getWindowManagerService().captureDisplayExcludeLayers(0, captureArgs, syncCaptureListener, new String[0]);
        } catch (Exception e) {
            VLog.w(TAG, "captureDisplayExcludeLayers failed!", e);
        }
        ScreenCapture.ScreenshotHardwareBuffer buffer = syncCaptureListener.getBuffer();
        Bitmap screenShot = buffer == null ? null : buffer.asBitmap();
        if (screenShot == null) {
            VLog.d(TAG, "screenShot is null");
            return null;
        }
        screenShot.setHasAlpha(false);
        VLog.d(TAG, "snapshot success!!!");
        return screenShot;
    }

    public static void setComponentEnableAsUser(String tag, Context context, Class<?> cls, boolean enable, int userId) {
        IPackageManager pm = AppGlobals.getPackageManager();
        ComponentName cn = new ComponentName(context, cls);
        try {
            int currentEnableState = pm.getComponentEnabledSetting(cn, userId);
            int i = 1;
            boolean currentEnable = currentEnableState == 1;
            String str = "enable";
            if (currentEnable != enable) {
                StringBuilder sbAppend = new StringBuilder().append("user: ").append(userId);
                if (!enable) {
                    str = "disable";
                }
                VLog.i(tag, sbAppend.append(str).append(" ").append(cls.getSimpleName()).append(", current: ").append(currentEnableState).toString());
                if (!enable) {
                    i = 2;
                }
                pm.setComponentEnabledSetting(cn, i, 1, userId, context.getPackageName());
            } else {
                StringBuilder sbAppend2 = new StringBuilder().append("user: ").append(userId).append(" no need ");
                if (!enable) {
                    str = "disable";
                }
                VLog.i(tag, sbAppend2.append(str).append(" ").append(cls.getSimpleName()).append(", current: ").append(currentEnableState).toString());
            }
        } catch (RemoteException | IllegalArgumentException e) {
            VLog.e(tag, "setComponentEnabledSetting failed", e);
        }
    }

    public static void vibrateAuthFailed(Vibrator vibrator, VibrationEffect errorVibrationEffect) {
        if (vibrator == null || errorVibrationEffect == null) {
            VLog.w(TAG, "vibrateAuthFailed null , vibrator = " + vibrator + " , errorVibrationEffect = " + errorVibrationEffect);
        } else {
            VLog.i(TAG, "vibrateAuthFailed");
            vibrator.vibrate(errorVibrationEffect, FINGERPRINT_SONFICATION_ATTRIBUTES);
        }
    }

    public static void vibrateAuthSuccess(Vibrator vibrator, VibrationEffect successVibrationEffect) {
        if (vibrator == null || successVibrationEffect == null) {
            VLog.w(TAG, "vibrateAuthSuccess null , vibrator = " + vibrator + " , successVibrationEffect = " + successVibrationEffect);
        } else {
            VLog.i(TAG, "vibrateAuthSuccess");
            vibrator.vibrate(successVibrationEffect, FINGERPRINT_SONFICATION_ATTRIBUTES);
        }
    }

    public static void vibratePro(Vibrator vibrator, int effectId) {
        if (vibrator == null) {
            VLog.w(TAG, "vibrator is null");
            return;
        }
        if (vibrator instanceof SystemVibrator) {
            try {
                long playMillis = ((SystemVibrator) vibrator).vibratorPro(effectId);
                VLog.i(TAG, "vibratorPro effect will play after " + playMillis + " millis");
            } catch (Exception e) {
                VLog.e(TAG, "vibratePro failed", e);
            }
        }
    }

    public static void reportEvent(int eventType, long timestamp, ContentValues content) {
        ExceptionPolicyManager.getInstance().reportEvent(eventType, timestamp, content);
    }
}
