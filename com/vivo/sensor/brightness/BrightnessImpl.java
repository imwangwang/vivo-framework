package com.vivo.sensor.brightness;

import android.os.SystemProperties;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.curve.UnFoldCurveConfig;
import com.vivo.sensor.brightness.info.AppManager;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.sensoroperate.ProximityOperation;

/* loaded from: classes.dex */
public class BrightnessImpl {
    private static ProximityOperation mProxOps;
    public static String TAG = "BrightnessImpl";
    private static float autobrightness = getBootBrightness();
    private static boolean isArdRPem = SystemProperties.get("persist.vivo.ArdR_Pem", "no").equals("yes");
    private static final BrightnessImpl instance = new BrightnessImpl();

    public static BrightnessImpl getInstance() {
        return instance;
    }

    private BrightnessImpl() {
    }

    public static boolean isMultilevel() {
        return BrightnessConfig.isMultilevel();
    }

    public static boolean isUnderLight() {
        return BrightnessConfig.isUnderLight();
    }

    public static boolean isUnderProx() {
        return BrightnessConfig.isUnderProx();
    }

    public static boolean isDoubleScreen() {
        return false;
    }

    public static boolean isRiderMode() {
        return BrightnessInfo.isRiderMode();
    }

    public static boolean supportNit() {
        return CurveConfig.supportNit();
    }

    public static boolean useSmoothDimming() {
        return BrightnessConfig.useSmoothDimming();
    }

    public static boolean supportDynamicBrightness() {
        return BrightnessConfig.supportDynamicBrightness();
    }

    public static float getBootBrightness() {
        return lcm2Algo(BrightnessConfig.getBootBrightness());
    }

    public static int getMinBrightnessLevel(int pos) {
        return CurveConfig.getMinBrightnessLevel(pos);
    }

    public static int maxLcmBrightness() {
        return BrightnessConfig.maxLcmBrightness();
    }

    public static int maxLcmBrightness(int deviceState) {
        return BrightnessConfig.maxLcmBrightness(deviceState);
    }

    public static int maxAlgoBrightness() {
        return CurveConfig.maxAlgoBrightness();
    }

    public static void setAutoBrightness(float brightness) {
        autobrightness = brightness;
    }

    public static float getAutoBrightness() {
        return autobrightness;
    }

    public static int algo2Lcm(float brightFloat) {
        if (brightFloat <= 0.0f) {
            return 0;
        }
        return CurveConfig.algo2Lcm(brightFloat);
    }

    public static float lcm2Algo(int brightInt) {
        return CurveConfig.lcm2Algo(brightInt);
    }

    public static int algo2HardwareBrightness(float brightness) {
        if (BrightnessConfig.isMultilevel()) {
            return algo2Lcm(brightness);
        }
        return (int) (BrightnessConfig.maxLcmBrightness() * brightness);
    }

    public static float m255algoFloat2AlgoInt(float brightness) {
        int algo = CurveConfig.m255Map2AlgoInt((int) (255.0f * brightness));
        if (algo > maxAlgoBrightness()) {
            return algoInt2AlgoFloat(maxAlgoBrightness());
        }
        return algoInt2AlgoFloat(algo);
    }

    public static float algoInt2AlgoFloat(int algo) {
        float br = Math.min(algo, CurveConfig.maxAlgoBrightness()) / CurveConfig.maxAlgoBrightness();
        return br;
    }

    public static int algoFloat2AlgoInt(float bright) {
        int algo = (int) (CurveConfig.maxAlgoBrightness() * bright);
        return algo;
    }

    public static double lcm2nit(int lcm) {
        return CurveConfig.lcm2nit(lcm);
    }

    public static int nit2Lcm(double nit) {
        return CurveConfig.nit2Lcm(nit);
    }

    public static int algoMap255(float algo) {
        return CurveConfig.algoMap255(algo);
    }

    public static float m255MapAlgo(int br) {
        return CurveConfig.m255MapAlgo(br);
    }

    public static double br255ToNit(int br255) {
        if (isArdRPem) {
            return lcm2nit(algo2Lcm(m255MapAlgo(br255)));
        }
        return lcm2nit(algo2Lcm(br255 / 255.0f));
    }

    public static void setNewLuxBrighness(boolean flag) {
        BrightnessInfo.setNewLuxBrighness(flag);
    }

    public static boolean isNewLuxBrightness() {
        return BrightnessInfo.isNewLuxBrightness();
    }

    public static String getForegroundPkg() {
        AppManager.getInstance();
        return AppManager.getForegroundPkg();
    }

    public static void notifyHBMWhenScreenOff(boolean status) {
        BrightnessInfo.notifyHBMWhenScreenOff(status);
        if (mProxOps == null) {
            mProxOps = ProximityOperation.getInstance(AutomaticBrightnessController.getContext());
        }
        mProxOps.notifyFingerHBMChangeWhenScreenOff(status);
    }

    public static void notifyHBMWhenScreenOn(boolean status) {
        mProxOps = ProximityOperation.getInstance(AutomaticBrightnessController.getContext());
        if (mProxOps != null) {
            mProxOps.notifyFingerHBMWhenScreenOn(status);
        }
    }

    public static void notifyHBMState(boolean state) {
        BrightnessInfo.setHBMState(state);
        SDCImpl sDCImpl = SDCImpl.getInstance(AutomaticBrightnessController.getContext());
        if (sDCImpl != null) {
            sDCImpl.notifyHBMState(state);
        }
    }

