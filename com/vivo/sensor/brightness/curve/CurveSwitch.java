package com.vivo.sensor.brightness.curve;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.FtFeature;
import com.vivo.sensor.AiAbility.AiAbilityInfo;
import com.vivo.sensor.AiAbility.AiAutoBrightnessManager;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneChangeReason;
import com.vivo.sensor.autobrightness.curve.CurveImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.curve.optimization.CurveOptimization;
import com.vivo.sensor.brightness.info.AutoList;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.sensor.brightness.modules.AnimateBrightness;
import com.vivo.sensor.common.CommonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.implement.SensorConfig;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import java.util.HashMap;

/* loaded from: classes.dex */
public class CurveSwitch {
    private static final String AUTO_ENHANCE_BRIGHTNESS = "vivo_career_mode_auto_enhance_brightness_toggle_state";
    public static final String CAMERA_SCENE_CURVE_NAME = "_camera";
    private static final String CAREER_MODE = "vivo_career_mode_toggle_state";
    public static final String DEFAULT_BASE_CURVE_NAME = "default";
    private static final int DEFAULT_MODE = 1;
    public static final String DEFAULT_SCENE_CURVE_NAME = "";
    public static final String DRIVE_SCENE_CURVE_NAME = "_drive";
    public static final String FLIP_SUB_CURVE_NAME = "auto_flip_sub";
    public static final String FLIP_SUB_CURVE_PKG = "vivo_autobrightness_flip_sub";
    public static final String GAME_SCENE_CURVE_NAME = "_game";
    private static final String KEY_ANTI_FATIGUE = "anti_fatigue_brightness";
    private static final int MSG_GET_BOOT_CURVE = 1;
    private static final int MSG_OPTIMIZED_CURVE = 4;
    private static final int MSG_RESET_CURRENT_CURVE = 5;
    private static final int MSG_RESET_CURVE = 6;
    private static final int MSG_SET_USER_INFO = 3;
    private static final int MSG_SWITCH_BASE_CURVE = 2;
    private static final int MSG_SWITCH_SCENE_CURVE = 8;
    private static final String PERSONAL_CURVE_CASE = "vivo_personalized_brightness_case";
    private static final String PERSONAL_CURVE_ENABLE = "vivo_personalized_brightness_enable";
    public static final String RIDER_BASE_CURVE_NAME = "rider";
    private static final String TAG = "CurveSwitch";
    public static final String VICO_BASE_CURVE_NAME = "vico";
    private IActivityManager mActivityManager;
    private Context mContext;
    private CurveImpl mCurveImpl;
    private CurveSwitchHandler mHandler;
    private ContentResolver mResolver;
    private SDCImpl mSDCImpl;
    private ThresholdChanged mThresChanged;
    private AbsVicoBrightness mVicoBrightness;
    private PowerManager.WakeLock mWakeLock;
    private HandlerThread thread;
    private static final boolean mIsProfessionModeSupport = FtFeature.isFeatureSupport("vivo.software.professionmode");
    private static CurveSwitch mInstance = null;
    private final String OPTIMIZED_PARAM_DEFAULT = "vivo_brightness_optimized_default";
    private final String OPTIMIZED_PARAM_GAME = "vivo_brightness_optimized_game";
    private String mPkg = "";
    private String mCurveName = "default";
    private HashMap<String, CurveImpl> mCurveMap = new HashMap<>();
    private boolean mTempUserSettings = false;
    private final int MAX_ALGO_BRIGHTNESS = 16383;
    private boolean isDisplayLandScape = false;
    private boolean isDriveModeCurve = false;
    private int personalCurveType = 0;
    private boolean isRiderModeCurve = false;
    private boolean isCameraCurve = false;
    private boolean isGameCurve = false;
    private boolean isVicoModeCurve = false;
    private double[][] mLuxThres = {new double[]{-1.0d, 3.0d}, new double[]{-1.0d, 5.0d}, new double[]{0.0d, 7.0d}, new double[]{0.0d, 9.0d}, new double[]{0.0d, 11.0d}, new double[]{1.0d, 13.0d}, new double[]{1.0d, 15.0d}, new double[]{1.0d, 17.0d}, new double[]{2.0d, 19.0d}, new double[]{2.0d, 21.0d}, new double[]{3.0d, 27.0d}, new double[]{3.0d, -2.0d}, new double[]{3.0d, -2.0d}, new double[]{4.0d, -2.0d}, new double[]{4.0d, -2.0d}, new double[]{4.0d, -2.0d}};
    private int mModifyLux = -1;
    private int mModifyBr = -1;
    private long mModifyOnDefaultTs = -1;
    private long mResetDefaultTs = -1;
    private String mSceneCurveName = "";
    private String mBaseCurveName = "default";
    private HashMap<Integer, String> personalCurveNameMap = new HashMap<Integer, String>() { // from class: com.vivo.sensor.brightness.curve.CurveSwitch.1
        {
            put(0, "");
            put(1001, CurveImpl.PERSONAL_A_CURVE_NAME);
            put(1002, CurveImpl.PERSONAL_B_CURVE_NAME);
            put(1003, CurveImpl.PERSONAL_C_CURVE_NAME);
            put(1004, CurveImpl.PERSONAL_D_CURVE_NAME);
        }
    };
    private AutoList mAutoList = AutoList.getInstance();

