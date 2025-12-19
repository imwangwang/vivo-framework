package com.vivo.sensor.SDC.snslogger.gyro;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.brightness.info.AutoList;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
public class GameGyroSettings {
    private static final String GAME_GYRO_DELAY_PROMOTION = "vivo_game_gyro_dealy_promotion";
    private static final String GAME_GYRO_SHAKE_PROMOTION = "vivo_game_gyro_anti_shake_promotion";
    private static final int MESSAGE_AT_NINE_CLOCK = 4;
    private static final int MESSAGE_BOOT_COMPLETE = 5;
    private static final int MESSAGE_GAME_GYRO_DELAY_PROMOTION_SETTING_CHANGE = 1;
    private static final int MESSAGE_GAME_GYRO_SHAKE_PROMOTION_SETTING_CHANGE = 2;
    private static final int MESSAGE_GAME_SDK_GYRO_INFO_CHANGE = 3;
    private static final int MESSAGE_GOREGROUND_PACKAGE_CHANGE = 0;
    private static final String TAG = "SDC_GameGyroSettings";
    private static final int TRIGER_BOOT_COMPLETE = 4;
    private static final int TRIGER_REASON_CLOCK_NINE = 3;
    private static final int TRIGER_REASON_ENTER_GAME = 1;
    private static final int TRIGER_REASON_SETTINGS_CHANGE = 2;
    private static ContentResolver mResolver;
    private static GameGyroSettings sInstance = null;
    private AutoList mAutoList;
    private Context mContext;
    private GameGyroHandler mHandler;
    private SDCManager mVCD;
    private boolean mNeedRecordData = true;
    private HashMap<String, String> mRecordMap = new HashMap<>();
    private int mTrigerReason = -1;
    private HashMap<String, Integer> mGameGryoDealyPromotionStatusMap = new HashMap<>();
    private HashMap<String, Integer> mGameGryoAntiShakePromotionStatusMap = new HashMap<>();
    private int mGameSdkGyroStatus = -1;
    private String mCurrentpkg = "default";

    public static GameGyroSettings getInstance(Context context) {
        if (sInstance == null) {
            synchronized (GameGyroSettings.class) {
                if (sInstance == null) {
                    sInstance = new GameGyroSettings(context);
                }
            }
        }
        return sInstance;
    }

    private GameGyroSettings(Context context) {
        this.mAutoList = null;
        this.mContext = context;
        mResolver = this.mContext.getContentResolver();
        this.mVCD = SDCManager.getInstance(this.mContext);
        this.mHandler = new GameGyroHandler(SDCImpl.getThread().getLooper());
        this.mAutoList = AutoList.getInstance();
    }

    public void notifyBootCompleted() {
        this.mHandler.removeMessages(5);
        this.mHandler.sendEmptyMessageDelayed(5, 6000L);
    }

    public void notifyCurrentForegroundPkg(String packageName) {
        this.mCurrentpkg = packageName;
        if (this.mAutoList.isGameGryoPromotionWhiteList(this.mCurrentpkg)) {
            this.mHandler.removeMessages(0);
            this.mHandler.sendEmptyMessageDelayed(0, 200L);
        }
    }

    public void notifyNineClock() {
        this.mHandler.removeMessages(4);
        this.mHandler.sendEmptyMessage(4);
    }

    public void notifyGameGyroSettingsMap(int type, HashMap<String, Integer> hashMap) {
        if (type == 1) {
            parseGameGyroPromotionSettingsMap(hashMap);
        } else if (type == 2) {
            parseGameGrypAntiShakePromotionMap(hashMap);
        }
        this.mHandler.removeMessages(1);
        this.mHandler.removeMessages(2);
        this.mHandler.sendEmptyMessageDelayed(type, 200L);
    }

    public void notifyGameSdkInfo(int gyroStatus) {
        this.mGameSdkGyroStatus = gyroStatus;
        this.mHandler.removeMessages(3);
        this.mHandler.sendEmptyMessage(3);
    }

    public void parseGameGyroPromotionSettingsMap(HashMap<String, Integer> hashMap) {
        try {
            for (Map.Entry<String, Integer> entry : hashMap.entrySet()) {
                this.mGameGryoDealyPromotionStatusMap.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleInitGameGrypDelayPromotionMap failed = " + e);
        }
    }

    public void parseGameGrypAntiShakePromotionMap(HashMap<String, Integer> hashMap) {
        try {
            for (Map.Entry<String, Integer> entry : hashMap.entrySet()) {
                this.mGameGryoAntiShakePromotionStatusMap.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            SElog.i(TAG, "handleInitGameGryoAntiShakePromotionMap failed = " + e);
        }
    }

    private class GameGyroHandler extends Handler {
        public GameGyroHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 0:
                    GameGyroSettings.this.handleGameGyroSettingData(0);
                    break;
                case 1:
                    GameGyroSettings.this.handleGameGyroSettingData(1);
                    break;
                case 2:
                    GameGyroSettings.this.handleGameGyroSettingData(2);
                    break;
                case 3:
                    GameGyroSettings.this.handleGameGyroSettingData(3);
                    break;
                case 4:
                    GameGyroSettings.this.handleGameGyroSettingData(4);
                    break;
                case 5:
                    GameGyroSettings.this.initRecordMap();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initRecordMap() {
        try {
            handleGameGyroSettingData(5);
        } catch (Exception e) {
            SElog.e(TAG, "initdata exception: " + e);
        }
    }

    public void notifyRecordGyroCaliData(boolean record) {
        this.mNeedRecordData = record;
    }

    public void handleGameGyroSettingData(int type) {
        if (this.mNeedRecordData) {
            String value = "";
            String currentTiem = CommonInfo.getCurrentSystemTime(System.currentTimeMillis());
            if (type != 0) {
                if (type == 1 || type == 2 || type == 3) {
                    this.mTrigerReason = 2;
                } else if (type == 4) {
                    this.mTrigerReason = 3;
                } else if (type == 5) {
                    this.mTrigerReason = 4;
                }
            } else {
                this.mTrigerReason = 1;
            }
            if (this.mGameGryoDealyPromotionStatusMap != null && this.mGameGryoAntiShakePromotionStatusMap != null) {
                String gyroDealystatus = this.mGameGryoDealyPromotionStatusMap.get(this.mCurrentpkg) != null ? String.valueOf(this.mGameGryoDealyPromotionStatusMap.get(this.mCurrentpkg)) : "null";
                String gyroAntiShakestatus = this.mGameGryoAntiShakePromotionStatusMap.get(this.mCurrentpkg) != null ? String.valueOf(this.mGameGryoAntiShakePromotionStatusMap.get(this.mCurrentpkg)) : "null";
                value = String.valueOf(this.mTrigerReason) + "_" + this.mCurrentpkg + "_" + currentTiem + "_" + String.valueOf(this.mGameSdkGyroStatus) + "_" + gyroDealystatus + "_" + gyroAntiShakestatus;
            }
            this.mRecordMap.put(String.valueOf(this.mRecordMap.size()), value);
            putGyroCaliVcode();
        }
    }

    private void putGyroCaliVcode() {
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
            HashMap<String, String> params = new HashMap<>();
            params.put("game_gyro_states", result2);
            SElog.e(TAG, "recode :  " + result2);
            this.mVCD.singleEvent(SDCManager.EventGameGyroSettings, System.currentTimeMillis(), 0L, params);
        } catch (Exception e) {
            SElog.e(TAG, "putGyroCaliVcode error " + e);
        }
    }
}
