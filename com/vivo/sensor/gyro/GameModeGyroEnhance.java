package com.vivo.sensor.gyro;

import android.content.Context;
import com.vivo.sensor.NativeNotification.NativeNotificationImpl;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.brightness.info.AutoList;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.sensoroperate.FactoryOperationImpl;
import com.vivo.sensor.sensoroperate.SensorTestResultV2;
import java.util.HashMap;

/* loaded from: classes.dex */
public class GameModeGyroEnhance {
    private static final int GAME_GYRO_DELAY_PROMOTION_SETTING_CHANGE = 1;
    private static final int GAME_GYRO_SHAKE_PROMOTION_SETTING_CHANGE = 2;
    private static final int GOREGROUND_PACKAGE_CHANGE = 0;
    private static final int MAPMAXSIZE = 10;
    private static final String TAG = "GameModeGyroEnhance";
    private static GameModeGyroEnhance mInstance = null;
    private AutoList mAutoList;
    private Context mContext;
    private FactoryOperationImpl mFactory;
    private String mPackageName;
    private SDCImpl mSDCImpl;
    private int mXGyroData;
    private int mYGyroData;
    private int mapSizeCount = 0;
    private String[] mPackageKeyName = new String[10];
    private HashMap<String, Integer> mPackageNameUidMapping = new HashMap<>();
    private String mCurrentPackageName = "";
    private int mGameCubeStatus = 1;
    private int mGameSdkGyroStatus = 1;
    private HashMap<String, Integer> mGameGryoDealyPromotionStatusMap = new HashMap<>();
    private int mGameGryoDealyPromotionStatus = 0;
    private HashMap<String, Integer> mGameGryoAntiShakePromotionStatusMap = new HashMap<>();
    private HashMap<String, Integer> mGameSdkFpsMap = new HashMap<>();
    private int mGameGryoAntiShakePromotionStatus = 0;

