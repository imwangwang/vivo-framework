package com.vivo.sensor.SDC.stability;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.DriverNodeOperate;
import com.vivo.sensor.common.SElog;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class SensorWakeTime {
    private static final int EXCEPTIONTIME = 100000;
    private static final int MSG_GET_WAKETIME = 2;
    private static final int MSG_INIT_TIME = 3;
    private static final int MSG_PATH_EXIT = 1;
    private static final int ONEHOUR = 3600000;
    private static final String TAG = "SensorWakeTime";
    private Context mContext;
    private SensorWakeHandler mHandler;
    private SDCManager mVCD;
    private static String wakeLockPath = "/d/wakeup_sources";
    private static String wakePkg = "unknown";
    private static int total_time = 0;
    private static int max_time = 0;
    private static int last_change_time = 0;
    private static int last_total_time = -1;
    private static long lastRecordTime = -1;
    private static int ExceptionCount = 0;
    private static boolean isWakePathExit = false;
    private static SensorWakeTime sInstance = null;
    private boolean mNeedRecord = false;
    private DriverNodeOperate mNodeOps = new DriverNodeOperate();
    private Calendar mCal = Calendar.getInstance();

    public static SensorWakeTime getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SensorWakeTime.class) {
                if (sInstance == null) {
                    sInstance = new SensorWakeTime(context);
                }
            }
        }
        return sInstance;
    }

    private SensorWakeTime(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        startHandler();
        isPathExit();
    }

    private void startHandler() {
        this.mHandler = new SensorWakeHandler(SDCImpl.getThread().getLooper());
    }

    private void isPathExit() {
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessage(1);
    }

    public void getWakeTime() {
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    public void fixedGetWakeTime() {
        this.mNeedRecord = true;
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessage(2);
    }

    public void initWakeTime() {
        this.mHandler.removeMessages(3);
        this.mHandler.sendEmptyMessage(3);
    }

    private class SensorWakeHandler extends Handler {
        public SensorWakeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws IOException {
            switch (msg.what) {
                case 1:
                    DriverNodeOperate unused = SensorWakeTime.this.mNodeOps;
                    SensorWakeTime.isWakePathExit = DriverNodeOperate.isPathExist(SensorWakeTime.wakeLockPath);
                    SElog.i(SensorWakeTime.TAG, "isWakePathExit = " + SensorWakeTime.isWakePathExit);
                    break;
                case 2:
                    long currentTime = SystemClock.elapsedRealtime();
                    if (SensorWakeTime.isWakePathExit) {
                        if (currentTime - SensorWakeTime.lastRecordTime > 3600000 || SensorWakeTime.this.mNeedRecord) {
                            SensorWakeTime.this.updateOldTime(currentTime);
                            SensorWakeTime.this.getInfoLine(SensorWakeTime.wakeLockPath);
                            break;
                        }
                    }
                    break;
                case 3:
                    if (SensorWakeTime.isWakePathExit) {
                        SensorWakeTime.this.initTimeArgs();
                        SensorWakeTime.this.getInfoLine(SensorWakeTime.wakeLockPath);
                        break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initTimeArgs() {
        last_total_time = total_time;
        lastRecordTime = SystemClock.elapsedRealtime();
        this.mNeedRecord = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateOldTime(long curtime) {
        float hour = (curtime - lastRecordTime) / 3600000.0f;
        int exceptTime = (int) ((total_time - last_total_time) / hour);
        lastRecordTime = curtime;
        last_total_time = total_time;
        if (exceptTime >= 100000) {
            ExceptionCount++;
            this.mNeedRecord = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getInfoLine(String path) throws IOException {
        BufferedReader br = null;
        String line = null;
        try {
            try {
                br = new BufferedReader(new FileReader(wakeLockPath));
                while (true) {
                    String line2 = br.readLine();
                    line = line2;
                    if (line2 == null) {
                        break;
                    }
                    getWakeArgs(line);
                }
                br.close();
            } catch (Exception e) {
                SElog.e(TAG, "Exception: " + e);
                if (br != null) {
                    br.close();
                }
            }
            return line;
        } catch (Throwable th) {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e2) {
                }
            }
            throw th;
        }
    }

    private void getWakeArgs(String str) {
        Pattern p = Pattern.compile("ensor");
        Matcher m = p.matcher(str);
        if (m.find()) {
            String[] temp = str.split("\\s+");
            setWakeTime(temp);
        }
    }

    private void setWakeTime(String[] str) {
        wakePkg = str[0];
        total_time = Integer.valueOf(str[6]).intValue();
        max_time = Integer.valueOf(str[7]).intValue();
        last_change_time = Integer.valueOf(str[8]).intValue();
        SElog.i(TAG, "total_time = " + total_time + "; max_time = " + max_time);
        if (this.mNeedRecord) {
            singleWakeEvent();
            this.mNeedRecord = false;
        }
    }

    private void singleWakeEvent() {
        HashMap<String, String> params = new HashMap<>();
        params.put("time", "" + total_time);
        params.put("pkg", wakePkg);
        params.put("max", "" + max_time);
        params.put("slot", "" + ExceptionCount);
        this.mVCD.singleEvent(SDCManager.EventWakeLockTime, System.currentTimeMillis(), 0L, params);
    }
}