    public static CurveSwitch getInstance(Context context) {
        if (mInstance == null) {
            synchronized (CurveSwitch.class) {
                if (mInstance == null) {
                    mInstance = new CurveSwitch(context);
                }
            }
        }
        return mInstance;
    }

    private CurveSwitch(Context context) {
        this.mSDCImpl = null;
        this.mContext = context;
        this.mResolver = this.mContext.getContentResolver();
        startHandler();
        setWakeLock();
        this.mSDCImpl = SDCImpl.getInstance(context);
        this.mThresChanged = ThresholdChanged.getInstance(this.mContext);
        initCurve();
        SElog.i(TAG, "CurveSwitch init!");
    }

    private void initCurve() {
        int ver = BrightnessConfig.getUserModifyVer();
        initRiderCurveState();
        initPersonalCurveState();
        initVicoCurveState();
        this.mCurveImpl = new CurveImpl(ver, getBaseCurveName(this.mCurveName));
        this.mCurveImpl.setCurveMaxNit(CurveConfig.algoInt2Nit(16383));
        this.mCurveName = getBaseCurveName(this.mCurveName);
        SElog.e(TAG, "initCurve : " + this.mCurveName);
        getBootCurve();
    }

    private void initRiderCurveState() {
        if (mIsProfessionModeSupport) {
            try {
                boolean z = false;
                int autoMode = Settings.System.getIntForUser(this.mResolver, "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
                int careerMode = Settings.Secure.getIntForUser(this.mResolver, CAREER_MODE, 0, ActivityManager.getCurrentUser());
                int autoEnhanceBrightness = Settings.Secure.getIntForUser(this.mResolver, AUTO_ENHANCE_BRIGHTNESS, 1, ActivityManager.getCurrentUser());
                Settings.System.getStringForUser(this.mResolver, "screen_brightness_mode_off_by", ActivityManager.getCurrentUser());
                if (autoMode == 1 && careerMode == 1 && autoEnhanceBrightness == 1) {
                    z = true;
                }
                this.isRiderModeCurve = z;
                SElog.e(TAG, "initRiderCurveState autoMode = " + autoMode + " careerMode = " + careerMode + " autoEnhanceBrightness = " + autoEnhanceBrightness + " isRiderModeCurve = " + this.isRiderModeCurve);
            } catch (Exception e) {
                SElog.e(TAG, "initRiderCurveState failed = " + e);
            }
        }
    }

    private void initPersonalCurveState() {
        try {
            int enable = Settings.System.getIntForUser(this.mResolver, PERSONAL_CURVE_ENABLE, ActivityManager.getCurrentUser());
            if (enable == 1) {
                this.personalCurveType = Settings.System.getIntForUser(this.mResolver, PERSONAL_CURVE_CASE, ActivityManager.getCurrentUser());
            }
            SElog.i(TAG, "initPersonalCurvetate enable = " + enable + "; personalCurveType = " + this.personalCurveType);
        } catch (Exception e) {
            SElog.e(TAG, "initPersonalCurvetate err = " + e);
        }
    }

    private void initVicoCurveState() {
        try {
            int enable = Settings.System.getIntForUser(this.mResolver, KEY_ANTI_FATIGUE, ActivityManager.getCurrentUser());
            boolean z = true;
            if (enable != 1) {
                z = false;
            }
            this.isVicoModeCurve = z;
            SElog.i(TAG, "initVicoCurveState isVicoModeCurve = " + this.isVicoModeCurve);
        } catch (Exception e) {
            SElog.e(TAG, "initVicoCurveState err = " + e);
        }
    }

    private void startHandler() {
        InfoManager.getInstance(this.mContext);
        this.mHandler = new CurveSwitchHandler(InfoManager.getThread().getLooper());
    }

    private void getBootCurve() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessageDelayed(1, 1000L);
    }

