package com.vivo.sensor.implement;

import android.content.Context;
import android.hardware.display.DisplayManagerInternal;
import android.os.WorkSource;
import android.view.KeyEvent;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.sensor.AiAbility.AiAutoBrightnessManager;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.antimisoperation.AntiMisoperation;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.cover.LightCoverManager;
import com.vivo.sensor.brightness.dimming.DimmingConfig;
import com.vivo.sensor.brightness.factory.FactoryConfig;
import com.vivo.sensor.brightness.factory.NotifyBrightness;
import com.vivo.sensor.brightness.info.AutoInfoManager;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.WindowBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;
import com.vivo.sensor.proximity.ProxDelayTime;
import com.vivo.sensor.proximity.ProxInfoManager;
import com.vivo.sensor.proximity.ProxStateController;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.SensorTestResultCallback;

/* loaded from: classes.dex */
public class VivoSensorImpl {
    private static final String TAG = "VivoSensorImpl";
    private static VivoSensorImpl mInstance = null;
    private AiAutoBrightnessManager mAiAutoBrightnessManager;
    private AutomaticBrightnessController mAutoController;
    private BrightnessImpl mBrightnessImpl;
    private Context mContext;
    private FactoryOperationImpl mFactory;
    private InfoImpl mInfoImpl;
    private LightCoverManager mLightCoverManager;
    private NativeNotificationImpl mNativeNotification;
    private NotifyBrightness mNotifyBrightness;
    private SDCImpl mSDCImpl;
    private AntiMisoperation mAntiOps = null;
    private int mLastState = -1;
    private int mScreenState = -1;

