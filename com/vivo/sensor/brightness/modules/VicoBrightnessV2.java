package com.vivo.sensor.brightness.modules;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.common.SElog;
import java.util.Calendar;

/* loaded from: classes.dex */
public class VicoBrightnessV2 extends AbsVicoBrightness {
    public static final int RESET_TIME = 300000;
    public static final String TAG = "VicoBrightnessV2";
    public static VicoBrightnessV2 mInstance = null;

    public static synchronized AbsVicoBrightness getInstance(Context context, Looper looper) {
        if (mInstance == null) {
            mInstance = new VicoBrightnessV2(context, looper);
        }
        return mInstance;
    }

    public VicoBrightnessV2(Context context, Looper looper) {
        super(context, looper);
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public void handleVicoLux(int lux) {
        if (lux >= 100 && lux <= 500) {
            handleEnterVico();
            this.mHandler.removeMessages(15);
        } else if (lux < 50 || lux > 500) {
            this.mHandler.sendEmptyMessageDelayed(15, 3000L);
            handleExitVico();
        } else {
            this.mHandler.removeMessages(5);
            this.mHandler.removeMessages(15);
        }
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public void getVicoState() {
        int eyeProtect = getEyeProtectState();
        float vicoNit = Settings.System.getFloatForUser(this.mContext.getContentResolver(), AbsVicoBrightness.VICO_BRIGHTNESS_NIT, Float.NaN, ActivityManager.getCurrentUser());
        int exitVico = Settings.System.getIntForUser(this.mContext.getContentResolver(), AbsVicoBrightness.ENFORCE_EXIT_VICO, 0, ActivityManager.getCurrentUser());
        boolean vicoEnable = false;
        if (BrightnessInfo.isSupportVico() && BrightnessInfo.getVicoEnable() && eyeProtect == 1 && exitVico == 0) {
            vicoEnable = true;
        }
        SElog.d(TAG, "getVicoState eyeProtect = " + eyeProtect + " exitVico=" + exitVico + " vicoEnable=" + vicoEnable);
        PemBrightness.getInstance().onVicoBrightnessChanged(vicoNit, vicoEnable);
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public void getVicoBrightnessMode() {
        int eyeProtect = getEyeProtectState();
        boolean curVicoEnable = false;
        if (eyeProtect == 1 && BrightnessInfo.getVicoEnable()) {
            curVicoEnable = true;
        }
        SElog.e(TAG, "getVicoBrightnessMode curVicoEnable = " + curVicoEnable);
        if (!curVicoEnable) {
            closeVicoTimePolicy();
        } else {
            if (this.mVicoEnable != curVicoEnable) {
                this.mVicoUsedTime = 0;
                setVicoTime();
            }
            if (!this.mHandler.hasMessages(8)) {
                this.mHandler.sendEmptyMessage(8);
            }
            notifyCaculateVicoBrightness();
        }
        if (this.mVicoEnable != curVicoEnable) {
            PemBrightness.getInstance().onVicoBrightnessChanged(0.0f, curVicoEnable);
        }
        this.mVicoEnable = curVicoEnable;
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public void caculateVicoBrightness() {
        if (!this.mNeedModifyBrightness) {
            return;
        }
        this.mVicoUsedTime++;
        setVicoTime();
        SElog.d(TAG, "caculateVicoBrightness mVicoBrightnessNit：" + this.mVicoBrightnessNit + " mVicoUsedTime: " + this.mVicoUsedTime);
        this.mHandler.sendEmptyMessage(7);
        if (this.mVicoUsedTime >= DelayTime && this.mVicoUsedTime <= DelayTime + 60) {
            int calTime = this.mVicoUsedTime - DelayTime;
            this.mVicoBrightnessNit = (float) ((((calTime * (-0.0443d)) * calTime) + (calTime * 3.3513d)) - 1.7053E-13d);
            this.mHandler.sendEmptyMessage(6);
            notifyCaculateVicoBrightness();
        }
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public void handleScreenOn() {
        if (this.mVicoEnable) {
            cancelResetVicoModifyAlarm();
            this.mHandler.removeMessages(8);
            this.mHandler.sendEmptyMessage(8);
            long screenOffTime = SystemClock.elapsedRealtime() - this.mSceenOffTime;
            if (this.mSceenOffTime != -1 && screenOffTime > 300000) {
                this.mVicoUsedTime = 0;
                setVicoTime();
                this.mVicoBrightnessNit = 0.0f;
                this.mHandler.sendEmptyMessage(6);
                this.mHandler.sendEmptyMessage(7);
            }
            notifyCaculateVicoBrightness();
        }
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public void handleScreenOff() {
        this.mSceenOffTime = SystemClock.elapsedRealtime();
        this.mHandler.removeMessages(5);
        this.mHandler.removeMessages(8);
        if (this.mVicoEnable) {
            if (this.mResetVicoModifyIntent == null) {
                this.mResetVicoModifyIntent = getPendingIntent(AbsVicoBrightness.ACTION_RESET_VICO_USER_MODIFY);
            }
            if (this.mResetVicoTimeIntent == null) {
                this.mResetVicoTimeIntent = getPendingIntent(AbsVicoBrightness.ACTION_RESET_VICO_TIME_POLICY);
            }
            Calendar calendar = Calendar.getInstance();
            long now = calendar.getTimeInMillis();
            cancelResetVicoModifyAlarm();
            this.mAlarmManager.setExact(0, 1800000 + now, this.mResetVicoModifyIntent);
            this.mAlarmManager.setExact(0, 300000 + now, this.mResetVicoTimeIntent);
        }
    }

    @Override // com.vivo.sensor.brightness.modules.AbsVicoBrightness
    public int getEyeProtectState() {
        return 1;
    }
}
