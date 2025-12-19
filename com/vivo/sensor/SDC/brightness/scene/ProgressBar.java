package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.time.mutimode.MutiModeImpl;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.brightness.info.BrightnessConfig;
import com.vivo.sensor.common.SElog;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class ProgressBar extends BaseSceneRecord {
    private static final int MSG_AUTO_DRAG_BRIGHTNESS_BAR = 2;
    private static final int MSG_AUTO_DRAG_TIME = 7;
    private static final int MSG_CLOSE_BRIGHTNESS_BAR = 5;
    private static final int MSG_INIT_RECORD = 1;
    private static final int MSG_MANNUAL_DRAG_BRIGHTNESS_BAR = 3;
    private static final int MSG_MANNUAL_DRAG_TIME = 8;
    private static final int MSG_OPEN_BRIGHTNESS_BAR = 4;
    private static final int MSG_SCREEN_ON = 6;
    private static final int MSG_UNREGISTER_ACC = 9;
    private static final String TAG = "ProgressBar";
    private static ProgressBar sInstance = null;
    private Context mContext;
    private RegisterSensor mRegisterLight;
    private StartDragInfo[] mStartDragInfo = {new StartDragInfo(), new StartDragInfo(), new StartDragInfo(), new StartDragInfo()};
    private ConcurrentHashMap<String, String> mProgressBarRecord = new ConcurrentHashMap<>();
    private BrightnessBarHandler mHandler = new BrightnessBarHandler(SDCImpl.getThread().getLooper());

    public static ProgressBar getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ProgressBar.class) {
                if (sInstance == null) {
                    sInstance = new ProgressBar(context);
                }
            }
        }
        return sInstance;
    }

    private ProgressBar(Context context) {
        this.mContext = context;
        this.mRegisterLight = RegisterSensor.getInstance(context);
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyBrightnessFloatChanged(Map params) throws NumberFormatException {
        handleBrightnessFloatChanged(params);
        if (params == null || !CommonInfo.isBootCompleted()) {
            return;
        }
        HighTemperature.getInstance(this.mContext).ignorePemChange();
        handleAnimatingDrag();
        boolean needDelay = false;
        try {
            if (params.get("pMod").equals(params.get("Mod"))) {
                if (!params.get("pSet").equals(params.get("Set"))) {
                    if (BrightnessInfo.isWindowBrightness() == 1 && (!BrightnessConfig.supportWindowDrag() || !BrightnessInfo.isSystemControlBrightness())) {
                        return;
                    }
                    String cBy = (String) params.get("cBy");
                    if (!cBy.equals(VivoThemeZipFile.PKG_ANDROID)) {
                        if (cBy.equals("com.android.settings") && !"com.android.settings".equals(params.get("Pkg"))) {
                            return;
                        }
                        needDelay = true;
                        if (BrightnessInfo.isStatusBarOrSetting(cBy) && params.get("Mod").equals("1")) {
                            MutiModeImpl.getInstance(this.mContext).setDragFlag(true);
                        }
                    } else {
                        return;
                    }
                } else {
                    return;
                }
            } else {
                MutiModeImpl.getInstance(this.mContext).setDragFlag(false);
                if (BrightnessInfo.isWindowBrightness() == 1 && !BrightnessConfig.supportWindowDrag()) {
                    return;
                }
            }
            handleStartDragValue(params, needDelay);
        } catch (Exception e) {
            SElog.e(TAG, "notify brightness event Exception = " + e);
        }
    }

    private void handleBrightnessFloatChanged(Map params) throws NumberFormatException {
        try {
            int lcm = Integer.parseInt((String) params.get("Lcm"));
            if (lcm > 0) {
                if (BrightnessInfo.isWindowBrightness() == 0 || BrightnessInfo.isSystemControlBrightness()) {
                    if (params.get("pMod").equals("0") && params.get("Mod").equals("1") && "com.vivo.childrenmode".equals(params.get("oBy"))) {
                        return;
                    } else {
                        BrightnessInfo.setBrightness(lcm, Integer.parseInt((String) params.get("nit")));
                    }
                }
                if (BrightnessInfo.isWindowBrightness() == 1) {
                    if (!BrightnessConfig.supportWindowDrag() || BrightnessInfo.isSystemControlBrightness()) {
                        if (BrightnessInfo.getAutoMode() == 0 || params.get("Mod").equals("0")) {
                            BrightnessInfo.setManualBrightnessForWindow(lcm, Integer.parseInt((String) params.get("nit")));
                        }
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessFloatChanged Exception = " + e);
        }
    }

    private void handleAnimatingDrag() {
        if (!this.mHandler.hasMessages(2)) {
            if (BrightnessInfo.getCurrentAnimate()) {
                this.mStartDragInfo[0].recordAnimating = 1;
                this.mStartDragInfo[0].recordRate = BrightnessInfo.getCurrentAnimateRate();
            } else if (BrightnessInfo.getLastAnimate() && BrightnessInfo.getLastAnimateRate() != 0 && !BrightnessInfo.getCurrentAnimate() && ((BrightnessInfo.getCurrentAnimateRate() == 0 || BrightnessInfo.getCurrentAnimateRate() == 1000) && SystemClock.elapsedRealtime() - BrightnessInfo.getAnimateChangeTime() < 3000)) {
                this.mStartDragInfo[0].recordAnimating = 1;
                this.mStartDragInfo[0].recordRate = BrightnessInfo.getLastAnimateRate();
            } else {
                this.mStartDragInfo[0].recordAnimating = 0;
                this.mStartDragInfo[0].recordRate = BrightnessInfo.getCurrentAnimateRate();
            }
        }
    }

    private void handleStartDragValue(Map params, boolean needDelay) {
        int msgInfo;
        try {
            if (params.get("pMod").equals(params.get("Mod"))) {
                if ("1".equals(params.get("Mod"))) {
                    msgInfo = 2;
                } else {
                    msgInfo = 3;
                }
                this.mStartDragInfo[msgInfo - 2].changeCount++;
                handleCalDragTotalTime(msgInfo);
            } else if ("1".equals(params.get("Mod"))) {
                msgInfo = 4;
            } else {
                msgInfo = 5;
            }
            StartDragInfo dragInfo = this.mStartDragInfo[msgInfo - 2];
            handleStartDragInfo(msgInfo, "0".equals(params.get("Mod")), (String) params.get("pLcm"), (String) params.get("pNit"), dragInfo);
            this.mHandler.removeMessages(msgInfo);
            Message msg = this.mHandler.obtainMessage(msgInfo);
            msg.obj = params;
            this.mHandler.sendMessageDelayed(msg, needDelay ? 2000L : 300L);
        } catch (Exception e) {
            SElog.e(TAG, "handleStartDragValue failed " + e);
        }
    }

    private void handleCalDragTotalTime(int type) {
        int msgInfo = type == 3 ? 8 : 7;
        if (!this.mHandler.hasMessages(msgInfo)) {
            this.mStartDragInfo[type - 2].dragTotalTime = 0L;
            this.mStartDragInfo[type - 2].dragStartCalTime = SystemClock.elapsedRealtime();
        }
        this.mHandler.removeMessages(msgInfo);
        this.mHandler.sendEmptyMessageDelayed(msgInfo, 100L);
    }

    private void handleStartDragInfo(int i, boolean z, String str, String str2, StartDragInfo startDragInfo) {
        if (!this.mHandler.hasMessages(i)) {
            CommonInfo.resetCurAccData();
            RegisterSensor.getInstance(this.mContext).registerAcc();
            this.mHandler.sendEmptyMessageDelayed(9, 1000L);
            if (z) {
                this.mRegisterLight.registerLight();
            }
            startDragInfo.preLcm = str;
            startDragInfo.preNit = str2;
            startDragInfo.userModified = BrightnessInfo.isUserModified();
            startDragInfo.dragStartTime = SystemClock.elapsedRealtime();
            startDragInfo.curSystemTime = System.currentTimeMillis();
            startDragInfo.screenOnTime = CommonInfo.getScreenOnTime();
            startDragInfo.autoAdjustEndTime = BrightnessInfo.getAdjustEndTime();
            startDragInfo.preChangeDownLux = BrightnessInfo.getChangeDownLux();
            startDragInfo.preChangeUpLux = BrightnessInfo.getChangeUpLux();
            startDragInfo.preChangeLux = BrightnessInfo.getChangeLux();
            startDragInfo.lockBrightness = BrightnessInfo.getLockBrightness();
            startDragInfo.useWindow = BrightnessInfo.isWindowBrightness();
            startDragInfo.brightnessForPem = BrightnessInfo.getBrightnessForPem();
            startDragInfo.motion = BrightnessInfo.getMotionStatus();
            startDragInfo.before2Lux = BrightnessInfo.getAverageLux(1);
            startDragInfo.before10Lux = BrightnessInfo.getAverageLux(2);
            startDragInfo.before30Lux = BrightnessInfo.getAverageLux(3);
            startDragInfo.before60Lux = BrightnessInfo.getAverageLux(4);
            startDragInfo.reason = i - 1;
            if (i == 5) {
                startDragInfo.recordAnimating = BrightnessInfo.getCurrentAnimate() ? 1 : 0;
            }
        }
    }

    public void notifyScreenState(boolean screenOn) {
        if (screenOn) {
            this.mHandler.removeMessages(6);
            this.mHandler.sendEmptyMessage(6);
        }
    }

    private class BrightnessBarHandler extends Handler {
        public BrightnessBarHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) throws JSONException {
            switch (msg.what) {
                case 1:
                    ProgressBar.this.initRecord();
                    break;
                case 2:
                case 3:
                case 4:
                case 5:
                    ProgressBar.this.handleBrightnessBarChanged(msg);
                    break;
                case 6:
                    ProgressBar.this.handleScreenOn();
                    break;
                case 7:
                case 8:
                    ProgressBar.this.mStartDragInfo[msg.what - 7].dragTotalTime += (SystemClock.elapsedRealtime() - ProgressBar.this.mStartDragInfo[msg.what - 7].dragStartCalTime) - 100;
                    break;
                case 9:
                    RegisterSensor.getInstance(ProgressBar.this.mContext).unregisterAcc();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initRecord() throws JSONException {
        try {
            String jsonStr = Settings.System.getString(this.mContext.getContentResolver(), "progress_bar_sdc");
            if (jsonStr != null && !"".equals(jsonStr)) {
                this.mProgressBarRecord.clear();
                if (jsonStr.length() > 30720) {
                    Settings.System.putString(this.mContext.getContentResolver(), "progress_bar_sdc", "");
                    return;
                }
                JSONObject jObject = new JSONObject(jsonStr);
                Iterator<?> keys = jObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    String value = jObject.getString(key);
                    this.mProgressBarRecord.put(key, value);
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "initRecord error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBrightnessBarChanged(Message msg) {
        try {
            removeDirtyRecord(msg.what);
            int index = msg.what - 2;
            HashMap<String, String> params = (HashMap) msg.obj;
            BrightnessAdjust.getInstance(this.mContext).notifyAutoAdjustEnd();
            SceneRecordInfo record = new SceneRecordInfo();
            record.reason = this.mStartDragInfo[index].reason;
            record.autoMode = params.get("Mod");
            record.windowBrightness = this.mStartDragInfo[index].useWindow;
            record.displayState = CommonInfo.isScreenOn() ? 1 : 0;
            handleTimeInfo(record, index);
            handleAppInfo(record, params);
            handleCurrentMode(record);
            handleLightInfo(record, index);
            handleBrightnessInfo(record, params, index);
            handleDeviceInfo(record);
            handleScreenStatusInfo(record);
            record.deviceStatus.motion = this.mStartDragInfo[index].motion;
            record.screenOnReason = CommonInfo.getWakeUpReason();
            record.progressBar.changeby = params.get("cBy");
            record.progressBar.offby = params.get("oBy");
            if ("0".equals(params.get("Mod"))) {
                this.mRegisterLight.unregisterLight();
            }
            updateBrightnessRecord(record);
            MutiModeImpl.getInstance(this.mContext).recordDragAndOpenCount(Integer.parseInt(params.get("pMod")), Integer.parseInt(params.get("Mod")));
            this.mStartDragInfo[index].reset();
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessBarChanged failed " + e);
        }
    }

    private void removeDirtyRecord(int what) {
        if (what == 4 && this.mHandler.hasMessages(3)) {
            if (this.mStartDragInfo[1].changeCount == 1) {
                this.mHandler.removeMessages(3);
                this.mStartDragInfo[1].reset();
                return;
            }
            return;
        }
        if (what == 5 && this.mHandler.hasMessages(2) && this.mStartDragInfo[0].changeCount == 1) {
            this.mHandler.removeMessages(2);
            this.mStartDragInfo[0].reset();
        }
    }

    protected void handleTimeInfo(SceneRecordInfo record, int index) {
        long pkgChangeTime = -1;
        long screenOnTime = (this.mStartDragInfo[index].screenOnTime == -1 || this.mStartDragInfo[index].dragStartTime == -1) ? -1L : (this.mStartDragInfo[index].dragStartTime - this.mStartDragInfo[index].screenOnTime) / 1000;
        long autoOpenTime = (BrightnessInfo.getOpenAutoTime() == -1 || this.mStartDragInfo[index].dragStartTime == -1) ? -1L : (this.mStartDragInfo[index].dragStartTime - BrightnessInfo.getOpenAutoTime()) / 1000;
        long autoAdjustEndTime = (this.mStartDragInfo[index].autoAdjustEndTime == -1 || this.mStartDragInfo[index].dragStartTime == -1) ? -1L : (this.mStartDragInfo[index].dragStartTime - this.mStartDragInfo[index].autoAdjustEndTime) / 1000;
        record.time.tigger = this.mStartDragInfo[index].curSystemTime / 1000;
        record.time.screenOn = screenOnTime;
        record.time.openAutoMode = autoOpenTime;
        record.time.autoAdjust = autoAdjustEndTime;
        SceneRecordInfo.TimeInfo timeInfo = record.time;
        if (CommonInfo.getPkgChangeTime() != -1 && this.mStartDragInfo[index].dragStartTime != -1) {
            pkgChangeTime = (this.mStartDragInfo[index].dragStartTime - CommonInfo.getPkgChangeTime()) / 1000;
        }
        timeInfo.appChange = pkgChangeTime;
        record.time.dragDuration = this.mStartDragInfo[index].dragTotalTime;
    }

    protected void handleAppInfo(SceneRecordInfo record, HashMap<String, String> params) {
        try {
            record.app.pkg = AppList.getPkgIndex(params.get("Pkg"));
            record.app.lastPkg = AppList.getPkgIndex(params.get("pPkg"));
            record.app.apptype = params.get("apptype") != null ? params.get("apptype") : "-1";
            record.app.subtype = params.get("subtype") != null ? params.get("subtype") : "-1";
        } catch (Exception e) {
            SElog.e(TAG, "handleAppInfo failed " + e);
        }
    }

    protected void handleLightInfo(SceneRecordInfo record, int index) {
        record.ambientLight.before2Lux = this.mStartDragInfo[index].before2Lux;
        record.ambientLight.before10Lux = this.mStartDragInfo[index].before10Lux;
        record.ambientLight.before30Lux = this.mStartDragInfo[index].before30Lux;
        record.ambientLight.before60Lux = this.mStartDragInfo[index].before60Lux;
        record.ambientLight.afterLux = BrightnessInfo.getCurrentLux();
        record.ambientLight.afterOriginLux = BrightnessInfo.getCurrentOriginLux();
        record.ambientLight.cctLux = BrightnessInfo.getCurrentCctLux();
        if (record.reason != 1) {
            record.ambientLight.before2Lux = this.mRegisterLight.getLightLux();
            record.ambientLight.before10Lux = this.mRegisterLight.getLightLux();
            record.ambientLight.before30Lux = this.mRegisterLight.getLightLux();
            record.ambientLight.before60Lux = this.mRegisterLight.getLightLux();
            record.ambientLight.afterLux = this.mRegisterLight.getLightLux();
            record.ambientLight.afterOriginLux = this.mRegisterLight.getLightLux();
            record.ambientLight.cctLux = this.mRegisterLight.getCctLux();
        }
        record.ambientLight.pUpLux = this.mStartDragInfo[index].preChangeUpLux;
        record.ambientLight.pDownLux = this.mStartDragInfo[index].preChangeDownLux;
        record.ambientLight.pChangeLux = this.mStartDragInfo[index].preChangeLux;
        record.ambientLight.upLux = BrightnessInfo.getChangeUpLux();
        record.ambientLight.downLux = BrightnessInfo.getChangeDownLux();
        record.ambientLight.changeLux = BrightnessInfo.getChangeLux();
        record.ambientLight.changeCctLux = BrightnessInfo.getChangeBrightnessCCtLux();
        record.ambientLight.changeOriginLux = BrightnessInfo.getChangeBrightnessOriginLux();
    }

    protected void handleBrightnessInfo(SceneRecordInfo record, HashMap<String, String> params, int index) {
        try {
            String hbm = BrightnessInfo.getCurrentLux() > 10000 ? SystemProperties.get("persist.vivo.phone.hbm_level", "0").trim() : "0";
            if ("0".equals(hbm)) {
                hbm = BrightnessInfo.getHBMState() ? "9" : "0";
            }
            record.screenBrightness.pNit = this.mStartDragInfo[index].preNit;
            record.screenBrightness.nit = params.get("nit");
            record.screenBrightness.pLcm = this.mStartDragInfo[index].preLcm;
            record.screenBrightness.lcm = params.get("Lcm");
            record.screenBrightness.animate = this.mStartDragInfo[index].recordAnimating;
            record.screenBrightness.rate = this.mStartDragInfo[index].recordRate;
            record.screenBrightness.hbm = hbm;
            record.screenBrightness.modify = this.mStartDragInfo[index].userModified;
            record.screenBrightness.vico = BrightnessInfo.getVicoNit();
            record.screenBrightness.xdr = BrightnessInfo.getXdrLcmBrightness();
        } catch (Exception e) {
            SElog.e(TAG, "handleBrightnessInfo Exception = " + e);
        }
    }

    private void updateBrightnessRecord(SceneRecordInfo record) {
        if (record.reason == 4) {
            if (!BrightnessInfo.isStatusBarOrSetting(record.progressBar.offby)) {
                record.reason = 48;
            }
        } else if (record.reason == 3) {
            if (!BrightnessInfo.isStatusBarOrSetting(record.progressBar.offby)) {
                record.reason = 47;
            }
        } else if (!BrightnessInfo.isStatusBarOrSetting(record.progressBar.changeby)) {
            record.reason = 46;
            if ("1".equals(record.autoMode)) {
                record.reason = 45;
            }
        }
        record.progressBar.changeby = AppList.getPkgIndex(record.progressBar.changeby);
        record.progressBar.offby = AppList.getPkgIndex(record.progressBar.offby);
        this.mProgressBarRecord.put(String.valueOf(record.time.tigger * 1000), record.toString());
        handleProgressBarRecord();
        updateRecordToDatabase();
    }

    private void handleProgressBarRecord() {
        try {
            Object[] keys = this.mProgressBarRecord.keySet().toArray();
            Arrays.sort(keys);
            for (int i = 0; i < keys.length - 1; i++) {
                SceneRecordInfo curRecord = new SceneRecordInfo(this.mProgressBarRecord.get(keys[i]));
                int j = i + 1;
                while (true) {
                    if (j < keys.length) {
                        SceneRecordInfo nextRecord = new SceneRecordInfo(this.mProgressBarRecord.get(keys[j]));
                        long internal = nextRecord.time.tigger - curRecord.time.tigger;
                        if (internal <= 300) {
                            handleProgressBarStatus(internal, curRecord, nextRecord);
                        }
                        this.mProgressBarRecord.put((String) keys[i], curRecord.toString());
                        this.mProgressBarRecord.put((String) keys[j], nextRecord.toString());
                        if (internal <= 300) {
                            j++;
                        } else {
                            if ((curRecord.reason != 3 && curRecord.reason != 47) || curRecord.windowBrightness == 1) {
                                BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(curRecord);
                            }
                            this.mProgressBarRecord.remove(keys[i]);
                        }
                    }
                }
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleProgressBarRecord exception " + e);
        }
    }

    private void handleProgressBarStatus(long internal, SceneRecordInfo curRecord, SceneRecordInfo nextRecord) {
        if (curRecord.reason == 3 || curRecord.reason == 47) {
            handleOpenStatus(internal, nextRecord);
        }
        if (nextRecord.reason == 3 || nextRecord.reason == 47) {
            handleOpenStatus(internal, curRecord);
        }
        if (curRecord.reason == 4 || curRecord.reason == 48) {
            handleCloseStatus(internal, nextRecord);
        }
        if (nextRecord.reason == 4 || nextRecord.reason == 48) {
            handleCloseStatus(internal, curRecord);
        }
        if (curRecord.reason == 46 || curRecord.reason == 45 || curRecord.reason == 2 || curRecord.reason == 1) {
            handleDragStatus(internal, nextRecord);
        }
        if (nextRecord.reason == 46 || nextRecord.reason == 45 || nextRecord.reason == 2 || nextRecord.reason == 1) {
            handleDragStatus(internal, curRecord);
        }
    }

    private void handleOpenStatus(long internal, SceneRecordInfo record) {
        if (record.reason == 3 || record.reason == 47) {
            return;
        }
        record.openStatus.five = 1;
        if (internal <= 180) {
            record.openStatus.three = 1;
            if (internal <= 120) {
                record.openStatus.two = 1;
                if (internal <= 60) {
                    record.openStatus.one = 1;
                    if (internal <= 30) {
                        record.openStatus.half = 1;
                        if (internal <= 10) {
                            record.openStatus.ten = 1;
                        }
                    }
                }
            }
        }
    }

    private void handleCloseStatus(long internal, SceneRecordInfo record) {
        if (record.reason == 3 || record.reason == 47) {
            return;
        }
        record.closeStatus.five = 1;
        if (internal <= 180) {
            record.closeStatus.three = 1;
            if (internal <= 120) {
                record.closeStatus.two = 1;
                if (internal <= 60) {
                    record.closeStatus.one = 1;
                    if (internal <= 30) {
                        record.closeStatus.half = 1;
                        if (internal <= 10) {
                            record.closeStatus.ten = 1;
                        }
                    }
                }
            }
        }
    }

    private void handleDragStatus(long internal, SceneRecordInfo record) {
        if (record.reason == 3 || record.reason == 47) {
            return;
        }
        record.dragStatus.five = 1;
        if (internal <= 180) {
            record.dragStatus.three = 1;
            if (internal <= 120) {
                record.dragStatus.two = 1;
                if (internal <= 60) {
                    record.dragStatus.one = 1;
                    if (internal <= 30) {
                        record.dragStatus.half = 1;
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleScreenOn() {
        boolean modify = false;
        try {
            long curTime = System.currentTimeMillis() / 1000;
            Iterator<Map.Entry<String, String>> iter = this.mProgressBarRecord.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, String> entry = iter.next();
                long internal = curTime - (Long.parseLong(entry.getKey()) / 1000);
                SceneRecordInfo record = new SceneRecordInfo(entry.getValue());
                if (internal > 300) {
                    if ((record.reason != 3 && record.reason != 47) || record.windowBrightness == 1) {
                        BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(record);
                    }
                    iter.remove();
                    modify = true;
                }
            }
            if (modify) {
                updateRecordToDatabase();
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleScreenOn exception " + e);
        }
    }

    private void updateRecordToDatabase() {
        try {
            JSONObject obj = new JSONObject(this.mProgressBarRecord);
            String jsonStr = obj.toString();
            if (jsonStr.length() > 30720) {
                this.mProgressBarRecord.clear();
                Settings.System.putString(this.mContext.getContentResolver(), "progress_bar_sdc", "");
            } else {
                Settings.System.putString(this.mContext.getContentResolver(), "progress_bar_sdc", jsonStr);
            }
        } catch (Exception e) {
            SElog.e(TAG, "updateRecordToDatabase exception " + e);
        }
    }
}
