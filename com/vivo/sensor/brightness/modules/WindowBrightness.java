package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.provider.Settings;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.common.adj.BrightnessAdjust;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.autobrightness.curve.brightcurve.OriginBrightCurve;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.AutoList;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class WindowBrightness {
    private static final int FAST_RATE = 200;
    private static final int MSG_UPDATE_FLOAT_SETTING = 1;
    private static final int SLOW_RATE = 40;
    private static final String TAG = "WindowBrightness";
    private static final WindowBrightness instance = new WindowBrightness();
    private static WindowBrightnessHandler mHandler;
    private BrightnessAdjust mBrightnessAdjust;
    private Context mContext;
    private ContentResolver mResolver;
    private boolean mOverride = false;
    private float mUserBrightness = -1.0f;
    private long mExitWindowTs = -1;
    private String mLastForegroundWindowPkg = null;
    private String mForegroundWindowPkg = null;
    private float mLastWindowBrightness = 2.0f;
    private int mScreenState = 0;
    private boolean mIsQRcodeScene = false;
    private float mQRcodeBr = -1.0f;
    private boolean mIsSystemController = true;
    private boolean mBrightnessChanged = false;
    private float mExitWindowBrightness = -1.0f;
    private float mEnterWindowBrightness = -1.0f;
    private float mCurrentWindowSystemAdj = -1.0f;
    private float mScreenBrightnessOverrideFromWindowManager = Float.NaN;

    public static WindowBrightness getInstance() {
        return instance;
    }

    private WindowBrightness() {
        this.mContext = null;
        this.mBrightnessAdjust = null;
        this.mResolver = null;
        this.mContext = AutomaticBrightnessController.getContext();
        this.mBrightnessAdjust = BrightnessAdjust.getInstance(this.mContext);
        this.mResolver = this.mContext.getContentResolver();
        mHandler = new WindowBrightnessHandler(AutomaticBrightnessController.getInfoThread().getLooper());
    }

    public void updateWindowBrightness(float brightness) {
    }

    public float getOverrideBrightness(float brightnessState, boolean override) {
        float brightness = brightnessState;
        boolean overrideChanged = this.mOverride != override;
        if (overrideChanged) {
            handleOverrideChanged(brightnessState, override);
            SElog.i(TAG, "getOverrideBrightness brightnessState = " + brightnessState + "; mLastWindowBrightness = " + this.mLastWindowBrightness + " mCurrentWindowSystemAdj = " + this.mCurrentWindowSystemAdj + " mIsSystemController = " + this.mIsSystemController + " mForegroundWindowPkg = " + this.mForegroundWindowPkg + " mLastForegroundWindowPkg = " + this.mLastForegroundWindowPkg);
        }
        if (override) {
            brightness = handleOverrideBrightness(brightnessState, overrideChanged);
            handleEnterWindowBrightness(brightnessState, overrideChanged);
        } else {
            BrightnessInfo.setEnterWindowBrightness(false);
            this.mLastForegroundWindowPkg = this.mForegroundWindowPkg;
            restoreManualBrightness();
            AnimateBrightness.setWindowBrightnessRamp(false);
            if (!this.mIsSystemController) {
                this.mCurrentWindowSystemAdj = -1.0f;
            }
        }
        BrightnessInfo.setWindowStatus(override);
        BrightnessSynchronizer.setWindowStatus(override);
        SDCImpl.getInstance(this.mContext).notifyBrightnessFromWindowManager(brightnessState, brightness);
        return brightness;
    }

    private float handleOverrideBrightness(float brightnessState, boolean overrideChanged) {
        if (!overrideChanged && BrightnessInfo.getDynamicBrightnessScaleChanged() && BrightnessSynchronizer.floatEquals(brightnessState, this.mLastWindowBrightness)) {
            AnimateBrightness.setWindowBrightnessRamp(true);
            BrightnessInfo.setDynamicBrightnessScaleChanged(false);
        }
        if (!BrightnessSynchronizer.floatEquals(brightnessState, this.mLastWindowBrightness) || (!this.mForegroundWindowPkg.equals(this.mLastForegroundWindowPkg) && overrideChanged)) {
            AnimateBrightness.setWindowBrightnessRamp(false);
            this.mBrightnessChanged = true;
            this.mIsSystemController = false;
            updateSystemControllerStatus();
            if (overrideChanged) {
                this.mCurrentWindowSystemAdj = -1.0f;
            }
        } else {
            this.mBrightnessChanged = false;
        }
        float changedBrightness = getChangedBrightness(brightnessState, overrideChanged);
        this.mLastWindowBrightness = brightnessState;
        float brightness = getWindowBrightness(changedBrightness, overrideChanged);
        updateSystemProgressBar(brightness, overrideChanged);
        if (this.mIsSystemController) {
            BrightnessInfo.setSupportLuxChangeBrightness(true);
            return Float.NaN;
        }
        BrightnessImpl.setAutoBrightness(brightness);
        BrightnessInfo.setSupportLuxChangeBrightness(false);
        this.mExitWindowBrightness = brightness;
        return brightness;
    }

    private void handleEnterWindowBrightness(float brightnessState, boolean overrideChanged) {
        if (overrideChanged && !this.mIsSystemController) {
            BrightnessInfo.setEnterWindowBrightness(true);
        } else if (!BrightnessSynchronizer.floatEquals(brightnessState, this.mScreenBrightnessOverrideFromWindowManager)) {
            BrightnessInfo.setEnterWindowBrightness(false);
        }
        this.mScreenBrightnessOverrideFromWindowManager = brightnessState;
    }

    private void handleOverrideChanged(float brightnessState, boolean override) {
        this.mOverride = override;
        if (!override) {
            this.mUserBrightness = -1.0f;
            if (!this.mIsSystemController) {
                AutomaticBrightnessController.calcNewBrightness();
            }
            if (this.mScreenState != 1) {
                AnimateBrightness.setExitingWindow(true);
                this.mExitWindowTs = SystemClock.elapsedRealtime();
            }
            this.mQRcodeBr = -1.0f;
            this.mIsQRcodeScene = false;
            return;
        }
        if (this.mIsQRcodeScene) {
            getQRcodeSceneBr(brightnessState);
        }
    }

    private float getChangedBrightness(float brightness, boolean overrideChanged) {
        if (this.mCurrentWindowSystemAdj >= 0.0f) {
            if (this.mIsSystemController) {
                return this.mCurrentWindowSystemAdj;
            }
            if (this.mLastWindowBrightness < brightness) {
                if (!BrightnessSynchronizer.floatEquals(this.mCurrentWindowSystemAdj, 1.0f) && !BrightnessSynchronizer.floatEquals(this.mLastWindowBrightness, 1.0f)) {
                    this.mCurrentWindowSystemAdj += ((brightness - this.mLastWindowBrightness) * (1.0f - this.mCurrentWindowSystemAdj)) / (1.0f - this.mLastWindowBrightness);
                }
            } else if (!BrightnessSynchronizer.floatEquals(this.mCurrentWindowSystemAdj, 3.3530043E-5f) && !BrightnessSynchronizer.floatEquals(this.mLastWindowBrightness, 0.0f)) {
                this.mCurrentWindowSystemAdj -= ((this.mLastWindowBrightness - brightness) * this.mCurrentWindowSystemAdj) / this.mLastWindowBrightness;
                if (brightness <= 0.01f && this.mCurrentWindowSystemAdj > 0.01f) {
                    this.mCurrentWindowSystemAdj = 0.01f;
                }
            }
            return this.mCurrentWindowSystemAdj;
        }
        if (!this.mBrightnessChanged && overrideChanged && this.mExitWindowBrightness > 0.0f) {
            if (!AutoList.getInstance().isSystemWindowList(this.mForegroundWindowPkg)) {
                return this.mBrightnessAdjust.float2Adj(this.mExitWindowBrightness, true);
            }
            return this.mExitWindowBrightness;
        }
        return brightness;
    }

    private float getWindowBrightness(float brightnessState, boolean overrideChanged) {
        if (this.mUserBrightness > 0.0f && !overrideChanged) {
            return this.mUserBrightness;
        }
        if (this.mIsQRcodeScene && this.mQRcodeBr > 0.0f) {
            return this.mQRcodeBr;
        }
        if (BrightnessSynchronizer.floatEquals(brightnessState, 0.0f)) {
            brightnessState = 1.0f / BrightnessImpl.maxAlgoBrightness();
        }
        if (!AutoList.getInstance().isSystemWindowList(this.mForegroundWindowPkg)) {
            return this.mBrightnessAdjust.adj2Float(brightnessState);
        }
        return brightnessState;
    }

    private void updateSystemProgressBar(float brightness, boolean overrideChanged) {
        if (!this.mIsSystemController && BrightnessConfig.supportWindowDrag()) {
            if (!BrightnessInfo.isAutoMode() && overrideChanged) {
                this.mEnterWindowBrightness = Settings.System.getFloatForUser(this.mResolver, "screen_brightness_float", 0.4f, ActivityManager.getCurrentUser());
            }
            Message msg = mHandler.obtainMessage(1);
            msg.obj = Float.valueOf(brightness);
            mHandler.removeMessages(1);
            mHandler.sendMessage(msg);
        }
    }

    private void restoreManualBrightness() {
        if (!this.mIsSystemController && BrightnessConfig.supportWindowDrag() && !BrightnessInfo.isAutoMode() && this.mEnterWindowBrightness > 0.0f) {
            Message msg = mHandler.obtainMessage(1);
            msg.obj = Float.valueOf(this.mEnterWindowBrightness);
            mHandler.removeMessages(1);
            mHandler.sendMessage(msg);
            this.mEnterWindowBrightness = -1.0f;
        }
    }

    private class WindowBrightnessHandler extends Handler {
        public WindowBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    WindowBrightness.this.updateFloatSetting(((Float) msg.obj).floatValue());
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFloatSetting(float brightness) {
        float adj = this.mBrightnessAdjust.float2Adj(brightness, true);
        Settings.System.putFloatForUser(this.mResolver, "screen_brightness_float", brightness, ActivityManager.getCurrentUser());
        Settings.System.putFloatForUser(this.mResolver, "vivo_screen_auto_brightness_adj", adj, ActivityManager.getCurrentUser());
    }

    public void updateApplicationProgressBar(float brightness, String adjChangeBy) {
        VivoSensorCallback.DPCCallback callback;
        if (("com.android.systemui".equals(adjChangeBy) || isSettingsModify(adjChangeBy)) && (callback = InfoImpl.getDPCCallback()) != null && BrightnessInfo.getWindowStatus() && BrightnessConfig.supportWindowDrag()) {
            this.mCurrentWindowSystemAdj = brightness;
            if (!BrightnessInfo.isAutoMode()) {
                this.mEnterWindowBrightness = this.mBrightnessAdjust.adj2Float(brightness);
            }
            this.mIsSystemController = true;
            BrightnessInfo.setEnterWindowBrightness(false);
            updateSystemControllerStatus();
            BrightnessImpl.setAutoBrightness(this.mBrightnessAdjust.adj2Float(brightness));
            callback.updateVivoSensorState(12);
        }
        if (!BrightnessInfo.getWindowStatus() && !this.mIsSystemController) {
            this.mCurrentWindowSystemAdj = -1.0f;
        }
    }

    public void autoModeChange(String offBy) {
        if (("com.android.systemui".equals(offBy) || isSettingsModify(offBy)) && BrightnessInfo.getWindowStatus() && BrightnessConfig.supportWindowDrag()) {
            this.mIsSystemController = true;
            BrightnessInfo.setEnterWindowBrightness(false);
            updateSystemControllerStatus();
        }
    }

    private void updateSystemControllerStatus() {
        SDCImpl.getInstance(this.mContext).setSystemControllerStatus(this.mIsSystemController);
    }

    private boolean isSettingsModify(String pkg) {
        return "com.android.settings".equals(pkg) && "com.android.settings".equals(BrightnessImpl.getForegroundPkg());
    }

    public void notifySystemBrightnessBarAdj(float adj, int rate) {
        if ((rate == 40 || rate == 200) && BrightnessInfo.getWindowStatus() && BrightnessConfig.supportWindowDrag() && this.mIsSystemController && this.mCurrentWindowSystemAdj > 0.0f) {
            this.mCurrentWindowSystemAdj = adj;
        }
    }

    public void notifyScreenOnAdj(float adj) {
        if (BrightnessInfo.getWindowStatus() && BrightnessConfig.supportWindowDrag() && this.mIsSystemController && this.mCurrentWindowSystemAdj > 0.0f) {
            this.mCurrentWindowSystemAdj = adj;
        }
    }

    public boolean isValidLux(long now, float lux) {
        boolean valid;
        if (isFaceFillLight()) {
            valid = this.mExitWindowTs <= 0 || now - this.mExitWindowTs >= 300;
        } else {
            valid = this.mExitWindowTs <= 0 || now - this.mExitWindowTs >= 1000;
        }
        SElog.i(TAG, "lux = " + lux + "; mExitWindowTs = " + this.mExitWindowTs + "; now = " + now + "; valid = " + valid);
        return valid;
    }

    public void notifyWindowPkg(String pkg, String includedTitle) {
        if (!pkg.equals(this.mForegroundWindowPkg)) {
            this.mLastForegroundWindowPkg = this.mForegroundWindowPkg;
            this.mForegroundWindowPkg = pkg;
        }
        this.mIsQRcodeScene = AutoList.getInstance().isQRcodeWhiteList(includedTitle);
    }

    public void screenStateChanged(int state) {
        this.mScreenState = state;
    }

    public boolean isFaceUnlockTimeout(long now, long timeGap) {
        if (!isFaceFillLight() || now - this.mExitWindowTs >= timeGap) {
            return true;
        }
        return false;
    }

    public boolean isFaceFillLight() {
        return this.mForegroundWindowPkg != null && this.mForegroundWindowPkg.contains("com.android.systemui");
    }

    private void getQRcodeSceneBr(float windowBr) {
        double windowNit = CurveConfig.algoFloat2Nit(windowBr);
        double autoNit = 320.0d;
        float autoBr = CurveConfig.nit2Algo(320.0d);
        if (BrightnessInfo.isAutoMode() && BrightnessInfo.getCurrentLux() >= 0) {
            if (BrightnessInfo.getCurrentLux() < 30) {
                autoNit = (BrightnessInfo.getCurrentLux() * 6.5d) + 125.0d;
                autoBr = CurveConfig.nit2Algo(autoNit);
            } else {
                autoBr = Math.max(autoBr, BrightnessImpl.algoInt2AlgoFloat((int) OriginBrightCurve.getInstance().calcBrightness(BrightnessInfo.getCurrentLux())));
                autoNit = CurveConfig.algoFloat2Nit(autoBr);
            }
        }
        this.mQRcodeBr = Math.max(autoBr, BrightnessInfo.getCurrentBrightFloat());
        SElog.i(TAG, "getQRcodeSceneBr windowBr = " + windowBr + "; windowNit = " + windowNit + "; isAutoMode = " + BrightnessInfo.isAutoMode() + "; getCurrentLux = " + BrightnessInfo.getCurrentLux() + "; getCurrentBrightFloat = " + BrightnessInfo.getCurrentBrightFloat() + "; autoBr = " + autoBr + "; autoNit = " + autoNit + "; qrcodebr = " + this.mQRcodeBr);
    }
}
