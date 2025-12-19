package com.vivo.common.brightmapping;

import com.vivo.sensor.config.RootConfig;
import java.util.Vector;

/* loaded from: classes.dex */
public class MappingConfigNormal {
    private static final String TAG = "MappingConfigNormal";
    private static boolean mNeedMapping;
    private static final String BarPath = RootConfig.getBarConfigPath();
    private static Vector<Double> mBrightnessBar = new Vector<>(3);
    private static final int mProgressMin = MappingConfigParser.getProgressMinInner();
    private static final int mProgressMax = MappingConfigParser.getProgressMaxInner();

    static {
        mNeedMapping = true;
        mNeedMapping = true;
        MappingConfigParser.parseBrightnessBar(BarPath, mBrightnessBar);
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