    public static int algo2HardwareBrightness(float brightness, int deviceState) {
        if (BrightnessConfig.isMultilevel()) {
            return algo2Lcm(brightness, deviceState);
        }
        return (int) (BrightnessConfig.maxLcmBrightness() * brightness);
    }

    public static int algo2Lcm(float brightFloat, int deviceState) {
        if (brightFloat <= 0.0f) {
            return 0;
        }
        if (deviceState > 0) {
            return UnFoldCurveConfig.algo2Lcm(brightFloat);
        }
        return CurveConfig.algo2Lcm(brightFloat, deviceState);
    }

    public static float lcm2Algo(int brightInt, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.lcm2Algo(brightInt);
        }
        return CurveConfig.lcm2Algo(brightInt);
    }

    public static float algoInt2AlgoFloat(int algo, int deviceState) {
        int maxAlgoInt;
        if (deviceState > 0) {
            maxAlgoInt = UnFoldCurveConfig.maxAlgoBrightness();
        } else {
            maxAlgoInt = CurveConfig.maxAlgoBrightness();
        }
        float br = Math.min(algo, maxAlgoInt) / maxAlgoInt;
        return br;
    }

    public static int algoFloat2AlgoInt(float bright, int deviceState) {
        if (deviceState > 0) {
            int algo = (int) (UnFoldCurveConfig.maxAlgoBrightness() * bright);
            return algo;
        }
        int algo2 = (int) (CurveConfig.maxAlgoBrightness() * bright);
        return algo2;
    }

    public static double lcm2nit(int lcm, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.lcm2nit(lcm);
        }
        return CurveConfig.lcm2nit(lcm);
    }

    public static int nit2Lcm(double nit, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.nit2Lcm(nit);
        }
        return CurveConfig.nit2Lcm(nit);
    }

    public static int algoMap255(float algo, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.algoMap255(algo);
        }
        return CurveConfig.algoMap255(algo);
    }

    public static float m255MapAlgo(int br, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.m255MapAlgo(br);
        }
        return CurveConfig.m255MapAlgo(br);
    }

    public static double algo2nit(int algo, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.lcm2nit(UnFoldCurveConfig.algoInt2Lcm(algo));
        }
        return CurveConfig.lcm2nit(CurveConfig.algoInt2Lcm(algo));
    }

    public static float nit2algo(double nit, int deviceState) {
        if (deviceState > 0) {
            return UnFoldCurveConfig.lcm2Algo(UnFoldCurveConfig.nit2Lcm(nit));
        }
        return CurveConfig.lcm2Algo(CurveConfig.nit2Lcm(nit));
    }

    public static double br255ToNit(int br255, int deviceState) {
        if (isArdRPem) {
            return lcm2nit(algo2Lcm(m255MapAlgo(br255)));
        }
        return lcm2nit(algo2Lcm(br255 / 255.0f, deviceState), deviceState);
    }

    public static double maxNit() {
        return CurveConfig.maxNit();
    }

    public static float nit2Algo(double nit) {
        return CurveConfig.nit2Algo(nit);
    }

    public static boolean getFlipIndependentMode() {
        return BrightnessInfo.getFlipIndependentMode();
    }

    public static float getFlipIndependentBr() {
        return BrightnessInfo.getFlipIndependentBr(InfoImpl.getDeviceState() == 0);
    }

    public static float nit2NitFloat(double nit) {
        return CurveConfig.nit2NitFloat(nit);
    }

    public static double nitFloat2Nit(float nit) {
        return CurveConfig.nitFloat2Nit(nit);
    }

    public static float nit2LcmFloat(double nit) {
        return CurveConfig.nit2LcmFloat(nit);
    }

    public static double lcmFloat2Nit(float lcm) {
        return CurveConfig.lcmFloat2Nit(lcm);
    }

    public static int nit2RealLcm(double nit) {
        return CurveConfig.nit2RealLcm(nit);
    }

    public static double realLcm2Nit(int lcm) {
        return CurveConfig.realLcm2Nit(lcm);
    }

    public static float nitFloat2Algo(float nit) {
        return CurveConfig.nitFloat2Algo(nit);
    }

    public static boolean isSmoothNit(double nit) {
        return CurveConfig.isSmoothNit(nit);
    }

    public static void setRealLcmNitList(float[] realLcmNitList, boolean unfold) {
        CurveConfig.setRealLcmNitList(realLcmNitList, unfold);
    }

    public static boolean isRealLcmNitListExist(boolean unfold) {
        return CurveConfig.isRealLcmNitListExist(unfold);
    }

    public static void setDeviceState(boolean unfold) {
        CurveConfig.setDeviceState(unfold);
    }

    public static void setSmoothThresholdNit(double nit, boolean unfold) {
        CurveConfig.setSmoothThresholdNit(nit, unfold);
    }

    public static boolean supportUnifiedMapping() {
        return CurveConfig.supportUnifiedMapping();
    }

    public static float getMaxNormalNitFloat() {
        return CurveConfig.getMaxNormalNitFloat();
    }

    public static float getNotRiderCloseAutoBrightness() {
        return BrightnessInfo.getNotRiderCloseAutoBrightness();
    }

    public static boolean isExitRider() {
        return BrightnessInfo.isExitRider();
    }

    public static boolean isUnderLightTransition() {
        return isUnderLight() && BrightnessInfo.getTransitionStatus() == 0;
    }

    public static void setIrEnabled() {
        BrightnessInfo.setIrEnabled();
    }
}
