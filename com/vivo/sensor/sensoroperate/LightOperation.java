package com.vivo.sensor.sensoroperate;

import android.content.Context;
import android.os.SystemProperties;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.common.DriverNodeOperate;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.info.InfoImpl;
import java.io.IOException;

/* loaded from: classes.dex */
public class LightOperation {
    public static final int ALS_EXCEPTION_CMD = 273;
    private static final String LCM_ID_1 = "0x00000023";
    private static final int LIGHT_A = 66553;
    private static final int LIGHT_B = 66551;
    private static final int LIGHT_C = 66583;
    private static final String SAMSUNG_E5_LCM_ID = "0xff000022";
    private static final String TAG = "LightOperation";
    private static final String lcmIdPath = "/sys/lcm/lcm_id";
    private Context mContext;
    private VivoSensorTest mVivoSensorTest;
    private static final int[] foldScreenLightArray = lightSensorJudge();
    private static LightOperation mInstance = null;
    private SensorTestResult result = new SensorTestResult();
    private float[] TestVal = new float[3];
    private float[] DefBase = new float[3];
    private float[] MinBase = new float[3];
    private float[] MaxBase = new float[3];
    int needCalibrationGain = 0;
    private int mLastRefreshRate = 0;

    public static synchronized LightOperation getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new LightOperation(context);
        }
        return mInstance;
    }

    private LightOperation(Context context) {
        this.mVivoSensorTest = null;
        this.mContext = context;
        this.mVivoSensorTest = VivoSensorTest.getInstance();
    }

    public void notifyAlsCaliState() {
        boolean isExVersion = isExceptionVersion();
        boolean caliState = SystemProperties.get("persist.sys.als_cali_flag", "0").equals("1");
        if (isExVersion && caliState) {
            int[] cmd = {ALS_EXCEPTION_CMD, 1, 0};
            this.mVivoSensorTest.vivoSensorTest(ALS_EXCEPTION_CMD, this.result, cmd, 0);
            this.result.getAllTestResult(this.TestVal, this.DefBase, this.MinBase, this.MaxBase);
            this.needCalibrationGain = (int) this.TestVal[0];
            if (this.needCalibrationGain == 4) {
                NativeNotificationImpl.getInstance(this.mContext).notifyAlsException(1);
            }
        }
    }

    private boolean isExceptionVersion() throws NumberFormatException {
        String alsCaliVer = SystemProperties.get("sys.als.cali.ver", "unknown");
        if (alsCaliVer.equals("alsiqoo")) {
            return false;
        }
        String[] str = alsCaliVer.split("_");
        if (str.length < 3) {
            return false;
        }
        if (getDriverLcmId(lcmIdPath).equals(LCM_ID_1) && (alsCaliVer.equals("PD2154F_EX_A_3.6.7") || alsCaliVer.equals("PD2154_A_2.10.3"))) {
            return true;
        }
        String alsCaliProject = str[0];
        String alsCaliVersion = str[2];
        if (!alsCaliProject.equals("PD2136") || getDriverLcmId(lcmIdPath).equals(SAMSUNG_E5_LCM_ID)) {
            return false;
        }
        int verNumA = Integer.parseInt(alsCaliVersion.split("\\.")[0]);
        int verNumB = Integer.parseInt(alsCaliVersion.split("\\.")[1]);
        int verNumC = Integer.parseInt(alsCaliVersion.split("\\.")[2]);
        return verNumA == 1 && ((verNumB == 9 && verNumC > 7) || (verNumB == 10 && verNumC < 7));
    }

    public static String getDriverLcmId(String driverLcmPath) throws IOException {
        String driverLcmId = DriverNodeOperate.getString(driverLcmPath);
        if (driverLcmId == null) {
            return null;
        }
        return driverLcmId.trim();
    }

    public void notifyRefreshRate(int refreshRateFloat) {
        if (InfoImpl.mIsFoldPhone && this.mLastRefreshRate != refreshRateFloat) {
            for (int i = 0; i < foldScreenLightArray.length; i++) {
                notifyRefreshRate(refreshRateFloat, foldScreenLightArray[i]);
            }
        }
        this.mLastRefreshRate = refreshRateFloat;
    }

    private void notifyRefreshRate(int refreshRate, int sensorType) {
        FactoryData param = new FactoryData();
        int[] mTempTestArg = {VivoSensorTest.ALS_SET_SCREEN_REFRESH_RATE, refreshRate, sensorType};
        param.cmd = mTempTestArg;
        param.type = VivoSensorTest.ALS_SET_SCREEN_REFRESH_RATE;
        param.length = 0;
        param.callback = null;
        param.result = this.result;
        FactoryManager.getInstance(this.mContext).sendFactoryData(param, 0L);
        SElog.d(TAG, "notifyRefreshRate cmd_type: data[0]" + mTempTestArg[0] + " RefreshRate: " + mTempTestArg[1] + " sensorType: " + sensorType);
    }

    private static int[] lightSensorJudge() {
        String lightThreshold = SystemProperties.get("ro.vivo.hardware.version", "abc");
        SElog.d(TAG, "lightThreshold product" + lightThreshold);
        if (lightThreshold.contains("PD2337") || lightThreshold.contains("PD2303")) {
            int[] LightIC = {LIGHT_A, LIGHT_B};
            return LightIC;
        }
        int[] LightIC2 = {LIGHT_A, LIGHT_B, LIGHT_C};
        return LightIC2;
    }
}
