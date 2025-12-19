package com.vivo.sensor.brightness.curve;

import android.content.Context;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;

/* loaded from: classes.dex */
public class PolicyManager {
    private static final String TAG = "AutoPolicyManager";
    private static PolicyManager mInstance = null;
    private Context mContext;
    private CurveManager mCurve;
    private boolean previousLuxLightCovered = false;

    public static synchronized PolicyManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new PolicyManager(context);
        }
        return mInstance;
    }

    private PolicyManager(Context context) {
        this.mContext = context;
        this.mCurve = CurveManager.getInstance(context);
    }

    public boolean needChangeBrightness(float lux) {
        boolean needChange;
        if (!BrightnessConfig.isUnderProx() && !BrightnessConfig.isPad()) {
            AutomaticBrightnessController.getInstance(this.mContext).notifyOverThreshold(lux <= ((float) BrightnessInfo.getDownLux()));
        }
        boolean isCover = LightCoverManager.getInstance(this.mContext).isLightCover();
        if (this.previousLuxLightCovered && !isCover) {
            this.mCurve.resetFlag();
        }
        this.previousLuxLightCovered = isCover;
        if (BrightnessInfo.getWindowStatus() && !BrightnessInfo.supportLuxChangeBrightness()) {
            needChange = false;
        } else if (!isCover) {
            needChange = this.mCurve.isOverThreshold(lux);
        } else if (lux >= BrightnessInfo.getUpLux()) {
            if (BrightnessConfig.isUnderLight()) {
                needChange = this.mCurve.isOverThreshold(lux);
            } else {
                needChange = true;
            }
        } else {
            needChange = false;
        }
        BrightnessInfo.setLightCover(isCover);
        NativeNotificationImpl.getInstance(this.mContext).notifyLightCoverState(isCover);
        return needChange && !BrightnessInfo.getUserDrag();
    }
}
