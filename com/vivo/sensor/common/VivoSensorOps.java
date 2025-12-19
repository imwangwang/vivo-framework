package com.vivo.sensor.common;

import java.util.Map;

/* loaded from: classes.dex */
public abstract class VivoSensorOps {
    private static final String TAG = "VSensorOps";
    private static final String implClass = "com.vivo.common.sensor.VivoSensorOpsImpl";
    private static VivoSensorOps mSensorOpsImpl;

    public abstract void singleEvent(String str, String str2, long j, long j2, Map map);

    public static synchronized VivoSensorOps getExternalImpl() {
        if (mSensorOpsImpl != null) {
            return mSensorOpsImpl;
        }
        try {
            mSensorOpsImpl = (VivoSensorOps) Class.forName(implClass).newInstance();
            if (mSensorOpsImpl != null) {
                SElog.i(TAG, "Instance implClass com.vivo.common.sensor.VivoSensorOpsImpl");
                return mSensorOpsImpl;
            }
            SElog.i(TAG, "Cannot instance implClass com.vivo.common.sensor.VivoSensorOpsImpl");
            return null;
        } catch (Exception localException) {
            SElog.i(TAG, "Cannot instance implClass com.vivo.common.sensor.VivoSensorOpsImpl with exception", localException);
            return null;
        }
    }
}