    private void setWakeLock() {
        PowerManager pm = (PowerManager) this.mContext.getSystemService("power");
        this.mWakeLock = pm.newWakeLock(1, TAG);
        this.mWakeLock.setReferenceCounted(false);
    }

    public void childModeChange(boolean mode) {
        if (mode) {
            this.mTempUserSettings = this.mCurveImpl.getUserSetting();
            this.mCurveImpl.setUserSettings(false);
        } else {
            this.mCurveImpl.setUserSettings(this.mTempUserSettings);
        }
    }

    public int calcBrightness(float lux) {
        int algoBrightness;
        if (SensorConfig.supportUseOriginNitCurve()) {
            algoBrightness = CurveConfig.nit2algoInt(this.mCurveImpl.calcNitBrightness(lux));
        } else {
            algoBrightness = (int) this.mCurveImpl.calcBrightness(lux);
        }
        SElog.d(TAG, "calcBrightness lux = " + lux + "; algo = " + algoBrightness + "; nit = " + CurveConfig.algoInt2Nit(algoBrightness));
        return algoBrightness;
    }

    public int calcUpLux(float lux) {
        double upLux;
        double d = lux;
        if (SensorConfig.supportUseOriginNitCurve()) {
            double upNit = this.mCurveImpl.calcUpNit(lux, CurveConfig.algoInt2Nit(calcBrightness(lux)));
            upLux = this.mCurveImpl.calcLuxFromNit(lux, upNit, true);
            if (lux <= 15.0f && upLux < this.mLuxThres[Math.max(0, Math.round(lux))][1]) {
                upLux = this.mLuxThres[Math.max(0, Math.round(lux))][1];
            }
            SElog.d(TAG, "calcUpLux lux = " + lux + " upNit = " + upNit + ", upLux = " + upLux + ", drag = " + this.mCurveImpl.getUserSetting());
        } else {
            upLux = this.mCurveImpl.calcUpLux(lux);
            SElog.d(TAG, "calcUpLux lux = " + lux + " upLux = " + upLux + ", drag = " + this.mCurveImpl.getUserSetting());
        }
        SElog.d(TAG, "calcUpLux upLux = " + upLux + ", drag = " + this.mCurveImpl.getUserSetting());
        return Math.round((float) upLux);
    }

    public int calcDownLux(float lux) {
        double downLux;
        double d = lux;
        if (SensorConfig.supportUseOriginNitCurve()) {
            double downNit = this.mCurveImpl.calcDownNit(lux, CurveConfig.algoInt2Nit(calcBrightness(lux)));
            downLux = this.mCurveImpl.calcLuxFromNit(lux, downNit, false);
            if (lux <= 15.0f && downLux > this.mLuxThres[Math.max(0, Math.round(lux))][0]) {
                downLux = this.mLuxThres[Math.max(0, Math.round(lux))][0];
            }
            SElog.d(TAG, "calcDownLux lux = " + lux + " downNit = " + downNit + ", downLux = " + downLux + ", drag = " + this.mCurveImpl.getUserSetting());
        } else {
            downLux = this.mCurveImpl.calcDownLux(lux);
            SElog.d(TAG, "calcUpLux lux = " + lux + " downLux = " + downLux + ", drag = " + this.mCurveImpl.getUserSetting());
        }
        SElog.d(TAG, "calcDownLux  downLux = " + downLux);
        if ((this.isDisplayLandScape || AiAbilityInfo.isAtHome(AiAutoBrightnessManager.getInstance().getAiScenarioStatus())) && BrightnessInfo.getSensorSceneOnfootStata() == 1) {
            SElog.d(TAG, "landscape and stay scene , downLux = " + downLux);
            if (downLux > 0.0d) {
                downLux /= 5.0d;
            }
        }
        return Math.round((float) downLux);
    }

    public boolean getUserSetting() {
        return this.mCurveImpl.getUserSetting();
    }

    public void setUseDynamicCurve(boolean flag) {
        this.mCurveImpl.setUseDynamicCurve(flag);
    }

    public void setUseNitThreshold(boolean flag) {
        this.mCurveImpl.setUseNitThreshold(flag);
    }

    public void setUserModifyInfo(int lux, int modifyBr) {
        setUserModifyInfo(lux, modifyBr, this.mCurveName);
        CurveOptimization.getInstance().setOptimizedCurve(lux, modifyBr, this.mCurveName);
    }

    public void setUserModifyInfo(int lux, int modifyBr, String curveName) {
        if (curveName.equals("default")) {
            this.mModifyOnDefaultTs = SystemClock.elapsedRealtime();
        }
        double modifyNit = CurveConfig.algoInt2Nit(modifyBr);
        getNewCurve(curveName);
        this.mCurveImpl.setUserModifyInfo(lux, modifyBr, modifyNit);
        Message msg = Message.obtain();
        msg.obj = curveName;
        msg.what = 3;
        this.mHandler.sendMessage(msg);
        this.mModifyLux = lux;
        this.mModifyBr = modifyBr;
    }

