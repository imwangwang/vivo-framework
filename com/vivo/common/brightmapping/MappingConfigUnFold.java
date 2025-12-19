package com.vivo.common.brightmapping;

import com.vivo.sensor.config.RootConfig;
import java.util.Vector;

/* loaded from: classes.dex */
public class MappingConfigUnFold {
    private static final String TAG = "MappingConfigUnFold";
    private static boolean mNeedMapping;
    private static Vector<Double> mBrightnessBar = new Vector<>(3);
    private static final int mProgressMin = MappingConfigParser.getProgressMinInner();
    private static final int mProgressMax = MappingConfigParser.getProgressMaxInner();

    static {
        mNeedMapping = true;
        mNeedMapping = true;
        String barPath = RootConfig.getBarConfigPath().substring(0, RootConfig.getBarConfigPath().indexOf(".json")) + "_UnFold.json";
        MappingConfigParser.parseBrightnessBar(barPath, mBrightnessBar);
    }

    public static boolean isNeedMapping() {
        return mNeedMapping;
    }

    public static int getProgressMin() {
        return mProgressMin;
    }

    public static int getProgressMax() {
        return mProgressMax;
    }

    public static Vector<Double> getBrightnessBarParam() {
        return mBrightnessBar;
    }
}
