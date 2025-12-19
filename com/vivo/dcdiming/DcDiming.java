package com.vivo.dcdiming;

import android.os.Process;
import android.os.SystemProperties;
import android.util.Log;

/* loaded from: classes.dex */
public class DcDiming {
    private static final String TAG = "DcDiming";
    private static DcDiming dcdiming = null;

    private static native int nativeGetDcDimingState(int i);

    private static native int nativeGetLightBound(int i);

    private static native void nativeSetBrightness(int i, int i2);

    private static native void nativeSetDcDimingState(int i, int i2);

    private static native void nativeSetDcDimingStateForLm(int i, int i2, int i3, int i4, float[] fArr);

    private DcDiming() {
        Log.e(TAG, "new DcDiming");
    }

    public static DcDiming getDcInstance() {
        if (dcdiming == null) {
            dcdiming = new DcDiming();
        }
        return dcdiming;
    }

    private static boolean isDcdimingTest() throws NumberFormatException {
        String testStr = SystemProperties.get("persist.dcdiming.unittest", "0");
        int test = Integer.parseInt(testStr);
        if (test > 0) {
            return true;
        }
        return false;
    }

    private static boolean isPidBelongTest() throws NumberFormatException {
        String testPidStr = SystemProperties.get("persist.dcdiming.unittest.pid", "0");
        int testPid = Integer.parseInt(testPidStr);
        int pid = Process.myPid();
        if (testPid == pid) {
            return true;
        }
        return false;
    }

    public void setBrightness(int display, int value) {
        if (isDcdimingTest()) {
            if (isPidBelongTest()) {
                nativeSetBrightness(display, value);
                return;
            }
            return;
        }
        nativeSetBrightness(display, value);
    }

    public void setDcDimingState(int display, int state) {
        if (isDcdimingTest()) {
            if (isPidBelongTest()) {
                nativeSetDcDimingState(display, state);
                return;
            }
            return;
        }
        nativeSetDcDimingState(display, state);
    }

    public int getDcDimingState(int display) {
        return nativeGetDcDimingState(display);
    }

    public void setDcDimingStateForLm(int display, int state, int flag, int brightness, float[] pLightMatrix) {
        if (isDcdimingTest()) {
            if (isPidBelongTest()) {
                nativeSetDcDimingStateForLm(display, state, flag, brightness, pLightMatrix);
                return;
            }
            return;
        }
        nativeSetDcDimingStateForLm(display, state, flag, brightness, pLightMatrix);
    }

    public int getLightBound(int display) {
        return nativeGetLightBound(display);
    }
}
