package com.vivo.sensor.brightness.min;

import java.math.BigDecimal;

/* loaded from: classes.dex */
public class SunZenith {
    private final BigDecimal degrees;
    public static final SunZenith ASTRONOMICAL = new SunZenith(108.0d);
    public static final SunZenith NAUTICAL = new SunZenith(102.0d);
    public static final SunZenith CIVIL = new SunZenith(96.0d);
    public static final SunZenith OFFICIAL = new SunZenith(90.8333d);

    public SunZenith(double degrees) {
        this.degrees = BigDecimal.valueOf(degrees);
    }

    public BigDecimal degrees() {
        return this.degrees;
    }
}
