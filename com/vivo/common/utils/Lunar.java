package com.vivo.common.utils;

import android.content.Context;
import android.content.res.Resources;
import android.os.FtBuild;
import android.system.ErrnoException;
import android.system.Os;
import android.util.MonthDisplayHelper;
import android.view.blur.BlurMaterial;
import com.vivo.sensor.sensoroperate.LightOperation;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;

/* loaded from: classes.dex */
public class Lunar {
    private static final boolean DEBUG = false;
    public static final String DEFAULT_FONT = "DroidSansFallbackBBK";
    private static final int END_YEAR = 2050;
    private static final boolean LOCKSCREEN_DEBUG = true;
    private static final int START_YEAR = 1901;
    private static final String TAG = "Lunar";
    private String[] animalYears;
    private String[] celestialStem;
    private String[] lunarDayPrefix;
    private String[] lunarDaySuffix;
    private String[] lunarMonths;
    private String[] terrestrialBranch;
    private static Lunar mDefaultInstance = null;
    private static Resources mRes = null;
    private static Context mContext = null;
    private static String mLanguage = null;
    private static String[] sSolarTermStrings = null;
    private static int[] mLunarMonthDays = {19168, 42352, 21096, 53856, 55632, 27304, 22176, 39632, 19176, 19168, 42200, 42192, 53840, 54600, 46416, 22176, 38608, 38320, 18872, 18864, 42160, 45656, 27216, 27968, 44456, 11104, 38256, 18808, 18800, 25776, 54432, 59984, 27976, 23248, 11104, 37744, 37600, 51560, 51536, 54432, 55888, 46416, 22176, 43736, 9680, 37584, 51544, 43344, 46248, 27808, 46416, 21928, 19872, 42416, 21176, 21168, 43344, 59728, 27296, 44368, 43856, 19296, 42352, 42352, 21088, 59696, 55632, 23208, 22176, 38608, 19176, 19152, 42192, 53864, 53840, 54568, 46400, 46752, 38608, 38320, 18864, 42168, 42160, 45656, 27216, 27968, 44448, 43872, 38256, 18808, 18800, 25776, 27216, 59984, 27432, 23232, 43872, 37736, 37600, 51552, 54440, 54432, 55888, 23208, 22176, 43736, 9680, 37584, 51544, 43344, 46240, 46416, 44368, 21928, 19360, 42416, 21176, 21168, 43312, 29864, 27296, 44368, 19880, 19296, 42352, 42208, 53856, 59696, 54576, 23200, 27472, 38608, 19176, 19152, 42192, 53848, 53840, 54560, 55968, 46496, 22224, 19160, 18864, 42168, 42160, 43600, 46376, 27936, 44448, 21936};
    private static short[] mLunarMonths = {0, 80, 4, 0, 32, 96, 5, 0, 32, 112, 5, 0, 64, 2, 6, 0, 80, 3, 7, 0, 96, 4, 0, 32, 112, 5, 0, 48, 128, 6, 0, 64, 3, 7, 0, 80, 4, 8, 0, 96, 4, 10, 0, 96, 5, 0, 48, 128, 5, 0, 64, 2, 7, 0, 80, 4, 9, 0, 96, 4, 0, 32, 96, 5, 0, 48, 176, 6, 0, 80, 2, 7, 0, 80, 3};
    private static short[] mSolarTerms = {150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 135, 121, 121, 121, 105, 120, 120, 150, 165, 135, 150, 135, 135, 121, 105, 105, 105, 120, 120, 134, 165, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 135, 150, 135, 135, 121, 105, 105, 105, 120, 120, 134, 165, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 135, 150, 135, 135, 121, 105, 105, 105, 120, 120, 134, 165, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 149, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 180, 150, 166, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 151, 150, 151, 135, 121, 121, 105, 105, 120, 120, 150, 165, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 166, 150, 151, 120, 121, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 121, 121, 121, 105, 120, 119, 150, 165, 151, 150, 151, 135, 121, 121, 105, 105, 120, 120, 150, 165, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 120, 121, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 121, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 135, 121, 121, 105, 105, 120, 120, 150, 165, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 120, 121, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 135, 121, 121, 121, 105, 120, 120, 150, 165, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 135, 121, 121, 121, 105, 120, 120, 150, 165, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 150, 150, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 150, 165, 166, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 166, 151, 151, 120, 121, 120, 105, 120, 119, 150, 180, 150, 166, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 166, 165, 166, 150, 136, 136, 120, 120, 135, 135, 165, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 120, 121, 120, 105, 120, 119, 150, 180, 150, 166, 151, 151, 121, 121, 121, 105, 120, 120, 150, 165, 166, 165, 166, 150, 136, 136, 120, 120, 135, 135, 165, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 120, 121, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 165, 165, 165, 166, 150, 136, 136, 120, 120, 135, 135, 165, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 165, 165, 166, 150, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 165, 165, 166, 150, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 121, 105, 120, 119, 150, 164, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 150, 166, 151, 151, 120, 121, 120, 105, 120, 119, 150, 164, 165, 181, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 121, 120, 135, 150, 180, 150, 166, 150, 151, 120, 121, 120, 105, 120, 119, 150, 164, 165, 181, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 120, 121, 120, 105, 120, 119, 150, 180, 165, 181, 
    166, 166, 135, 136, 136, 120, 135, 135, 165, 180, 166, 165, 166, 150, 136, 136, 120, 120, 135, 135, 165, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 136, 121, 120, 105, 120, 135, 150, 180, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 180, 165, 165, 166, 150, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 121, 119, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 150, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 105, 120, 135, 150, 180, 165, 181, 166, 166, 135, 136, 135, 120, 135, 134, 165, 179, 165, 181, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 121, 120, 135, 150, 180, 165, 181, 165, 166, 135, 136, 135, 120, 135, 134, 165, 179, 165, 181, 166, 166, 135, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 150, 165, 150, 151, 136, 120, 120, 121, 119, 135, 149, 180, 165, 180, 165, 166, 135, 136, 135, 120, 135, 134, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 135, 165, 180, 166, 165, 166, 150, 136, 136, 120, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 121, 119, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 120, 135, 134, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 180, 165, 165, 166, 150, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 121, 119, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 120, 135, 150, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 120, 135, 150, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 150, 150, 136, 120, 120, 120, 135, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 120, 135, 150, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 120, 135, 150, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 134, 165, 179, 165, 165, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 120, 135, 150, 165, 195, 165, 181, 165, 166, 135, 136, 135, 120, 135, 134, 165, 179, 165, 181, 166, 166, 136, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 165, 180, 165, 166, 151, 135, 135, 136, 135, 150, 165, 195, 165, 180, 165, 166, 135, 136, 135, 120, 135, 134, 165, 179, 165, 181, 166, 166, 135, 136, 136, 120, 135, 135, 165, 180, 150, 165, 166, 150, 136, 136, 120, 120, 135, 135, 149, 180, 165, 180, 165, 165, 151, 135, 135, 136, 134, 150, 164, 195, 165, 180, 165, 166, 151, 135, 135, 120, 135, 134, 165, 195, 165, 181, 166, 166, 135, 136, 136, 120, 135, 135};
    public static int LUNAR_DATE_STRING_LENGTH_SHORT = 0;
    public static int LUNAR_DATE_STRING_LENGTH_LONG = 1;
    private static int oldLockSreenId = -1;
    private static String oldLockScreenHolidayStr = "";
    public static boolean LastDayIsHoliday = false;
    public static int DefaultTime = 0;
    private static int Today = 0;
    private static boolean LockScreenChangeTimeAfterNow = false;
    private static long lastScreenChangeDay = 0;
    public static final String FONT_PATH = "/data/vfonts/VivoFont.ttf";
    private static HashMap<String, Integer> hashHoliday = null;
    private static HashSet<String> statutorHoliday = null;
    private static HashMap<String, Integer> hashHolidaySecond = null;
    private Integer[] mSimpleGregorianHolidayDateArray = {50725020, 50725019, 50725023, 50725016, 50725024, 50725022, 50725021, 50725017, 50725027, 50725026, 50725025, 50725018};
    private Integer[] mSimpleGregorianHolidayArray = {50726605, 50726604, 50726608, 50726600, 50726609, 50726607, 50726606, 50726601, 50726612, 50726611, 50726610, 50726603};

