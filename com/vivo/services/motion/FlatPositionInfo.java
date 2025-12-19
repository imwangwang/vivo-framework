package com.vivo.services.motion;

import android.os.SystemProperties;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

/* loaded from: classes.dex */
public class FlatPositionInfo {
    static final String TAG = "FlatPositionInfo";
    static long last_acc_x = 65535;
    static long last_acc_y = 65535;
    static long last_acc_z = 65535;
    private static String QCOM_PLATFORM = "QCOM";
    private static String MTK_PLATFORM = "MTK";
    private static String PLATFORM_TAG = "ro.vivo.product.solution";
    private static VivoSensorTest mVivoSensorTest = null;

    private static String readFile(String fileName) throws IOException {
        StringBuilder sb;
        File file = new File(fileName);
        BufferedReader reader = null;
        String tempString = null;
        try {
            try {
                reader = new BufferedReader(new FileReader(file));
                try {
                    tempString = reader.readLine();
                    reader.close();
                } catch (Exception e) {
                    VLog.d(TAG, "reader.readLine():" + e.getMessage());
                }
            } catch (FileNotFoundException e2) {
                VLog.d(TAG, "the readFile is:" + e2.getMessage());
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e3) {
                        e1 = e3;
                        sb = new StringBuilder();
                        VLog.d(TAG, sb.append("the readFile is:").append(e1.getMessage()).toString());
                        return tempString;
                    }
                }
            }
            try {
                reader.close();
            } catch (IOException e4) {
                e1 = e4;
                sb = new StringBuilder();
                VLog.d(TAG, sb.append("the readFile is:").append(e1.getMessage()).toString());
                return tempString;
            }
            return tempString;
        } catch (Throwable th) {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e1) {
                    VLog.d(TAG, "the readFile is:" + e1.getMessage());
                }
            }
            throw th;
        }
    }

    FlatPositionInfo() {
        String prop = SystemProperties.get("ro.product.model.bbk", (String) null);
        if (prop != null && AllConfig.mIsArchADSP) {
            mVivoSensorTest = VivoSensorTest.getInstance();
        }
    }

    public boolean IsDevInFlatState() {
        long acc_x;
        long acc_z;
        boolean result;
        String data = null;
        float[] mAccSensorVal = new float[3];
        float[] DefBase_digit = new float[3];
        float[] MinBase_digit = new float[3];
        float[] MaxBase_digit = new float[3];
        try {
            SystemProperties.get("ro.product.model.bbk", (String) null);
            if (!AllConfig.mIsArchADSP) {
                data = readFile("/sys/bus/platform/drivers/gsensor/data");
            } else {
                SensorTestResult vivo_result = new SensorTestResult();
                int[] arg = {1};
                if (mVivoSensorTest != null) {
                    if (mVivoSensorTest.vivoSensorTest(49, vivo_result, arg, 1) == 0) {
                        data = "1";
                        vivo_result.getAllTestResult(mAccSensorVal, DefBase_digit, MinBase_digit, MaxBase_digit);
                    } else {
                        vivo_result.getTestResult(mAccSensorVal);
                    }
                }
            }
        } catch (Exception e) {
            VLog.d(TAG, "readFile:" + e.getMessage());
        }
        if (data == null) {
            VLog.d(TAG, "IsDevInFlatState Data Error!!");
            return false;
        }
        long acc_y = 0;
        String[] out = data.split(" ");
        SystemProperties.get("ro.product.model.bbk", (String) null);
        SystemProperties.get(PLATFORM_TAG);
        if (!AllConfig.mIsArchADSP) {
            if (out == null) {
                VLog.d(TAG, "out null");
                return false;
            }
            try {
                acc_x = Integer.parseInt(out[0].trim());
                try {
                    acc_y = Integer.parseInt(out[1].trim());
                    acc_z = Integer.parseInt(out[2].trim());
                } catch (Exception e2) {
                    e = e2;
                    VLog.d(TAG, "acc_x" + acc_x + "acc_y" + acc_y + "acc_z0");
                    VLog.d(TAG, "data error");
                    return false;
                }
            } catch (Exception e3) {
                e = e3;
                acc_x = 0;
            }
        } else {
            acc_x = ((int) mAccSensorVal[0]) * 10;
            acc_y = ((int) mAccSensorVal[1]) * 10;
            long acc_z2 = ((int) mAccSensorVal[2]) * 10;
            VLog.d(TAG, "++++++++++++acc_x" + acc_x + "acc_y" + acc_y + "acc_z" + acc_z2);
            acc_z = acc_z2;
        }
        long comp_sum = (acc_x * acc_x) + (acc_y * acc_y) + (acc_z * acc_z);
        if (comp_sum < 240000000 && comp_sum > 30000000) {
            last_acc_x = acc_x;
            last_acc_y = acc_y;
            last_acc_z = acc_z;
            result = true;
        } else {
            last_acc_x = 65535L;
            last_acc_y = 65535L;
            last_acc_z = 65535L;
            result = false;
        }
        if (result && last_acc_x != 65535 && last_acc_y != 65535 && last_acc_z != 65535 && (Math.abs(acc_x - last_acc_x) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || Math.abs(acc_y - last_acc_y) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || Math.abs(acc_z - last_acc_z) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS)) {
            result = false;
        }
        if (!result && Math.abs(acc_x) < 3000 && Math.abs(acc_y) < 3000 && acc_z > -3000) {
            last_acc_x = 65535L;
            last_acc_y = 65535L;
            last_acc_z = 65535L;
            result = true;
        }
        VLog.d(TAG, "IsDevInFlatState--" + acc_x + "," + acc_y + "," + acc_z + "," + comp_sum + "," + last_acc_x + "," + last_acc_y + "," + last_acc_z + "," + result);
        return result;
    }

    public static boolean IsProxAcrossInFlatState() {
        long acc_x;
        long acc_z;
        boolean result;
        String data = null;
        float[] mAccSensorVal = new float[3];
        float[] DefBase_digit = new float[3];
        float[] MinBase_digit = new float[3];
        float[] MaxBase_digit = new float[3];
        try {
            SystemProperties.get("ro.product.model.bbk", (String) null);
            SystemProperties.get(PLATFORM_TAG);
            if (!AllConfig.mIsArchADSP) {
                data = readFile("/sys/bus/platform/drivers/gsensor/data");
            } else {
                SensorTestResult vivo_result = new SensorTestResult();
                int[] arg = {1};
                if (mVivoSensorTest != null) {
                    if (mVivoSensorTest.vivoSensorTest(49, vivo_result, arg, 1) == 0) {
                        data = "1";
                        vivo_result.getAllTestResult(mAccSensorVal, DefBase_digit, MinBase_digit, MaxBase_digit);
                    } else {
                        vivo_result.getTestResult(mAccSensorVal);
                    }
                }
            }
        } catch (Exception e) {
            VLog.d(TAG, "readFile:" + e.getMessage());
        }
        if (data == null) {
            VLog.d(TAG, "IsProxAcrossInFlatState Data Error!!");
            return false;
        }
        long acc_y = 0;
        String[] out = data.split(" ");
        SystemProperties.get("ro.product.model.bbk", (String) null);
        SystemProperties.get(PLATFORM_TAG);
        if (!AllConfig.mIsArchADSP) {
            if (out == null) {
                VLog.d(TAG, "out null");
                return false;
            }
            try {
                acc_x = Integer.parseInt(out[0].trim());
                try {
                    acc_y = Integer.parseInt(out[1].trim());
                    acc_z = Integer.parseInt(out[2].trim());
                } catch (Exception e2) {
                    e = e2;
                    VLog.d(TAG, "acc_x" + acc_x + "acc_y" + acc_y + "acc_z0");
                    VLog.d(TAG, "data error");
                    return false;
                }
            } catch (Exception e3) {
                e = e3;
                acc_x = 0;
            }
        } else {
            acc_x = ((int) mAccSensorVal[0]) * 10;
            acc_y = ((int) mAccSensorVal[1]) * 10;
            long acc_z2 = ((int) mAccSensorVal[2]) * 10;
            VLog.d(TAG, "++++++++++++acc_x" + acc_x + "acc_y" + acc_y + "acc_z" + acc_z2);
            acc_z = acc_z2;
        }
        long comp_sum = (acc_x * acc_x) + (acc_y * acc_y) + (acc_z * acc_z);
        if (comp_sum < 240000000 && comp_sum > 30000000) {
            last_acc_x = acc_x;
            last_acc_y = acc_y;
            last_acc_z = acc_z;
            result = true;
        } else {
            last_acc_x = 65535L;
            last_acc_y = 65535L;
            last_acc_z = 65535L;
            result = false;
        }
        if (result && last_acc_x != 65535 && last_acc_y != 65535 && last_acc_z != 65535) {
            if (Math.abs(acc_x - last_acc_x) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || Math.abs(acc_y - last_acc_y) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || Math.abs(acc_z - last_acc_z) > VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS || acc_y < -8000) {
                result = false;
            } else if (Math.abs(acc_x) > 9500 && Math.abs(acc_y) + Math.abs(acc_z) > 2900) {
                result = false;
            }
        }
        if (!result && Math.abs(acc_x) < 3000 && Math.abs(acc_y) < 3000 && acc_z > -3000) {
            last_acc_x = 65535L;
            last_acc_y = 65535L;
            last_acc_z = 65535L;
            result = true;
        }
        VLog.d(TAG, "IsDevInFlatState--" + acc_x + "," + acc_y + "," + acc_z + "," + comp_sum + "," + last_acc_x + "," + last_acc_y + "," + last_acc_z + "," + result);
        return result;
    }

    public static boolean IsDevInStaticState() throws IOException {
        long acc_z;
        boolean result = false;
        String data = null;
        try {
            SystemProperties.get(PLATFORM_TAG);
            SystemProperties.get("ro.product.model.bbk", (String) null);
            if (!AllConfig.mIsArchADSP) {
                data = readFile("/sys/bus/platform/drivers/gsensor/data");
            } else {
                data = readFile("/sys/class/input/input2/data");
            }
        } catch (Exception e) {
            VLog.d(TAG, "readFile:" + e.getMessage());
        }
        if (data != null) {
            long acc_x = 0;
            long acc_y = 0;
            String[] out = data.split(" ");
            SystemProperties.get(PLATFORM_TAG);
            SystemProperties.get("ro.product.model.bbk", (String) null);
            if (!AllConfig.mIsArchADSP) {
                if (out != null) {
                    try {
                        acc_x = Integer.parseInt(out[0].trim());
                        acc_y = Integer.parseInt(out[1].trim());
                        acc_z = Integer.parseInt(out[2].trim());
                    } catch (Exception e2) {
                        VLog.d(TAG, "acc_x" + acc_x + "acc_y" + acc_y + "acc_z0");
                        VLog.d(TAG, "data error");
                        return false;
                    }
                } else {
                    VLog.d(TAG, "out null");
                    return false;
                }
            } else if (out != null) {
                try {
                    acc_x = Integer.parseInt(out[0].trim()) / 100;
                    acc_y = Integer.parseInt(out[1].trim()) / 100;
                    acc_z = Integer.parseInt(out[2].trim()) / 100;
                } catch (Exception e3) {
                    VLog.d(TAG, "acc_x" + acc_x + "acc_y" + acc_y + "acc_z0");
                    VLog.d(TAG, "data error");
                    return false;
                }
            } else {
                VLog.d(TAG, "out null");
                return false;
            }
            long comp_sum = (acc_x * acc_x) + (acc_y * acc_y) + (acc_z * acc_z);
            if (comp_sum < 121000000 && comp_sum > 72250000) {
                result = true;
            } else {
                result = false;
            }
            VLog.d(TAG, "IsDevInStaticState--" + acc_x + "," + acc_y + "," + acc_z + "," + comp_sum + "," + result);
        } else {
            VLog.d(TAG, "IsDevInStaticState Data Error!!");
        }
        return result;
    }
}
