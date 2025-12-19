package com.vivo.common.brightmapping;

import android.os.SystemProperties;
import com.vivo.sensor.brightness.BrightnessImpl;
import com.vivo.sensor.brightness.curve.CurveConfig;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import java.util.Vector;

/* loaded from: classes.dex */
public class BrightMappingNormal {
    protected Vector<Double> mBrightnessBarParam;
    protected double[] mNitSection;
    protected double[] mParamASection;
    protected double[] mParamBSection;
    protected int[] mProSection;
    protected final String TAG = "BrightMapping";
    protected boolean DEBUG = SystemProperties.getBoolean("debug.bright.mapping", false);
    protected int mMaxSettingBrightness = 255;
    protected int mMinSettingBrightness = 2;
    protected double mPARAM_A = -1.803082050717037E-5d;
    protected double mPARAM_B = 0.022908484588825d;
    protected double mPARAM_C = 1.232846971071544d;
    protected int MAX_BRGIHTNESS_ALGO = CurveConfig.maxAlgoBrightness();
    protected int MAX_BRIGHTNESS_LCM = BrightnessConfig.maxLcmBrightness();
    protected double MAX_NIT = CurveConfig.lcm2nit(this.MAX_BRIGHTNESS_LCM);
    protected int MAX_PROGRESS = MappingConfigNormal.getProgressMax();
    protected boolean isUseNitBrightnessBar = BrightnessConfig.isUseNitBrightnessBar();
    protected int INDEX = 0;

    public BrightMappingNormal() {
        setMaxMinBrightness();
        setBrightnessParam();
    }

    private void setBrightnessParam() {
        if (BrightnessImpl.isMultilevel()) {
            this.mBrightnessBarParam = MappingConfigNormal.getBrightnessBarParam();
            if (this.isUseNitBrightnessBar) {
                initParamForNit();
            } else if (this.mBrightnessBarParam != null && this.mBrightnessBarParam.size() >= 3) {
                this.mPARAM_A = this.mBrightnessBarParam.get(0).doubleValue();
                this.mPARAM_B = this.mBrightnessBarParam.get(1).doubleValue();
                this.mPARAM_C = this.mBrightnessBarParam.get(2).doubleValue();
            }
        }
    }

    protected void initParamForNit() {
        double maxNitForJudge = this.MAX_NIT;
        int maxProgressForJudge = this.MAX_PROGRESS;
        if (maxNitForJudge < 350.0d) {
            maxNitForJudge = 500.0d;
            SElog.w("BrightMapping", " MAX_NIT is invaid!! ");
        }
        if (maxProgressForJudge < 22000) {
            maxProgressForJudge = 30000;
            SElog.w("BrightMapping", " MAX_PROGRESS is invaid!! ");
        }
        this.mNitSection = new double[]{18.0d, 40.0d, 80.0d, 185.0d, 280.0d, maxNitForJudge};
        this.mProSection = new int[]{6000, 9000, 12000, 18000, 21678, maxProgressForJudge};
        double k = (maxNitForJudge - this.mNitSection[4]) / (maxProgressForJudge - this.mProSection[4]);
        double b = maxNitForJudge - (maxProgressForJudge * k);
        this.mParamASection = new double[]{0.003d, 0.007333d, 0.013333d, 0.0175d, 0.025833d, k};
        this.mParamBSection = new double[]{0.0d, -26.0d, -80.0d, -130.0d, -280.0d, b};
    }

    private void setMaxMinBrightness() {
        if (BrightnessImpl.isMultilevel()) {
            this.mMaxSettingBrightness = CurveConfig.maxAlgoBrightness();
            this.mMinSettingBrightness = CurveConfig.getMinBrightnessLevel(0);
        } else {
            this.mMaxSettingBrightness = 255;
            this.mMinSettingBrightness = 2;
        }
    }

    public boolean isNeedBrightMapping() {
        return MappingConfigNormal.isNeedMapping();
    }

    public int getBrightProgressMin() {
        if (MappingConfigNormal.isNeedMapping()) {
            return MappingConfigNormal.getProgressMin();
        }
        return this.mMinSettingBrightness;
    }

