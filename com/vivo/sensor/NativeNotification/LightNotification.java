package com.vivo.sensor.NativeNotification;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
class LightNotification {
    static final String COLOUR_GAMUT_MODE_VALUE = "colour_gamut_mode_value";
    static final String DISPLAY_AUTO_CCT_MODE = "vivo_auto_eye_cct_enable";
    static final String DISPLAY_COLOR_MODE = "vivo_display_color_mode";
    static final String DISPLAY_COLOR_REVERSAL_VALUE = "accessibility_display_inversion_enabled";
    static final String DISPLAY_DC_18_PULSE = "vivo_dc_18_pulse_state";
    static final String DISPLAY_DC_1_PULSE = "vivo_dc_1_pulse_state";
    static final String DISPLAY_DC_MODE_VALUE = "vivo_dc_dimming_enabled";
    static final String DISPLAY_EYE_PROTECT = "night_display_activated";
    static final String DISPLAY_FACTORY_GAMMA_MODE = "factory_gamma_mode";
    static final String DISPLAY_PWM_STATE = "vivo_dc_dimming_pwm_state";
    static final String EM_UPDATE_DARK_CALI = "vivo_em_update_dark_cali";
    static final String MINSCREEN_STATE_SWITCH = "minscreen_state_switch";
    static final String NIGHT_MODE = "vivo_nightmode_used";
    private static final String TAG = "NativeNotification";
    private static LightNotification mInstance = null;
    private Context mContext;
    private SDCImpl mSDCImpl;
    private int mPolicy = -1;
    private int mColorReverse = 0;
    private int mDcState = 0;
    private int mOrientation = -1;
    private float mBacklight = -1.0f;
    private boolean mAutoMode = true;
    private int mTransition = 1;
    private int mLastCoverState = -1;
    private Handler mHandler = NativeNotificationManager.getNotifyHandler();

    private enum ColorMode {
        STANDARD_MODE,
        PROFESSIONAL_MODE,
        BRIGHT_MODE,
        ZEISS_MODE
    }

