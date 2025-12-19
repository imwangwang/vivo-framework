package com.vivo.sensor.NetworkConfig;

import android.content.Context;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.FileCheck;
import com.vivo.sensor.sensoroperate.SensorTestResult;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.File;
import java.util.Iterator;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class NvUpdate {
    private static final String NV_PATH = "data/bbkcore/SensorNv.json";
    private static final String TAG = "Network_NvUpdate";
    private static Context mContext;
    private static NvUpdate mInstance = null;
    private static JSONObject mJsonObj = null;
    private static VivoSensorTest mVivoSensorTest = null;

    public static NvUpdate getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new NvUpdate(context);
        }
        return mInstance;
    }

    private NvUpdate(Context context) {
        mContext = context;
        mVivoSensorTest = VivoSensorTest.getInstance();
    }

    public static void startUpdateNv() {
        try {
            if (FileCheck.isFileValid(NV_PATH)) {
                File mJsonFile = new File(NV_PATH);
                if (!mJsonFile.exists()) {
                    SElog.e(TAG, "nv file not exists!");
                    return;
                }
                mJsonObj = ParseJsonUtil.parseJsonObj(NV_PATH);
                Iterator it = mJsonObj.keys();
                while (it.hasNext()) {
                    String key = String.valueOf(it.next());
                    SElog.d(TAG, "key: " + key + " value: " + mJsonObj.get(key));
                    String[] value = ((String) mJsonObj.get(key)).split("_");
                    int[] param = new int[value.length];
                    int i = 0;
                    for (String s : value) {
                        param[i] = Integer.parseInt(s);
                        i++;
                    }
                    sendCali(key, param);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "beginUpdateNv error! Exception e " + e);
        }
    }

    public static void sendCali(String index, int[] param) throws NumberFormatException {
        SensorTestResult mRes = new SensorTestResult();
        if (index.startsWith("0x")) {
            int i = Integer.parseInt(index.substring(2), 16);
            SElog.d(TAG, " index=" + i + "  toHexString=0x" + Integer.toHexString(i));
            mVivoSensorTest.vivoSensorTest(i, mRes, param, param.length);
            return;
        }
        SElog.e(TAG, "param error!");
    }
}
