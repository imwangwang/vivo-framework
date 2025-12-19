package com.vivo.sensor.autobrightness.curve.scenecurve;

import com.vivo.sensor.autobrightness.curve.nitcurve.BaseNitCurve;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class GameNitCurve extends BaseNitCurve {
    public GameNitCurve(BaseNitCurve baseNitCurve) {
        try {
            this.TAG = "GameNitCurve";
            initParam();
            copyParamFrom(baseNitCurve);
            printParam();
        } catch (Exception e) {
            SElog.d(this.TAG, "initParam error: " + e);
        }
    }
}