    public void optimizedCurve() {
        this.mWakeLock.acquire(500L);
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessage(4);
    }

    public void gameModeChange() {
        if (this.mAutoList.isGameCurve(this.mPkg) == this.isGameCurve) {
            return;
        }
        this.isGameCurve = this.mAutoList.isGameCurve(this.mPkg);
        this.mHandler.removeMessages(8);
        Message msg = this.mHandler.obtainMessage(8);
        if (this.isGameCurve) {
            msg.obj = "_game";
        } else {
            msg.obj = "";
        }
        this.mHandler.sendMessageDelayed(msg, 500L);
    }

    public void driveModeChange(boolean isDriveMode) {
        if (this.mAutoList.supportDrive() && this.isDriveModeCurve != isDriveMode) {
            this.isDriveModeCurve = isDriveMode;
            this.mHandler.removeMessages(8);
            Message msg = this.mHandler.obtainMessage(8);
            if (isDriveMode) {
                msg.obj = "_drive";
            } else {
                msg.obj = "default";
            }
            SElog.d(TAG, "drivemodeChange switch curve , isDriveModeCurve = " + this.isDriveModeCurve);
            this.mHandler.sendMessage(msg);
        }
    }

    public void riderModeChange(boolean isRiderMode) {
        if (this.mAutoList.supportRider() && this.isRiderModeCurve != isRiderMode) {
            this.isRiderModeCurve = isRiderMode;
            this.mHandler.removeMessages(2);
            Message msg = this.mHandler.obtainMessage(2);
            if (isRiderMode) {
                msg.obj = "rider";
            } else {
                msg.obj = "default";
            }
            SElog.d(TAG, "riderModeChange switch curve , isRiderModeCurve = " + this.isRiderModeCurve);
            this.mHandler.sendMessage(msg);
        }
    }

    public void vicoModeChange(boolean enable) {
        if (this.isVicoModeCurve == enable) {
            return;
        }
        this.isVicoModeCurve = enable;
        this.mHandler.removeMessages(2);
        Message msg = this.mHandler.obtainMessage(2);
        if (this.isVicoModeCurve) {
            msg.obj = "vico";
        } else {
            msg.obj = "default";
        }
        SElog.d(TAG, "vicoModeChange switch curve , isVicoModeCurve = " + this.isVicoModeCurve);
        this.mHandler.sendMessage(msg);
    }

    public void appChange(String pkg) {
        if (pkg.equals("com.android.permissioncontroller")) {
            return;
        }
        this.mPkg = pkg;
        boolean inFreeformOrMultiWindow = CommonUtil.isAppInFreeformModeOrMultiWindow(pkg);
        if (inFreeformOrMultiWindow) {
            return;
        }
        gameModeChange();
    }

    public void onCameraModeChanged() {
        if (BrightnessInfo.isCameraMode() == this.isCameraCurve) {
            return;
        }
        this.isCameraCurve = BrightnessInfo.isCameraMode();
        this.mHandler.removeMessages(8);
        Message msg = this.mHandler.obtainMessage(8);
        if (this.isCameraCurve) {
            msg.obj = "_camera";
        } else {
            msg.obj = "";
        }
        SElog.d(TAG, "onCameraModeChanged switch curve , isCameraCurve = " + this.isCameraCurve);
        this.mHandler.sendMessage(msg);
    }

    public void personalCurveChanged(int type) {
        if (this.personalCurveType == type || !this.personalCurveNameMap.containsKey(Integer.valueOf(type))) {
            return;
        }
        this.personalCurveType = type;
        this.mHandler.removeMessages(2);
        Message msg = this.mHandler.obtainMessage(2);
        msg.obj = this.personalCurveNameMap.get(Integer.valueOf(type));
        SElog.d(TAG, "personalCurveChanged switch curve , type = " + this.personalCurveType);
        this.mHandler.sendMessage(msg);
    }

    public void resetCurrentCurve() {
        this.mCurveImpl.setUserSettings(false);
        this.mHandler.removeMessages(5);
        this.mHandler.sendEmptyMessage(5);
        if (this.mCurveName.equals("default")) {
            this.mResetDefaultTs = SystemClock.elapsedRealtime();
        }
    }

