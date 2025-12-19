package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import java.util.ArrayList;
import java.util.Objects;

/* loaded from: classes.dex */
public class WindowBrightness extends BaseSceneRecord {
    private static final float EPSILON = 1.0E-6f;
    private static final int MSG_DRAG_WIMDOW_BRIGHTNESS = 2;
    private static final int MSG_ENTER_WIMDOW_BRIGHTNESS = 1;
    private static final int MSG_EXIT_WIMDOW_BRIGHTNESS = 3;
    private static final int MSG_UNREGISTER_ACC = 4;
    private static final String TAG = "WindowBrightness";
    private static WindowBrightness sInstance = null;
    private Context mContext;
    private RegisterSensor mRegisterLight;
    private float mScreenBrightnessOverrideFromWindowManager = Float.NaN;
    private long mStartTiggerTime = -1;
    private long mEnterWindowTime = -1;
    private long mDragStartTime = -1;
    private int mPreLcm = -1;
    private int mPreNit = -1;
    private boolean mWindowDraged = false;
    private boolean mExitWindow = true;
    private ArrayList<SceneRecordInfo> mRecordList = new ArrayList<>();
    private WindowDragHandler mHandler = new WindowDragHandler(SDCImpl.getThread().getLooper());

    public static WindowBrightness getInstance(Context context) {
        if (sInstance == null) {
            synchronized (WindowBrightness.class) {
                if (sInstance == null) {
                    sInstance = new WindowBrightness(context);
                }
            }
        }
        return sInstance;
    }

    private WindowBrightness(Context context) {
        this.mRegisterLight = null;
        this.mContext = context;
        this.mRegisterLight = RegisterSensor.getInstance(context);
    }

    public void notifyBrightnessFromWindowManager(float brightness, int lcm, int nit) {
        if (Float.isNaN(brightness) || brightness < 0.0f) {
            handleExitWindowBrightness();
            this.mScreenBrightnessOverrideFromWindowManager = Float.NaN;
        } else if (Float.isNaN(this.mScreenBrightnessOverrideFromWindowManager) || Math.abs(brightness - this.mScreenBrightnessOverrideFromWindowManager) >= EPSILON) {
            HighTemperature.getInstance(this.mContext).ignorePemChange();
            if (isBrightnessForEntry()) {
                AppSwitch.getInstance(this.mContext).ignoreAppChange();
            }
            handleEnterWindowBrightness(brightness, lcm, nit);
            handleDragWindowBrightness(brightness, lcm, nit);
            BrightnessInfo.setBrightness(lcm, nit);
            this.mScreenBrightnessOverrideFromWindowManager = brightness;
        }
    }

    private void handleExitWindowBrightness() {
        if (!this.mExitWindow) {
            this.mExitWindow = true;
            this.mEnterWindowTime = -1L;
            this.mWindowDraged = false;
            HighTemperature.getInstance(this.mContext).ignorePemChange();
            AppSwitch.getInstance(this.mContext).ignoreAppChange();
            this.mHandler.removeMessages(3);
            this.mHandler.sendEmptyMessage(3);
        }
    }

    private boolean isBrightnessForEntry() {
        if (!Float.isNaN(this.mScreenBrightnessOverrideFromWindowManager)) {
            return false;
        }
        long interval = CommonInfo.getPkgChangeTime() > 0 ? SystemClock.elapsedRealtime() - CommonInfo.getPkgChangeTime() : -1L;
        return interval < 2000 && interval >= 0;
    }

    private void handleEnterWindowBrightness(float brightness, int lcm, int nit) {
        if (Float.isNaN(this.mScreenBrightnessOverrideFromWindowManager) && !Float.isNaN(brightness)) {
            BrightnessInfo.setPreAutoBrightness();
            BrightnessAdjust.getInstance(this.mContext).notifyAutoAdjustEnd();
            this.mExitWindow = false;
            this.mEnterWindowTime = SystemClock.elapsedRealtime();
            handleFirstWindowBrightness();
            this.mHandler.removeMessages(1);
            Message msg = this.mHandler.obtainMessage(1);
            msg.arg1 = BrightnessInfo.isSystemControlBrightness() ? BrightnessInfo.getPreAutoLcm() : lcm;
            msg.arg2 = BrightnessInfo.isSystemControlBrightness() ? BrightnessInfo.getPreAutoNit() : nit;
            this.mHandler.sendMessageDelayed(msg, 400L);
        }
    }