    public static synchronized VivoSensorImpl getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new VivoSensorImpl(context);
        }
        return mInstance;
    }

    public static synchronized VivoSensorImpl getInstance() {
        return mInstance;
    }

    private VivoSensorImpl(Context context) {
        this.mNotifyBrightness = null;
        this.mSDCImpl = null;
        this.mContext = context;
        this.mInfoImpl = InfoImpl.getInstance(context);
        this.mFactory = FactoryOperationImpl.getInstance(context);
        this.mNativeNotification = NativeNotificationImpl.getInstance(context);
        this.mAutoController = AutomaticBrightnessController.getInstance(this.mContext);
        this.mNotifyBrightness = NotifyBrightness.getInstance(context);
        AutoInfoManager.getInstance(context);
        ProxInfoManager.getInstance(context);
        this.mBrightnessImpl = BrightnessImpl.getInstance();
        this.mSDCImpl = SDCImpl.getInstance(this.mContext);
        this.mLightCoverManager = LightCoverManager.getInstance(this.mContext);
        this.mAiAutoBrightnessManager = AiAutoBrightnessManager.getInstance(this.mContext);
    }

    public void setDPCCallback(VivoSensorCallback.DPCCallback callback, String uniqueDisplayId) {
        InfoImpl.setDPCCallback(callback, uniqueDisplayId);
        SElog.d(TAG, "setDPCCallback = " + callback + ", id = " + uniqueDisplayId);
    }

    public void setSceneCallback(VivoSensorCallback.SceneCallback callback) {
        InfoImpl.setSceneCallback(callback);
    }

    public void vivoSensorTest(int type, SensorTestResult result, int[] cmd, long delay) {
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(type, result, cmd, delay);
        }
    }

    public void vivoSensorTest(int type, SensorTestResult result, int[] cmd, long delay, SensorTestResultCallback callback) {
        if (this.mFactory != null) {
            this.mFactory.vivoSensorTest(type, result, cmd, delay, callback);
        }
    }

    public void notifyDisplayState(int frontDisplayState, int backDisplayState) {
        if (this.mLastState == 900 && (frontDisplayState == 3 || frontDisplayState == 4)) {
            return;
        }
        this.mLastState = frontDisplayState;
        if (frontDisplayState == 900) {
            frontDisplayState = 2;
        }
        BrightnessInfo.setDisplyState(frontDisplayState);
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifyDisplayState(frontDisplayState, backDisplayState);
        }
        if (this.mFactory != null) {
            this.mFactory.notifyDisplayState(frontDisplayState);
        }
        if (this.mLightCoverManager != null) {
            this.mLightCoverManager.notifyDisplayState(frontDisplayState);
        }
    }

    public void notifySensorHubRestart() {
        if (this.mFactory != null) {
            this.mFactory.notifyDisplayStateAfterRestart();
        }
        if (this.mNotifyBrightness != null) {
            this.mNotifyBrightness.notifyLcmBrightnesssLvAfterRestart();
        }
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifyStateInfoAfterRestart();
        }
    }

    public void notifyFingerIconChange(boolean show) {
        if (this.mFactory != null) {
            this.mFactory.notifyFingerIconChange(show);
        }
    }

    public void notifyScreenChange(int screenId) {
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifyScreenChange(screenId);
        }
    }

    public void notifyDPCState(boolean useAutoBrightness, int policy) {
        InfoManager.getInstance(this.mContext).notifyDPCState(useAutoBrightness, policy);
    }

    public void notifyTransition(int status) {
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifyTransition(status);
        }
    }

    public void setPMSCallback(DisplayManagerInternal.DisplayPowerRequest request, VivoSensorCallback.PMSCallback callback) {
        if (this.mAntiOps != null) {
            this.mAntiOps.setPMSCallback(request, callback);
        }
    }

    public boolean isUseAnti() {
        if (this.mAntiOps != null) {
            return this.mAntiOps.isUseAnti();
        }
        return false;
    }

    public void enableAntiMonitor(boolean enable) {
        if (this.mAntiOps != null) {
            this.mAntiOps.enableMonitor(enable);
        }
    }

    public boolean onAcquireWakeLock(int flags, String tag, String packageName, WorkSource ws, int uid, int pid, int lockHashCode) {
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifyProxLockUid(flags, uid);
        }
        if (this.mSDCImpl != null) {
            this.mSDCImpl.onProximityLockChanged(flags, tag, packageName, true);
            if (packageName.contains(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN)) {
                this.mSDCImpl.onChangeWechatLock(flags, tag, true, lockHashCode);
            }
        }
        ProxInfoManager.getInstance(this.mContext).handleAcquireProxLock(flags, tag, packageName, uid, pid, lockHashCode);
        if (this.mAntiOps != null) {
            return this.mAntiOps.onAcquireWakeLock(flags, tag, packageName, ws, uid, pid, lockHashCode);
        }
        return false;
    }

    public static boolean shouldForceProxFar() {
        return ProxStateController.getInstance().shouldForceProxFar();
    }

    public static boolean appShouldDelayProx() {
        return ProxDelayTime.appShouldDelayProx();
    }

    public void onReleaseWakeLock(int lockHashCode, int flags, String tag) {
        if (this.mAntiOps != null) {
            this.mAntiOps.onReleaseWakelock(lockHashCode);
        }
        if (this.mSDCImpl != null) {
            this.mSDCImpl.onProximityLockChanged(flags, tag, "-1", false);
            this.mSDCImpl.onChangeWechatLock(flags, tag, false, lockHashCode);
        }
    }

    public void onReleaseWakeLock(int lockHashCode) {
        ProxInfoManager.getInstance(this.mContext).handleReleaseProxLock(lockHashCode);
    }

    public boolean getAntiEnable() {
        if (this.mAntiOps != null && this.mAntiOps.isUseAnti()) {
            return this.mAntiOps.mMonitorEnabled;
        }
        return false;
    }

    public boolean getAntiTrigger() {
        if (this.mAntiOps != null && this.mAntiOps.isUseAnti()) {
            return this.mAntiOps.getTriggered();
        }
        return false;
    }

    public boolean isAntiProxPositive() {
        if (this.mAntiOps != null) {
            return !this.mAntiOps.isProxNegative;
        }
        return false;
    }

    public boolean isBlockWakeUp(String details) {
        if (this.mAntiOps != null) {
            return this.mAntiOps.isBlockWakeUp(details);
        }
        return false;
    }

    public void antiBlockWakeup(boolean enter, boolean blocked) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.antiBlockWakeup(enter, blocked);
        }
    }

    public void notifyUseProxLock(boolean change) {
        if (this.mFactory != null) {
            this.mFactory.notifyUseProxLock(change);
        }
    }

    public void onGotoSleep(int reason) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.onGotoSleep(reason);
        }
    }

    public void onWakeupKeyPressd(String key) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.onWakeupKeyPressd(key);
        }
    }

    public void notifyWindowPkg(String pkg, String includedTitle) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyWindowPkg(pkg);
        }
        WindowBrightness.getInstance().notifyWindowPkg(pkg, includedTitle);
    }

    public void notifyAutoAdjustEnd() {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyAutoAdjustEnd();
        }
    }

    public void notifyAnimateStatus(boolean animating, int rate, float target, float current) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyAnimateStatus(animating, rate);
        }
        this.mAutoController.notifyAnimateStatus(animating, target, current);
    }

    public void gatherPopupVibCounts(int type) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.gatherPopupVibCounts(type);
        }
    }

    public void notifyWakeUpReason(int wakeUpReason) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyWakeUpReason(wakeUpReason);
        }
    }

    public void notifyProxType(int type) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyProxType(type);
        }
    }

    public void notifySensorActiveInfo(int type, int enable) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifySensorActiveInfo(type, enable);
        }
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifySensorRegisterInfo(pkg, type, enable);
        }
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifySensorRegisterInfo(pkg, type, enable);
        }
    }

    public void notifySystemBootCompleted(boolean completed) {
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifySystemBootCompleted(completed);
        }
    }

    public void notifyXdrRealBrightness(int br) {
        notifyRealHardwareBrightness(br);
        if (this.mNativeNotification != null) {
            this.mNativeNotification.notifyXdrRealBrightness(br);
        }
    }

    public void notifyRealHardwareBrightness(int br) {
        SElog.d(TAG, " notifyRealHardwareBrightness = " + br);
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyRealHardwareBrightness(br);
        }
        if (this.mNotifyBrightness != null && FactoryConfig.isNotifyLcmBrightnessToDriver()) {
            this.mNotifyBrightness.notifyRealHardwareBrightness(br);
        }
        BrightnessInfo.setXdrMode(br > 0);
    }

    public void setLightSensorEnabled(boolean enabled) {
        this.mAutoController.setLightSensorEnabled(enabled);
    }

    public float getManualBrightness(float brightnessState) {
        return this.mAutoController.getManualBrightness(brightnessState);
    }

    public float getAutoBrightness() {
        this.mAutoController.notifyGetAutoBrightness();
        return BrightnessImpl.getAutoBrightness();
    }

    public void algoBrightnessChanged(float algo, int displayId) {
        int lcm = BrightnessImpl.algo2Lcm(algo);
        int nit = (int) BrightnessImpl.lcm2nit(lcm);
        if (BrightnessImpl.supportUnifiedMapping()) {
            nit = (int) BrightnessImpl.nitFloat2Nit(algo);
            lcm = BrightnessImpl.nit2Lcm(nit);
            algo = BrightnessImpl.nitFloat2Algo(algo);
        }
        InfoImpl.algoBrightnessChanged(algo);
        if (DimmingConfig.supportPredictDimming()) {
            this.mAutoController.notifyFrameLcmBr(SensorConfig.algo2Lcm(algo));
        } else {
            this.mNativeNotification.notifyUnderLightBrightness(algo);
            if (this.mNotifyBrightness != null) {
                if (!InfoImpl.mIsFlipPhone || displayId != 1) {
                    this.mNotifyBrightness.notifyLcmBrightness(BrightnessImpl.algo2Lcm(algo));
                }
            } else {
                SElog.e(TAG, " mNotifyBrightness is null.");
            }
        }
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyBrightnessChanged(BrightnessImpl.algoMap255(algo), lcm, nit);
        }
    }

    public void setSmoothBrightness(int level) {
        this.mNativeNotification.notifyUnderLightBrightness(level);
    }

    public void setFingerprintLightSensor(boolean enabled) {
        this.mAutoController.setFingerprintLightSensor(enabled);
    }

    public void getFingerprintBrightness() {
        this.mAutoController.getFingerprintBrightness();
    }

    public void notifyFingerState(boolean isOn) {
        SElog.d(TAG, "notifyFingerState advance to close prox = " + isOn);
        if (this.mFactory != null && isOn) {
            this.mFactory.notifyDisplayState(2);
        }
    }

    public float float2Adj(float brightnessFloat) {
        return this.mAutoController.float2Adj(brightnessFloat);
    }

    public float adj2Float(float brightnessFloatAdj) {
        return this.mAutoController.adj2Float(brightnessFloatAdj);
    }

    public void notifyScreenState(int state) {
        if (this.mScreenState == state) {
            return;
        }
        this.mScreenState = state;
        this.mInfoImpl.notifyScreenState(state);
        this.mAutoController.screenStateChanged(state);
        if (this.mAntiOps != null) {
            this.mAntiOps.screenStateChanged(state);
        }
    }

    public float getAnimateBrightness(float brightnessState, int state, boolean slowChange, DisplayManagerInternal.DisplayPowerRequest powerRequest) {
        return this.mAutoController.getAnimateBrightness(brightnessState, state, slowChange, powerRequest);
    }

    public int getAnimateRate(int state, boolean slowChange) {
        return this.mAutoController.getAnimateRate(state, slowChange);
    }

    public float getBrightnessInvisible(float brightness, int displayID) {
        return this.mAutoController.getBrightnessInvisible(brightness, displayID);
    }

    public float getLcmBrightnessInvisible(float brightness, boolean invisibleBrightChange, int displayID) {
        return this.mAutoController.getLcmBrightnessInvisible(brightness, invisibleBrightChange, displayID);
    }

    public boolean isCurrentDisplaySupportPDS(int displayId) {
        return this.mAutoController.isCurrentDisplaySupportPDS(displayId);
    }

    public float getOverrideBrightness(float brightnessState, boolean override) {
        return this.mAutoController.getOverrideBrightness(brightnessState, override);
    }

    public void setSmallWindowMode(boolean z) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.setSmallWindowMode(z ? 1 : 0);
        }
    }

    public void notifyBrightnessChanged(String pkg) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyBrightnessChanged(pkg);
        }
    }

    public void notifyTouchHappened() {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyTouchHappened();
        }
    }

    public void notifySarCaliOffset(int sartype, int caliType, int offset0, int offset1, int offset2) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifySarCaliOffset(sartype, caliType, offset0, offset1, offset2);
        }
    }

    public void notifyRegisterSarFailed(int sartype) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifyRegisterSarFailed(sartype);
        }
    }

    public boolean changeUseAutoBrightness(boolean useAutoBrightness) {
        return this.mAutoController.changeUseAutoBrightness(useAutoBrightness);
    }

    public void setScreenBrightnessOverrideFromPem(int brightness) {
        this.mAutoController.setScreenBrightnessOverrideFromPem(brightness);
    }

    public int getDeviceState() {
        return InfoImpl.getDeviceState();
    }

    public boolean getFlipIndependentMode() {
        return BrightnessImpl.getFlipIndependentMode();
    }

    public float getFlipIndependentBr() {
        return BrightnessImpl.getFlipIndependentBr();
    }

    public boolean switchFlipIndependentBr() {
        return this.mAutoController.switchFlipIndependentBr();
    }

    public void setBootTime() {
        this.mAutoController.setBootTime();
    }

    public static float getNotRiderCloseAutoBrightness() {
        return BrightnessImpl.getNotRiderCloseAutoBrightness();
    }

    public static boolean isExitRider() {
        return BrightnessImpl.isExitRider();
    }

    public void notifySceneStatus(int type, float data) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifySceneStatus(type, data);
        }
    }

    public void setAieScenarioStatus(int scenarioStatus) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.setAieScenarioStatus(scenarioStatus);
        }
        if (this.mAiAutoBrightnessManager != null) {
            this.mAiAutoBrightnessManager.setAieScenarioStatus(scenarioStatus);
        }
    }

    public void setAiBrightnessTagStatus(int AiBrightnessTagStatus) {
        if (this.mAiAutoBrightnessManager != null) {
            this.mAiAutoBrightnessManager.setAiBrightnessTagStatus(AiBrightnessTagStatus);
        }
    }

    public void notifySarReportStatus(boolean forbid) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.notifySarReportStatus(forbid);
        }
    }

    public void notifyFingerInfo2Sensor(int type, int value) {
        SElog.d(TAG, " notifyFingerInfo2Sensor type = " + type + ", value " + value);
        if (type == 1) {
            notifyDisplayState(value, -1);
        } else if (type == 3) {
            BrightnessImpl.notifyHBMWhenScreenOn(value > 0);
        } else if (type == 4) {
            BrightnessImpl.notifyHBMWhenScreenOff(value > 0);
        }
    }

    public void updateSystemSettings() {
        this.mAutoController.updateSystemSettings();
    }

    public void notifySystemBrightnessBarAdj(float adj, int rate) {
        this.mAutoController.notifySystemBrightnessBarAdj(adj, rate);
    }

    public void notifyScreenOnAdj(float adj) {
        this.mAutoController.notifyScreenOnAdj(adj);
    }

    public void onKeyEvent(KeyEvent event, boolean showing) {
        if (this.mSDCImpl != null) {
            this.mSDCImpl.onKeyEvent(event, showing);
        }
    }

    public void notifyDisplayConfigChange(int fps, int configBits) {
        this.mNotifyBrightness.notifyDisplayConfigChange(fps, configBits);
    }

    public void setIrEnabled() {
        BrightnessImpl.setIrEnabled();
    }
}
