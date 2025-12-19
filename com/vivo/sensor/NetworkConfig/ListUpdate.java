package com.vivo.sensor.NetworkConfig;

import android.content.Context;
import android.hardware.SensorManager;
import com.vivo.sensor.brightness.info.AutoList;
import com.vivo.sensor.common.ParseJsonUtil;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.config.FileCheck;
import com.vivo.sensor.sensoroperate.VivoSensorTest;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ListUpdate {
    private static final int EXECUTE_ADD = 1;
    private static final int EXECUTE_DELETE = 0;
    private static final int FRAMEWORK_LIST_INDEX = 1;
    private static final String FRAMEWORK_LIST_PATH = "data/bbkcore/SensorUpdateFrameworkList.json";
    private static final int NATIVE_LIST_INDEX = 0;
    private static final String NATIVE_LIST_PATH = "data/bbkcore/SensorUpdateNativeList.json";
    private static final String TAG = "Network_ListUpdate";
    private static Context mContext;
    private static ListUpdate mInstance = null;
    private static JSONObject mJsonObj = null;
    private static VivoSensorTest mVivoSensorTest = null;
    private static SensorManager mSensorManager = null;
    private static AutoList mAutoList = null;

    private static native int nativeUpdateList(long j, int i, int i2, float[] fArr, int[] iArr);

    public static ListUpdate getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ListUpdate(context);
        }
        return mInstance;
    }

    private ListUpdate(Context context) {
        mContext = context;
        mVivoSensorTest = VivoSensorTest.getInstance();
        if (mSensorManager == null) {
            mSensorManager = (SensorManager) context.getSystemService("sensor");
        }
        mAutoList = AutoList.getInstance();
    }

    public static void startUpdateList() throws JSONException, IOException {
        updateList(0, 1);
        updateList(0, 0);
        updateList(1, 1);
        updateList(1, 0);
        FileUpdate.getInstance(mContext);
        FileUpdate.copySensorFile("SensorUpdateNativeList.json");
        FileUpdate.getInstance(mContext);
        FileUpdate.copySensorFile("SensorUpdateFrameworkList.json");
    }

    public static void updateList(int listIndex, int execute) throws JSONException {
        String path = listIndex == 0 ? NATIVE_LIST_PATH : null;
        if (listIndex == 1) {
            path = FRAMEWORK_LIST_PATH;
        }
        String jsonObjName = execute == 1 ? "add" : null;
        if (execute == 0) {
            jsonObjName = "delete";
        }
        try {
            if (FileCheck.isFileValid(path)) {
                File jsonFile = new File(path);
                if (jsonFile.exists() && path != null && jsonObjName != null) {
                    mJsonObj = ParseJsonUtil.parseJsonObj(path);
                    JSONObject obj = mJsonObj.getJSONObject(jsonObjName);
                    Iterator it = obj.keys();
                    while (it.hasNext()) {
                        String listName = String.valueOf(it.next());
                        JSONArray array = obj.getJSONArray(listName);
                        for (int i = 0; i < array.length(); i++) {
                            String itemName = array.getString(i);
                            SElog.d(TAG, "" + listName + " " + jsonObjName + " " + itemName);
                            if (listIndex == 0) {
                                mSensorManager.updateList(listName, itemName, execute);
                            }
                            if (listIndex == 1) {
                                mAutoList.updateList(listName, itemName, execute);
                            }
                        }
                    }
                    return;
                }
                SElog.e(TAG, "list file not exists! index = " + listIndex);
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateList error! Exception e " + e);
        }
    }
}