    private boolean isLeapYear(int year) {
        return year % 400 == 0 || (year % 4 == 0 && year % 100 != 0);
    }

    private boolean isLeapMonth(int iLunarYear, int iLunarMonth, int[] iGregorianDate) {
        int[] curLunarDate = new int[3];
        short tmp = LunarMonthDays(iLunarYear, iLunarMonth);
        int days = 0 + ((tmp >> 8) & 255);
        int[] startDate = {1901, 1, 1};
        long iSpanDays = CalcDateDiff(startDate, iGregorianDate);
        CalcLunarDate(iSpanDays, curLunarDate);
        int LunarMonth1 = curLunarDate[1];
        CalcLunarDate(days + (tmp & 255) + iSpanDays, curLunarDate);
        int LunarMonth2 = curLunarDate[1];
        return LunarMonth2 - LunarMonth1 != 1;
    }

    private int getLeapMonth(int iLunarYear) {
        if (iLunarYear > 2050) {
            iLunarYear = 2050;
        } else if (iLunarYear < 1901) {
            iLunarYear = 1901;
        }
        short flag = mLunarMonths[(iLunarYear - 1901) / 2];
        return (iLunarYear + (-1901)) % 2 != 0 ? flag & 15 : flag >> 4;
    }

    private short LunarMonthDays(int iLunarYear, int iLunarMonth) {
        if (iLunarYear < 1901) {
            return (short) 30;
        }
        if (iLunarYear > 2050) {
            iLunarYear = 2050;
        }
        int high = 0;
        int low = 29;
        int iBit = 16 - iLunarMonth;
        int leapMonth = getLeapMonth(iLunarYear);
        if (leapMonth != 0 && iLunarMonth > leapMonth) {
            iBit--;
        }
        if ((mLunarMonthDays[iLunarYear - 1901] & (1 << iBit)) != 0) {
            low = 29 + 1;
        }
        if (iLunarMonth == leapMonth) {
            if ((mLunarMonthDays[iLunarYear - 1901] & (1 << (iBit - 1))) != 0) {
                high = 30;
            } else {
                high = 29;
            }
        }
        return (short) (((short) low) | (((short) high) << 8));
    }

    private int LunarYearDays(int iLunarYear) {
        if (iLunarYear > 2050) {
            iLunarYear = 2050;
        } else if (iLunarYear < 1901) {
            iLunarYear = 1901;
        }
        int days = 0;
        for (int i = 1; i <= 12; i++) {
            short tmp = LunarMonthDays(iLunarYear, i);
            days = days + ((tmp >> 8) & 255) + (tmp & 255);
        }
        return days;
    }

    private long CalcDateDiff(int[] startDate, int[] endDate) {
        int i = 0;
        int startYear = startDate[0];
        int startMonth = startDate[1];
        int startDay = startDate[2];
        int endYear = endDate[0];
        int endMonth = endDate[1];
        int endDay = endDate[2];
        int[] monthday = {0, 31, 59, 90, 120, 151, 181, BlurMaterial.COMMON_WIDGET_MATERIAL_LIGHT_12, 243, LightOperation.ALS_EXCEPTION_CMD, 304, 334};
        long iDiffDays = (endYear - startYear) * 365;
        long iDiffDays2 = ((iDiffDays + (((endYear - 1) / 4) - ((startYear - 1) / 4))) - (((endYear - 1) / 100) - ((startYear - 1) / 100))) + (((endYear - 1) / 400) - ((startYear - 1) / 400)) + monthday[endMonth - 1] + ((!isLeapYear(endYear) || endMonth <= 2) ? 0 : 1) + endDay;
        int i2 = monthday[startMonth - 1];
        if (isLeapYear(startYear) && startMonth > 2) {
            i = 1;
        }
        return (iDiffDays2 - (i2 + i)) - startDay;
    }

