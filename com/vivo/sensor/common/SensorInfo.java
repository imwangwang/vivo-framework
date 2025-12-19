package com.vivo.sensor.common;

import com.vivo.aod.Constants;
import com.vivo.sensor.config.RootConfig;
import com.vivo.sensor.config.UnFoldRootConfig;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SensorInfo {
    private static final String TAG = "SensorInfo";
    private static SensorInfo sensorInfo = null;
    private String mUnFoldVersion;
    private String mVersion;
    private int mDeviceState = -1;
    private boolean isFoldableProject = false;

    public static SensorInfo getInstance() {
        if (sensorInfo == null) {
            synchronized (SensorInfo.class) {
                if (sensorInfo == null) {
                    sensorInfo = new SensorInfo();
                }
            }
        }
        return sensorInfo;
    }

    private SensorInfo() {
        this.mVersion = null;
        this.mUnFoldVersion = null;
        this.mVersion = initVersion();
        this.mUnFoldVersion = initUnFoldVersion();
        SElog.d(TAG, "mVersion : " + this.mVersion + " ; mUnFoldVersion : " + this.mUnFoldVersion + "; isFoldableProject : " + this.isFoldableProject);
    }

    private String initVersion() throws JSONException {
        try {
            String path = RootConfig.getLcmMapAlgoPath();
            String jsonData = JsonObjectOperate.readJson(path);
            JSONObject jsonObj = new JSONObject(jsonData);
            String version = jsonObj.getString(Constants.Key.VERSION);
            return version;
        } catch (Exception e) {
            SElog.d(TAG, "getVersion error: " + e);
            return "null";
        }
    }

    private String initUnFoldVersion() throws JSONException {
        try {
            String path = UnFoldRootConfig.getLcmMapAlgoPathUnFold();
            if (!path.contains("UnFold")) {
                return "null";
            }
            this.isFoldableProject = true;
            String jsonData = JsonObjectOperate.readJson(path);
            JSONObject jsonObj = new JSONObject(jsonData);
            String version = jsonObj.getString(Constants.Key.VERSION);
            return version;
        } catch (Exception e) {
            SElog.d(TAG, "getUnFoldVersion error: " + e);
            return "null";
        }
    }

    public void setDeviceState(int state) {
        this.mDeviceState = state;
    }

    public int getDeviceState() {
        return this.mDeviceState;
    }

    public String getVersion() {
        return this.mVersion;
    }

    public String getUnFoldVersion() {
        return this.mUnFoldVersion;
    }

    public boolean isFoldableProject() {
        return this.isFoldableProject;
    }
}
