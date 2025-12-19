package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.SystemClock;
import android.os.SystemProperties;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.common.SElog;
import java.util.Objects;

/* loaded from: classes.dex */
public class BaseSceneRecord {
    protected static final int LIMITSIZE = 30720;
    private static final String TAG = "BaseSceneRecord";

    protected void handleSceneChange(Context context, int reason, SceneRecordInfo.ScreenBrightnessInfo info) {
        SceneRecordInfo record = getSceneRecordInfo(reason, info);
        BrightDC.getInstance(context).updateSceneBrightnessRecord(record);
    }

    protected SceneRecordInfo getSceneRecordInfo(int i, SceneRecordInfo.ScreenBrightnessInfo screenBrightnessInfo) {
        SceneRecordInfo sceneRecordInfo = new SceneRecordInfo();
        sceneRecordInfo.reason = i;
        sceneRecordInfo.autoMode = String.valueOf(BrightnessInfo.getAutoMode());
        sceneRecordInfo.windowBrightness = BrightnessInfo.isWindowBrightness();
        sceneRecordInfo.displayState = CommonInfo.isScreenOn() ? 1 : 0;
        handleTimeInfo(sceneRecordInfo);
        handleAppInfo(sceneRecordInfo);
        handleCurrentMode(sceneRecordInfo);
        handleLightInfo(sceneRecordInfo);
        handleBrightnessInfo(sceneRecordInfo, screenBrightnessInfo);
        handleDeviceInfo(sceneRecordInfo);
        handleScreenStatusInfo(sceneRecordInfo);
        sceneRecordInfo.screenOnReason = CommonInfo.getWakeUpReason();
        return sceneRecordInfo;
    }

    protected void handleTimeInfo(SceneRecordInfo record) {
        long currentTime = SystemClock.elapsedRealtime();
        long screenOnTime = CommonInfo.getScreenOnTime() != -1 ? (currentTime - CommonInfo.getScreenOnTime()) / 1000 : -1L;
        long autoOpenTime = BrightnessInfo.getOpenAutoTime() != -1 ? (currentTime - BrightnessInfo.getOpenAutoTime()) / 1000 : -1L;
        long autoAdjustEndTime = BrightnessInfo.getAdjustEndTime() != -1 ? (currentTime - BrightnessInfo.getAdjustEndTime()) / 1000 : -1L;
        record.time.tigger = System.currentTimeMillis() / 1000;
        record.time.screenOn = screenOnTime;
        record.time.openAutoMode = autoOpenTime;
        record.time.autoAdjust = autoAdjustEndTime;
        record.time.appChange = CommonInfo.getPkgChangeTime() != -1 ? (currentTime - CommonInfo.getPkgChangeTime()) / 1000 : -1L;
    }

    protected void handleAppInfo(SceneRecordInfo record) {
        record.app.pkg = AppList.getPkgIndex(CommonInfo.getCurrentPkg());
        record.app.lastPkg = AppList.getPkgIndex(CommonInfo.getLastPkg());
        record.app.apptype = CommonInfo.getAppType();
        record.app.subtype = CommonInfo.getSubType();
    }

    protected void handleCurrentMode(SceneRecordInfo sceneRecordInfo) {
        sceneRecordInfo.mode.lowPower = BrightnessInfo.getLowPowerMode();
        sceneRecordInfo.mode.camera = BrightnessInfo.getCamMode();
        sceneRecordInfo.mode.deep = BrightnessInfo.getNightMode();
        sceneRecordInfo.mode.eye = BrightnessInfo.getProtectedEyeMode();
        sceneRecordInfo.mode.children = BrightnessInfo.getChildrenMode();
        sceneRecordInfo.mode.savePower = BrightnessInfo.getSavePowerMode();
        sceneRecordInfo.mode.driver = BrightnessInfo.getDriverMode();
        sceneRecordInfo.mode.autoEyeCct = BrightnessInfo.getAutoEyeCctEnable();
        sceneRecordInfo.mode.game = BrightnessInfo.getGameMode();
        sceneRecordInfo.mode.lock = BrightnessInfo.getLockBrightness();
        sceneRecordInfo.mode.split = BrightnessInfo.getSplitScreenMode();
        sceneRecordInfo.mode.pip = BrightnessInfo.getPipMode();
        sceneRecordInfo.mode.smallwindow = BrightnessInfo.getSmallWindow();
        sceneRecordInfo.mode.hdr = BrightnessInfo.getHdrMode();
        sceneRecordInfo.mode.vico = BrightnessInfo.getVicoMode();
        sceneRecordInfo.mode.flipsub = BrightnessInfo.getFlipSubMode();
        sceneRecordInfo.mode.sleepMode = BrightnessInfo.getPemSleepMode();
        sceneRecordInfo.mode.onfoot = BrightnessInfo.getOnFootState();
        sceneRecordInfo.mode.carKitMode = BrightnessInfo.getCarKitMode() ? 1 : 0;
        sceneRecordInfo.mode.carCastScreenMode = BrightnessInfo.getCarCastScreenMode() ? 1 : 0;
        sceneRecordInfo.mode.inVehicle = BrightnessInfo.getInVehicleState();
        sceneRecordInfo.mode.atHome = BrightnessInfo.getAtHomeStatus() ? 1 : 0;
        sceneRecordInfo.mode.wifiConnected = BrightnessInfo.getWifiStatus() ? 1 : 0;
        sceneRecordInfo.mode.riderMode = BrightnessInfo.getRiderMode() ? 1 : 0;
        sceneRecordInfo.mode.careerMode = BrightnessInfo.getCareerMode();
        sceneRecordInfo.mode.autoEnhanceBrightness = BrightnessInfo.getAutoEnhanceBrightness();
        sceneRecordInfo.mode.stay = BrightnessInfo.getStayStatus();
        sceneRecordInfo.mode.forbidSar = BrightnessInfo.getSarReportStatus() ? 1 : 0;
        sceneRecordInfo.mode.sunIncreaseBrightness = BrightnessInfo.getSunIncreaseBrightness();
        sceneRecordInfo.mode.atOffice = BrightnessInfo.getAtOfficeStatus() ? 1 : 0;
        sceneRecordInfo.mode.optimizedType = BrightnessInfo.getOptimizedType();
        sceneRecordInfo.mode.systemControlBrightness = BrightnessInfo.isSystemControlBrightness() ? 1 : 0;
    }