    private void CalcLunarDate(long iSpanDays, int[] lunarDate) {
        if (iSpanDays < 49) {
            lunarDate[0] = 1900;
            if (iSpanDays < 19) {
                lunarDate[1] = 11;
                lunarDate[2] = (int) (11 + iSpanDays);
                return;
            } else {
                lunarDate[1] = 12;
                lunarDate[2] = ((int) iSpanDays) - 18;
                return;
            }
        }
        long iSpanDays2 = iSpanDays - 49;
        lunarDate[0] = 1901;
        lunarDate[1] = 1;
        lunarDate[2] = 1;
        long tmp = LunarYearDays(lunarDate[0]);
        while (iSpanDays2 >= tmp) {
            iSpanDays2 -= tmp;
            int i = lunarDate[0] + 1;
            lunarDate[0] = i;
            tmp = LunarYearDays(i);
        }
        short sLunarMonthDays = LunarMonthDays(lunarDate[0], lunarDate[1]);
        while (true) {
            long tmp2 = sLunarMonthDays & 255;
            if (iSpanDays2 < tmp2) {
                break;
            }
            iSpanDays2 -= tmp2;
            if (lunarDate[1] == getLeapMonth(lunarDate[0])) {
                long tmp3 = (LunarMonthDays(lunarDate[0], lunarDate[1]) >> 8) & 255;
                if (iSpanDays2 < tmp3) {
                    break;
                } else {
                    iSpanDays2 -= tmp3;
                }
            }
            int i2 = lunarDate[0];
            int i3 = lunarDate[1] + 1;
            lunarDate[1] = i3;
            sLunarMonthDays = LunarMonthDays(i2, i3);
        }
        lunarDate[2] = (int) (lunarDate[2] + iSpanDays2);
    }

    private int getSolarTermIndex(int[] gregorian_date) {
        int day;
        int index = (((gregorian_date[0] - 1901) * 12) + gregorian_date[1]) - 1;
        if (index < 0 || index > 24599) {
            return 0;
        }
        short flag = mSolarTerms[index];
        if (gregorian_date[2] < 15) {
            day = 15 - ((flag >> 4) & 15);
        } else {
            int day2 = flag & 15;
            day = day2 + 15;
        }
        if (gregorian_date[2] == day) {
            return ((gregorian_date[1] - 1) * 2) + 1 + (gregorian_date[2] > 15 ? 1 : 0);
        }
        return 0;
    }

    public Lunar() {
        this.celestialStem = null;
        this.terrestrialBranch = null;
        this.animalYears = null;
        this.lunarDayPrefix = null;
        this.lunarDaySuffix = null;
        this.lunarMonths = null;
        mRes = Resources.getSystem();
        init(mRes);
        this.celestialStem = mRes.getStringArray(50724931);
        this.terrestrialBranch = mRes.getStringArray(50726679);
        this.animalYears = mRes.getStringArray(50724868);
        this.lunarDayPrefix = mRes.getStringArray(50725035);
        this.lunarDaySuffix = mRes.getStringArray(50725036);
        this.lunarMonths = mRes.getStringArray(50725039);
    }

    public static Lunar getDefault() {
        if (mDefaultInstance == null) {
            mDefaultInstance = new Lunar();
            VLog.v(TAG, "===============getDefault");
        }
        return mDefaultInstance;
    }

    public int[] getLunarDate(int gregorian_year, int gregorian_month, int gregorian_day) {
        int[] startDate = {1901, 1, 1};
        int[] endDate = {gregorian_year, gregorian_month, gregorian_day};
        long iSpanDays = CalcDateDiff(startDate, endDate);
        int[] lunarDate = new int[3];
        CalcLunarDate(iSpanDays, lunarDate);
        return lunarDate;
    }

    public int[] getGregorianDate(int lunar_year, int lunar_month, int lunar_day) {
        return null;
    }

    public String getLunarYear(int gregorian_year, int gregorian_month, int gregorian_day) {
        int[] lunarDate = getLunarDate(gregorian_year, gregorian_month, gregorian_day);
        return this.celestialStem[lunarDate[0] % 10] + this.terrestrialBranch[lunarDate[0] % 12];
    }

    public String getLunarAnimalYear(int gregorian_year, int gregorian_month, int gregorian_day) {
        int[] lunarDate = getLunarDate(gregorian_year, gregorian_month, gregorian_day);
        return this.animalYears[lunarDate[0] % 12];
    }

    public String getLunarMonth(int gregorian_year, int gregorian_month, int gregorian_day) {
        int[] lunarDate = getLunarDate(gregorian_year, gregorian_month, gregorian_day);
        int[] gregorianDate = {gregorian_year, gregorian_month, gregorian_day};
        boolean isLeap = false;
        StringBuilder sb = new StringBuilder();
        if (getLeapMonth(lunarDate[0]) == lunarDate[1]) {
            isLeap = judgeIsLeapMonth(lunarDate[0], lunarDate[1], gregorianDate);
        }
        if (!isLeap) {
            sb.append(this.lunarMonths[lunarDate[1] - 1]);
        } else {
            sb.append("闰");
            if (lunarDate[1] != 1) {
                sb.append(this.lunarMonths[lunarDate[1] - 1]);
            } else {
                sb.append("一");
            }
        }
        return sb.toString();
    }

