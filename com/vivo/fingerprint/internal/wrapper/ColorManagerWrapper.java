package com.vivo.fingerprint.internal.wrapper;

import android.content.Context;
import com.vivo.common.utils.VLog;
import vivo.common.AbsVivoColorManager;

/* loaded from: classes.dex */
public final class ColorManagerWrapper {
    public static final int COLOR_MODE_STANDARD = 0;
    private static final String TAG = "F/ColorManagerWrapper";
    private AbsVivoColorManager mColorManager;

    public ColorManagerWrapper(Context context) {
        this.mColorManager = AbsVivoColorManager.getInstance(context);
    }

    public boolean setEyeProtectionEnabled(boolean enabled) {
        if (this.mColorManager == null) {
            VLog.d(TAG, "not initialized");
            return false;
        }
        return this.mColorManager.setEyeProtectionEnabled(enabled);
    }

    public boolean setColorMode(int colorMode) {
        if (this.mColorManager == null) {
            VLog.d(TAG, "not initialized");
            return false;
        }
        return this.mColorManager.setColorMode(colorMode, 1);
    }

    public int getColorMode() {
        if (this.mColorManager == null) {
            return 0;
        }
        return this.mColorManager.getColorMode();
    }
}