    private void handleDragWindowBrightness(float brightness, int lcm, int nit) {
        if (!Float.isNaN(this.mScreenBrightnessOverrideFromWindowManager) && !Float.isNaN(brightness)) {
            if (!this.mWindowDraged) {
                this.mWindowDraged = true;
                if (!this.mHandler.hasMessages(1)) {
                    handleFirstWindowBrightness();
                }
            }
            this.mHandler.removeMessages(1);
            this.mHandler.removeMessages(2);
            Message msg = this.mHandler.obtainMessage(2);
            msg.arg1 = lcm;
            msg.arg2 = nit;
            this.mHandler.sendMessageDelayed(msg, 2000L);
        }
    }

    private void handleFirstWindowBrightness() {
        CommonInfo.resetCurAccData();
        RegisterSensor.getInstance(this.mContext).registerAcc();
        this.mHandler.sendEmptyMessageDelayed(4, 1000L);
        this.mStartTiggerTime = System.currentTimeMillis() / 1000;
        this.mDragStartTime = SystemClock.elapsedRealtime();
        this.mPreLcm = BrightnessInfo.getLcmBrightness();
        this.mPreNit = BrightnessInfo.getCurrentNit();
        this.mRegisterLight.registerLight();
    }

    private class WindowDragHandler extends Handler {
        public WindowDragHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    WindowBrightness.this.recordEnterWindowBrightness(msg.arg1, msg.arg2);
                    break;
                case 2:
                    WindowBrightness.this.recordDragBrightness(msg.arg1, msg.arg2);
                    break;
                case 3:
                    WindowBrightness.this.recordExitBrightness();
                    break;
                case 4:
                    RegisterSensor.getInstance(WindowBrightness.this.mContext).unregisterAcc();
                    break;
            }
        }
    }

    public void recordEnterWindowBrightness(int i, int i2) {
        this.mRecordList.clear();
        SceneRecordInfo sceneRecordInfo = new SceneRecordInfo();
        Objects.requireNonNull(sceneRecordInfo);
        SceneRecordInfo.ScreenBrightnessInfo screenBrightnessInfo = sceneRecordInfo.new ScreenBrightnessInfo();
        screenBrightnessInfo.setNitAndLcm(String.valueOf(this.mPreNit), String.valueOf(i2), String.valueOf(this.mPreLcm), String.valueOf(i));
        SceneRecordInfo sceneRecordInfo2 = getSceneRecordInfo(26, screenBrightnessInfo);
        sceneRecordInfo2.ambientLight.before2Lux = this.mRegisterLight.getLightLux();
        sceneRecordInfo2.ambientLight.afterLux = this.mRegisterLight.getLightLux();
        sceneRecordInfo2.ambientLight.cctLux = this.mRegisterLight.getCctLux();
        BrightnessInfo.setWindowBrightnessVedio(CommonInfo.isVedio() ? 1 : 0);
        this.mRecordList.add(sceneRecordInfo2);
        this.mWindowDraged = false;
        this.mPreLcm = i;
        this.mPreNit = i2;
        this.mRegisterLight.unregisterLight();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordDragBrightness(int i, int i2) {
        SceneRecordInfo sceneRecordInfo = new SceneRecordInfo();
        Objects.requireNonNull(sceneRecordInfo);
        SceneRecordInfo.ScreenBrightnessInfo screenBrightnessInfo = sceneRecordInfo.new ScreenBrightnessInfo();
        screenBrightnessInfo.setNitAndLcm(String.valueOf(this.mPreNit), String.valueOf(i2), String.valueOf(this.mPreLcm), String.valueOf(i));
        SceneRecordInfo sceneRecordInfo2 = getSceneRecordInfo(28, screenBrightnessInfo);
        sceneRecordInfo2.ambientLight.before2Lux = this.mRegisterLight.getLightLux();
        sceneRecordInfo2.ambientLight.afterLux = this.mRegisterLight.getLightLux();
        sceneRecordInfo2.ambientLight.cctLux = this.mRegisterLight.getCctLux();
        sceneRecordInfo2.time.autoAdjust = sceneRecordInfo2.time.autoAdjust > 0 ? sceneRecordInfo2.time.autoAdjust - 2 : sceneRecordInfo2.time.autoAdjust;
        BrightnessInfo.setWindowBrightnessVedio(CommonInfo.isVedio() ? 1 : 0);
        this.mRecordList.add(sceneRecordInfo2);
        this.mWindowDraged = false;
        this.mPreLcm = i;
        this.mPreNit = i2;
        this.mRegisterLight.unregisterLight();
    }

    @Override // com.vivo.sensor.SDC.brightness.scene.BaseSceneRecord
    protected void handleTimeInfo(SceneRecordInfo record) {
        SystemClock.elapsedRealtime();
        long screenOnTime = CommonInfo.getScreenOnTime() != -1 ? (this.mDragStartTime - CommonInfo.getScreenOnTime()) / 1000 : -1L;
        long autoOpenTime = BrightnessInfo.getOpenAutoTime() != -1 ? (this.mDragStartTime - BrightnessInfo.getOpenAutoTime()) / 1000 : -1L;
        long autoAdjustEndTime = (this.mEnterWindowTime == -1 || this.mDragStartTime == -1) ? -1L : (this.mDragStartTime - this.mEnterWindowTime) / 1000;
        record.time.tigger = this.mStartTiggerTime;
        record.time.screenOn = screenOnTime;
        record.time.openAutoMode = autoOpenTime;
        record.time.autoAdjust = autoAdjustEndTime;
        record.time.appChange = CommonInfo.getPkgChangeTime() != -1 ? (this.mDragStartTime - CommonInfo.getPkgChangeTime()) / 1000 : -1L;
    }

    @Override // com.vivo.sensor.SDC.brightness.scene.BaseSceneRecord
    protected void handleAppInfo(SceneRecordInfo record) {
        record.app.pkg = AppList.getPkgIndex(BrightnessInfo.getWindowPkg());
        record.app.apptype = CommonInfo.getAppType();
        record.app.subtype = CommonInfo.getSubType();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void recordExitBrightness() {
        if (BrightnessInfo.getAutoMode() == 0 || BrightnessInfo.isSystemControlBrightness()) {
            this.mDragStartTime = SystemClock.elapsedRealtime();
            SceneRecordInfo sceneRecordInfo = new SceneRecordInfo();
            Objects.requireNonNull(sceneRecordInfo);
            SceneRecordInfo.ScreenBrightnessInfo screenBrightnessInfo = sceneRecordInfo.new ScreenBrightnessInfo();
            screenBrightnessInfo.setNitAndLcm(String.valueOf(BrightnessInfo.isSystemControlBrightness() ? BrightnessInfo.getCurrentNit() : this.mPreNit), String.valueOf(BrightnessInfo.isSystemControlBrightness() ? BrightnessInfo.getCurrentNit() : BrightnessInfo.getPreAutoNit()), String.valueOf(BrightnessInfo.isSystemControlBrightness() ? BrightnessInfo.getLcmBrightness() : this.mPreLcm), String.valueOf(BrightnessInfo.isSystemControlBrightness() ? BrightnessInfo.getLcmBrightness() : BrightnessInfo.getPreAutoLcm()));
            SceneRecordInfo sceneRecordInfo2 = getSceneRecordInfo(27, screenBrightnessInfo);
            sceneRecordInfo2.deviceStatus.vedio = BrightnessInfo.getWindowBrightnessVedio();
            this.mRecordList.add(sceneRecordInfo2);
            BrightnessInfo.setWindowBrightnessVedio(CommonInfo.isVedio() ? 1 : 0);
            if (SceneChangeReason.getChangeReason() == 27) {
                SceneChangeReason.setChangeReason(-1);
            }
            this.mDragStartTime = -1L;
        }
        recordWholeInfo();
    }

    private void recordWholeInfo() {
        int size = this.mRecordList.size();
        if (size <= 0) {
            return;
        }
        boolean result = this.mRecordList.get(0).reason == 26;
        for (int index = 0; index < size; index++) {
            this.mRecordList.get(index).progressBar.adjustcount = result ? size - 1 : size;
        }
        BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(this.mRecordList);
        this.mRecordList.clear();
    }
}
