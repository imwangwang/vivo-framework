package com.vivo.fingerprint;

/* loaded from: classes.dex */
public class FingerprintBacklightController {
    private static final String TAG = "FingerprintBacklightController";
    private boolean mBlackOverlayShown;
    private float mCurBacklight;
    private boolean mDeviceFold;
    private boolean mHasAodBacklight;

    public void onBlackOverlayShown(boolean shown) {
        debug("shown: " + shown + ", mHasAodBacklight:" + this.mHasAodBacklight, new Object[0]);
        this.mBlackOverlayShown = shown;
        if (!shown && this.mHasAodBacklight) {
            setNodeBacklight(0, 0, this.mDeviceFold);
        }
    }

    public void onSystemSetBacklight(long displayId, int state, float brightness) {
        if (displayId != 0) {
            return;
        }
        if ((this.mCurBacklight <= 0.0f && brightness > 0.0f) || (this.mCurBacklight > 0.0f && brightness <= 0.0f)) {
            debug("brightness: " + brightness + ", mCurBacklight:" + this.mCurBacklight, new Object[0]);
        }
        this.mCurBacklight = brightness;
        if (this.mHasAodBacklight) {
            if (brightness > 0.0f || state != 2) {
                info("release mHasAodBacklight", new Object[0]);
                this.mHasAodBacklight = false;
            }
        }
    }

    public void setNodeBacklight(int reason, int backlight, boolean deviceFold) {
        this.mDeviceFold = deviceFold;
        debug("setNodeBacklight r:" + reasonToString(reason) + ", bl:" + backlight + ", black:" + this.mBlackOverlayShown, new Object[0]);
        switch (reason) {
            case 0:
                this.mHasAodBacklight = false;
                PowerUtils.setNodeBacklight(backlight, deviceFold);
                break;
            case 1:
                this.mHasAodBacklight = true;
                PowerUtils.setNodeBacklight(backlight, deviceFold);
                break;
            case 2:
                this.mHasAodBacklight = true;
                PowerUtils.sendLcmToSetBl(deviceFold);
                break;
            case 3:
                PowerUtils.setNodeBacklight(backlight, deviceFold);
                this.mHasAodBacklight = false;
                break;
            case 4:
                this.mHasAodBacklight = false;
                PowerUtils.closeHbmAndSetLights(backlight);
                break;
        }
    }

    public static String reasonToString(int reason) {
        switch (reason) {
            case 0:
                return "zero bl";
            case 1:
                return "aod bl";
            case 2:
                return "send aod bl";
            case 3:
                return "unlock bl";
            case 4:
                return "close hbm and set bl";
            default:
                return Integer.toString(reason);
        }
    }

    private static void debug(String format, Object... args) {
        Slog.debug(TAG, String.format(format, args));
    }

    private static void info(String format, Object... args) {
        Slog.info(TAG, String.format(format, args));
    }

    private static void warning(String format, Object... args) {
        Slog.warning(TAG, String.format(format, args));
    }

    private static void error(String format, Object... args) {
        Slog.error(TAG, String.format(format, args));
    }
}