    public void resetCurve(String curveName) {
        if (curveName.equals(this.mCurveName)) {
            resetCurrentCurve();
            return;
        }
        CurveImpl curve = getNewCurve(curveName);
        if (curve == null) {
            return;
        }
        curve.setUserSettings(false);
        Message msg = this.mHandler.obtainMessage(5);
        msg.obj = curveName;
        this.mHandler.sendMessage(msg);
    }

    public void handleUserSwitch() {
        String[] str = new String[3];
        if (getCurveParamFromSettings(str, this.mCurveImpl.getCurveName())) {
            this.mCurveImpl.setUserSettings(true);
            this.mCurveImpl.setCurveParam(str[0], str[1], str[2]);
        } else {
            this.mCurveImpl.setUserSettings(false);
        }
    }

    public void setDisplayLandScape(int orientation) {
        this.isDisplayLandScape = orientation == 0;
        this.mCurveImpl.setDisplayLandscape(this.isDisplayLandScape);
    }

    public void handleFlipIndCurveSwitch(int deviceState) {
        String curve = deviceState == 0 ? FLIP_SUB_CURVE_NAME : "default";
        boolean switchToFlipSub = this.mCurveName.equals("default") && curve.equals(FLIP_SUB_CURVE_NAME);
        this.mHandler.removeMessages(2);
        Message msg = this.mHandler.obtainMessage(2);
        msg.obj = switchToFlipSub ? FLIP_SUB_CURVE_PKG : this.mPkg;
        this.mHandler.sendMessage(msg);
    }

