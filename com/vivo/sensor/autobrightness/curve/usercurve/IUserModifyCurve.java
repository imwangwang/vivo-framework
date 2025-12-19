package com.vivo.sensor.autobrightness.curve.usercurve;

/* loaded from: classes.dex */
interface IUserModifyCurve {
    double calcBrightness(double d);

    double calcDownLux(double d);

    double calcDownNit(double d, double d2);

    double calcUpLux(double d);

    double calcUpNit(double d, double d2);

    String getBrSecStr();

    String getLuxSecStr();

    String getSlopeBrStr();

    String getVersion();

    double handleFloatCurve(double d, double d2);

    void resetParam();

    void setCurveParam(String str, String str2, String str3);

    void setLimmitSlope(boolean z);

    void setModifyInfo(double d, int i, double d2);

    void setUseDynamicCurve(boolean z);
}
