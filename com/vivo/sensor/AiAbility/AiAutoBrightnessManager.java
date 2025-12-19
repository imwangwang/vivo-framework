package com.vivo.sensor.AiAbility;

import android.content.Context;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.AutomaticBrightnessController;
import com.vivo.sensor.brightness.curve.optimization.CurveOptimization;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class AiAutoBrightnessManager {
    public static final String TAG = "AiAutobrightnessManager";
    private static AiAutoBrightnessManager mInstance = null;
    private Context mContext;
    private int[] mTimeIntenal = {0, 15, 60};
    private double[] mRange = {1.3d, 1.5d, 1.75d};
    private int mCurrentScenarioStatus = -1;
    private int mPreScenarioStatus = -1;

    public static AiAutoBrightnessManager getInstance(Context context) {
        if (mInstance == null) {
            synchronized (AiAutoBrightnessManager.class) {
                if (mInstance == null) {
                    mInstance = new AiAutoBrightnessManager(context);
                }
            }
        }
        return mInstance;
    }

    public static AiAutoBrightnessManager getInstance() {
        if (mInstance == null) {
            synchronized (AiAutoBrightnessManager.class) {
                if (mInstance == null) {
                    mInstance = new AiAutoBrightnessManager(AutomaticBrightnessController.getContext());
                }
            }
        }
        return mInstance;
    }

    private AiAutoBrightnessManager(Context context) {
        this.mContext = null;
        this.mContext = context;
    }

    public int getAiScenarioStatus() {
        return this.mCurrentScenarioStatus;
    }

    public void setAieScenarioStatus(int scenarioStatus) {
        this.mPreScenarioStatus = this.mCurrentScenarioStatus;
        this.mCurrentScenarioStatus = scenarioStatus;
        if (this.mCurrentScenarioStatus != this.mPreScenarioStatus) {
            SElog.d(TAG, "update scenario from " + this.mPreScenarioStatus + " to " + this.mCurrentScenarioStatus);
            updateCurveOptimization();
        }
    }

    private void updateCurveOptimization() {
        if (!AiAbilityInfo.isAtHome(this.mPreScenarioStatus) && AiAbilityInfo.isAtHome(this.mCurrentScenarioStatus)) {
            SDCImpl.getInstance(this.mContext).setOptimizedType(2);
            CurveOptimization.getInstance().updateCurveOptimizationForScenarioChange(this.mTimeIntenal[0], this.mRange[0]);
        }
        if (AiAbilityInfo.isAtHome(this.mPreScenarioStatus) && !AiAbilityInfo.isAtHome(this.mCurrentScenarioStatus)) {
            SDCImpl.getInstance(this.mContext).setOptimizedType(3);
            CurveOptimization.getInstance().updateCurveOptimizationForScenarioChange(this.mTimeIntenal[0], this.mRange[0]);
        }
        if (!AiAbilityInfo.isAtOffice(this.mPreScenarioStatus) && AiAbilityInfo.isAtOffice(this.mCurrentScenarioStatus)) {
            SDCImpl.getInstance(this.mContext).setOptimizedType(4);
            CurveOptimization.getInstance().updateCurveOptimizationForScenarioChange(this.mTimeIntenal[1], this.mRange[2]);
        }
        if (AiAbilityInfo.isAtOffice(this.mPreScenarioStatus) && !AiAbilityInfo.isAtOffice(this.mCurrentScenarioStatus)) {
            SDCImpl.getInstance(this.mContext).setOptimizedType(5);
            CurveOptimization.getInstance().updateCurveOptimizationForScenarioChange(this.mTimeIntenal[1], this.mRange[2]);
        }
    }

    public void setAiBrightnessTagStatus(int brightnessTagStatus) {
        CurveOptimization.getInstance().updateAIBrightTagInfo(brightnessTagStatus);
    }
}
