package com.vivo.sensor.proximity;

import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.RootConfig;
import java.util.ArrayList;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ProxConfig {
    private static String TAG = "ProxConfig";
    private static boolean mUseOpticsCali = false;
    private static boolean mUseCCTCali = false;
    private static boolean mUseFrontCCTCali = false;
    private static boolean mUseLightCali = false;
    private static boolean mUseMagCali = false;
    private static boolean mDoubleUnderProx = false;
    private static boolean mSingleUnderProx = false;
    private static boolean mDoubleScreenUnderProx = false;
    private static boolean mUseSectionCali = false;
    private static boolean mSectionCaliWriteBackToNv = false;
    private static boolean mSendPsOffset = false;
    private static int mExpectPsOffsetValue = -1;
    private static int mDefaultLongBaseValueFrontValue = 4000;
    private static int mDefaultLongBaseValueBackValue = 4000;
    private static int mDefaultShortBaseValueFrontValue = 8000;
    private static int mDefaultShortBaseValueBackValue = 8000;
    private static int mDefaultBaseLowValue = 4000;
    private static int mDefaultBaseValue = 300;
    private static int mSendNVDelay = 2000;
    private static boolean mScreenOnProxTempCali = false;
    private static boolean mDriverProxTempCali = true;
    private static boolean mDecreaseProxBaseValue = false;
    private static boolean mEllipseUltra = false;
    private static int mPositiveForegroundDelayTime = 0;
    private static ArrayList<Integer> mPositiveSuspendDelayTime = new ArrayList<>();
    private static ArrayList<Integer> mPositiveBackgroundDelayTime = new ArrayList<>();
    private static String[] mProxDelayAppList = {"com.systec.umeeting", VivoWifiViewUtil.TXMEET.PKG_TENGXUNFUIYI, VivoWifiViewUtil.WEIXIN.PKG_WEIXIN, "com.tencent.mobileqq"};

    static {
        parseSensorCaliConfig();
        parseSensorFrameworkConfig();
    }

    public static boolean isUseOpticsCali() {
        return mUseOpticsCali;
    }

    public static boolean isUseCCTCali() {
        return mUseCCTCali;
    }

    public static boolean isUseFrontCctCali() {
        return mUseFrontCCTCali;
    }

    public static boolean isUseMagCali() {
        return mUseMagCali;
    }

    public static boolean isUseLightCali() {
        return mUseLightCali;
    }

    public static boolean isDoubleUnderProx() {
        return mDoubleUnderProx;
    }

    public static boolean isSingleUnderProx() {
        return mSingleUnderProx;
    }

    public static boolean isDoubleScreenUnderProx() {
        return mDoubleScreenUnderProx;
    }

    public static boolean isSectionCaliWriteBackToNv() {
        return mSectionCaliWriteBackToNv;
    }

    public static boolean isUseSectionCali() {
        return mUseSectionCali;
    }

    public static boolean isSendPsOffset() {
        return mSendPsOffset;
    }

    public static boolean isScreenOnProxTempCali() {
        return mScreenOnProxTempCali;
    }

    public static boolean isDriverProxTempCali() {
        return mDriverProxTempCali;
    }

    public static boolean decreaseProxBaseValue() {
        return mDecreaseProxBaseValue;
    }

    public static int getExpectPsOffsetValue() {
        return mExpectPsOffsetValue;
    }

    public static int getDefaultLongBaseValueFrontValue() {
        return mDefaultLongBaseValueFrontValue;
    }

    public static int getDefaultLongBaseValueBackValue() {
        return mDefaultLongBaseValueBackValue;
    }

    public static int getDefaultShortBaseValueFrontValue() {
        return mDefaultShortBaseValueFrontValue;
    }

    public static int getDefaultShortBaseValueBackValue() {
        return mDefaultShortBaseValueBackValue;
    }

    public static int getDefaultBaseLowValue() {
        return mDefaultBaseLowValue;
    }

    public static int getDefaultBaseValue() {
        return mDefaultBaseValue;
    }

    public static int getSendNVDelay() {
        return mSendNVDelay;
    }

    public static int getPositiveForegroundDelayTime() {
        return mPositiveForegroundDelayTime;
    }

    public static int getPositiveSuspendDelayTime(int pos) {
        if (mPositiveSuspendDelayTime.size() < 3) {
            return 0;
        }
        return mPositiveSuspendDelayTime.get(Math.max(0, Math.min(3, pos))).intValue();
    }

    public static int getPositiveBackgroundDelayTime(int pos) {
        if (mPositiveBackgroundDelayTime.size() < 3) {
            return 0;
        }
        return mPositiveBackgroundDelayTime.get(Math.max(0, Math.min(3, pos))).intValue();
    }

    public static boolean supportJsonDelayTime() {
        if (mPositiveBackgroundDelayTime.size() == 3 && mPositiveSuspendDelayTime.size() == 3) {
            return true;
        }
        return false;
    }

    public static boolean isEllipseUltra() {
        return mEllipseUltra;
    }

    public static String[] getProxDelayAppList() {
        return mProxDelayAppList;
    }

    private static void parseSensorCaliConfig() {
        try {
            String path = RootConfig.getProximityCaliPath();
            JSONObject jsonObj = ParseJsonUtil.parseJsonObj(path);
            if (jsonObj == null) {
                return;
            }
            boolean z = true;
            mUseOpticsCali = ParseJsonUtil.getKeyInt(jsonObj, "UseOpticsCali", 0) == 1;
            mUseCCTCali = ParseJsonUtil.getKeyInt(jsonObj, "UseCCTCali", 0) == 1;
            mUseFrontCCTCali = ParseJsonUtil.getKeyInt(jsonObj, "UseFrontCCTCali", 0) == 1;
            mUseMagCali = ParseJsonUtil.getKeyInt(jsonObj, "UseMagCali", 0) == 1;
            mDoubleUnderProx = ParseJsonUtil.getKeyInt(jsonObj, "DoubleUnderProx", 0) == 1;
            mSingleUnderProx = ParseJsonUtil.getKeyInt(jsonObj, "SingleUnderProx", 0) == 1;
            mUseLightCali = ParseJsonUtil.getKeyInt(jsonObj, "UseLightCali", 0) == 1;
            mDoubleScreenUnderProx = ParseJsonUtil.getKeyInt(jsonObj, "DoubleScreenUnderProx", 0) == 1;
            mUseSectionCali = ParseJsonUtil.getKeyInt(jsonObj, "UseSectionCali", 0) == 1;
            mSectionCaliWriteBackToNv = ParseJsonUtil.getKeyInt(jsonObj, "SectionCaliWriteBackToNv", 0) == 1;
            if (ParseJsonUtil.getKeyInt(jsonObj, "SendPsOffset", 0) != 1) {
                z = false;
            }
            mSendPsOffset = z;
            mExpectPsOffsetValue = ParseJsonUtil.getKeyInt(jsonObj, "ExpectPsOffsetValue", -1);
            mDefaultLongBaseValueFrontValue = ParseJsonUtil.getKeyInt(jsonObj, "DefaultLongBaseValueFrontValue", 4000);
            mDefaultLongBaseValueBackValue = ParseJsonUtil.getKeyInt(jsonObj, "DefaultLongBaseValueBackValue", 4000);
            mDefaultShortBaseValueFrontValue = ParseJsonUtil.getKeyInt(jsonObj, "DefaultShortBaseValueFrontValue", 8000);
            mDefaultLongBaseValueBackValue = ParseJsonUtil.getKeyInt(jsonObj, "DefaultShortBaseValueBackValue", 8000);
            mDefaultBaseLowValue = ParseJsonUtil.getKeyInt(jsonObj, "DefaultBaseLowValue", 4000);
            mSendNVDelay = ParseJsonUtil.getKeyInt(jsonObj, "SendNVDelay", 2000);
            mDefaultBaseValue = ParseJsonUtil.getKeyInt(jsonObj, "DefaultBaseValue", 300);
            mPositiveForegroundDelayTime = ParseJsonUtil.getKeyInt(jsonObj, "ProxPositiveForeGroundDelayTime", 0);
            ParseJsonUtil.getInts(jsonObj, "ProxPositiveSuspendDelayTime", mPositiveSuspendDelayTime);
            ParseJsonUtil.getInts(jsonObj, "ProxPositiveBackGroundDelayTime", mPositiveBackgroundDelayTime);
            SElog.d(TAG, "mUseOpticsCali = " + mUseOpticsCali + "; mDoubleUnderProx = " + mDoubleUnderProx + "; mSingleUnderProx = " + mSingleUnderProx + "; mUseSectionCali = " + mUseSectionCali + "; mSectionCaliWriteBackToNv = " + mSectionCaliWriteBackToNv + "; mUseCCTCali = " + mUseCCTCali + "; mUseFrontCCTCali = " + mUseFrontCCTCali + "; mDoubleScreenUnderProx = " + mDoubleScreenUnderProx + "; mSendPsOffset = " + mSendPsOffset + "; mExpectPsOffsetValue = " + mExpectPsOffsetValue + "; mDefaultLongBaseValueFrontValue = " + mDefaultLongBaseValueFrontValue + "; mDefaultLongBaseValueBackValue = " + mDefaultLongBaseValueBackValue + "; mDefaultShortBaseValueFrontValue = " + mDefaultShortBaseValueFrontValue + "; mDefaultShortBaseValueBackValue = " + mDefaultShortBaseValueBackValue + "; mDefaultBaseLowValue = " + mDefaultBaseLowValue + "; mUseMagCali = " + mUseMagCali + "; ProxPositiveForeGroundDelayTime = " + mPositiveForegroundDelayTime + "; ProxPositiveSuspendDelayTime = " + mPositiveSuspendDelayTime + "; ProxPositiveBackGroundDelayTime = " + mPositiveBackgroundDelayTime + "; mEllipseUltra = " + mEllipseUltra);
        } catch (Exception e) {
            SElog.e(TAG, "parseSensorCaliConfig error");
        }
    }

    private static void parseSensorFrameworkConfig() {
        try {
            String path = RootConfig.getFrameworkConfigPath();
            JSONObject jsonObj = ParseJsonUtil.parseJsonObj(path);
            if (jsonObj == null) {
                return;
            }
            mScreenOnProxTempCali = ParseJsonUtil.getKeyInt(jsonObj, "ScreenOnProxTempCali", 0) == 1;
            mDriverProxTempCali = ParseJsonUtil.getKeyInt(jsonObj, "DriverProxTempCali", 1) == 1;
            mDecreaseProxBaseValue = ParseJsonUtil.getKeyInt(jsonObj, "DecreaseProxBaseValue", 0) == 1;
            mEllipseUltra = ParseJsonUtil.getKeyInt(jsonObj, "ellipseUltra", 0) == 1;
            SElog.d(TAG, "mScreenOnProxTempCali = " + mScreenOnProxTempCali + "; mDriverProxTempCali = " + mDriverProxTempCali + "; mDecreaseProxBaseValue = " + mDecreaseProxBaseValue);
        } catch (Exception e) {
            SElog.e(TAG, "parseSensorFrameworkConfig error");
        }
    }
}
