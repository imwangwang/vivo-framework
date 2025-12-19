package com.vivo.services.motion;

import com.vivo.common.utils.VLog;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;

/* loaded from: classes.dex */
public class AllConfig {
    private static final int PRODUCT_SOLUTION_MTK = 2;
    private static final int PRODUCT_SOLUTION_QCOM = 1;
    public static final float ROMVERION10 = 1.0f;
    public static final float ROMVERION20 = 2.0f;
    private static final int SENSOR_COMMAND_SET_PS_PARA_INDEX = 9;
    public static final int STATE_DIRECT_CALILING = 2;
    public static final int STATE_PROXIMITY_ACCROSS = 4;
    public static final int STATE_SCREEN_OFF_WAKEUP = 8;
    private static final String TAG = "AllConfig";
    private static String mProductName = "";
    private static String mPlatformName = "";
    private static String mRomVersionSt = "";
    public static boolean mIsArchADSP = false;
    public static boolean mIsAKMVirtGryo = false;
    public static boolean mIsADSPAKMVirtGryo = false;
    public static boolean mIsALPSVirtGryo = false;
    public static boolean mIsPhyGryo = false;
    public static boolean mIsShakeTwo = false;
    public static boolean mIsYASVirtGryo = false;
    public static boolean mScreenOffWakeupDeviceNode = false;
    public static boolean mOpenDirectory = false;
    public static boolean mLimitSwitch = false;
    public static boolean mIsDoubleloudspeaker = false;
    public static boolean mNeedMag = false;
    public static boolean mVibrate_badly = false;
    public static boolean mIsNewMTKArch = false;
    public static float mRomVersion = 1.0f;
    public static float REMIND_ANGLE = 15.0f;
    public static float SWITCH_ANGLE = 30.0f;
    public static float POSTURE_X_ANGLE = 0.0f;
    public static float POSTURE_Y_ANGLE = 0.0f;
    private static int mProductSolution = 1;

    AllConfig() {
        VLog.d(TAG, "AllConfig platform: " + mProductSolution);
        if (mProductSolution == 1) {
            mIsArchADSP = true;
        } else if (mProductSolution == 2) {
            mIsNewMTKArch = true;
        }
    }

    public static void changeProximityParam(boolean change, int state) {
        SensorTestResult mTempRes = new SensorTestResult();
        VivoSensorTest mVivoSensorTest = VivoSensorTest.getInstance();
        int[] mTempTestArg = new int[3];
        mTempTestArg[0] = 9;
        if (change) {
            mTempTestArg[1] = 1;
        } else {
            mTempTestArg[1] = 0;
        }
        mTempTestArg[2] = state;
        if (mVivoSensorTest != null) {
            VLog.d(TAG, "ps_para: data[0]" + mTempTestArg[0] + " data[1]=" + mTempTestArg[1] + "data[2]=" + mTempTestArg[2]);
            mVivoSensorTest.vivoSensorTest(45, mTempRes, mTempTestArg, mTempTestArg.length);
        }
    }
}
