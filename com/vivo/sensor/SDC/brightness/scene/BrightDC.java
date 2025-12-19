package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class BrightDC {
    private static final int LIMITSIZE = 18432;
    private static final int MSG_INIT_RECORD = 1;
    private static final int MSG_PUT_VCODE = 2;
    private static final String TAG = "BrightDC";
    private static BrightDC sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private HashMap<String, String> mRecordMap = new HashMap<>();
    private BrightDCHandler mHandler = new BrightDCHandler(SDCImpl.getThread().getLooper());

    public static BrightDC getInstance(Context context) {
        if (sInstance == null) {
            synchronized (BrightDC.class) {
                if (sInstance == null) {
                    sInstance = new BrightDC(context);
                }
            }
        }
        return sInstance;
    }

    private BrightDC(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mContext = context;
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyRecordVcode() {
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    private class BrightDCHandler extends Handler {
        public BrightDCHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    BrightDC.this.initRecordMap();
                    break;
                case 2:
                    BrightDC.this.putRecordVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initRecordMap() {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "scene_brightness_change_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mRecordMap.putAll(CommonInfo.jsonStringToMap(jsonStr));
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecordMap exception: " + e);
        }
    }

    public void updateSceneBrightnessRecord(SceneRecordInfo record) {
        this.mRecordMap.put(String.valueOf(this.mRecordMap.size()), record.toString());
        updateRecordToDatabase();
    }

    public void updateSceneBrightnessRecord(ArrayList<SceneRecordInfo> info) {
        for (int index = 0; index < info.size(); index++) {
            this.mRecordMap.put(String.valueOf(this.mRecordMap.size()), info.get(index).toString());
        }
        updateRecordToDatabase();
    }

    private void updateRecordToDatabase() {
        try {
            JSONObject obj = new JSONObject(this.mRecordMap);
            String jsonStr = obj.toString();
            if (jsonStr != null && !"".equals(jsonStr)) {
                Settings.System.putString(this.mContext.getContentResolver(), "scene_brightness_change_sdc", jsonStr);
                if (jsonStr.length() > LIMITSIZE) {
                    putRecordVcode();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateRecordToDatabase exception: " + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putRecordVcode() {
        if (this.mRecordMap.size() == 0) {
            return;
        }
        try {
            String result = "[";
            int index = 1;
            for (Map.Entry<String, String> entry : this.mRecordMap.entrySet()) {
                int index2 = index + 1;
                if (index == 1) {
                    result = result + "{" + entry.getValue() + "}";
                } else {
                    result = result + ",{" + entry.getValue() + "}";
                }
                index = index2;
            }
            String result2 = result + "]";
            this.mRecordMap.clear();
            Settings.System.putString(this.mContext.getContentResolver(), "scene_brightness_change_sdc", "");
            if (result2.length() > 2) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result2);
                this.mVCD.singleEvent(SDCManager.EventSceneBrightnessChange, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putRecordVcode error " + e);
        }
    }
}
