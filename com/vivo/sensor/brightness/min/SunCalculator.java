package com.vivo.sensor.brightness.min;

import java.util.Calendar;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class SunCalculator {
    private SunEventCalculator calculator;
    private SunLocation location;

    public SunCalculator(SunLocation location, String timeZoneIdentifier) {
        this.location = location;
        this.calculator = new SunEventCalculator(location, timeZoneIdentifier);
    }

    public SunCalculator(SunLocation location, TimeZone timeZone) {
        this.location = location;
        this.calculator = new SunEventCalculator(location, timeZone);
    }

    public String getAstronomicalSunriseForDate(Calendar date) {
        return this.calculator.computeSunriseTime(SunZenith.ASTRONOMICAL, date);
    }

    public Calendar getAstronomicalSunriseCalendarForDate(Calendar date) {
        return this.calculator.computeSunriseCalendar(SunZenith.ASTRONOMICAL, date);
    }

    public String getAstronomicalSunsetForDate(Calendar date) {
        return this.calculator.computeSunsetTime(SunZenith.ASTRONOMICAL, date);
    }

    public Calendar getAstronomicalSunsetCalendarForDate(Calendar date) {
        return this.calculator.computeSunsetCalendar(SunZenith.ASTRONOMICAL, date);
    }

    public String getNauticalSunriseForDate(Calendar date) {
        return this.calculator.computeSunriseTime(SunZenith.NAUTICAL, date);
    }

    public Calendar getNauticalSunriseCalendarForDate(Calendar date) {
        return this.calculator.computeSunriseCalendar(SunZenith.NAUTICAL, date);
    }

    public String getNauticalSunsetForDate(Calendar date) {
        return this.calculator.computeSunsetTime(SunZenith.NAUTICAL, date);
    }

    public Calendar getNauticalSunsetCalendarForDate(Calendar date) {
        return this.calculator.computeSunsetCalendar(SunZenith.NAUTICAL, date);
    }

    public String getCivilSunriseForDate(Calendar date) {
        return this.calculator.computeSunriseTime(SunZenith.CIVIL, date);
    }

    public Calendar getCivilSunriseCalendarForDate(Calendar date) {
        return this.calculator.computeSunriseCalendar(SunZenith.CIVIL, date);
    }

    public String getCivilSunsetForDate(Calendar date) {
        return this.calculator.computeSunsetTime(SunZenith.CIVIL, date);
    }

    public Calendar getCivilSunsetCalendarForDate(Calendar date) {
        return this.calculator.computeSunsetCalendar(SunZenith.CIVIL, date);
    }

    public String getOfficialSunriseForDate(Calendar date) {
        return this.calculator.computeSunriseTime(SunZenith.OFFICIAL, date);
    }

    public Calendar getOfficialSunriseCalendarForDate(Calendar date) {
        return this.calculator.computeSunriseCalendar(SunZenith.OFFICIAL, date);
    }

    public String getOfficialSunsetForDate(Calendar date) {
        return this.calculator.computeSunsetTime(SunZenith.OFFICIAL, date);
    }

    public Calendar getOfficialSunsetCalendarForDate(Calendar date) {
        return this.calculator.computeSunsetCalendar(SunZenith.OFFICIAL, date);
    }

    public static Calendar getSunrise(double latitude, double longitude, TimeZone timeZone, Calendar date, double degrees) {
        SunEventCalculator solarEventCalculator = new SunEventCalculator(new SunLocation(latitude, longitude), timeZone);
        return solarEventCalculator.computeSunriseCalendar(new SunZenith(90.0d - degrees), date);
    }

    public static Calendar getSunset(double latitude, double longitude, TimeZone timeZone, Calendar date, double degrees) {
        SunEventCalculator solarEventCalculator = new SunEventCalculator(new SunLocation(latitude, longitude), timeZone);
        return solarEventCalculator.computeSunsetCalendar(new SunZenith(90.0d - degrees), date);
    }

    public SunLocation getLocation() {
        return this.location;
    }
}
