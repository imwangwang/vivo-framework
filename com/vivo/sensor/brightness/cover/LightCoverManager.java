package com.vivo.sensor.brightness.cover;

import android.content.Context;
import android.view.DisplayInfo;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;

/* loaded from: classes.dex */
public class LightCoverManager {
    public static final int LIGHT_COVER_PROXIMITY = 0;
    public static final int LIGHT_COVER_SENSOR = 1;
    public static final int LIGHT_COVER_TOUCH = 2;
    private static final String TAG = "LightCoverManager";
    private static LightCoverManager mInstance = null;
    private boolean mCctCover = false;
    private Context mContext;
    private LightCoverSensorListener mLightCoverSensorListener;
    private LightCoverTouchListener mLightCoverTouchListener;
    private int mLightCoverType;

    public static synchronized LightCoverManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new LightCoverManager(context);
        }
        return mInstance;
    }

    private LightCoverManager(Context context) {
        this.mContext = null;
        this.mLightCoverSensorListener = null;
        this.mLightCoverTouchListener = null;
        this.mLightCoverType = 0;
        this.mContext = context;
        if (BrightnessConfig.useLightCoverSensor() || BrightnessConfig.useTOFSensor()) {
            this.mLightCoverType = 1;
            this.mLightCoverSensorListener = new LightCoverSensorListener(context);
        } else if (BrightnessConfig.isUnderProx() || BrightnessConfig.useLightCoverTouch()) {
            this.mLightCoverType = 2;
            this.mLightCoverTouchListener = LightCoverTouchListener.getInstance(context);
        } else {
            this.mLightCoverType = 0;
        }
    }

    public int getLightCoverType() {
        return this.mLightCoverType;
    }

    public void updateLightCoverType(int foldDeviceState) {
        if (BrightnessConfig.isUnderProx() || (foldDeviceState == 1 && BrightnessConfig.useLightCoverTouch())) {
            this.mLightCoverType = 2;
            if (this.mContext != null) {
                this.mLightCoverTouchListener = LightCoverTouchListener.getInstance(this.mContext);
            }
        } else {
            this.mLightCoverType = 0;
        }
        SElog.i(TAG, "updateLightCoverType = " + this.mLightCoverType);
    }

    public boolean isLightCover() {
        switch (this.mLightCoverType) {
            case 0:
                float prox = InfoImpl.getProximity();
                boolean ret = prox < 5.0f || isCoverFlipBackCCT();
                return ret;
            case 1:
                boolean ret2 = this.mLightCoverSensorListener.isLightCover();
                return ret2;
            case 2:
                boolean ret3 = this.mLightCoverTouchListener.isLightCover();
                return ret3;
            default:
                return false;
        }
    }

    public void handleAutoMode(int mode) {
        if (this.mLightCoverType == 1 && this.mLightCoverSensorListener != null) {
            this.mLightCoverSensorListener.handleAutoMode(mode);
        }
    }

    public void notifyDisplayState(int state) {
        if (this.mLightCoverType == 1 && this.mLightCoverSensorListener != null) {
            this.mLightCoverSensorListener.notifyDisplayState(state);
        }
    }

    public void setCctCover(float[] eventValues) {
        boolean lastCctCover = this.mCctCover;
        this.mCctCover = ((int) ((eventValues[8] % 10000.0f) / 100.0f)) > 0;
        if (lastCctCover != this.mCctCover) {
            SElog.e(TAG, "setCctCover lastCctCover = " + lastCctCover + "; mCctCover = " + this.mCctCover + "; eventValues[8] = " + eventValues[8]);
        }
    }

    private boolean isCoverFlipBackCCT() {
        return InfoImpl.mIsFlipPhone && this.mCctCover && InfoImpl.getDeviceState() == 0;
    }

    public void notifyDisplayChanged(DisplayInfo displayInfo) {
        if (this.mLightCoverType == 2 && this.mLightCoverTouchListener != null) {
            this.mLightCoverTouchListener.notifyDisplayChanged(displayInfo);
        }
    }
}