    public int getBrightProgressMax() {
        return MappingConfigNormal.getProgressMax();
    }

    public int getProgressBarMaxBrightness() {
        if (BrightnessImpl.isMultilevel()) {
            return this.mMaxSettingBrightness;
        }
        return 255;
    }

    private int validateProgress(int progress) {
        if (progress >= MappingConfigNormal.getProgressMax()) {
            return MappingConfigNormal.getProgressMax();
        }
        if (progress <= MappingConfigNormal.getProgressMin()) {
            return MappingConfigNormal.getProgressMin();
        }
        return progress;
    }

    protected int validateSetting(int setting) {
        if (setting > this.mMaxSettingBrightness) {
            return this.mMaxSettingBrightness;
        }
        if (setting <= this.mMinSettingBrightness) {
            return this.mMinSettingBrightness;
        }
        return setting;
    }

    public int progressMappingToSetting(int progress) {
        double exponent;
        int setting;
        int progress2 = validateProgress(progress);
        if (progress != progress2) {
            SElog.w("BrightMapping", "progressMappingToSetting validate progress from " + progress + " to " + progress2);
        }
        if (this.isUseNitBrightnessBar) {
            exponent = getAlgoIntForNitBar(progress);
        } else {
            double exponent2 = this.mPARAM_A;
            exponent = (exponent2 * progress * progress) + (this.mPARAM_B * progress) + this.mPARAM_C;
        }
        if (BrightnessImpl.isMultilevel()) {
            setting = (int) Math.round(exponent);
        } else {
            double set = Math.pow(2.0d, exponent);
            setting = (int) Math.round(set);
        }
        int setting2 = validateSetting(setting);
        if (BrightnessImpl.isMultilevel()) {
            if (progress2 <= getBrightProgressMin()) {
                setting2 = this.mMinSettingBrightness;
            } else if (progress2 >= getBrightProgressMax()) {
                setting2 = this.mMaxSettingBrightness;
            }
        }
        if (this.DEBUG) {
            SElog.d("BrightMapping", "progressMappingToSetting progress:" + progress2 + "to setting:" + setting2);
        }
        return setting2;
    }

    public float progressMappingToSettingFloat(int progress) {
        double exponent;
        int setting;
        int progress2 = validateProgress(progress);
        if (progress != progress2) {
            SElog.w("BrightMapping", "progressMappingToSettingFloat validate progress from " + progress + " to " + progress2);
        }
        if (this.isUseNitBrightnessBar) {
            exponent = getAlgoIntForNitBar(progress);
        } else {
            double exponent2 = this.mPARAM_A;
            exponent = (exponent2 * progress * progress) + (this.mPARAM_B * progress) + this.mPARAM_C;
        }
        if (BrightnessImpl.isMultilevel()) {
            setting = (int) Math.round(exponent);
        } else {
            double set = Math.pow(2.0d, exponent);
            setting = (int) Math.round(set);
        }
        int setting2 = validateSetting(setting);
        if (BrightnessImpl.isMultilevel()) {
            if (progress2 <= getBrightProgressMin()) {
                setting2 = this.mMinSettingBrightness;
            } else if (progress2 >= getBrightProgressMax()) {
                setting2 = this.mMaxSettingBrightness;
            }
        }
        if (this.DEBUG) {
            SElog.d("BrightMapping", "progressMappingToSettingFloat progress:" + progress2 + " to setting:" + setting2 + ", return " + BrightnessImpl.algoInt2AlgoFloat(setting2, this.INDEX));
        }
        return BrightnessImpl.algoInt2AlgoFloat(setting2, this.INDEX);
    }