    protected void handleLightInfo(SceneRecordInfo record) {
        record.ambientLight.before2Lux = BrightnessInfo.getAverageLux(1);
        record.ambientLight.before10Lux = BrightnessInfo.getAverageLux(2);
        record.ambientLight.before30Lux = BrightnessInfo.getAverageLux(3);
        record.ambientLight.before60Lux = BrightnessInfo.getAverageLux(4);
        record.ambientLight.afterLux = BrightnessInfo.getCurrentLux();
        record.ambientLight.cctLux = BrightnessInfo.getCurrentCctLux();
        record.ambientLight.pUpLux = BrightnessInfo.getPchangeUpLux();
        record.ambientLight.pDownLux = BrightnessInfo.getPchangeDownLux();
        record.ambientLight.pChangeLux = BrightnessInfo.getPchangeLux();
        record.ambientLight.upLux = BrightnessInfo.getChangeUpLux();
        record.ambientLight.downLux = BrightnessInfo.getChangeDownLux();
        record.ambientLight.changeLux = BrightnessInfo.getChangeLux();
        record.ambientLight.changeCctLux = BrightnessInfo.getChangeBrightnessCCtLux();
        record.ambientLight.afterOriginLux = BrightnessInfo.getCurrentOriginLux();
        record.ambientLight.changeOriginLux = BrightnessInfo.getChangeBrightnessOriginLux();
    }

    protected void handleBrightnessInfo(SceneRecordInfo record, SceneRecordInfo.ScreenBrightnessInfo info) {
        try {
            String hbm = BrightnessInfo.getCurrentLux() > 10000 ? SystemProperties.get("persist.vivo.phone.hbm_level", "0").trim() : "0";
            if ("0".equals(hbm)) {
                hbm = BrightnessInfo.getHBMState() ? "9" : "0";
            }
            record.screenBrightness.pNit = info.getPreNit();
            record.screenBrightness.nit = info.getCurNit();
            record.screenBrightness.pLcm = info.getPreLcm();
            record.screenBrightness.lcm = info.getCurLcm();
            if (record.reason == 31 || record.reason == 32) {
                record.screenBrightness.pLcm = String.valueOf(BrightnessInfo.getLastLcmBrightness());
                record.screenBrightness.pNit = String.valueOf(BrightnessInfo.getLastNit());
            }
            record.screenBrightness.animate = BrightnessInfo.getCurrentAnimate() ? 1 : 0;
            record.screenBrightness.rate = BrightnessInfo.getCurrentAnimateRate();
            record.screenBrightness.hbm = hbm;
            record.screenBrightness.modify = BrightnessInfo.isUserModified();
            record.screenBrightness.vico = BrightnessInfo.getVicoNit();
            record.screenBrightness.xdr = BrightnessInfo.getXdrLcmBrightness();
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessInfo exception: " + e);
        }
    }

    protected void handleDeviceInfo(SceneRecordInfo sceneRecordInfo) {
        sceneRecordInfo.deviceStatus.temp = CommonInfo.getTemperature();
        sceneRecordInfo.deviceStatus.pct = BrightnessInfo.getBatteryLevel();
        sceneRecordInfo.deviceStatus.pem = BrightnessInfo.getBrightnessForPem();
        sceneRecordInfo.deviceStatus.portrait = CommonInfo.isScreenPortrait();
        sceneRecordInfo.deviceStatus.proximity = BrightnessInfo.isProximityNear();
        sceneRecordInfo.deviceStatus.motion = BrightnessInfo.getMotionStatus();
        sceneRecordInfo.deviceStatus.vedio = CommonInfo.isVedio() ? 1 : 0;
        sceneRecordInfo.deviceStatus.accData = CommonInfo.getCurAccData();
    }

    protected void handleScreenStatusInfo(SceneRecordInfo record) {
        record.screenStatus.status = CommonInfo.getDeviceState();
        record.screenStatus.angle = CommonInfo.getFoldAngle();
    }

    protected SceneRecordInfo.ScreenBrightnessInfo getNitAndLcm() {
        SceneRecordInfo record = new SceneRecordInfo();
        Objects.requireNonNull(record);
        SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
        String nit = String.valueOf(BrightnessInfo.getCurrentNit());
        String lcm = String.valueOf(BrightnessInfo.getLcmBrightness());
        info.setNitAndLcm(nit, nit, lcm, lcm);
        return info;
    }
}
