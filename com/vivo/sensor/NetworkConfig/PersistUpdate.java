package com.vivo.sensor.NetworkConfig;

import android.content.Context;
import android.os.SystemProperties;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.FileCheck;
import java.io.File;
import java.util.Iterator;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class PersistUpdate {
    private static final String PERSIST_PATH = "data/bbkcore/SensorPersist.json";
    private static final String TAG = "Network_PersistUpdate";
    private static Context mContext;
    private static PersistUpdate mInstance = null;
    private static JSONObject mJsonObj = null;

    public static PersistUpdate getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new PersistUpdate(context);
        }
        return mInstance;
    }

    private PersistUpdate(Context context) {
        mContext = context;
    }

    public static void startUpdatePersist() {
        try {
            if (FileCheck.isFileValid(PERSIST_PATH)) {
                File mJsonFile = new File(PERSIST_PATH);
                if (!mJsonFile.exists()) {
                    SElog.e(TAG, "persist file not exists!");
                    return;
                }
                mJsonObj = ParseJsonUtil.parseJsonObj(PERSIST_PATH);
                Iterator it = mJsonObj.keys();
                while (it.hasNext()) {
                    String key = String.valueOf(it.next());
                    SElog.d(TAG, "key: " + key + " value: " + mJsonObj.get(key));
                    SystemProperties.set(key, mJsonObj.get(key) + "");
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "beginUpdatePersist error! Exception e " + e);
        }
    }
}
