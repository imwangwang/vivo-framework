package com.vivo.sensor.brightness.info;

import android.util.FtFeature;
import com.android.internal.telephony.VivoRILConstants;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.info.InfoManager;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class BrightnessConfig {
    private static String TAG = "BrightnessConfig";
    private static int bootBrightness = 500;
    private static int maxLcmBrightness = VivoRILConstants.RIL_REQUEST_SET_PHB_MEM_STORAGE;
    private static int maxLcmBrightnessFold = -1;
    private static int minimumBrightness = 100;
    private static int mScreenOnWaitLux = 240;
    private static int mMtkRawLuxTime = 180;
    private static boolean isMultilevel = false;
    private static boolean isUnderProx = false;
    private static boolean isUnderLight = false;
    private static double mGameOptimizedBright = -1.0d;
    private static boolean isUseNitBrightnessBar = false;
    private static boolean isSmoothDimming = false;
    private static int mUserModifyVer = 1;
    private static boolean mCameraCurvePromotion = false;
    private static boolean isUseLearnedDarkBrightness = false;
    private static boolean mNotUseCct = false;
    private static int mVicoVersion = 1;
    private static int mDcWaterMark = -1;
    private static boolean mIsPad = false;
    private static boolean mUseLightCoverSensor = false;
    private static boolean isUseTOFSensor = false;
    private static boolean isUseMultiCct = false;
    private static boolean isLightLeak = false;
    private static boolean mRestrictRGBShotWifiDisplay = false;
    private static boolean mSupportDynamicBrightness = false;
    private static boolean mSupportWindowDrag = false;
    private static boolean mUseOriginNitCurve = false;
    private static boolean supportEnhancedLuxFilter = true;
    private static int mUseLcmSmooth = 0;
    private static boolean fingerprintHBMStopRamp = false;
    private static boolean mOtgRestrictBrightness = false;
    private static boolean mSupportDriveModeCurve = true;
    private static boolean useLightCoverTouch = false;
    private static boolean mProxcoverNoticeNewBigDate = false;
    private static boolean mSupportUnderProximityCoverNotice = false;
    private static boolean mHSSampErrLarge = false;
    private static boolean mUnSupportVico = false;
    private static boolean mShouldSendDC18 = false;

    static {
        parseFrameworkConfig();
    }

    public static int getBootBrightness() {
        if (bootBrightness == -1) {
            return 500;
        }
        return bootBrightness;
    }

    public static boolean isMultilevel() {
        return isMultilevel;
    }

    public static int maxLcmBrightness() {
        if (maxLcmBrightnessFold > 0 && InfoManager.getDeviceState() == 0) {
            return maxLcmBrightnessFold;
        }
        return maxLcmBrightness;
    }

    public static int maxLcmBrightness(int deviceState) {
        if (maxLcmBrightnessFold > 0 && deviceState == 0) {
            return maxLcmBrightnessFold;
        }
        return maxLcmBrightness;
    }

    public static boolean isUnderProx() {
        return isUnderProx;
    }

    public static boolean isUnderLight() {
        return isUnderLight;
    }

    public static boolean useSmoothDimming() {
        return isSmoothDimming;
    }

    public static int getScreenOnWaitLux() {
        return mScreenOnWaitLux;
    }

    public static int getMtkRawLuxTime() {
        return mMtkRawLuxTime;
    }

    public static float gameOptimizedBright() {
        return (float) mGameOptimizedBright;
    }

    public static boolean isUseNitBrightnessBar() {
        return isUseNitBrightnessBar;
    }

    public static int getUserModifyVer() {
        if (mUseOriginNitCurve) {
            return 3;
        }
        if (mUseOriginNitCurve || mUserModifyVer != 3) {
            return mUserModifyVer;
        }
        return 2;
    }

    public static boolean getCameraCurvePromotion() {
        return mCameraCurvePromotion;
    }

    public static boolean isUseLearnedDarkBrightness() {
        return isUseLearnedDarkBrightness;
    }

    public static boolean isNotUseCct() {
        return mNotUseCct;
    }

    public static int getVicoVersion() {
        return mVicoVersion;
    }

    public static int getDcWaterMark() {
        return mDcWaterMark;
    }

    public static boolean isPad() {
        return mIsPad;
    }

    public static boolean useLightCoverSensor() {
        return mUseLightCoverSensor;
    }

    public static boolean useTOFSensor() {
        return isUseTOFSensor;
    }

    public static boolean isUseMultiCct() {
        return isUseMultiCct;
    }

    public static boolean isLightLeak() {
        return isLightLeak;
    }

    public static boolean restrictRGBShotWifiDisplay() {
        return mRestrictRGBShotWifiDisplay;
    }

    public static boolean supportDynamicBrightness() {
        return mSupportDynamicBrightness;
    }

    public static boolean supportWindowDrag() {
        return mSupportWindowDrag;
    }

    public static boolean supportUseOriginNitCurve() {
        return mUseOriginNitCurve;
    }

    public static boolean supportEnhancedLuxFilter() {
        return supportEnhancedLuxFilter;
    }

    public static boolean useLcmSmooth() {
        return mUseLcmSmooth == 1;
    }

    public static boolean isFingerprintHBMStopRamp() {
        return fingerprintHBMStopRamp;
    }

    public static boolean otgRestrictBrightness() {
        return mOtgRestrictBrightness;
    }

    public static boolean supportDriveModeCurve() {
        return mSupportDriveModeCurve;
    }

    public static boolean useLightCoverTouch() {
        return useLightCoverTouch;
    }

    public static boolean useProxcoverNoticeNewBigDate() {
        return mProxcoverNoticeNewBigDate || mSupportUnderProximityCoverNotice;
    }

    public static boolean isHSSampErrLarge() {
        return mHSSampErrLarge;
    }

    public static boolean unSupportVico() {
        return mUnSupportVico;
    }

    public static boolean shouldSendDC18() {
        return mShouldSendDC18;
    }

    private static void parseFrameworkConfig() {
        String path = RootConfig.getFrameworkConfigPath();
        JSONObject json = ParseJsonUtil.parseJsonObj(path);
        if (json == null) {
            return;
        }
        bootBrightness = ParseJsonUtil.getKeyInt(json, "BoostBrightness");
        isMultilevel = ParseJsonUtil.getKeyInt(json, "MultilevelBright") == 1;
        maxLcmBrightness = ParseJsonUtil.getKeyInt(json, "MaxBrightness");
        maxLcmBrightnessFold = ParseJsonUtil.getKeyInt(json, "MaxBrightnessFold");
        isUnderProx = ParseJsonUtil.getKeyInt(json, "is_underproximitysensor") == 1;
        isUnderLight = ParseJsonUtil.getKeyInt(json, "UnderDisplayLight") == 1;
        mScreenOnWaitLux = ParseJsonUtil.getKeyInt(json, "ScreenOnWaitLux", 240);
        mMtkRawLuxTime = ParseJsonUtil.getKeyInt(json, "MtkRawLuxTime", 180);
        mProxcoverNoticeNewBigDate = Integer.parseInt(FtFeature.getFeatureAttribute("vivo.hardware.sensorconfig", "ProxcoverNoticeNewBigDate", "0")) == 1;
        mSupportUnderProximityCoverNotice = Integer.parseInt(FtFeature.getFeatureAttribute("vivo.hardware.sensorconfig", "supportUnderProximityCoverNotice", "0")) == 1;
        mGameOptimizedBright = ParseJsonUtil.getKeyDouble(json, "GameOptimizeBrightness");
        isUseNitBrightnessBar = ParseJsonUtil.getKeyInt(json, "IsUseNitBrightnessBar") == 1;
        isSmoothDimming = ParseJsonUtil.getKeyInt(json, "SupportSmoothDimming") == 1;
        mUserModifyVer = ParseJsonUtil.getKeyInt(json, "UserModifyVer", 1);
        mCameraCurvePromotion = ParseJsonUtil.getKeyInt(json, "CameraCurvePromotion") == 1;
        isUseLearnedDarkBrightness = ParseJsonUtil.getKeyInt(json, "IsUseLearnedDarkBrightness") == 1;
        mNotUseCct = ParseJsonUtil.getKeyInt(json, "NotUseCct") == 1;
        mVicoVersion = ParseJsonUtil.getKeyInt(json, "VicoVersion");
        mDcWaterMark = ParseJsonUtil.getKeyInt(json, "DcWaterMark");
        mIsPad = ParseJsonUtil.getKeyInt(json, "IsPad") == 1;
        mUseLightCoverSensor = ParseJsonUtil.getKeyInt(json, "mUseLightCoverSensor") == 1;
        isUseTOFSensor = ParseJsonUtil.getKeyInt(json, "UseTOFSensor") == 1;
        isUseMultiCct = ParseJsonUtil.getKeyInt(json, "UseMultiCct") == 1;
        isLightLeak = ParseJsonUtil.getKeyInt(json, "isLightLeakV2") == 1;
        mRestrictRGBShotWifiDisplay = ParseJsonUtil.getKeyInt(json, "RestrictRGBShotWifiDisplay") == 1;
        mSupportDynamicBrightness = ParseJsonUtil.getKeyInt(json, "UseDynamicBrightness") == 1;
        mSupportWindowDrag = ParseJsonUtil.getKeyInt(json, "UseWindowDrag") == 1;
        mUseOriginNitCurve = ParseJsonUtil.getKeyInt(json, "UseOriginNitCurve") == 1;
        mUseLcmSmooth = ParseJsonUtil.getKeyInt(json, "UseLcmSmooth", 0);
        fingerprintHBMStopRamp = ParseJsonUtil.getKeyInt(json, "fingerprintHBMStopRamp") == 1;
        mOtgRestrictBrightness = ParseJsonUtil.getKeyInt(json, "OtgRestrictBrightness") == 1;
        useLightCoverTouch = ParseJsonUtil.getKeyInt(json, "useLightCoverTouch") == 1;
        if (bootBrightness < 0) {
            bootBrightness = CurveConfig.nit2Lcm(110.0d);
        }
        mHSSampErrLarge = ParseJsonUtil.getKeyInt(json, "HSSampErrLarge") == 1;
        mUnSupportVico = ParseJsonUtil.getKeyInt(json, "unSupportVico") == 1;
        mShouldSendDC18 = ParseJsonUtil.getKeyInt(json, "ShouldSendDC18") == 1;
        SElog.i(TAG, "bootBrightness = " + bootBrightness + "; isMultilevel = " + isMultilevel + "; maxLcmBrightness = " + maxLcmBrightness + "; isUnderProx = " + isUnderProx + "; isUnderLight = " + isUnderLight + "; gameOptimizedBright = " + mGameOptimizedBright + "; mNotUseCct = " + mNotUseCct + "; maxLcmBrightnessFold = " + maxLcmBrightnessFold + "; mUseLightCoverSensor = " + mUseLightCoverSensor + "; isUseTOFSensor = " + isUseTOFSensor + "; isUseMultiCct = " + isUseMultiCct + "isLightLeak" + isLightLeak + "; mSupportWindowDrag = " + mSupportWindowDrag + "; mSupportDynamicBrightness = " + mSupportDynamicBrightness + "; mUseOriginNitCurve = " + mUseOriginNitCurve + "; supportEnhancedLuxFilter = " + supportEnhancedLuxFilter + "; mUseLcmSmooth = " + mUseLcmSmooth + "; RestrictRGBShotWifiDisplay = " + mRestrictRGBShotWifiDisplay + "; fingerprintHBMStopRamp" + fingerprintHBMStopRamp + "; mMtkRawLuxTime = " + mMtkRawLuxTime + "; supportDriveModeCurve = " + mSupportDriveModeCurve + "; useLightCoverTouch =" + useLightCoverTouch + "; mProxcoverNoticeNewBigDate: " + mProxcoverNoticeNewBigDate + "; mSupportUnderProximityCoverNotice: " + mSupportUnderProximityCoverNotice + "; mUnSupportVico = " + mUnSupportVico + "; mShouldSendDC18 = " + mShouldSendDC18);
    }
}
