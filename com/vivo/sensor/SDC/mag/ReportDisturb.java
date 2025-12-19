package com.vivo.sensor.SDC.mag;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.ListenBlueTooth;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ReportDisturb {
    private static final String ALLDISTURB = "all_disturb_list";
    private static final int LIMITSIZE = 16384;
    private static final int MSG_INIT_MAG_DISTURB_VALUE = 1;
    private static final int MSG_PUT_MAG_DISTURB_VCODE = 2;
    private static final String PRIMEDISTURB = "prime_disturb_list";
    private static String TAG = "ReportDisturb";
    private static ReportDisturb sInstance = null;
    private Context mContext;
    private SDCManager mVCD;
    private ConcurrentHashMap<String, String> mPrimeDisturbList = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, ArrayList<String>> mAllDisturbList = new ConcurrentHashMap<>();
    private ReportDisturbHandler mHandler = new ReportDisturbHandler(SDCImpl.getThread().getLooper());

    public static ReportDisturb getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ReportDisturb.class) {
                if (sInstance == null) {
                    sInstance = new ReportDisturb(context);
                }
            }
        }
        return sInstance;
    }

    private ReportDisturb(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(context);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyRecordVcode() {
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifyExitMap(String key, boolean timeout) {
        handleExitPrimeDisturb(key);
        handleExitAllDisturb(key, timeout);
    }

    private void handleExitPrimeDisturb(String key) {
        try {
            for (Map.Entry<String, String> entry : this.mPrimeDisturbList.entrySet()) {
                if (entry.getKey().contains(key)) {
                    String[] keys = entry.getKey().split("_");
                    if (keys[3].equals("0")) {
                        entry.getValue();
                        this.mPrimeDisturbList.remove(CommonInfo.stringArrayToStr(keys));
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleExitPrimeDisturb error" + e);
        }
    }

    private void handleExitAllDisturb(String key, boolean timeout) {
        try {
            Iterator<Map.Entry<String, ArrayList<String>>> iter = this.mAllDisturbList.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, ArrayList<String>> entry = iter.next();
                if (entry.getKey().contains(key)) {
                    String[] keys = entry.getKey().split("_");
                    if (keys[3].equals("0")) {
                        if (timeout) {
                            iter.remove();
                        } else {
                            ArrayList<String> value = entry.getValue();
                            this.mAllDisturbList.remove(CommonInfo.stringArrayToStr(keys));
                            if (value.size() > 0) {
                                keys[3] = String.valueOf(System.currentTimeMillis() / 1000);
                                this.mAllDisturbList.put(CommonInfo.stringArrayToStr(keys), value);
                                JSONObject obj = new JSONObject(this.mAllDisturbList);
                                String jsonStr = obj.toString();
                                Settings.System.putString(this.mContext.getContentResolver(), ALLDISTURB, jsonStr);
                                if (jsonStr.length() > 16384) {
                                    putAllDisturbVcode();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleExitAllDisturb error" + e);
        }
    }

    public void addPrimeDisturb(String key, String value) {
        this.mPrimeDisturbList.put(key, value);
    }

    public void updateNavigationStatus(int navigation) {
        try {
            for (Map.Entry<String, String> entry : this.mPrimeDisturbList.entrySet()) {
                String[] keys = entry.getKey().split("_");
                String[] values = entry.getValue().split("_");
                if (keys[3].equals("0")) {
                    if (values[2].equals("2") && navigation != 2) {
                        values[2] = "0";
                    }
                    this.mPrimeDisturbList.put(CommonInfo.stringArrayToStr(keys), CommonInfo.stringArrayToStr(values));
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateNavigationStatus exception " + e);
        }
    }

    public void recordPrimeDisturbList(String key) {
        try {
            String value = this.mPrimeDisturbList.get(key);
            if (value != null) {
                String[] keys = key.split("_");
                String[] values = value.split("_");
                this.mPrimeDisturbList.remove(CommonInfo.stringArrayToStr(keys));
                keys[3] = "1";
                this.mPrimeDisturbList.put(CommonInfo.stringArrayToStr(keys), CommonInfo.stringArrayToStr(values));
                JSONObject obj = new JSONObject(this.mPrimeDisturbList);
                String jsonStr = obj.toString();
                Settings.System.putString(this.mContext.getContentResolver(), PRIMEDISTURB, jsonStr);
                if (jsonStr.length() - (this.mPrimeDisturbList.size() * 15) > 16384) {
                    putPrimeDisturbVcode();
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "recordPrimeDisturbList exception " + e);
        }
    }

    public void addAllDisturb(String key, ArrayList<String> value) {
        try {
            if (value.size() == 0) {
                String[] keys = key.split("_");
                String primeKey = keys[0] + "_" + keys[1] + "_" + keys[2] + "_1_0";
                String result = this.mPrimeDisturbList.get(primeKey);
                if (result != null) {
                    value.add(result);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "addAllDisturb exception " + e);
        }
        this.mAllDisturbList.put(key, value);
    }

    public void updateMaxMagIntensity(int lastMaxIntensity) {
        try {
            Iterator<Map.Entry<String, ArrayList<String>>> iter = this.mAllDisturbList.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, ArrayList<String>> entry = iter.next();
                String[] keys = entry.getKey().split("_");
                if (keys[3].equals("0")) {
                    int maxIntensity = Integer.parseInt(keys[4]);
                    if (maxIntensity < lastMaxIntensity) {
                        keys[4] = String.valueOf(lastMaxIntensity);
                        ArrayList<String> value = entry.getValue();
                        iter.remove();
                        this.mAllDisturbList.put(CommonInfo.stringArrayToStr(keys), value);
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateMaxMagIntensity exception " + e);
        }
    }

    public void addAllDisturbValue(String info) {
        try {
            for (Map.Entry<String, ArrayList<String>> entry : this.mAllDisturbList.entrySet()) {
                String[] keys = entry.getKey().split("_");
                ArrayList<String> value = entry.getValue();
                if (keys[3].equals("0")) {
                    value.add(info);
                    this.mAllDisturbList.put(entry.getKey(), value);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "addAllDisturbValue exception " + e);
        }
    }

    private class ReportDisturbHandler extends Handler {
        public ReportDisturbHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    ReportDisturb.this.initMagDisturb();
                    break;
                case 2:
                    ReportDisturb.this.putMagDisturbVcode();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initMagDisturb() {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), PRIMEDISTURB);
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mPrimeDisturbList.putAll(DisturbInfo.jsonStringToMap(jsonStr));
            }
            String jsonStr2 = Settings.System.getString(this.mContext.getContentResolver(), ALLDISTURB);
            if (jsonStr2 != null && !"".equals(jsonStr2)) {
                this.mAllDisturbList.putAll(DisturbInfo.jsonStringToMapList(jsonStr2));
            }
            ListenBlueTooth.getInstance(this.mContext).registerBroadCast();
        } catch (Exception e) {
            SElog.e(TAG, "initMagDisturbValue error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void putMagDisturbVcode() {
        putPrimeDisturbVcode();
        putAllDisturbVcode();
    }

    private void putPrimeDisturbVcode() {
        if (this.mPrimeDisturbList.size() == 0) {
            return;
        }
        try {
            ConcurrentHashMap<String, String> runningList = new ConcurrentHashMap<>();
            String result = "[";
            int index = 1;
            for (Map.Entry<String, String> entry : this.mPrimeDisturbList.entrySet()) {
                String[] keys = entry.getKey().split("_");
                if (keys[3].equals("0")) {
                    runningList.put(entry.getKey(), entry.getValue());
                } else {
                    int index2 = index + 1;
                    if (index == 1) {
                        result = result + "{" + keys[0] + "_" + keys[1] + "_" + entry.getValue() + "}";
                        index = index2;
                    } else {
                        result = result + ",{" + keys[0] + "_" + keys[1] + "_" + entry.getValue() + "}";
                        index = index2;
                    }
                }
            }
            String result2 = result + "]";
            this.mPrimeDisturbList.clear();
            if (runningList.size() > 0) {
                this.mPrimeDisturbList.putAll(runningList);
            }
            Settings.System.putString(this.mContext.getContentResolver(), PRIMEDISTURB, "");
            if (result2.length() > 2) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result2);
                this.mVCD.singleEvent(SDCManager.EventPrimeDisturb, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putPrimeDisturbVcode error" + e);
        }
    }

    private void putAllDisturbVcode() {
        if (this.mAllDisturbList.size() == 0) {
            return;
        }
        try {
            ConcurrentHashMap<String, ArrayList<String>> runningList = new ConcurrentHashMap<>();
            String result = "[";
            int index = 1;
            for (Map.Entry<String, ArrayList<String>> entry : this.mAllDisturbList.entrySet()) {
                String[] keys = entry.getKey().split("_");
                if (keys[3].equals("0")) {
                    runningList.put(entry.getKey(), entry.getValue());
                } else {
                    String value = CommonInfo.arrayListToString(entry.getValue());
                    if (value.length() > 2) {
                        int index2 = index + 1;
                        if (index == 1) {
                            result = result + "{" + entry.getKey() + value + "}";
                            index = index2;
                        } else {
                            result = result + ",{" + entry.getKey() + value + "}";
                            index = index2;
                        }
                    }
                }
            }
            String result2 = result + "]";
            this.mAllDisturbList.clear();
            if (runningList.size() > 0) {
                this.mAllDisturbList.putAll(runningList);
            }
            Settings.System.putString(this.mContext.getContentResolver(), ALLDISTURB, "");
            if (result2.length() > 2) {
                HashMap<String, String> params = new HashMap<>();
                params.put("info", result2);
                this.mVCD.singleEvent(SDCManager.EventAllDisturb, System.currentTimeMillis(), 0L, params);
            }
        } catch (Exception e) {
            SElog.e(TAG, "putAllDisturbVcode error" + e);
        }
    }
}
