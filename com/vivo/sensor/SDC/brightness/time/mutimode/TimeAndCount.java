package com.vivo.sensor.SDC.brightness.time.mutimode;

import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.common.provider.Calendar;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class TimeAndCount {
    private static final String TAG = "TimeAndCount";
    private Context mContext;
    private boolean mDragd = false;
    private int mLastGameMode = 0;
    private int mLastLockBrightness = 0;
    private int[] mModeType = {1, 0, 0, 0, 1};
    private SDCManager mVCD;
    private static long mScreenOnTime = -1;
    private static long[] mChangeTime = {-1, -1, -1, -1, -1, -1, -1, -1};
    private static long[] mUsedTime = {0, 0, 0, 0, 0, 0, 0, 0};
    private static long[] mCount = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    private static TimeAndCount sInstance = null;

    public static TimeAndCount getInstance(Context context) {
        if (sInstance == null) {
            synchronized (TimeAndCount.class) {
                if (sInstance == null) {
                    sInstance = new TimeAndCount(context);
                }
            }
        }
        return sInstance;
    }

    private TimeAndCount(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mContext = context;
    }

    public void notifyScreenState(boolean screenOn) {
        if (screenOn) {
            long[] jArr = mCount;
            jArr[4] = jArr[4] + 1;
            long currentTime = SystemClock.elapsedRealtime();
            mScreenOnTime = currentTime;
            for (int type = 0; type < mChangeTime.length; type++) {
                mChangeTime[type] = currentTime;
            }
            return;
        }
        mScreenOnTime = -1L;
        updateAllModeTime(true);
    }

    public void notifyOptimized() {
        long[] jArr = mCount;
        jArr[8] = jArr[8] + 1;
        updateUsedTimeAndCount();
    }

    public void notifyCameraLightOpen() {
        long[] jArr = mCount;
        jArr[10] = jArr[10] + 1;
        updateUsedTimeAndCount();
    }

    public void notifyOffOverThirtyMinutes() {
        long[] jArr = mCount;
        jArr[7] = jArr[7] + 1;
        if (this.mDragd) {
            this.mDragd = false;
            long[] jArr2 = mCount;
            jArr2[9] = jArr2[9] + 1;
        }
        updateUsedTimeAndCount();
    }

    public void setDragFlag(boolean flag) {
        this.mDragd = flag;
    }

    public void handleDragAndOpenCount(int pMod, int mod) {
        if (pMod == 0 && mod == 1) {
            long[] jArr = mCount;
            jArr[0] = jArr[0] + 1;
        } else if (pMod == 1 && mod == 0) {
            long[] jArr2 = mCount;
            jArr2[1] = jArr2[1] + 1;
        } else if (pMod == 1 && mod == 1) {
            long[] jArr3 = mCount;
            jArr3[2] = jArr3[2] + 1;
        } else if (pMod == 0 && mod == 0) {
            long[] jArr4 = mCount;
            jArr4[3] = jArr4[3] + 1;
        }
        updateUsedTimeAndCount();
    }

    public void notifyGameStatusChanged(int gameMode, int lockBrightness) {
        if (this.mLastGameMode != gameMode) {
            if (this.mLastGameMode == 1) {
                long[] jArr = mCount;
                jArr[5] = jArr[5] + 1;
                if (mScreenOnTime != -1) {
                    long[] jArr2 = mUsedTime;
                    jArr2[6] = jArr2[6] + ((SystemClock.elapsedRealtime() - mChangeTime[6]) / 1000);
                }
                updateUsedTimeAndCount();
            }
            mChangeTime[6] = SystemClock.elapsedRealtime();
            this.mLastGameMode = gameMode;
        }
        if (this.mLastLockBrightness != lockBrightness) {
            if (this.mLastLockBrightness == 1) {
                long[] jArr3 = mCount;
                jArr3[6] = jArr3[6] + 1;
                if (mScreenOnTime != -1) {
                    long[] jArr4 = mUsedTime;
                    jArr4[7] = jArr4[7] + ((SystemClock.elapsedRealtime() - mChangeTime[7]) / 1000);
                }
                updateUsedTimeAndCount();
            }
            mChangeTime[7] = SystemClock.elapsedRealtime();
            this.mLastLockBrightness = lockBrightness;
        }
    }

    public void initialize(int acc) {
        initModeType(acc);
        initChangeTime();
        initUsedTime();
        initUsedCount();
    }

    private void initModeType(int accRotation) {
        this.mModeType[0] = BrightnessInfo.getLowPowerMode();
        this.mModeType[1] = BrightnessInfo.getCamMode();
        this.mModeType[2] = BrightnessInfo.getNightMode();
        this.mModeType[3] = BrightnessInfo.getProtectedEyeMode();
        this.mModeType[4] = accRotation;
    }

    private void initChangeTime() {
        long time = SystemClock.elapsedRealtime();
        for (int i = 0; i < mChangeTime.length; i++) {
            mChangeTime[i] = time;
        }
    }

    private void initUsedTime() {
        try {
            String usedTime = Settings.System.getString(this.mContext.getContentResolver(), "sdc_mode_used_time");
            if (usedTime == null) {
                usedTime = "0-0-0-0-0-0-0-0";
            }
            String[] recordStr = usedTime.split("-");
            int len = mUsedTime.length > recordStr.length ? recordStr.length : mUsedTime.length;
            for (int i = 0; i < len; i++) {
                mUsedTime[i] = Long.parseLong(recordStr[i]);
            }
            for (int k = recordStr.length; k < mUsedTime.length; k++) {
                mUsedTime[k] = 0;
            }
        } catch (Exception e) {
            for (int i2 = 0; i2 < mUsedTime.length; i2++) {
                mUsedTime[i2] = 0;
            }
            SElog.e(TAG, " init used time error " + e);
        }
    }

    private void initUsedCount() {
        try {
            String count = Settings.System.getString(this.mContext.getContentResolver(), "sdc_switch_count");
            if (count == null) {
                count = "0-0-0-0-0-0-0";
            }
            String[] recordStr = count.split("-");
            int len = mCount.length > recordStr.length ? recordStr.length : mCount.length;
            for (int i = 0; i < len; i++) {
                mCount[i] = Long.parseLong(recordStr[i]);
            }
            for (int k = recordStr.length; k < mCount.length; k++) {
                mCount[k] = 0;
            }
        } catch (Exception e) {
            for (int i2 = 0; i2 < mCount.length; i2++) {
                mCount[i2] = 0;
            }
            SElog.e(TAG, " init used count error " + e);
        }
    }

    public void handleModeByType(int type, int mode, boolean single, boolean off) {
        int type2;
        int type3 = type;
        if (type3 != -1) {
            if (!single) {
                type2 = type3;
            } else {
                if (type3 == 16) {
                    type3 -= 10;
                }
                type2 = type3 - 2;
            }
            try {
                long time = (SystemClock.elapsedRealtime() - mChangeTime[type2]) / 1000;
                boolean acc = false;
                boolean save = type2 == 0 && this.mModeType[type2] == 2;
                boolean cam = type2 == 1 && this.mModeType[type2] == 1;
                boolean night = type2 == 2 && this.mModeType[type2] == 1;
                boolean eye = type2 == 3 && this.mModeType[type2] == 1;
                if (type2 == 4 && this.mModeType[type2] == 0) {
                    acc = true;
                }
                if ((save || cam || night || eye || acc) && (off || mScreenOnTime != -1)) {
                    long[] jArr = mUsedTime;
                    jArr[type2] = jArr[type2] + time;
                }
                mChangeTime[type2] = SystemClock.elapsedRealtime();
                this.mModeType[type2] = mode;
                if (single) {
                    updateUsedTimeAndCount();
                }
                type3 = type2;
            } catch (Exception e) {
                SElog.e(TAG, "handle different mode exception: " + e);
            }
        }
    }

    public void putAutoModeVcode() {
        try {
            HashMap<String, String> params = new HashMap<>();
            int mode = Settings.System.getIntForUser(this.mContext.getContentResolver(), "screen_brightness_mode", 0, ActivityManager.getCurrentUser());
            params.put("Mod", mode + "");
            JSONObject obj = handleUsedTimeAndCount();
            if (obj != null) {
                params.put("timeInfo", obj.toString());
            }
            this.mVCD.singleEvent(SDCManager.EventBrightChange, System.currentTimeMillis(), 0L, params);
        } catch (Exception e) {
            SElog.e(TAG, "put auto mode exception:" + e);
        }
    }

    private JSONObject handleUsedTimeAndCount() throws JSONException {
        try {
            JSONObject json = new JSONObject();
            if (mScreenOnTime != -1) {
                long[] jArr = mUsedTime;
                jArr[5] = jArr[5] + ((SystemClock.elapsedRealtime() - mChangeTime[5]) / 1000);
                mChangeTime[5] = SystemClock.elapsedRealtime();
            }
            updateAllModeTime(false);
            json.put("save", String.valueOf(mUsedTime[0]));
            json.put("cam", String.valueOf(mUsedTime[1]));
            json.put("deep", String.valueOf(mUsedTime[2]));
            json.put("eye", String.valueOf(mUsedTime[3]));
            json.put("acc", String.valueOf(mUsedTime[4]));
            json.put("screen", String.valueOf(mUsedTime[5]));
            json.put("gametime", String.valueOf(mUsedTime[6]));
            json.put("locktime", String.valueOf(mUsedTime[7]));
            json.put("open", String.valueOf(mCount[0]));
            json.put("close", String.valueOf(mCount[1]));
            json.put(Calendar.CalendarCache.TIMEZONE_TYPE_AUTO, String.valueOf(mCount[2]));
            json.put("man", String.valueOf(mCount[3]));
            json.put("on", String.valueOf(mCount[4]));
            json.put("gamecount", String.valueOf(mCount[5]));
            json.put("lockcount", String.valueOf(mCount[6]));
            json.put("offover", String.valueOf(mCount[7]));
            json.put("optimized", String.valueOf(mCount[8]));
            json.put("dragover", String.valueOf(mCount[9]));
            json.put("cameralight", String.valueOf(mCount[10]));
            resetUsedTime();
            return json;
        } catch (Exception e) {
            SElog.e(TAG, "handleUsedTimeAndCount error" + e);
            return null;
        }
    }

    public void resetUsedTime() {
        for (int i = 0; i < mUsedTime.length; i++) {
            mUsedTime[i] = 0;
        }
        for (int i2 = 0; i2 < mCount.length; i2++) {
            mCount[i2] = 0;
        }
        updateUsedTimeAndCount();
    }

    public void updateAllModeTime(boolean off) {
        if (off || mScreenOnTime != -1) {
            long[] jArr = mUsedTime;
            jArr[5] = jArr[5] + ((SystemClock.elapsedRealtime() - mChangeTime[5]) / 1000);
            mChangeTime[5] = SystemClock.elapsedRealtime();
        }
        for (int type = 0; type < this.mModeType.length; type++) {
            handleModeByType(type, this.mModeType[type], false, off);
        }
        if (off || mScreenOnTime != -1) {
            if (this.mLastGameMode == 1) {
                long[] jArr2 = mUsedTime;
                jArr2[6] = jArr2[6] + ((SystemClock.elapsedRealtime() - mChangeTime[6]) / 1000);
            }
            if (this.mLastLockBrightness == 1) {
                long[] jArr3 = mUsedTime;
                jArr3[7] = jArr3[7] + ((SystemClock.elapsedRealtime() - mChangeTime[7]) / 1000);
            }
        }
        long[] jArr4 = mChangeTime;
        long[] jArr5 = mChangeTime;
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        jArr5[7] = jElapsedRealtime;
        jArr4[6] = jElapsedRealtime;
        updateUsedTimeAndCount();
    }

    public void updateUsedTimeAndCount() {
        try {
            String count = "" + mCount[0] + "-" + mCount[1] + "-" + mCount[2] + "-" + mCount[3] + "-" + mCount[4] + "-" + mCount[5] + "-" + mCount[6] + "-" + mCount[7] + "-" + mCount[8] + "-" + mCount[9] + "-" + mCount[10];
            String usedTime = "" + mUsedTime[0] + "-" + mUsedTime[1] + "-" + mUsedTime[2] + "-" + mUsedTime[3] + "-" + mUsedTime[4] + "-" + mUsedTime[5] + "-" + mUsedTime[6] + "-" + mUsedTime[7];
            Settings.System.putString(this.mContext.getContentResolver(), "sdc_mode_used_time", usedTime);
            Settings.System.putString(this.mContext.getContentResolver(), "sdc_switch_count", count);
        } catch (Exception e) {
            SElog.e(TAG, "updateUsedTimeAndCount failed " + e);
        }
    }

    public void updateShutdownTime() {
        try {
            long time = System.currentTimeMillis();
            Settings.System.putLongForUser(this.mContext.getContentResolver(), "sdc_shutdown_time", time, ActivityManager.getCurrentUser());
        } catch (Exception e) {
            SElog.e(TAG, "updateShutdownTime failed " + e);
        }
    }
}
