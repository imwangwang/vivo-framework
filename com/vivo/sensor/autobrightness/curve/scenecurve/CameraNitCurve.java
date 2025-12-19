package com.vivo.sensor.autobrightness.curve.scenecurve;

import com.vivo.sensor.autobrightness.curve.nitcurve.BaseNitCurve;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class CameraNitCurve extends BaseNitCurve {
    public CameraNitCurve(BaseNitCurve baseNitCurve) {
        try {
            this.TAG = "CameraNitCurve";
            initParam();
            copyParamFrom(baseNitCurve);
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }
}
