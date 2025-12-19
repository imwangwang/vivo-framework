package com.vivo.fingerprint;

import android.app.AppGlobals;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.CompatibilityInfo;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.RectF;
import android.hardware.biometrics.SensorLocationInternal;
import android.hardware.display.DisplayManagerGlobal;
import android.hardware.fingerprint.FingerprintManager;
import android.hardware.fingerprint.FingerprintSensorPropertiesInternal;
import android.util.DisplayMetrics;
import android.view.DisplayInfo;
import java.util.List;

/* loaded from: classes.dex */
public final class FingerprintHelper {
    public static boolean hasFingerprintFeature(Context context) {
        PackageManager pm = context.getPackageManager();
        return pm.hasSystemFeature("android.hardware.fingerprint");
    }

    public static boolean hasFingerprintFeature() {
        Context context = AppGlobals.getInitialApplication();
        PackageManager pm = context.getPackageManager();
        return pm.hasSystemFeature("android.hardware.fingerprint");
    }

    public static boolean isPowerButtonFingerprintSensor(Context context) {
        return getFingerprintSensorType(context) == 4;
    }

    public static boolean isOpticalFingerprintSensor(Context context) {
        return getFingerprintSensorType(context) == 3;
    }

    public static boolean isUltrasonicFingerprintSensor(Context context) {
        return getFingerprintSensorType(context) == 2;
    }

    public static boolean isUltrasonicAreaSensor(Context context) {
        return getFingerprintSensorType(context) == 6;
    }

    public static boolean isAnyUltrasonicsType(Context context) {
        return getFingerprintSensorType(context) == 2 || getFingerprintSensorType(context) == 6;
    }

    public static boolean isUnderDisplayFingerprintSensor(Context context) {
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null) {
            return properties.isAnyUdfpsType();
        }
        return false;
    }

    public static int getFingerprintSensorType(Context context) {
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null) {
            return properties.sensorType;
        }
        return 0;
    }

    public static int getFingerprintSensorType() {
        Context context = AppGlobals.getInitialApplication();
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null) {
            return properties.sensorType;
        }
        return 0;
    }

    public static boolean isDoubleFingerprintSensor(Context context) {
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        return properties != null && properties.getAllLocations().size() > 2;
    }

    public static Rect getFingerprintSensorLocation(Context context) {
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null) {
            SensorLocationInternal sli = properties.getLocation();
            return sli.getRect();
        }
        return new Rect();
    }

    public static Rect getFingerprintSensorLocation(Context context, int displayId) {
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null) {
            SensorLocationInternal sli = properties.getLocation(Integer.toString(displayId));
            return sli.getRect();
        }
        return new Rect();
    }

    public static RectF getFingerprintSensorLocationF(Context context) {
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null) {
            SensorLocationInternal sli = properties.getLocation();
            return sli.getRectF();
        }
        return new RectF();
    }

    public static RectF getFingerprintSensorLocationF(Context context, int displayId) {
        SensorLocationInternal sli;
        FingerprintSensorPropertiesInternal properties = getFingerprintSensorTypeInternal(context);
        if (properties != null && (sli = properties.getLocation(Integer.toString(displayId))) != null) {
            return sli.getRectF();
        }
        return new RectF();
    }

    public static FingerprintSensorPropertiesInternal getFingerprintSensorTypeInternal(Context context) {
        List<FingerprintSensorPropertiesInternal> sensorProperties = getSensorProperties(context);
        if (sensorProperties != null && sensorProperties.size() > 0) {
            return sensorProperties.get(0);
        }
        return null;
    }

    public static List<FingerprintSensorPropertiesInternal> getSensorProperties(Context context) {
        FingerprintManager fm;
        PackageManager pm = context.getPackageManager();
        if (pm != null && pm.hasSystemFeature("android.hardware.fingerprint") && (fm = (FingerprintManager) context.getSystemService(FingerprintManager.class)) != null) {
            return fm.getSensorPropertiesInternal();
        }
        return null;
    }

    public static Rect propertiesToRect(FingerprintSensorPropertiesInternal properties, Rect r) {
        Rect location = r != null ? r : new Rect();
        SensorLocationInternal sli = properties.getLocation();
        int deltaX = sli.sensorWidth / 2;
        int deltaY = sli.sensorHeight / 2;
        location.left = sli.sensorLocationX - deltaX;
        location.top = sli.sensorLocationY - deltaY;
        location.right = sli.sensorLocationX + deltaX;
        location.bottom = sli.sensorLocationY + deltaY;
        return location;
    }

    public static Rect getFingerprintSensorLocationRotation(Context context) {
        RectF rect = getFingerprintSensorLocationF(context);
        DisplayMetrics dm = new DisplayMetrics();
        DisplayInfo displayInfo = DisplayManagerGlobal.getInstance().getDisplayInfo(0);
        displayInfo.getLogicalMetrics(dm, CompatibilityInfo.DEFAULT_COMPATIBILITY_INFO, (Configuration) null);
        return rectf2Rect(rect, dm.widthPixels, dm.heightPixels, displayInfo.rotation);
    }

    public static Rect rectf2Rect(RectF rf, int width, int height, int rotation) {
        float horizontalAxis = Math.min(width, height);
        float verticalAxis = Math.max(width, height);
        rf.left *= horizontalAxis;
        rf.right *= horizontalAxis;
        rf.top *= verticalAxis;
        rf.bottom *= verticalAxis;
        Rect rect = new Rect();
        if (rotation == 1) {
            rect.left = (int) rf.top;
            rect.top = (int) (height - rf.right);
            rect.right = (int) rf.bottom;
            rect.bottom = (int) (height - rf.left);
        } else if (rotation == 2) {
            rect.left = (int) (width - rf.right);
            rect.top = (int) (height - rf.bottom);
            rect.right = (int) (width - rf.left);
            rect.bottom = (int) (height - rf.top);
        } else if (rotation == 3) {
            rect.left = (int) (width - rf.bottom);
            rect.top = (int) rf.left;
            rect.right = (int) (width - rf.top);
            rect.bottom = (int) rf.right;
        } else {
            rect.left = (int) rf.left;
            rect.top = (int) rf.top;
            rect.right = (int) rf.right;
            rect.bottom = (int) rf.bottom;
        }
        return rect;
    }

    public static String getModuleName(Context context) {
        FingerprintSensorPropertiesInternal sensorProperties = getFingerprintSensorTypeInternal(context);
        if (sensorProperties == null) {
            return "unknown";
        }
        String moduleName = sensorProperties.moduleName;
        return moduleName;
    }

    public static String getFullModuleName(Context context) {
        StringBuilder bd = new StringBuilder();
        FingerprintSensorPropertiesInternal sensorProperties = getFingerprintSensorTypeInternal(context);
        if (sensorProperties != null) {
            int sensorType = sensorProperties.sensorType;
            if (sensorType == 3) {
                bd.append("udfp_");
            } else if (sensorType == 2) {
                bd.append("udfp_ultrasonic_");
            }
            bd.append(sensorProperties.manufacturerName).append("_");
            bd.append(sensorProperties.moduleName);
        }
        return bd.toString();
    }

    public static boolean needCalbration(Context context) {
        return isUnderDisplayFingerprintSensor(context);
    }
}