    private class CurveSwitchHandler extends Handler {
        public CurveSwitchHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    CurveSwitch.this.getBootCurveInner();
                    break;
                case 2:
                    CurveSwitch.this.handleSwitchBaseCurve((String) msg.obj);
                    break;
                case 3:
                    String curveName = (String) msg.obj;
                    CurveSwitch.this.storeCurveParamToSettings(curveName);
                    break;
                case 4:
                    CurveSwitch.this.optimizedCurveInner(1);
                    break;
                case 5:
                    CurveSwitch.this.handleResetCurrentCurve();
                    break;
                case 6:
                    CurveSwitch.this.handleResetCurve((String) msg.obj);
                    break;
                case 8:
                    CurveSwitch.this.handleSwitchSceneCurve((String) msg.obj);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getBootCurveInner() {
        BrightnessInfo.setVicoEnable(this.isVicoModeCurve);
        AbsVicoBrightness.getInstance(this.mContext, this.mHandler.getLooper()).getVicoState();
        AbsVicoBrightness.getInstance(this.mContext, this.mHandler.getLooper()).getVicoMode();
        BrightnessInfo.setCurveName(this.mCurveName);
        BrightnessInfo.setRiderMode(this.isRiderModeCurve);
        setCurveParamFromSettings(this.mCurveImpl, this.mCurveName);
        optimizedCurveInner(1);
        AutomaticBrightnessController.calcNewBrightness();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSwitchBaseCurve(String curveName) {
        String baseCurveName = getBaseCurveName(curveName);
        if (this.mBaseCurveName.equals(baseCurveName)) {
            SElog.i(TAG, "no need to switch baseCurve old = " + this.mBaseCurveName + "; new = " + baseCurveName);
            return;
        }
        SElog.i(TAG, "switch baseCurve old mBaseCurveName = " + this.mBaseCurveName + "; new curveName = " + baseCurveName);
        resetBaseCurve(this.mBaseCurveName);
        int shouldBrighter = shouldBrighter(this.mBaseCurveName, baseCurveName);
        this.mBaseCurveName = baseCurveName;
        handleCurveChange(this.mBaseCurveName + this.mSceneCurveName, shouldBrighter);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSwitchSceneCurve(String curveName) {
        String sceneCurveName = getSceneCurveName(curveName);
        if (this.mSceneCurveName.equals(sceneCurveName)) {
            SElog.i(TAG, "no need to switch sceneCurve old = " + this.mSceneCurveName + "; new = " + sceneCurveName);
            return;
        }
        SElog.i(TAG, "switch sceneCurve old mSceneCurveName = " + this.mSceneCurveName + "; new sceneCurveName = " + sceneCurveName);
        handleCameraCase(this.mSceneCurveName, sceneCurveName);
        int shouldBrighter = shouldBrighter(this.mSceneCurveName, sceneCurveName);
        this.mSceneCurveName = sceneCurveName;
        handleCurveChange(this.mBaseCurveName + this.mSceneCurveName, shouldBrighter);
    }

    private void handleCurveChange(String curveName, int shouldBrighter) {
        if (this.mCurveName == curveName) {
            return;
        }
        SElog.i(TAG, "handleCurveChange old curveName = " + this.mCurveName + "; new curveName = " + curveName + "; shouldBrighter = " + shouldBrighter + "; curveMap = " + this.mCurveMap);
        boolean notCalcNewBrightness = false;
        if (this.mCurveName.contains("_drive") && !curveName.contains("_drive")) {
            notCalcNewBrightness = true;
        }
        this.mCurveImpl = getNewCurve(curveName);
        this.mCurveName = curveName;
        BrightnessInfo.setCurveName(this.mCurveName);
        if (this.mCurveName.equals("default")) {
            AnimateBrightness.switchDefaultCurve(true);
        }
        if (this.mBaseCurveName.equals("default") || this.mBaseCurveName.equals(FLIP_SUB_CURVE_NAME) || this.mBaseCurveName.equals("_drive") || this.mBaseCurveName.equals("rider")) {
            this.mCurveImpl.setLimmitSlope(true);
        } else {
            this.mCurveImpl.setLimmitSlope(false);
        }
        insertModifyInfo(shouldBrighter);
        if (!notCalcNewBrightness) {
            AutomaticBrightnessController.calcNewBrightness();
        }
        if (this.mThresChanged != null) {
            this.mThresChanged.notifyCurveUpdate(calcBrightness(300.0f));
        }
        if (BrightnessInfo.getVicoEnable()) {
            if (this.mVicoBrightness == null) {
                Context context = this.mContext;
                InfoManager.getInstance(this.mContext);
                this.mVicoBrightness = AbsVicoBrightness.getInstance(context, InfoManager.getThread().getLooper());
            }
            this.mVicoBrightness.vicoResetVicoTimePolicy();
        }
        SceneChangeReason.setChangeReason(7);
    }

    private CurveImpl getNewCurve(String curveName) {
        CurveImpl curve;
        try {
            CurveImpl curve2 = this.mCurveMap.get(curveName);
            if (curve2 != null) {
                return curve2;
            }
            if (curveName.contains("_")) {
                int index = curveName.indexOf("_");
                String base = curveName.substring(0, index);
                String scene = curveName.substring(index);
                SElog.d(TAG, "getNewCurve base = " + base + " ; scene = " + scene);
                curve = new CurveImpl(BrightnessConfig.getUserModifyVer(), base, scene);
            } else {
                SElog.d(TAG, "getNewCurve = " + curveName);
                curve = new CurveImpl(BrightnessConfig.getUserModifyVer(), curveName);
            }
            SElog.d(TAG, "getNewCurve modify version = " + BrightnessConfig.getUserModifyVer());
            setCurveParamFromSettings(curve, curveName);
            this.mCurveMap.put(curveName, curve);
            curve.setCurveMaxNit(CurveConfig.algoInt2Nit(16383));
            return curve;
        } catch (Exception e) {
            SElog.i(TAG, "getNewCurve failed: " + e);
            return this.mCurveImpl;
        }
    }

    private void setCurveParamFromSettings(CurveImpl curve, String curveName) {
        String[] str = new String[3];
        if (getCurveParamFromSettings(str, curveName)) {
            curve.setUserSettings(true);
            curve.setCurveParam(str[0], str[1], str[2]);
        }
    }

    private boolean getCurveParamFromSettings(String[] param, String curveName) {
        try {
            param[0] = Settings.Secure.getStringForUser(this.mResolver, curveName + "_br", ActivityManager.getCurrentUser());
            param[1] = Settings.Secure.getStringForUser(this.mResolver, curveName + "_lux", ActivityManager.getCurrentUser());
            param[2] = Settings.Secure.getStringForUser(this.mResolver, curveName + "_slopeBr", ActivityManager.getCurrentUser());
            String ver = getCurveModifyVersion(curveName);
            if (isValidCurveSettings(param, ver)) {
                SElog.i(TAG, "getParam curveName = " + curveName + "; br = " + param[0] + "; lux = " + param[1] + "; slopeBr = " + param[2] + "; ver = " + ver);
                return true;
            }
            return false;
        } catch (Exception e) {
            SElog.i(TAG, "getCurveParamFromSettings failed = " + e);
            return false;
        }
    }

    private String getCurveModifyVersion(String curveName) {
        try {
            String ver = Settings.Secure.getStringForUser(this.mResolver, curveName + "_ver", ActivityManager.getCurrentUser());
            return ver;
        } catch (Exception e) {
            SElog.i(TAG, "getCurveModifyVersion failed = " + e);
            return "0";
        }
    }

    private boolean isValidCurveSettings(String[] param, String ver) {
        if (!ver.trim().equals(this.mCurveImpl.getVersion())) {
            SElog.i(TAG, "ver not match setting ver = " + ver + " : new ver" + this.mCurveImpl.getVersion());
            return false;
        }
        for (int i = 0; i < param.length; i++) {
            if (param[i] == null || param[i].length() < 5) {
                return false;
            }
        }
        String[] luxStr = param[1].split("\\,");
        if (luxStr.length < 0) {
            return false;
        }
        int maxLuxSection = (int) Double.parseDouble(luxStr[luxStr.length - 1]);
        if (maxLuxSection >= 0) {
            return true;
        }
        SElog.i(TAG, "luxSection max " + maxLuxSection);
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void storeCurveParamToSettings(String curveName) {
        try {
            CurveImpl curve = getNewCurve(curveName);
            String brStr = curve.getBrSecStr();
            String luxStr = curve.getLuxSecStr();
            String slopeBr = curve.getSlopeBrStr();
            String ver = this.mCurveImpl.getVersion();
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_br", brStr, ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_lux", luxStr, ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_slopeBr", slopeBr, ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_ver", ver, ActivityManager.getCurrentUser());
            if (this.mThresChanged != null) {
                this.mThresChanged.notifyCurveUpdate(calcBrightness(300.0f));
            }
            SElog.i(TAG, "setParam curveName = " + curveName + "; br = " + brStr + "; lux = " + luxStr + "; slopeBr = " + slopeBr + "; ver = " + ver);
        } catch (Exception e) {
            SElog.i(TAG, "storeCurveParamToSettings failed = " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void optimizedCurveInner(int optimizedMode) {
        switch (optimizedMode) {
            case 1:
                int[] iArr = new int[2];
                String baseCurve = getBaseCurveName(this.mCurveName);
                String gameCurve = baseCurve + "_game";
                optimizedCurveInnerForCurve(baseCurve);
                optimizedCurveInnerForCurve(gameCurve);
                int optimizedBrightness = calcBrightness(0.0f);
                if (BrightnessConfig.isUseLearnedDarkBrightness()) {
                    int currentBrightness = calcBrightness(0.0f);
                    int learnedDarkBrightness = LearnedDarkBrightness.getInstance().getLearnedDarkBrightness();
                    if (learnedDarkBrightness != -1 && learnedDarkBrightness < currentBrightness) {
                        setUserModifyInfo(0, learnedDarkBrightness);
                        if (this.mSDCImpl != null) {
                            this.mSDCImpl.notifyOptimizedParam(0, currentBrightness, learnedDarkBrightness);
                        }
                    }
                    SElog.d(TAG, "curBr = " + currentBrightness + ", optBr = " + optimizedBrightness + ", learnedBr = " + learnedDarkBrightness);
                }
                BrightnessInfo.setOptimizedCurve(false);
                break;
        }
    }

    private boolean getOptimizedParamFromSettings(int[] param, String optimizationCurve) {
        if (!this.mCurveImpl.getVersion().equals(getCurveModifyVersion("default"))) {
            return false;
        }
        try {
            String str = Settings.Secure.getStringForUser(this.mResolver, optimizationCurve, ActivityManager.getCurrentUser());
            if (str == null || str == "null") {
                return false;
            }
            String[] temp = str.split("\\,");
            param[0] = Integer.parseInt(temp[0]);
            param[1] = Integer.parseInt(temp[1]);
            SElog.i(TAG, "getOptimizedParamFromSettings lux = " + param[0] + "; br = " + param[1] + ", from " + optimizationCurve);
            Settings.Secure.putStringForUser(this.mResolver, optimizationCurve, "null", ActivityManager.getCurrentUser());
            return true;
        } catch (Exception e) {
            SElog.i(TAG, "getOptimizedParamFromSettings failed = " + e);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleResetCurrentCurve() {
        this.mCurveImpl.setUserSettings(false);
        this.mCurveImpl.resetParam();
        resetCurveParam(this.mCurveName);
        resetOptimizedParam(this.mCurveName);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleResetCurve(String curveName) {
        CurveImpl curve = getNewCurve(curveName);
        if (curve == null) {
            return;
        }
        SElog.i(TAG, "handleResetCurve : " + curveName);
        curve.setUserSettings(false);
        curve.resetParam();
        resetCurveParam(curveName);
        resetOptimizedParam(curveName);
    }

    private void resetCurveParam(String curveName) {
        try {
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_br", "null", ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_lux", "null", ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mResolver, curveName + "_slopeBr", "null", ActivityManager.getCurrentUser());
            Settings.Secure.putStringForUser(this.mResolver, "vivo_brightness_optimized", "null", ActivityManager.getCurrentUser());
            SElog.i(TAG, "resetCurveParam curveName = " + curveName + "; param = null");
        } catch (Exception e) {
            SElog.i(TAG, "resetCurveParam failed = " + e);
        }
    }

    private void resetOptimizedParam(String curveName) {
        try {
            if (!curveName.contains("_")) {
                Settings.Secure.putStringForUser(this.mResolver, "vivo_brightness_optimized_default", "null", ActivityManager.getCurrentUser());
            } else if (curveName.contains("_game")) {
                Settings.Secure.putStringForUser(this.mContext.getContentResolver(), "vivo_brightness_optimized_game", "null", ActivityManager.getCurrentUser());
            }
        } catch (Exception e) {
            SElog.i(TAG, "resetOptimizedParam failed = " + e);
        }
    }

    private void handleCameraCase(String oldSceneName, String newSceneName) {
        if (oldSceneName.equals("_camera")) {
            handleResetCurve(this.mBaseCurveName + oldSceneName);
        }
        if (newSceneName.equals("_camera")) {
            String[] str = new String[3];
            if (getCurveParamFromSettings(str, this.mBaseCurveName + oldSceneName)) {
                CurveImpl curve = getNewCurve(this.mBaseCurveName + newSceneName);
                curve.setUserSettings(true);
                curve.setCurveParam(str[0], str[1], str[2]);
            }
        }
    }

    public int calcOriginBrightness(float lux) {
        if (SensorConfig.supportUseOriginNitCurve()) {
            return CurveConfig.nit2algoInt(this.mCurveImpl.calcOriginBrightnessNit(lux));
        }
        return Math.round((float) this.mCurveImpl.calcOriginBrightness(lux));
    }

    private void resetBaseCurve(String baseName) {
        for (String key : this.mCurveMap.keySet()) {
            if (key.contains(baseName)) {
                handleResetCurve(key);
            }
        }
    }

    private String getBaseCurveName(String curveName) {
        return this.isRiderModeCurve ? "rider" : this.personalCurveType != 0 ? this.personalCurveNameMap.containsKey(Integer.valueOf(this.personalCurveType)) ? this.personalCurveNameMap.get(Integer.valueOf(this.personalCurveType)) : "default" : this.isVicoModeCurve ? "vico" : "default";
    }

    private String getSceneCurveName(String curveName) {
        return this.isGameCurve ? "_game" : this.isCameraCurve ? "_camera" : this.isDriveModeCurve ? "_drive" : "";
    }

    private int shouldBrighter(String oldCurveName, String newCurveName) {
        return 0;
    }

    private void insertModifyInfo(int shouldBrighter) {
        if (this.mSceneCurveName.equals("_game") && SystemClock.elapsedRealtime() - this.mModifyOnDefaultTs < 15000 && this.mModifyOnDefaultTs > this.mResetDefaultTs && this.mModifyLux >= 0 && this.mModifyBr >= 0) {
            setUserModifyInfo(this.mModifyLux, this.mModifyBr);
        }
        if (shouldBrighter == 0) {
            return;
        }
        int nowLux = BrightnessInfo.getCurrentLux();
        int expectedAlgo = calcBrightness(nowLux);
        int nowAlgo = CurveConfig.algoFloat2AlgoInt(InfoImpl.getCurrentAlgoFloat());
        if ((shouldBrighter > 0 && expectedAlgo < nowAlgo) || (shouldBrighter < 0 && expectedAlgo > nowAlgo)) {
            setUserModifyInfo(nowLux, nowAlgo);
            SElog.d(TAG, "insertModifyInfo  nowLux = " + nowLux + "; nowAlgo = " + nowAlgo + "; expectedAlgo = " + expectedAlgo + "; shouldBrighter = " + shouldBrighter);
        }
    }

    private boolean isSupportOptimization(String curveName) {
        if (!curveName.contains("_") || curveName.contains("_game")) {
            return true;
        }
        return false;
    }

    private void optimizedCurveInnerForCurve(String curveName) {
        if (curveName == null) {
            return;
        }
        int[] param = new int[2];
        String optimizationCurve = "vivo_brightness_optimized_default";
        if (curveName.contains("_game")) {
            optimizationCurve = "vivo_brightness_optimized_game";
        }
        if (getOptimizedParamFromSettings(param, optimizationCurve)) {
            int preAlgoInt = calcBrightness(param[0]);
            setUserModifyInfo(param[0], param[1], curveName);
            SElog.d(TAG, "optimizedCurveInnerForCurve " + curveName);
            if (this.mSDCImpl != null) {
                this.mSDCImpl.notifyOptimizedParam(param[0], preAlgoInt, param[1]);
            }
        }
    }
}