    public String getLunarDay(int gregorian_year, int gregorian_month, int gregorian_day) {
        int[] lunarDate = getLunarDate(gregorian_year, gregorian_month, gregorian_day);
        StringBuilder sb = new StringBuilder();
        if (lunarDate[2] != 20 && lunarDate[2] != 30) {
            sb.append(this.lunarDayPrefix[(lunarDate[2] - 1) / 10]);
            sb.append(this.lunarDaySuffix[(lunarDate[2] - 1) % 10]);
        } else if (lunarDate[2] != 20) {
            sb.append(this.lunarDayPrefix[lunarDate[2] / 10]);
            sb.append(this.lunarDaySuffix[9]);
        } else {
            sb.append(this.lunarDaySuffix[1]);
            sb.append(this.lunarDaySuffix[9]);
        }
        return sb.toString();
    }

    public String getLunarDateString(int gregorian_year, int gregorian_month, int gregorian_day, int format) {
        int[] lunarDate = getLunarDate(gregorian_year, gregorian_month, gregorian_day);
        StringBuilder sb = new StringBuilder();
        sb.append(this.celestialStem[lunarDate[0] % 10]);
        sb.append(this.terrestrialBranch[lunarDate[0] % 12]);
        if (format == LUNAR_DATE_STRING_LENGTH_LONG) {
            sb.append('(');
            sb.append(this.animalYears[lunarDate[0] % 12]);
            sb.append(')');
        }
        sb.append("年");
        int[] gregorianDate = {gregorian_year, gregorian_month, gregorian_day};
        if (getLeapMonth(lunarDate[0]) == lunarDate[1]) {
            boolean isLeap = judgeIsLeapMonth(lunarDate[0], lunarDate[1], gregorianDate);
            if (!isLeap) {
                sb.append(this.lunarMonths[lunarDate[1] - 1]);
            } else {
                sb.append("闰");
                if (lunarDate[1] != 1) {
                    sb.append(this.lunarMonths[lunarDate[1] - 1]);
                } else {
                    sb.append("一");
                }
            }
        } else {
            sb.append(this.lunarMonths[lunarDate[1] - 1]);
        }
        sb.append("月");
        if (lunarDate[2] != 20 && lunarDate[2] != 30) {
            sb.append(this.lunarDayPrefix[(lunarDate[2] - 1) / 10]);
            sb.append(this.lunarDaySuffix[(lunarDate[2] - 1) % 10]);
        } else if (lunarDate[2] == 20) {
            sb.append(this.lunarDaySuffix[1]);
            sb.append(this.lunarDaySuffix[9]);
        } else {
            sb.append(this.lunarDayPrefix[lunarDate[2] / 10]);
            sb.append(this.lunarDaySuffix[9]);
        }
        return sb.toString();
    }

    public String getSolarTermString(int gregorian_year, int gregorian_month, int gregorian_day) {
        StringBuilder sb = new StringBuilder();
        int[] gregorian_date = {gregorian_year, gregorian_month, gregorian_day};
        int solarTermIndex = getSolarTermIndex(gregorian_date);
        if (solarTermIndex != 0) {
            sb.append(sSolarTermStrings[solarTermIndex - 1]);
            return sb.toString();
        }
        return null;
    }

    private String calLunarHoliday(int lunar_month, int lunar_day) throws Resources.NotFoundException {
        Resources res = Resources.getSystem();
        int[] dateArray = res.getIntArray(50725038);
        String[] lunarHolidayArray = {res.getString(51249867), res.getString(51249459), res.getString(51249364), res.getString(51249362), res.getString(51249490), res.getString(51249361), res.getString(51249456)};
        int index = Arrays.binarySearch(dateArray, (lunar_month * 100) + lunar_day);
        if (index >= 0) {
            return lunarHolidayArray[index];
        }
        return null;
    }

    public String getLunarHolidayByGregorian(int gregorian_year, int gregorian_month, int gregorian_day) {
        int[] lunarDate = getLunarDate(gregorian_year, gregorian_month, gregorian_day);
        int[] gregorianDate = {gregorian_year, gregorian_month, gregorian_day};
        if (getLeapMonth(lunarDate[0]) == lunarDate[1]) {
            boolean isLeap = judgeIsLeapMonth(lunarDate[0], lunarDate[1], gregorianDate);
            if (isLeap) {
                return null;
            }
        }
        if (lunarDate[1] != 12 || lunarDate[2] != LunarMonthDays(lunarDate[0], lunarDate[1])) {
            return calLunarHoliday(lunarDate[1], lunarDate[2]);
        }
        return mRes.getString(51249269);
    }

    public String getLunarHolidayByLunar(int lunarYear, int lunayMonth, int lunayDay, int[] gregorianDate) {
        if (getLeapMonth(lunarYear) == lunayMonth) {
            boolean isLeap = judgeIsLeapMonth(lunarYear, lunayMonth, gregorianDate);
            if (isLeap) {
                return null;
            }
        }
        if (lunayMonth == 12 && lunayDay == LunarMonthDays(lunarYear, lunayMonth)) {
            return mRes.getString(51249866);
        }
        return calLunarHoliday(lunayMonth, lunayDay);
    }

    public String getGregorianHoliday(int gregorian_year, int gregorian_month, int gregorian_day) throws Resources.NotFoundException {
        if (gregorian_month == 5 || gregorian_month == 6 || gregorian_month == 11) {
            Calendar calendar = Calendar.getInstance();
            calendar.set(gregorian_year, gregorian_month - 1, gregorian_day);
            calendar.setFirstDayOfWeek(1);
            int month = calendar.get(2);
            int dayOfWeek = calendar.get(7) - 1;
            int dayOfMonth = calendar.get(5);
            if (month == 4 && dayOfWeek == 0 && dayOfMonth >= 8 && dayOfMonth <= 14) {
                return mRes.getString(51249493);
            }
            if (month == 5 && dayOfWeek == 0 && dayOfMonth >= 15 && dayOfMonth <= 21) {
                return mRes.getString(51249389);
            }
            if (month == 10 && dayOfWeek == 4 && dayOfMonth >= 22 && dayOfMonth <= 28) {
                return mRes.getString(51249904);
            }
        }
        int[] dateArray = mRes.getIntArray(this.mSimpleGregorianHolidayDateArray[gregorian_month - 1].intValue());
        String[] holidayArray = mRes.getStringArray(this.mSimpleGregorianHolidayArray[gregorian_month - 1].intValue());
        int index = Arrays.binarySearch(dateArray, gregorian_day);
        if (index >= 0) {
            return holidayArray[index];
        }
        return null;
    }

