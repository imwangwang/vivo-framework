package com.vivo.sensor.SDC.brightness.scene;

/* loaded from: classes.dex */
public class StartDragInfo {
    public String preSet = "-1";
    public String preLcm = "-1";
    public String preNit = "-1";
    public int recordAnimating = 0;
    public int recordRate = 0;
    public int preChangeUpLux = -1;
    public int preChangeDownLux = -1;
    public int preChangeLux = -1;
    public long dragStartTime = -1;
    public long screenOnTime = -1;
    public long autoAdjustEndTime = -1;
    public int userModified = 0;
    public int useWindow = 0;
    public int lockBrightness = 0;
    public long curSystemTime = -1;
    public int brightnessForPem = 0;
    public int reason = -1;
    public int motion = -1;
    public int angle = -1;
    public int before2Lux = -1;
    public int before10Lux = -1;
    public int before30Lux = -1;
    public int before60Lux = -1;
    public int changeCount = 0;
    public long dragStartCalTime = -1;
    public long dragTotalTime = -1;

    public StartDragInfo() {
        reset();
    }

    public void reset() {
        this.preSet = "-1";
        this.preLcm = "-1";
        this.preNit = "-1";
        this.recordAnimating = 0;
        this.recordRate = 0;
        this.preChangeUpLux = -1;
        this.preChangeDownLux = -1;
        this.preChangeLux = -1;
        this.dragStartTime = -1L;
        this.screenOnTime = -1L;
        this.autoAdjustEndTime = -1L;
        this.userModified = 0;
        this.useWindow = 0;
        this.lockBrightness = 0;
        this.curSystemTime = -1L;
        this.brightnessForPem = 0;
        this.reason = -1;
        this.motion = -1;
        this.angle = -1;
        this.before2Lux = -1;
        this.before10Lux = -1;
        this.before30Lux = -1;
        this.before60Lux = -1;
        this.changeCount = 0;
    }
}