    public static synchronized LightNotification getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new LightNotification(context);
        }
        return mInstance;
    }

    private LightNotification(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        this.mSDCImpl = SDCImpl.getInstance(context);
    }

    void sendInitialMode() {
        try {
            int colorMode = Settings.System.getIntForUser(this.mContext.getContentResolver(), DISPLAY_COLOR_MODE, 0, ActivityManager.getCurrentUser());
            notifyDisplayColorMode(colorMode);
            int dcState = Settings.System.getIntForUser(this.mContext.getContentResolver(), DISPLAY_DC_MODE_VALUE, 0, ActivityManager.getCurrentUser());
            notifyDcState(dcState);
            int nightMode = Settings.System.getIntForUser(this.mContext.getContentResolver(), NIGHT_MODE, 0, ActivityManager.getCurrentUser());
            notifyNightMode(nightMode);
            int eyeProtect = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), "night_display_activated", 0, ActivityManager.getCurrentUser());
            notifyEyeProtectSwitch(eyeProtect);
            int colorReverse = Settings.Secure.getIntForUser(this.mContext.getContentResolver(), DISPLAY_COLOR_REVERSAL_VALUE, 0, ActivityManager.getCurrentUser());
            notifyColorReverse(colorReverse);
            SElog.i(TAG, "Initial color = " + colorMode + ";dcState = " + dcState + ";nightMode = " + nightMode + ";eyeProtect = " + eyeProtect);
        } catch (Exception e) {
            SElog.i(TAG, "sendInitialMode failed = " + e);
        }
    }

    void notifyChangeUpDown(int uplux, int downlux) {
        int[] value = {uplux, downlux};
        sendLightMessage(1, value);
    }

    void notifyDPCState(boolean z, int i) {
        if (this.mAutoMode == z && this.mPolicy == i) {
            return;
        }
        SElog.i(TAG, "autoMode = " + z + "; policy = " + i);
        sendLightMessage(4, new int[]{i, z ? 1 : 0});
        this.mAutoMode = z;
        this.mPolicy = i;
    }

    void notifyAppChange(int appSwitch) {
        int[] value = {appSwitch};
        sendLightMessage(6, value);
    }

    void notifyUnderLightBrightness(int backlight, int native_backlight) {
        if (this.mBacklight == native_backlight) {
            return;
        }
        if (backlight < BrightnessConfig.getDcWaterMark() && backlight > 0 && this.mDcState == 1) {
            backlight = BrightnessConfig.getDcWaterMark();
            native_backlight = BrightnessConfig.getDcWaterMark();
            SElog.i(TAG, "backlight = " + backlight + "; BrightnessConfig.getDcWaterMark() = " + BrightnessConfig.getDcWaterMark() + "; mDcState: " + this.mDcState);
        }
        int[] value = {backlight, native_backlight};
        sendLightMessage(7, value);
        this.mBacklight = native_backlight;
    }

    void notifyDisplayColorMode(int colorMode) {
        if (colorMode >= ColorMode.STANDARD_MODE.ordinal() && colorMode <= ColorMode.ZEISS_MODE.ordinal()) {
            int[] value = {colorMode};
            sendLightMessage(9, value);
        }
        SElog.i(TAG, "notifyDisplayColorMode = " + colorMode);
    }

    void notifyEyeProtectSwitch(int enable) {
        int[] value = {enable};
        sendLightMessage(10, value);
        SElog.i(TAG, "notifyEyeProtectSwitch = " + enable);
    }

    void notifyColorReverse(int colorReverse) {
        this.mColorReverse = colorReverse;
        notifyDcState(this.mDcState);
    }

    void notifyDcState(int state) {
        this.mDcState = state;
        if (state == 1 && this.mColorReverse == 1) {
            state = 0;
        }
        int[] value = {state};
        sendLightMessage(11, value);
        SElog.i(TAG, "notifyDcState = " + state);
    }

    void notifyNightMode(int mode) {
        int[] value = {mode};
        sendLightMessage(12, value);
        SElog.i(TAG, "notifyNightMode = " + mode);
    }

    void oritationChanged(int orientation) {
        if (orientation != this.mOrientation) {
            this.mOrientation = orientation;
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyOrientation(orientation);
            }
            notifyOrientation(orientation);
        }
    }

    void notifyOrientation(int orient) {
        int[] value = {orient};
        sendLightMessage(13, value);
        SElog.i(TAG, "notifyOrientation = " + orient);
    }

    void notifyUnderLightTouchSs(int touch_ss) {
        int[] value = {touch_ss};
        sendLightMessage(14, value);
        SElog.i(TAG, "touch_ss = " + touch_ss);
    }

    public void notifyTransition(int oriStatus) {
        int status = oriStatus;
        if (this.mPolicy == 0) {
            status = 1;
        }
        SElog.i(TAG, "transition original = " + oriStatus + "final = " + status + "; policy = " + this.mPolicy);
        if (status == this.mTransition) {
            return;
        }
        int[] value = {status};
        sendLightMessage(15, value);
        this.mTransition = status;
        BrightnessInfo.setTransitionStatus(status);
    }

    public void notifyScreenshotForCCT(boolean z) {
        sendLightMessage(16, new int[]{z ? 1 : 0});
    }

    public void userPresent() {
        int[] value = {17};
        sendLightMessage(17, value);
    }

    public void notifyDeviceState(int state) {
        int[] value = {state};
        sendLightMessage(19, value);
    }

    void notifyAlsException(int isAlsException) {
        int[] value = {isAlsException};
        sendLightMessage(20, value);
        SElog.i(TAG, "notifyAlsException isAlsException = " + isAlsException);
    }

    public void notifyScreenDpi(int screenDpi) {
        int[] value = {screenDpi};
        sendLightMessage(21, value);
    }

    public void notifyGammaMode(int gammaMode) {
        int[] value = {gammaMode};
        sendLightMessage(22, value);
    }

    public void notifyStatusBarChange() {
        int[] value = {1};
        sendLightMessage(23, value);
    }

    public void notifyXdrRealBrightness(int br) {
        int[] value = {br};
        sendLightMessage(24, value);
    }

    public void notifyEmUpdateDarkCali(int state) {
        int[] value = {state};
        sendLightMessage(25, value);
        SElog.i(TAG, "notifyEmUpdateDarkCali state = " + state);
    }

    public void notifyMinscreenState(int state) {
        int[] value = {state};
        sendLightMessage(26, value);
        SElog.i(TAG, "notifyMinscreenState state = " + state);
    }

    public void notifyEmTestScreenShot(int state) {
        int[] value = {state};
        sendLightMessage(27, value);
        SElog.i(TAG, "notifyEmTestScreenShot = " + state);
    }

    public void notifyScreenHop(int state) {
        int[] value = {state};
        sendLightMessage(28, value);
        SElog.i(TAG, "notifyScreenHop = " + state);
    }

    public void notifyLightCoverState(boolean z) {
        if (z == this.mLastCoverState) {
            return;
        }
        sendLightMessage(29, new int[]{z ? 1 : 0});
        this.mLastCoverState = z ? 1 : 0;
        SElog.i(TAG, "notifyLightCoverState = " + (z ? 1 : 0));
    }

    public void notifyWifiDisplayState(int state) {
        int[] value = {state};
        sendLightMessage(30, value);
        SElog.i(TAG, "notifyWifiDisplayState = " + state);
    }

    public void notifyDcDimmingPWMState(int state) {
        int[] value = {state};
        sendLightMessage(31, value);
        SElog.i(TAG, "notifyDcDimmingPWMState = " + state);
    }

    private void sendLightMessage(int pos, int[] value) {
        Message msg = this.mHandler.obtainMessage(2);
        msg.arg1 = pos;
        msg.obj = value;
        this.mHandler.sendMessage(msg);
    }
}
