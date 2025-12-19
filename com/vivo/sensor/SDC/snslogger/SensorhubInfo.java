package com.vivo.sensor.SDC.snslogger;

import android.content.Context;
import android.hardware.SensorEvent;
import android.os.SystemClock;
import com.vivo.common.VivoCloudData;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SensorhubInfo {
    private static final String EVENT_ID = "000001";
    private static final int MODULE_ID = 20000;
    private static final String TAG = "SensorhubInfo";
    private static SensorhubInfo sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private VivoCloudData mVivoCloudData;

    public static SensorhubInfo getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SensorhubInfo.class) {
                if (sInstance == null) {
                    sInstance = new SensorhubInfo(context);
                }
            }
        }
        return sInstance;
    }

    private SensorhubInfo(Context context) {
        this.mVCD = null;
        this.mVivoCloudData = null;
        this.mContext = context;
        this.mVivoCloudData = VivoCloudData.getInstance(context);
        this.mVCD = SDCManager.getInstance(this.mContext);
    }

    public void handleSensorhubInfo(SensorEvent event) {
        try {
            HashMap<String, String> map = new HashMap<>();
            String str = "";
            for (int i = 0; i < 16; i++) {
                if (i == 0) {
                    str = str + event.values[i];
                } else {
                    str = str + "|" + event.values[i];
                }
            }
            long time = ((System.currentTimeMillis() - SystemClock.elapsedRealtime()) * 1000000) + event.timestamp;
            String str2 = str + "|" + time;
            map.put("info", str2);
            map.put("timestamp", "" + event.timestamp);
            this.mVCD.singleEvent(SDCManager.EventSensorhubInfo, System.currentTimeMillis(), 0L, map);
            sendDataForSDA(str2, event.timestamp, (int) event.values[0]);
        } catch (Exception e) {
            SElog.i(TAG, "handleSensorhubInfo failed = " + e);
        }
    }

    private void sendDataForSDA(String str, long timestamp, int type) throws JSONException {
        if (type != 201011) {
            return;
        }
        try {
            JSONObject dt = new JSONObject();
            dt.put("info", str);
            dt.put("time", System.currentTimeMillis());
            dt.put("timestamp", "" + timestamp);
            ArrayList<String> data = new ArrayList<>();
            data.add(VivoCloudData.initOneData(EVENT_ID, dt));
            if (this.mVivoCloudData != null) {
                this.mVivoCloudData.sendDataForSDA(MODULE_ID, data);
            }
        } catch (Exception e) {
            SElog.i(TAG, "sendDataForSDA failed = " + e);
        }
    }
}
