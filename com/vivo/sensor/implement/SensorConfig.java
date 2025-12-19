package com.vivo.sensor.implement;

import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.proximity.ProxConfig;
import com.vivo.sensor.proximity.ProxDelayTime;
import com.vivo.sensor.sarpower.SarPowerConfig;

/* loaded from: classes.dex */
public class SensorConfig {
    private static final String TAG = "SensorConfig";

    public static int getCallingDebounceTime() {
        return ProxDelayTime.getCallingPositiveTime();
    }

    public static int getAppDebounceTime() {
        return ProxDelayTime.getAppPositiveTime();
    }

    public static int getCallingState() {
        return InfoImpl.getCallingState();
    }

    public static float getProximity() {
        return InfoImpl.getProximity();
    }

    public static int algo2Lcm(float brightFloat) {
        return BrightnessImpl.algo2Lcm(brightFloat);
    }

    public static int algo2Lcm(float brightFloat, int deviceState) {
        return BrightnessImpl.algo2Lcm(brightFloat, deviceState);
    }

    public static float lcm2Algo(int brightInt) {
        return BrightnessImpl.lcm2Algo(brightInt);
    }

    public static float algo2LcmFloat(float algo) {
        if (isMultilevel()) {
            int lcm = algo2Lcm(algo);
            return lcm / maxLcmBrightness();
        }
        return algo;
    }

    public static float algo2LcmFloat(float algo, int displayId) {
        if (InfoImpl.mIsFlipPhone) {
            if (displayId == 0) {
                return algo2Lcm(algo, 1) / maxLcmBrightness(1);
            }
            return algo2Lcm(algo, 0) / maxLcmBrightness(0);
        }
        return algo2LcmFloat(algo);
    }

    public static int lcmFloat2LcmInt(float lcmFloat) {
        float lcm = maxLcmBrightness() * lcmFloat;
        return (int) Math.ceil(lcm);
    }

    public static float lcmInt2LcmFloat(int lcm) {
        return lcm / maxLcmBrightness();
    }

    public static int algo2Lcm4Light(float algo) {
        return BrightnessImpl.algo2Lcm(algo);
    }

    public static int algoFloatMap255(float algo) {
        return (int) (255.0f * algo);
    }

    public static double lcm2nit(int lcm) {
        return BrightnessImpl.lcm2nit(lcm);
    }

    public static int nit2Lcm(double nit) {
        return BrightnessImpl.nit2Lcm(nit);
    }

    public static float getBootBrightness() {
        return BrightnessImpl.getBootBrightness();
    }

    public static boolean isDoubleScreen() {
        return false;
    }

    public static boolean isUnderProx() {
        return BrightnessImpl.isUnderProx();
    }

    public static boolean isMultilevel() {
        return BrightnessImpl.isMultilevel();
    }

    public static boolean supportNit() {
        return BrightnessImpl.supportNit();
    }

    public static boolean isRiderMode() {
        return BrightnessImpl.isRiderMode();
    }

    public static boolean logOpened() {
        return true;
    }

    public static boolean supportDynamicBrightness() {
        return BrightnessConfig.supportDynamicBrightness();
    }

    public static boolean useLcmSmooth() {
        return BrightnessConfig.useLcmSmooth();
    }

    public static int maxLcmBrightness() {
        return BrightnessImpl.maxLcmBrightness();
    }

    public static int maxLcmBrightness(int deviceState) {
        return BrightnessImpl.maxLcmBrightness(deviceState);
    }

    public static int algoMap255(float algo) {
        return BrightnessImpl.algoMap255(algo);
    }

    public static float m255MapAlgo(int br) {
        return BrightnessImpl.m255MapAlgo(br);
    }

    public static double br255ToNit(int br255, int deviceState) {
        return BrightnessImpl.br255ToNit(br255, deviceState);
    }

    public static double maxNit() {
        return BrightnessImpl.maxNit();
    }

    public static float nit2Algo(double nit) {
        return BrightnessImpl.nit2Algo(nit);
    }

    public static boolean isMtkSupportDsiCommand() {
        return SarPowerConfig.isMtkSupportDsiCommand();
    }

    public static boolean isEngineModeRejectReduceSar() {
        return SarPowerConfig.isEngineModeRejectReduceSar();
    }

