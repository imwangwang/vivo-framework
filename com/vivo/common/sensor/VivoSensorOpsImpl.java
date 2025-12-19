package com.vivo.common.sensor;

import com.vivo.sensor.common.VivoSensorOps;
import com.vivo.vcodetransbase.EventTransfer;
import java.util.Map;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoSensorOpsImpl extends VivoSensorOps {
    private static final String TAG = "VSensorOpsImpl";
    public Object mVCD = null;

    public VivoSensorOpsImpl() {
        VSlog.i(TAG, "INIT!");
        getVCD();
    }

    public Object getVCD() {
        if (this.mVCD == null) {
            this.mVCD = EventTransfer.getInstance();
        }
        return this.mVCD;
    }

    @Override // com.vivo.sensor.common.VivoSensorOps
    public void singleEvent(String moduleId, String eventId, long startTime, long duration, Map params) {
        if (params != null) {
            try {
                EventTransfer.getInstance().singleEvent(moduleId, eventId, startTime, duration, params);
            } catch (Exception e) {
                VSlog.e(TAG, "singleEvent failed, e = " + e);
            }
        }
    }
}