    private String getLunarDayString(int lunarYear, int lunarMonth, int lunarDay) {
        StringBuilder sb = new StringBuilder();
        if (lunarDay != 20 && lunarDay != 30) {
            sb.append(this.lunarDayPrefix[(lunarDay - 1) / 10]);
            sb.append(this.lunarDaySuffix[(lunarDay - 1) % 10]);
        } else {
            sb.append(this.lunarDayPrefix[lunarDay / 10]);
            sb.append(this.lunarDaySuffix[9]);
        }
        return sb.toString();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r8v10 */
    /* JADX WARN: Type inference failed for: r8v2 */
    /* JADX WARN: Type inference failed for: r8v8 */
    private void getMonthLunarDays(DayOfMonthCursor dayOfMonthCursor, String[][] strArr, boolean[][] zArr) throws Resources.NotFoundException {
        int iLunarMonthDays;
        int i;
        boolean z;
        int i2;
        char c;
        char c2;
        char c3;
        char c4;
        DayOfMonthCursor dayOfMonthCursor2 = dayOfMonthCursor;
        String[][] strArr2 = strArr;
        if (strArr2 == null || zArr == null) {
            return;
        }
        int length = strArr2.length;
        int length2 = strArr2[0].length;
        int year = dayOfMonthCursor.getYear();
        char c5 = 1;
        int month = dayOfMonthCursor.getMonth() + 1;
        int dayAt = dayOfMonthCursor2.getDayAt(0, 0);
        if (!dayOfMonthCursor2.isWithinCurrentMonth(0, 0) && month - 1 == 0) {
            month = 12;
            year--;
        }
        int[] lunarDate = getLunarDate(year, month, dayAt);
        int[] iArr = {year, month, dayAt};
        short sLunarMonthDays = LunarMonthDays(lunarDate[0], lunarDate[1]);
        boolean zJudgeIsLeapMonth = false;
        if (getLeapMonth(lunarDate[0]) == lunarDate[1]) {
            zJudgeIsLeapMonth = judgeIsLeapMonth(lunarDate[0], lunarDate[1], iArr);
        }
        if (zJudgeIsLeapMonth) {
            iLunarMonthDays = (sLunarMonthDays >> 8) & 255;
        } else {
            iLunarMonthDays = sLunarMonthDays & 255;
        }
        int i3 = 0;
        while (i3 < length) {
            int i4 = 0;
            ?? r8 = c5;
            while (i4 < length2) {
                if (i3 == 0 && i4 == 0) {
                    i = length;
                    z = r8;
                } else if (lunarDate[2] + 1 > iLunarMonthDays) {
                    int i5 = i3;
                    int i6 = i4 - 1;
                    if (i6 >= 0) {
                        i2 = i6;
                    } else {
                        i5 = i3 - 1;
                        i2 = length2 - 1;
                    }
                    iArr[0] = dayOfMonthCursor.getYear();
                    iArr[r8] = dayOfMonthCursor.getMonth() + 1;
                    int i7 = i2;
                    i = length;
                    iArr[2] = dayOfMonthCursor2.getDayAt(i5, i7);
                    if (dayOfMonthCursor2.isWithinCurrentMonth(i5, i7)) {
                        c = 0;
                        z = true;
                    } else if (i3 < 2) {
                        z = true;
                        z = true;
                        iArr[1] = dayOfMonthCursor.getMonth() + 1;
                        iArr[1] = iArr[1] - 1;
                        if (iArr[1] == 0) {
                            iArr[0] = iArr[0] - 1;
                            iArr[1] = 12;
                            c = 0;
                        } else {
                            c = 0;
                        }
                    } else {
                        z = true;
                        z = true;
                        iArr[1] = dayOfMonthCursor.getMonth() + 1;
                        iArr[1] = iArr[1] + 1;
                        if (iArr[1] != 13) {
                            c = 0;
                        } else {
                            c = 0;
                            iArr[0] = iArr[0] + 1;
                            iArr[1] = 1;
                        }
                    }
                    lunarDate[2] = z ? 1 : 0;
                    if (getLeapMonth(lunarDate[c]) == lunarDate[z ? 1 : 0]) {
                        if (judgeIsLeapMonth(lunarDate[0], lunarDate[z ? 1 : 0], iArr)) {
                            lunarDate[z ? 1 : 0] = lunarDate[z ? 1 : 0] + 1;
                            if (lunarDate[z ? 1 : 0] <= 12) {
                                c3 = 0;
                            } else {
                                lunarDate[z ? 1 : 0] = z ? 1 : 0;
                                c3 = 0;
                                lunarDate[0] = lunarDate[0] + 1;
                            }
                            iLunarMonthDays = LunarMonthDays(lunarDate[c3], lunarDate[z ? 1 : 0]) & 255;
                        } else {
                            iLunarMonthDays = (LunarMonthDays(lunarDate[0], lunarDate[z ? 1 : 0]) >> 8) & 255;
                        }
                    } else {
                        lunarDate[z ? 1 : 0] = lunarDate[z ? 1 : 0] + 1;
                        if (lunarDate[z ? 1 : 0] <= 12) {
                            c2 = 0;
                        } else {
                            lunarDate[z ? 1 : 0] = z ? 1 : 0;
                            c2 = 0;
                            lunarDate[0] = lunarDate[0] + 1;
                        }
                        iLunarMonthDays = LunarMonthDays(lunarDate[c2], lunarDate[z ? 1 : 0]) & 255;
                    }
                } else {
                    i = length;
                    z = r8;
                    lunarDate[2] = lunarDate[2] + 1;
                }
                iArr[0] = dayOfMonthCursor.getYear();
                iArr[z ? 1 : 0] = dayOfMonthCursor.getMonth() + 1;
                iArr[2] = dayOfMonthCursor2.getDayAt(i3, i4);
                if (dayOfMonthCursor2.isWithinCurrentMonth(i3, i4)) {
                    c4 = 0;
                } else if (i3 < 2) {
                    iArr[z ? 1 : 0] = iArr[z ? 1 : 0] - 1;
                    if (iArr[z ? 1 : 0] != 0) {
                        c4 = 0;
                    } else {
                        iArr[0] = iArr[0] - 1;
                        iArr[z ? 1 : 0] = 12;
                        c4 = 0;
                    }
                } else {
                    iArr[z ? 1 : 0] = iArr[z ? 1 : 0] + 1;
                    if (iArr[z ? 1 : 0] != 13) {
                        c4 = 0;
                    } else {
                        c4 = 0;
                        iArr[0] = iArr[0] + 1;
                        iArr[z ? 1 : 0] = z ? 1 : 0;
                    }
                }
                String gregorianHoliday = getGregorianHoliday(iArr[c4], iArr[z ? 1 : 0], iArr[2]);
                if (gregorianHoliday == null) {
                    String lunarHolidayByLunar = getLunarHolidayByLunar(lunarDate[0], lunarDate[z ? 1 : 0], lunarDate[2], iArr);
                    if (lunarHolidayByLunar == null) {
                        String solarTermString = getSolarTermString(iArr[0], iArr[z ? 1 : 0], iArr[2]);
                        if (solarTermString != null) {
                            strArr2[i3][i4] = solarTermString;
                            zArr[i3][i4] = z;
                        } else {
                            zArr[i3][i4] = false;
                            strArr2[i3][i4] = getLunarDayString(lunarDate[0], lunarDate[z ? 1 : 0], lunarDate[2]);
                        }
                    } else {
                        strArr2[i3][i4] = lunarHolidayByLunar;
                        zArr[i3][i4] = z;
                    }
                } else {
                    strArr2[i3][i4] = gregorianHoliday;
                    zArr[i3][i4] = z;
                }
                i4++;
                dayOfMonthCursor2 = dayOfMonthCursor;
                strArr2 = strArr;
                r8 = z ? 1 : 0;
                length = i;
            }
            i3++;
            dayOfMonthCursor2 = dayOfMonthCursor;
            strArr2 = strArr;
            c5 = r8;
        }
    }

    public int getHolidayId(long lockscreenchange) {
        return getHolidayId(lockscreenchange, 0);
    }

    public int getHolidayId(long lockscreenchange, int displayId) throws Resources.NotFoundException {
        if (mLanguage != null && !mLanguage.equals(Locale.getDefault().getLanguage())) {
            init(Resources.getSystem());
        }
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(System.currentTimeMillis());
        int day = getJulianDayByCalendar(today);
        Calendar screenChangeTime = Calendar.getInstance();
        screenChangeTime.setTimeInMillis(lockscreenchange);
        int changeDay = getJulianDayByCalendar(screenChangeTime);
        VLog.v(TAG, "getHolidayId before setId lockscreenchange=" + lockscreenchange + ",Today=" + Today + ",day=" + day + ", displayId=" + displayId + ",changeDay=" + changeDay + ",LockScreenChangeTimeAfterNow=" + LockScreenChangeTimeAfterNow + ",lastScreenChangeDay=" + lastScreenChangeDay + ",oldLockSreenId=" + oldLockSreenId);
        if (Today == 0 || Today != day) {
            Today = day;
            setId(today, displayId);
            VLog.v(TAG, "getHolidayId after setId lockscreenchange=" + lockscreenchange + ",Today=" + Today + ",day=" + day + ",changeDay=" + changeDay + ",LockScreenChangeTimeAfterNow=" + LockScreenChangeTimeAfterNow + ",lastScreenChangeDay=" + lastScreenChangeDay + ",oldLockSreenId=" + oldLockSreenId);
        }
        if (changeDay > Today) {
            LockScreenChangeTimeAfterNow = true;
        } else if (changeDay < Today) {
            LockScreenChangeTimeAfterNow = false;
        }
        if (lockscreenchange != lastScreenChangeDay) {
            LockScreenChangeTimeAfterNow = false;
            lastScreenChangeDay = lockscreenchange;
        }
        if (changeDay == Today && !LockScreenChangeTimeAfterNow) {
            return -1;
        }
        if (displayId == 0 || oldLockSreenId == -1) {
            return oldLockSreenId;
        }
        return hashHoliday.get(oldLockScreenHolidayStr).intValue() == oldLockSreenId ? hashHolidaySecond.get(oldLockScreenHolidayStr).intValue() : oldLockSreenId;
    }

    private void setId(Calendar calendar, int displayId) throws Resources.NotFoundException {
        int calendarYear = calendar.get(1);
        int calendarMonth = calendar.get(2) + 1;
        int calendarDate = calendar.get(5);
        String gregholiday = getGregorianHoliday(calendarYear, calendarMonth, calendarDate);
        String lunarholiday = getLunarHolidayByGregorian(calendarYear, calendarMonth, calendarDate);
        String solar_term = getSolarTermString(calendarYear, calendarMonth, calendarDate);
        String holiday = null;
        mRes = Resources.getSystem();
        if (mRes.getString(51249920).equals(solar_term) || mRes.getString(51249461).equals(solar_term) || mRes.getString(51249360).equals(solar_term)) {
            holiday = solar_term;
        }
        if ((gregholiday != null && !mRes.getString(51249233).equals(gregholiday)) || lunarholiday != null) {
            holiday = (gregholiday == null || mRes.getString(51249233).equals(gregholiday)) ? lunarholiday : gregholiday;
        }
        if (statutorHoliday.contains(solar_term)) {
            holiday = solar_term;
        }
        if (statutorHoliday.contains(lunarholiday)) {
            holiday = lunarholiday;
        }
        if (statutorHoliday.contains(gregholiday)) {
            holiday = gregholiday;
        }
        if (holiday == null) {
            oldLockSreenId = -1;
            oldLockScreenHolidayStr = "";
        } else if (hashHoliday.containsKey(holiday)) {
            oldLockSreenId = (displayId == 0 ? hashHoliday.get(holiday) : hashHolidaySecond.get(holiday)).intValue();
            oldLockScreenHolidayStr = holiday;
        } else {
            oldLockSreenId = -1;
            oldLockScreenHolidayStr = "";
        }
    }

    private int getJulianDayByCalendar(Calendar calendar) {
        int calendarYear = calendar.get(1);
        int calendarMonth = calendar.get(2) + 1;
        int calendarDate = calendar.get(5);
        int julianDay = getJulianDay(calendarYear, calendarMonth, calendarDate);
        return julianDay;
    }

    private int getJulianDay(int year, int month, int day) {
        int a = (14 - month) / 12;
        int y = (year + 4800) - a;
        int m = ((a * 12) + month) - 3;
        int julianDay = ((((((((m * 153) + 2) / 5) + day) + (y * 365)) + (y / 4)) - (y / 100)) + (y / 400)) - 32045;
        return julianDay;
    }

    private boolean judgeIsLeapMonth(int iLunarYear, int iLunarMonth, int[] iGregorianDate) {
        int[] curLunarDate = new int[3];
        short tmp = LunarMonthDays(iLunarYear, iLunarMonth);
        int days = 0 + ((tmp >> 8) & 255);
        int i = days + (tmp & 255);
        int[] startDate = {1901, 1, 1};
        long iSpanDays = CalcDateDiff(startDate, iGregorianDate);
        int curLeapYearUsedDay = calcCurLunarYearUsedDays(1 + iSpanDays, curLunarDate);
        if (curLeapYearUsedDay <= 0 || curLunarDate[0] != iLunarYear) {
            VLog.i(TAG, "here is an exception " + iLunarYear);
            return false;
        }
        boolean isLeapMonth = calcCurDateIsBelongToLunarLeapMonth(curLeapYearUsedDay, iLunarYear);
        return isLeapMonth;
    }

    private boolean calcCurDateIsBelongToLunarLeapMonth(int curLeapYearUsedDay, int iLunarYear) {
        int lunarMonth = 1;
        int tmp = LunarMonthDays(iLunarYear, 1) & 255;
        while (curLeapYearUsedDay >= tmp) {
            curLeapYearUsedDay -= tmp;
            if (lunarMonth == getLeapMonth(iLunarYear)) {
                int tmp2 = (LunarMonthDays(iLunarYear, lunarMonth) >> 8) & 255;
                if (curLeapYearUsedDay <= 0 || curLeapYearUsedDay > tmp2) {
                    return false;
                }
                return true;
            }
            lunarMonth++;
            tmp = LunarMonthDays(iLunarYear, lunarMonth) & 255;
        }
        return false;
    }

    private int calcCurLunarYearUsedDays(long usedDays, int[] lunarDate) {
        if (usedDays < 49) {
            lunarDate[0] = 1900;
            if (usedDays < 19) {
                lunarDate[1] = 11;
                lunarDate[2] = (int) (11 + usedDays);
            } else {
                lunarDate[1] = 12;
                lunarDate[2] = ((int) usedDays) - 18;
            }
            return 0;
        }
        long usedDays2 = usedDays - 49;
        lunarDate[0] = 1901;
        lunarDate[1] = 1;
        lunarDate[2] = 1;
        long tmp = LunarYearDays(lunarDate[0]);
        while (usedDays2 >= tmp) {
            usedDays2 -= tmp;
            int i = lunarDate[0] + 1;
            lunarDate[0] = i;
            tmp = LunarYearDays(i);
        }
        return (int) usedDays2;
    }

    public String getLunarDateString(int gregorian_year, int gregorian_month, int gregorian_day, int format, boolean isCheckVivoSansFont) {
        String lunarDateStr = getLunarDateString(gregorian_year, gregorian_month, gregorian_day, format);
        if (isCheckVivoSansFont && LUNAR_DATE_STRING_LENGTH_LONG == format && isUsedVivoSansFont()) {
            return lunarDateStr.replace("(", "（").replace(")", "）");
        }
        return lunarDateStr;
    }

    private boolean isUsedVivoSansFont() {
        if (FtBuild.getRomVersion() >= 14.0f && verifyDefaultFont()) {
            return true;
        }
        return false;
    }

    private static boolean verifyDefaultFont() throws ErrnoException {
        String path = "";
        if (!FtBuild.isOverSeas()) {
            try {
                path = Os.readlink(FONT_PATH);
            } catch (ErrnoException e) {
                e.printStackTrace();
            }
            return path.contains("DroidSansFallbackBBK");
        }
        return false;
    }

    private class DayOfMonthCursor extends MonthDisplayHelper {
        private int mColumn;
        private int mRow;

        public DayOfMonthCursor(int year, int month, int dayOfMonth, int weekStartDay) {
            super(year, month, weekStartDay);
            this.mRow = getRowOf(dayOfMonth);
            this.mColumn = getColumnOf(dayOfMonth);
        }

        public int getSelectedRow() {
            return this.mRow;
        }

        public int getSelectedColumn() {
            return this.mColumn;
        }

        public void setSelectedRowColumn(int row, int col) {
            this.mRow = row;
            this.mColumn = col;
        }

        public int getSelectedDayOfMonth() {
            return getDayAt(this.mRow, this.mColumn);
        }

        public int getSelectedMonthOffset() {
            if (isWithinCurrentMonth(this.mRow, this.mColumn)) {
                return 0;
            }
            if (this.mRow == 0) {
                return -1;
            }
            return 1;
        }

        public void setSelectedDayOfMonth(int dayOfMonth) {
            this.mRow = getRowOf(dayOfMonth);
            this.mColumn = getColumnOf(dayOfMonth);
        }

        public boolean isSelected(int row, int column) {
            return this.mRow == row && this.mColumn == column;
        }

        public boolean up() {
            if (isWithinCurrentMonth(this.mRow - 1, this.mColumn)) {
                this.mRow--;
                return false;
            }
            previousMonth();
            this.mRow = 5;
            while (!isWithinCurrentMonth(this.mRow, this.mColumn)) {
                this.mRow--;
            }
            return true;
        }

        public boolean down() {
            if (isWithinCurrentMonth(this.mRow + 1, this.mColumn)) {
                this.mRow++;
                return false;
            }
            nextMonth();
            this.mRow = 0;
            while (!isWithinCurrentMonth(this.mRow, this.mColumn)) {
                this.mRow++;
            }
            return true;
        }

        public boolean left() {
            if (this.mColumn == 0) {
                this.mRow--;
                this.mColumn = 6;
            } else {
                this.mColumn--;
            }
            if (isWithinCurrentMonth(this.mRow, this.mColumn)) {
                return false;
            }
            previousMonth();
            int lastDay = getNumberOfDaysInMonth();
            this.mRow = getRowOf(lastDay);
            this.mColumn = getColumnOf(lastDay);
            return true;
        }

        public boolean right() {
            if (this.mColumn == 6) {
                this.mRow++;
                this.mColumn = 0;
            } else {
                this.mColumn++;
            }
            if (isWithinCurrentMonth(this.mRow, this.mColumn)) {
                return false;
            }
            nextMonth();
            this.mRow = 0;
            this.mColumn = 0;
            while (!isWithinCurrentMonth(this.mRow, this.mColumn)) {
                this.mColumn++;
            }
            return true;
        }
    }

    private static void init(Resources Rs) {
        if (hashHoliday != null && mLanguage != null && mLanguage.equals(Locale.getDefault().getLanguage())) {
            return;
        }
        hashHoliday = new HashMap<>();
        hashHoliday.put(Rs.getString(51249529), 50465021);
        hashHoliday.put(Rs.getString(51249958), 50465030);
        hashHoliday.put(Rs.getString(51250593), 50465032);
        hashHoliday.put(Rs.getString(51249232), 50464985);
        hashHoliday.put(Rs.getString(51249920), 50465028);
        hashHoliday.put(Rs.getString(51249458), 50465009);
        hashHoliday.put(Rs.getString(51250597), 50465034);
        hashHoliday.put(Rs.getString(51249266), 50464987);
        hashHoliday.put(Rs.getString(51249896), 50465025);
        hashHoliday.put(Rs.getString(51249500), 50465019);
        hashHoliday.put(Rs.getString(51249494), 50465017);
        hashHoliday.put(Rs.getString(51249390), 50465003);
        hashHoliday.put(Rs.getString(51249867), 50465023);
        hashHoliday.put(Rs.getString(51249459), 50465011);
        hashHoliday.put(Rs.getString(51249364), 50464999);
        hashHoliday.put(Rs.getString(51249362), 50464997);
        hashHoliday.put(Rs.getString(51249490), 50465015);
        hashHoliday.put(Rs.getString(51249361), 50464995);
        hashHoliday.put(Rs.getString(51249456), 50465007);
        hashHoliday.put(Rs.getString(51249269), 50464991);
        hashHoliday.put(Rs.getString(51249461), 50465013);
        hashHoliday.put(Rs.getString(51249360), 50464993);
        initSecond(Rs);
        statutorHoliday = new HashSet<>();
        statutorHoliday.add(Rs.getString(51249529));
        statutorHoliday.add(Rs.getString(51249269));
        statutorHoliday.add(Rs.getString(51249867));
        statutorHoliday.add(Rs.getString(51249920));
        statutorHoliday.add(Rs.getString(51249458));
        statutorHoliday.add(Rs.getString(51249364));
        statutorHoliday.add(Rs.getString(51249490));
        statutorHoliday.add(Rs.getString(51249500));
        sSolarTermStrings = mRes.getStringArray(50726613);
        mLanguage = Locale.getDefault().getLanguage();
    }

    private static void initSecond(Resources Rs) {
        if (hashHolidaySecond != null && mLanguage != null && mLanguage.equals(Locale.getDefault().getLanguage())) {
            return;
        }
        hashHolidaySecond = new HashMap<>();
        hashHolidaySecond.put(Rs.getString(51249529), 50465022);
        hashHolidaySecond.put(Rs.getString(51249958), 50465031);
        hashHolidaySecond.put(Rs.getString(51250593), 50465033);
        hashHolidaySecond.put(Rs.getString(51249232), 50464986);
        hashHolidaySecond.put(Rs.getString(51249920), 50465029);
        hashHolidaySecond.put(Rs.getString(51249458), 50465010);
        hashHolidaySecond.put(Rs.getString(51250597), 50465035);
        hashHolidaySecond.put(Rs.getString(51249266), 50464988);
        hashHolidaySecond.put(Rs.getString(51249896), 50465026);
        hashHolidaySecond.put(Rs.getString(51249500), 50465020);
        hashHolidaySecond.put(Rs.getString(51249494), 50465018);
        hashHolidaySecond.put(Rs.getString(51249390), 50465004);
        hashHolidaySecond.put(Rs.getString(51249867), 50465024);
        hashHolidaySecond.put(Rs.getString(51249459), 50465012);
        hashHolidaySecond.put(Rs.getString(51249364), 50465000);
        hashHolidaySecond.put(Rs.getString(51249362), 50464998);
        hashHolidaySecond.put(Rs.getString(51249490), 50465016);
        hashHolidaySecond.put(Rs.getString(51249361), 50464996);
        hashHolidaySecond.put(Rs.getString(51249456), 50465008);
        hashHolidaySecond.put(Rs.getString(51249269), 50464992);
        hashHolidaySecond.put(Rs.getString(51249461), 50465014);
        hashHolidaySecond.put(Rs.getString(51249360), 50464994);
    }
}
