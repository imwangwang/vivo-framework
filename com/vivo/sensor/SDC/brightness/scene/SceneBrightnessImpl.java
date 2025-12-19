package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.AiAbility.AiAbilityInfo;
import com.vivo.sensor.brightness.BrightnessImpl;
import java.util.Map;

/* loaded from: classes.dex */
public class SceneBrightnessImpl {
    private static SceneBrightnessImpl sInstance = null;
    private AppSwitch mAppSwitch;
    private BrightDC mBrightDC;
    private BrightnessAdjust mBrightnessAdjust;
    private CurveOptimized mCurveOptimized;
    private DirectBrightness mDirectBrightness;
    private HdrChangeListener mHdrChange;
    private LuxChange mLuxChange;
    private MultiMode mMultiMode;
    private ProgressBar mProgressBar;
    private ThirdBrightnessChange mThirdBrightnessChange;
    private WakeUpScreen mWakeUpScreen;
    private WindowBrightness mWindowBrightness;

    public static SceneBrightnessImpl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SceneBrightnessImpl.class) {
                if (sInstance == null) {
                    sInstance = new SceneBrightnessImpl(context);
                }
            }
        }
        return sInstance;
    }

    private SceneBrightnessImpl(Context context) {
        this.mAppSwitch = AppSwitch.getInstance(context);
        this.mProgressBar = ProgressBar.getInstance(context);
        this.mMultiMode = MultiMode.getInstance(context);
        this.mWindowBrightness = WindowBrightness.getInstance(context);
        this.mBrightnessAdjust = BrightnessAdjust.getInstance(context);
        this.mWakeUpScreen = WakeUpScreen.getInstance(context);
        this.mThirdBrightnessChange = ThirdBrightnessChange.getInstance(context);
        this.mLuxChange = LuxChange.getInstance(context);
        this.mHdrChange = HdrChangeListener.getInstance(context);
        this.mCurveOptimized = CurveOptimized.getInstance(context);
        this.mDirectBrightness = DirectBrightness.getInstance(context);
        this.mBrightDC = BrightDC.getInstance(context);
        CloseAutoModeListener.getInstance(context);
    }

    public void notifyNewLux(int lux) {
        this.mLuxChange.notifyNewLux(lux);
    }

    public void onForegroundActivitiesChanged() {
        this.mAppSwitch.onForegroundActivitiesChanged();
    }

    public void notifyBrightnessFloatChanged(Map params) {
        this.mProgressBar.notifyBrightnessFloatChanged(params);
        this.mMultiMode.notifyBrightnessFloatChanged(params);
    }

    public void notifyBrightnessFromWindowManager(float initialBrightness, float actualBrightness) {
        if (!BrightnessSynchronizer.floatEquals(initialBrightness, BrightnessInfo.getWindowBrightness())) {
            int lcm = Float.isNaN(actualBrightness) ? BrightnessInfo.getLcmBrightness() : BrightnessImpl.algo2Lcm(actualBrightness);
            int nit = Float.isNaN(actualBrightness) ? BrightnessInfo.getCurrentNit() : (int) BrightnessImpl.lcm2nit(lcm);
            BrightnessInfo.setBrightnessFromWindowManager(initialBrightness, lcm, nit);
            this.mWindowBrightness.notifyBrightnessFromWindowManager(initialBrightness, lcm, nit);
        }
    }

    public void notifyAutoAdjustEnd() {
        BrightnessInfo.notifyAutoAdjustEnd();
        this.mBrightnessAdjust.notifyAutoAdjustEnd();
    }

    public void notifyAdjustBrightness(int lastLcm, int lcm, int lastNit, int nit, int rate, int reason) {
        this.mBrightnessAdjust.notifyAdjustBrightness(lastLcm, lcm, lastNit, nit, rate, reason);
        if (rate == 0) {
            this.mDirectBrightness.notifyDirectBrightness(lastLcm, lcm, lastNit, nit, reason);
        }
    }

    public void notifyScreenState(boolean screenOn) {
        this.mWakeUpScreen.notifyScreenState(screenOn);
        this.mBrightnessAdjust.notifyScreenState(screenOn);
        this.mProgressBar.notifyScreenState(screenOn);
    }

    public void setSmallWindowMode(int smallWindow) {
        if (BrightnessInfo.getSmallWindow() != smallWindow) {
            this.mMultiMode.notifyModeChanged(smallWindow == 1 ? 43 : 44);
        }
        BrightnessInfo.setSmallWindowMode(smallWindow);
    }

    public void notifyRealHardwareBrightness(int br) {
        if (BrightnessInfo.getXdrLcmBrightness() != br) {
            if (br != -1) {
                if (BrightnessInfo.getXdrLcmBrightness() == -1) {
                    this.mMultiMode.notifyModeChanged(52);
                }
            } else {
                this.mMultiMode.notifyModeChanged(53);
            }
        }
        BrightnessInfo.setRealHardwareBrightness(br);
    }

    public void notifyHBMState(boolean state) {
        if (BrightnessInfo.getHBMState() != state) {
            this.mMultiMode.notifyModeChanged(state ? 60 : 61);
        }
        BrightnessInfo.setHBMState(state);
    }

    public void notifyPemSleepModeChange(int pemSleepMode) {
        if (BrightnessInfo.getPemSleepMode() != pemSleepMode) {
            this.mMultiMode.notifyModeChanged(pemSleepMode == 1 ? 68 : 69);
        }
        BrightnessInfo.setPemSleepMode(pemSleepMode);
    }

    public void notifyCarKitModeChange(boolean carKitMode) {
        if (BrightnessInfo.getCarKitMode() != carKitMode) {
            this.mMultiMode.notifyModeChanged(carKitMode ? 72 : 73);
        }
        BrightnessInfo.setCarKitMode(carKitMode);
    }

    public void notifyCarCastScreenModeChange(boolean carCastScreenMode) {
        if (BrightnessInfo.getCarCastScreenMode() != carCastScreenMode) {
            this.mMultiMode.notifyModeChanged(carCastScreenMode ? 74 : 75);
        }
        BrightnessInfo.setCarCastScreenMode(carCastScreenMode);
    }

    public void notifyRiderModeChange(boolean riderMode) {
        if (BrightnessInfo.getRiderMode() != riderMode) {
            this.mMultiMode.notifyModeChanged(riderMode ? 82 : 83);
        }
        BrightnessInfo.setRiderMode(riderMode);
    }

    public void notifySceneStatus(int type, float data) {
        int state = (int) data;
        if (type == 8) {
            if (BrightnessInfo.getInVehicleState() != state && state != -1) {
                this.mMultiMode.notifyModeChanged(state == 1 ? 76 : 77);
            }
            BrightnessInfo.setInVehicleState(state);
            return;
        }
        if (type == 3) {
            if (BrightnessInfo.getOnFootState() != state && state != -1) {
                this.mMultiMode.notifyModeChanged(state == 0 ? 70 : 71);
            }
            BrightnessInfo.setOnFootState(state);
        }
    }

    public void setAieScenarioStatus(int scenarioStatus) {
        boolean atHome = AiAbilityInfo.isAtHome(scenarioStatus);
        boolean atOffice = AiAbilityInfo.isAtOffice(scenarioStatus);
        if (BrightnessInfo.getAtHomeStatus() != atHome) {
            this.mMultiMode.notifyModeChanged(atHome ? 78 : 79);
        }
        BrightnessInfo.setAtHomeStatus(atHome);
        if (BrightnessInfo.getAtOfficeStatus() != atOffice) {
            this.mMultiMode.notifyModeChanged(atOffice ? 90 : 91);
        }
        BrightnessInfo.setAtOfficeStatus(atOffice);
    }

    public void notifySarReportStatus(boolean forbid) {
        if (BrightnessInfo.getSarReportStatus() != forbid) {
            this.mMultiMode.notifyModeChanged(forbid ? 87 : 86);
        }
        BrightnessInfo.setSarReportStatus(forbid);
    }

    public void setWifiStatus(boolean wifiConnected) {
        if (BrightnessInfo.getWifiStatus() != wifiConnected) {
            this.mMultiMode.notifyModeChanged(wifiConnected ? 80 : 81);
        }
        BrightnessInfo.setWifiStatus(wifiConnected);
    }

    public void notifyBrightnessChanged(String pkg) {
        this.mThirdBrightnessChange.notifyBrightnessChanged(pkg);
    }

    public void notifyRecordVcode() {
        this.mBrightDC.notifyRecordVcode();
    }

    public void notifyUserChanged() {
        this.mMultiMode.notifyModeChanged(63);
    }

    public void notifyOptimizedParam(int lux, int preLcm, int lcm, int preNit, int nit) {
        this.mCurveOptimized.notifyOptimizedParam(lux, preLcm, lcm, preNit, nit);
    }
}