    public int settingFloatMappingToProgress(float setingFloat) {
        double pro;
        int setting = validateSetting(BrightnessImpl.algoFloat2AlgoInt(setingFloat, this.INDEX));
        if (this.isUseNitBrightnessBar) {
            pro = getProgressForNitBar(setting);
        } else if (BrightnessImpl.isMultilevel()) {
            pro = (-(this.mPARAM_B - Math.sqrt(((this.mPARAM_B * this.mPARAM_B) + ((this.mPARAM_A * 4.0d) * setting)) - ((this.mPARAM_A * 4.0d) * this.mPARAM_C)))) / (this.mPARAM_A * 2.0d);
        } else {
            pro = (Math.sqrt((((Math.log(2.0d) * this.mPARAM_B) * this.mPARAM_B) + ((this.mPARAM_A * 4.0d) * Math.log(setting))) - (((this.mPARAM_A * 4.0d) * this.mPARAM_C) * Math.log(2.0d))) - (this.mPARAM_B * Math.sqrt(Math.log(2.0d)))) / ((this.mPARAM_A * 2.0d) * Math.sqrt(Math.log(2.0d)));
        }
        int progress = Math.max(getBrightProgressMin(), Math.min(getBrightProgressMax(), (int) Math.round(pro)));
        if (this.DEBUG) {
            SElog.d("BrightMapping", "progressMappingToSetting progress:" + progress + "to setting:" + setting + ", nit:" + BrightnessImpl.algo2nit(setting, this.INDEX));
        }
        if (setting >= this.mMaxSettingBrightness) {
            return getBrightProgressMax();
        }
        if (setting <= this.mMinSettingBrightness) {
            return getBrightProgressMin();
        }
        return progress;
    }

    public int settingMappingToProgress(int setting) {
        int setting2 = validateSetting(setting);
        if (setting != setting2) {
            SElog.w("BrightMapping", "settingMappingToProgress validate setting from " + setting + " to " + setting2);
        }
        double pro = BrightnessImpl.isMultilevel() ? (-(this.mPARAM_B - Math.sqrt(((this.mPARAM_B * this.mPARAM_B) + ((this.mPARAM_A * 4.0d) * setting2)) - ((this.mPARAM_A * 4.0d) * this.mPARAM_C)))) / (this.mPARAM_A * 2.0d) : (Math.sqrt((((Math.log(2.0d) * this.mPARAM_B) * this.mPARAM_B) + ((this.mPARAM_A * 4.0d) * Math.log(setting2))) - (((this.mPARAM_A * 4.0d) * this.mPARAM_C) * Math.log(2.0d))) - (this.mPARAM_B * Math.sqrt(Math.log(2.0d)))) / ((this.mPARAM_A * 2.0d) * Math.sqrt(Math.log(2.0d)));
        int progress = Math.max(getBrightProgressMin(), Math.min(getBrightProgressMax(), (int) Math.round(pro)));
        if (this.DEBUG) {
            SElog.d("BrightMapping", "settingMappingToProgress setting:" + setting2 + " to progress:" + progress);
        }
        if (setting2 >= this.mMaxSettingBrightness) {
            return getBrightProgressMax();
        }
        if (setting2 <= this.mMinSettingBrightness) {
            return getBrightProgressMin();
        }
        return progress;
    }

    public double getAlgoIntForNitBar(int pro) {
        double nit = this.MAX_NIT;
        int i = 0;
        while (true) {
            if (i >= this.mProSection.length) {
                break;
            }
            if (pro > this.mProSection[i]) {
                i++;
            } else {
                nit = (this.mParamASection[i] * pro) + this.mParamBSection[i];
                break;
            }
        }
        if (nit > this.MAX_NIT) {
            SElog.w("BrightMapping", " nit is invaid!! please check!!");
            nit = this.MAX_NIT;
        }
        double result = BrightnessImpl.nit2algo(nit, this.INDEX) * this.MAX_BRGIHTNESS_ALGO;
        return result;
    }

    public double getProgressForNitBar(int setting) {
        double nit = BrightnessImpl.algo2nit(setting, this.INDEX);
        double pro = this.MAX_PROGRESS;
        for (int i = 0; i < this.mNitSection.length; i++) {
            if (nit <= this.mNitSection[i]) {
                double pro2 = (nit - this.mParamBSection[i]) / this.mParamASection[i];
                return pro2;
            }
        }
        return pro;
    }
}