    public static boolean isEngineModeForbidSarCali() {
        return SarPowerConfig.isEngineModeForbidSarCali();
    }

    public static boolean isUseGsm900() {
        return SarPowerConfig.isUseGsm900();
    }

    public static int getGsmChannelLow() {
        return SarPowerConfig.getGsmChannelLow();
    }

    public static int getGsmChannelHigh() {
        return SarPowerConfig.getGsmChannelLow();
    }

    public static double br255ToNit(int br255) {
        return BrightnessImpl.br255ToNit(br255);
    }

    public static void setNewLuxBrighness(boolean flag) {
        BrightnessImpl.setNewLuxBrighness(flag);
    }

    public static boolean isNewLuxBrightness() {
        return BrightnessImpl.isNewLuxBrightness();
    }

    public static boolean useSmoothDimming() {
        return BrightnessImpl.useSmoothDimming();
    }

    public static void notifyHBMState(boolean state) {
        BrightnessImpl.notifyHBMState(state);
    }

    public static boolean isScreenOnProxTempCali() {
        return ProxConfig.isScreenOnProxTempCali();
    }

    public static boolean isDriverProxTempCali() {
        return ProxConfig.isDriverProxTempCali();
    }

    public static boolean decreaseProxBaseValue() {
        return ProxConfig.decreaseProxBaseValue();
    }

    public static boolean isEllipseUltra() {
        return ProxConfig.isEllipseUltra();
    }

    public static float nit2NitFloat(double nit) {
        return BrightnessImpl.nit2NitFloat(nit);
    }

    public static double nitFloat2Nit(float nit) {
        return BrightnessImpl.nitFloat2Nit(nit);
    }

    public static float nitFloat2Algo(float nit) {
        return BrightnessImpl.nitFloat2Algo(nit);
    }

    public static boolean isSmoothNit(double nit) {
        return BrightnessImpl.isSmoothNit(nit);
    }

    public static boolean supportUnifiedMapping() {
        return BrightnessImpl.supportUnifiedMapping();
    }

    public static void setRealLcmNitList(float[] realLcmNitList, boolean unfold) {
        BrightnessImpl.setRealLcmNitList(realLcmNitList, unfold);
    }

    public static boolean isRealLcmNitListExist(boolean unfold) {
        return BrightnessImpl.isRealLcmNitListExist(unfold);
    }

    public static void setDeviceState(boolean unfold) {
        BrightnessImpl.setDeviceState(unfold);
    }

    public static void setSmoothThresholdNit(double nit, boolean unFlod) {
        BrightnessImpl.setSmoothThresholdNit(nit, unFlod);
    }

    public static float nit2LcmFloat(double nit) {
        return BrightnessImpl.nit2LcmFloat(nit);
    }

    public static double lcmFloat2Nit(float lcm) {
        return BrightnessImpl.lcmFloat2Nit(lcm);
    }

    public static int nit2RealLcm(double nit) {
        return BrightnessImpl.nit2RealLcm(nit);
    }

    public static double realLcm2Nit(int lcm) {
        return BrightnessImpl.realLcm2Nit(lcm);
    }

    public static float getMaxNormalNitFloat() {
        return BrightnessImpl.getMaxNormalNitFloat();
    }

    public static boolean supportUseOriginNitCurve() {
        return BrightnessConfig.supportUseOriginNitCurve();
    }

    public static boolean supportEnhancedLuxFilter() {
        return BrightnessConfig.supportEnhancedLuxFilter();
    }

    public static boolean isBootCompleted() {
        return CommonInfo.isBootCompleted();
    }

    public static float[] getCentroidCoordinate(float[] x, float[] y, float[] value) {
        float sumX = 0.0f;
        float sumY = 0.0f;
        float sumXValueWeight = 0.0f;
        float sumYValueWeight = 0.0f;
        float[] loc = new float[2];
        for (int i = 0; i < x.length; i++) {
            sumX += x[i] * value[i];
            sumXValueWeight += value[i];
        }
        for (int i2 = 0; i2 < y.length; i2++) {
            sumY += y[i2] * value[i2];
            sumYValueWeight += value[i2];
        }
        loc[0] = sumX / sumXValueWeight;
        loc[1] = sumY / sumYValueWeight;
        return loc;
    }

    public static void notifyProxLockState(boolean proxLock) {
        SDCImpl.notifyProxLockState(proxLock);
    }
}