    public static synchronized GameModeGyroEnhance getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new GameModeGyroEnhance(context);
        }
        return mInstance;
    }

    private GameModeGyroEnhance(Context context) {
        this.mAutoList = null;
        this.mContext = context;
        this.mAutoList = AutoList.getInstance();
        this.mFactory = FactoryOperationImpl.getInstance(context);
        this.mSDCImpl = SDCImpl.getInstance(context);
    }

    public void SetGameSdkGyroInfo(int gyroStatus) {
        this.mGameSdkGyroStatus = gyroStatus;
        this.mSDCImpl.notifyGameSdkInfo(gyroStatus);
        if (this.mAutoList.isGameGryoPromotionWhiteList(this.mCurrentPackageName)) {
            if (this.mGameSdkGyroStatus == 0) {
                SElog.i(TAG, "PUBG_SDK_USE_GYRO_STATUS: " + this.mGameSdkGyroStatus + ", close GameGyro Promotion!");
                notifyGameGyroDelayPromotionInfo(0);
                notifyGameGyroShakePromotionInfo(0);
                notifyGameGyroDataPrediction(0);
                return;
            }
            SElog.i(TAG, "PUBG_SDK_USE_GYRO_STATUS: " + this.mGameSdkGyroStatus + ", open GameGyro Promotion!");
            handleGameGyroPromotion(this.mCurrentPackageName);
        }
    }

    public void NotifyGyroInfo(String packageName, int xGyroData, int yGyroData) {
        this.mPackageName = packageName;
        this.mXGyroData = xGyroData;
        this.mYGyroData = yGyroData;
        if (this.mPackageNameUidMapping.containsKey(this.mPackageName)) {
            NativeNotificationImpl.getInstance(this.mContext).notifyGyroEnhanceParam(this.mPackageNameUidMapping.get(this.mPackageName).intValue(), this.mXGyroData, this.mYGyroData);
        }
    }

    public void notifyGyroPromotionInfo(String packageName, int state) {
        int uid = 0;
        if (this.mPackageNameUidMapping.containsKey(packageName)) {
            uid = this.mPackageNameUidMapping.get(packageName).intValue();
            NativeNotificationImpl.getInstance(this.mContext).notifyGyroPromotionParam(uid, state);
        } else {
            NativeNotificationImpl.getInstance(this.mContext).notifyGyroPromotionParam(0, 0);
        }
        SElog.i(TAG, "game gyro promotion v1, pkg = " + packageName + " state = " + state + " uid = " + uid);
    }

    public void NotifyProcessInfo(String packageName, int uid, boolean isForegroundActivities) {
        if (isForegroundActivities) {
            if (this.mPackageNameUidMapping.containsKey(packageName)) {
                this.mPackageNameUidMapping.put(packageName, Integer.valueOf(uid));
            } else if (this.mapSizeCount < 10) {
                if (this.mPackageKeyName[this.mapSizeCount] != null) {
                    this.mPackageNameUidMapping.remove(this.mPackageKeyName[this.mapSizeCount]);
                }
                this.mPackageKeyName[this.mapSizeCount] = packageName;
                this.mPackageNameUidMapping.put(this.mPackageKeyName[this.mapSizeCount], Integer.valueOf(uid));
                this.mapSizeCount++;
            } else {
                this.mapSizeCount = 0;
                this.mPackageNameUidMapping.remove(this.mPackageKeyName[this.mapSizeCount]);
                this.mPackageKeyName[this.mapSizeCount] = packageName;
                this.mPackageNameUidMapping.put(this.mPackageKeyName[this.mapSizeCount], Integer.valueOf(uid));
                this.mapSizeCount++;
            }
            if (!"com.vivo.sdkplugin".equals(packageName)) {
                this.mCurrentPackageName = packageName;
            }
            handleGameGyroPromotion(packageName);
        }
    }

    public void handleGameGyroPromotion(String packageName) {
        if (this.mAutoList.isGameGryoPromotionWhiteList(packageName) && this.mGameGryoDealyPromotionStatusMap.get(packageName) != null) {
            notifyGameGyroDelayPromotionInfo(this.mGameGryoDealyPromotionStatusMap.get(packageName).intValue());
        } else if (this.mGameGryoDealyPromotionStatus != 0) {
            notifyGameGyroDelayPromotionInfo(0);
        }
        if (this.mAutoList.isGameGryoPromotionWhiteList(packageName) && this.mGameGryoAntiShakePromotionStatusMap.get(packageName) != null) {
            int param = this.mGameGryoAntiShakePromotionStatusMap.get(packageName).intValue();
            if (param != this.mGameGryoAntiShakePromotionStatus) {
                notifyGameGyroShakePromotionInfo(param);
                return;
            }
            return;
        }
        if (this.mGameGryoAntiShakePromotionStatus != 0) {
            notifyGameGyroShakePromotionInfo(0);
        }
    }

    public void updateGameCubeStatus(int enable) {
        this.mGameCubeStatus = enable;
    }

    public void handleGameSdkChange(String value) throws NumberFormatException {
        parseGameSdkFpsMap(value);
        handleGameGyroPromotion(this.mCurrentPackageName);
    }

    public void parseGameSdkFpsMap(String status) throws NumberFormatException {
        if (status != null) {
            try {
                if (this.mGameSdkFpsMap == null) {
                    this.mGameSdkFpsMap = new HashMap<>();
                }
                String[] list = status.split(",");
                for (String item : list) {
                    String[] value = item.split("_");
                    if (value.length > 2) {
                        String pkgName = value[0];
                        int fps = Integer.parseInt(value[2]);
                        this.mGameSdkFpsMap.put(pkgName, Integer.valueOf(fps));
                    }
                }
            } catch (Exception e) {
                SElog.i(TAG, "mGameSdkFpsMap failed = " + e);
            }
        }
    }

    public void initGameGrypDelayPromotionMap(String status) throws NumberFormatException {
        if (status != null) {
            try {
                if (this.mGameGryoDealyPromotionStatusMap == null) {
                    this.mGameGryoDealyPromotionStatusMap = new HashMap<>();
                }
                String[] list = status.split(",");
                for (String item : list) {
                    String[] value = item.split("#");
                    if (value.length > 1) {
                        String pkgName = value[0];
                        int appStatus = Integer.parseInt(value[1]);
                        this.mGameGryoDealyPromotionStatusMap.put(pkgName, Integer.valueOf(appStatus));
                    }
                }
                this.mSDCImpl.notifyGameGyroSettingsMap(1, this.mGameGryoDealyPromotionStatusMap);
            } catch (Exception e) {
                SElog.i(TAG, "handleInitGameGrypDelayPromotionMap failed = " + e);
            }
        }
    }

    public void initGameGrypAntiShakePromotionMap(String status) throws NumberFormatException {
        if (status != null) {
            try {
                if (this.mGameGryoAntiShakePromotionStatusMap == null) {
                    this.mGameGryoAntiShakePromotionStatusMap = new HashMap<>();
                }
                String[] list = status.split(",");
                for (String item : list) {
                    String[] value = item.split("#");
                    if (value.length > 1) {
                        String pkgName = value[0];
                        int appStatus = Integer.parseInt(value[1]);
                        this.mGameGryoAntiShakePromotionStatusMap.put(pkgName, Integer.valueOf(appStatus));
                    }
                }
                this.mSDCImpl.notifyGameGyroSettingsMap(2, this.mGameGryoAntiShakePromotionStatusMap);
            } catch (Exception e) {
                SElog.i(TAG, "handleInitGameGryoAntiShakePromotionMap failed = " + e);
            }
        }
    }

    public int updateGameGryoDelayPromotionMap(String status) throws NumberFormatException {
        if (status != null) {
            try {
                if (this.mGameGryoDealyPromotionStatusMap != null) {
                    String[] list = status.split(",");
                    for (String item : list) {
                        String[] value = item.split("#");
                        if (value.length > 1) {
                            String pkgName = value[0];
                            int appStatus = Integer.parseInt(value[1]);
                            this.mGameGryoDealyPromotionStatusMap.put(pkgName, Integer.valueOf(appStatus));
                            SElog.d(TAG, "updateGameGryoDelayPromotionMap key = " + pkgName + ", value = " + appStatus);
                        }
                    }
                    this.mSDCImpl.notifyGameGyroSettingsMap(1, this.mGameGryoDealyPromotionStatusMap);
                }
            } catch (Exception e) {
                SElog.i(TAG, "handleUpdateGameGrypDelayPromotionMap failed = " + e);
            }
        }
        if (this.mGameGryoDealyPromotionStatusMap.get(this.mCurrentPackageName) == null) {
            return 0;
        }
        int ret = this.mGameGryoDealyPromotionStatusMap.get(this.mCurrentPackageName).intValue();
        return ret;
    }

    public int updateGameGryoAntiShakePromotionMap(String status) throws NumberFormatException {
        if (status != null) {
            try {
                if (this.mGameGryoAntiShakePromotionStatusMap != null) {
                    String[] list = status.split(",");
                    for (String item : list) {
                        String[] value = item.split("#");
                        if (value.length > 1) {
                            String pkgName = value[0];
                            int appStatus = Integer.parseInt(value[1]);
                            this.mGameGryoAntiShakePromotionStatusMap.put(pkgName, Integer.valueOf(appStatus));
                            SElog.d(TAG, "updateGameGryoAntiShakePromotionMap key = " + pkgName + ", value = " + appStatus);
                        }
                    }
                    this.mSDCImpl.notifyGameGyroSettingsMap(2, this.mGameGryoAntiShakePromotionStatusMap);
                }
            } catch (Exception e) {
                SElog.i(TAG, "handleUpdateGameGryoAntiShakePromotionMap failed = " + e);
            }
        }
        if (this.mGameGryoAntiShakePromotionStatusMap.get(this.mCurrentPackageName) == null) {
            return 0;
        }
        int ret = this.mGameGryoAntiShakePromotionStatusMap.get(this.mCurrentPackageName).intValue();
        return ret;
    }

    public void notifyGameGyroDelayPromotionInfo(int param) {
        if (param > 0 && !this.mAutoList.isGameGryoPromotionWhiteList(this.mCurrentPackageName)) {
            SElog.i(TAG, "ForegroundActivitie is not in GameGryoPromotionWhiteList！donot need open.");
            return;
        }
        if (param > 0 && this.mGameCubeStatus == 0) {
            SElog.i(TAG, "GameCube status is unenable！donot need open.");
            return;
        }
        if (param > 0 && this.mGameSdkGyroStatus == 0) {
            SElog.i(TAG, "Game Use Gyro is unenable！donot need open.");
            return;
        }
        if (param == 2 && this.mGameSdkFpsMap != null && this.mGameSdkFpsMap.get(this.mCurrentPackageName) != null && this.mGameSdkFpsMap.get(this.mCurrentPackageName).intValue() == 120) {
            param = 3;
        }
        this.mGameGryoDealyPromotionStatus = param;
        NativeNotificationImpl.getInstance(this.mContext).notifyGyroPromotionParam(1, param);
        SElog.i(TAG, "game gyro delay promotion v2, pkg = " + this.mCurrentPackageName + ", param = " + param + ", GameSdkGyroStatus = " + this.mGameSdkGyroStatus);
    }

    public void notifyGameGyroShakePromotionInfo(int param) {
        if (param > 0 && !this.mAutoList.isGameGryoPromotionWhiteList(this.mCurrentPackageName)) {
            SElog.i(TAG, "ForegroundActivitie is not in GameGryoPromotionWhiteList！donot need open.");
            return;
        }
        if (param > 0 && this.mGameCubeStatus == 0) {
            SElog.i(TAG, "GameCube status is unenable！donot need open.");
            return;
        }
        if (param > 0 && this.mGameSdkGyroStatus == 0) {
            SElog.i(TAG, "Game Use Gyro is unenable！donot need open.");
            return;
        }
        int[] cmd = {param, 0, 0};
        this.mGameGryoAntiShakePromotionStatus = param;
        SensorTestResultV2 result = new SensorTestResultV2();
        try {
            if (this.mFactory != null) {
                this.mFactory.vivoSensorTestV2(352, result, cmd);
                SElog.i(TAG, "VivoSensorTest send ShakePromotionInfo , level = " + param + ", GameSdkGyroStatus = " + this.mGameSdkGyroStatus);
            }
        } catch (Exception e) {
            SElog.e(TAG, "Get Setting SENSOR_LOG_SWITCH Failed:" + e);
        }
    }

    public void notifyGameGyroDataPrediction(int enable) {
        NativeNotificationImpl.getInstance(this.mContext).notifyGyroDataPrediction(enable);
        SElog.i(TAG, "game gyro data prediction, enable = " + enable);
    }
}
