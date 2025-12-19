package com.vivo.common.brightmapping;

import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.UnFoldCurveConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;

/* loaded from: classes.dex */
public class BrightMappingUnFold extends BrightMappingNormal {
    public BrightMappingUnFold() {
        setMaxMinBrightness();
        setBrightnessParam();
        this.MAX_BRGIHTNESS_ALGO = UnFoldCurveConfig.maxAlgoBrightness();
        this.MAX_BRIGHTNESS_LCM = BrightnessConfig.maxLcmBrightness();
        this.MAX_NIT = UnFoldCurveConfig.lcm2nit(this.MAX_BRIGHTNESS_LCM);
        this.MAX_PROGRESS = MappingConfigUnFold.getProgressMax();
        this.INDEX = 1;
    }

    private void setBrightnessParam() {
        if (BrightnessImpl.isMultilevel()) {
            this.mBrightnessBarParam = MappingConfigUnFold.getBrightnessBarParam();
            if (this.isUseNitBrightnessBar) {
                initParamForNit();
            } else if (this.mBrightnessBarParam != null && this.mBrightnessBarParam.size() >= 3) {
                this.mPARAM_A = this.mBrightnessBarParam.get(0).doubleValue();
                this.mPARAM_B = this.mBrightnessBarParam.get(1).doubleValue();
                this.mPARAM_C = this.mBrightnessBarParam.get(2).doubleValue();
            }
        }
    }

    private void setMaxMinBrightness() {
        if (BrightnessImpl.isMultilevel()) {
            this.mMaxSettingBrightness = UnFoldCurveConfig.maxAlgoBrightness();
            this.mMinSettingBrightness = UnFoldCurveConfig.getMinBrightnessLevel(0);
        } else {
            this.mMaxSettingBrightness = 255;
            this.mMinSettingBrightness = 2;
        }
    }

    @Override // com.vivo.common.brightmapping.BrightMappingNormal
    public boolean isNeedBrightMapping() {
        return MappingConfigUnFold.isNeedMapping();
    }

    @Override // com.vivo.common.brightmapping.BrightMappingNormal
    public int getBrightProgressMin() {
        if (MappingConfigUnFold.isNeedMapping()) {
            return MappingConfigUnFold.getProgressMin();
        }
        return this.mMinSettingBrightness;
    }

    @Override // com.vivo.common.brightmapping.BrightMappingNormal
    public int getBrightProgressMax() {
        return MappingConfigUnFold.getProgressMax();
    }

    private int validateProgress(int progress) {
        if (progress >= MappingConfigUnFold.getProgressMax()) {
            return MappingConfigUnFold.getProgressMax();
        }
        if (progress <= MappingConfigUnFold.getProgressMin()) {
            return MappingConfigUnFold.getProgressMin();
        }
        return progress;
    }
}
