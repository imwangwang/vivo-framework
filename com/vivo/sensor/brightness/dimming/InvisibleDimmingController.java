package com.vivo.sensor.brightness.dimming;

import android.content.Context;
import android.util.FtFeature;
import android.view.Choreographer;
import com.android.internal.display.BrightnessSynchronizer;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.brightness.info.BrightnessInfo;
import com.vivo.sensor.brightness.modules.ElderBrightness;
import com.vivo.sensor.brightness.modules.GameBrightness;
import com.vivo.sensor.brightness.modules.MultiModeBrightness;
import com.vivo.sensor.brightness.modules.PemBrightness;
import com.vivo.sensor.brightness.modules.SBDBrightness;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import com.vivo.sensor.info.InfoManager;
import com.vivo.sensor.info.VivoSensorCallback;

/* loaded from: classes.dex */
public class InvisibleDimmingController {
    private static final String TAG = "InvisibleDimmingController";
    private static InvisibleDimmingController mInstance = null;
    private Context mContext;
    private Choreographer.FrameCallback mFrameCallback;
    private int mEmptyFlag = 1;
    private float lastBrightness = -2.0f;

    public static synchronized InvisibleDimmingController getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new InvisibleDimmingController(context);
        }
        return mInstance;
    }

    private InvisibleDimmingController(Context context) {
        this.mContext = null;
        this.mContext = context;
    }

    public void registerRefeshCallBack(int emptyFlag) {
        if (emptyFlag == 1 && this.mEmptyFlag == -1) {
            return;
        }
        if (emptyFlag != this.mEmptyFlag) {
            SElog.i(TAG, "registerRefeshCallBack cur state:" + this.mEmptyFlag + "; input[state]:" + emptyFlag + "; lastBrightness = " + this.lastBrightness);
        }
        this.mEmptyFlag = emptyFlag;
        if (this.mFrameCallback == null) {
            this.mFrameCallback = new Choreographer.FrameCallback() { // from class: com.vivo.sensor.brightness.dimming.InvisibleDimmingController.1
                @Override // android.view.Choreographer.FrameCallback
                public void doFrame(long frameTimeNanos) {
                    if (InvisibleDimmingController.this.mEmptyFlag == -1) {
                        if (BrightnessSynchronizer.floatEquals(InvisibleDimmingController.this.lastBrightness, -1.0f)) {
                            InvisibleDimmingController.this.mEmptyFlag = 0;
                            SElog.i(InvisibleDimmingController.TAG, "doFrame stop refresh when screen off. mEmptyFlag = " + InvisibleDimmingController.this.mEmptyFlag + "; lastBrightness = " + InvisibleDimmingController.this.lastBrightness);
                        } else {
                            Choreographer.getInstance().postFrameCallback(this);
                        }
                    }
                    VivoSensorCallback.DPCCallback callback = InfoImpl.getDPCCallback();
                    if (callback != null) {
                        callback.updateInvisibleBrightness();
                    }
                }
            };
        }
        if (this.mEmptyFlag == 1 && !BrightnessSynchronizer.floatEquals(this.lastBrightness, -1.0f)) {
            Choreographer.getInstance().postFrameCallback(this.mFrameCallback);
            this.mEmptyFlag = -1;
        }
    }

    public float getInvisibleDimmingBrightness(float finalBrightness, boolean invisibleBrightChange, int displayID) {
        boolean pemShouldEnd = true;
        if (BrightnessConfig.isMultilevel()) {
            finalBrightness = PemBrightness.getInstance().getLcmPemBrightness(finalBrightness, invisibleBrightChange);
            pemShouldEnd = PemBrightness.getInstance().pemShouldEnd();
            PemBrightness.getInstance().setPemEndFlag(true);
        }
        float finalBrightness2 = MultiModeBrightness.getInstance().getPowerSaveBrightnessPack(finalBrightness);
        if (BrightnessInfo.getAutoCCTMode()) {
            finalBrightness2 = MultiModeBrightness.getInstance().getColorTemperatureBrightness(finalBrightness2);
        }
        float finalBrightness3 = GameBrightness.getInstance().getGameEyeProtectBrightness(ElderBrightness.getInstance(this.mContext).getElderBrightness(SBDBrightness.getInstance().getColorTemperatureSBDBrightness(finalBrightness2)));
        boolean pdsShouldEnd = true;
        if (FtFeature.isFeatureSupport("vivo.hardware.display.vivo_smoothbrightness")) {
            if (PanelDimmingSimulator.getInstance(this.mContext).isCurrentDisplaySupport(displayID)) {
                InfoManager.getInstance(this.mContext).updateInvisibleBrightness(1);
                finalBrightness3 = PanelDimmingSimulator.getInstance(this.mContext).getPanelDimmingBrightness(finalBrightness3, invisibleBrightChange, displayID);
            }
            pdsShouldEnd = PanelDimmingSimulator.getInstance(this.mContext).shouldEnd();
        }
        if (pemShouldEnd && pdsShouldEnd) {
            InfoManager.getInstance(this.mContext).updateInvisibleBrightness(0);
        }
        this.lastBrightness = finalBrightness3;
        return finalBrightness3;
    }
}
