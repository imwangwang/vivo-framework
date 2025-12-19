package com.vivo.framework.vivolight;

import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import vivo.app.vivolight.AbsVivoLightManager;
import vivo.app.vivolight.ILightChangeCallback;
import vivo.app.vivolight.IVivoLightManager;
import vivo.app.vivolight.VivoLightRecord;

/* loaded from: classes.dex */
public class VivoLightManager extends AbsVivoLightManager {
    private static final int MSG_NOTITY_CHANGE = 1;
    private static final String TAG = "DynamicLight-VivoLightManager";
    private Binder mBinder;
    private LightChangeCallback mCallback;
    private final LightHandler mLightHandler;
    private final HandlerThread mLightHandlerThread;
    private final Object mLock = new Object();
    private final ArrayList<VivoLightObserver> mVivoLightObservers = new ArrayList<>();
    private static int LIGHT_CASE = -1;
    private static volatile VivoLightManager sInstance = null;
    private static volatile IVivoLightManager sService = null;

    public interface VivoLightObserver {
        void onLightStateChange(int i);
    }

    public static VivoLightManager getInstance() {
        if (sInstance == null) {
            synchronized (VivoLightManager.class) {
                if (sInstance == null) {
                    sInstance = new VivoLightManager();
                }
            }
        }
        return sInstance;
    }

    private VivoLightManager() {
        sService = getService();
        this.mBinder = new Binder();
        this.mLightHandlerThread = new HandlerThread(TAG);
        this.mLightHandlerThread.start();
        this.mLightHandler = new LightHandler(this.mLightHandlerThread.getLooper());
    }

    private static IVivoLightManager getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_light_service");
        if (b == null) {
            VLog.e(TAG, "getService null");
            return null;
        }
        sService = IVivoLightManager.Stub.asInterface(b);
        if (LIGHT_CASE < 0 && sService != null) {
            try {
                LIGHT_CASE = sService.getLightCase();
            } catch (RemoteException e) {
                VLog.e(TAG, "light Dead object in ping", e);
            }
        }
        return sService;
    }

    public boolean hasLight() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "hasLight service null");
            return false;
        }
        try {
            boolean status = service.hasLight();
            VLog.d(TAG, "++++++hasLight, status=" + status);
            return status;
        } catch (RemoteException e) {
            VLog.e(TAG, "hasLight Dead object in ping", e);
            return false;
        }
    }

    public int getLightCase() {
        VLog.e(TAG, "++++++getLightCase");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getLightCase service null");
            return -1;
        }
        try {
            int cs = service.getLightCase();
            VLog.d(TAG, "++++++getLightCase, case=" + cs);
            return cs;
        } catch (RemoteException e) {
            VLog.e(TAG, "getLightCase Dead object in ping", e);
            return -1;
        }
    }

    public int getLightType() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.d(TAG, "getLightType service null");
            return -1;
        }
        try {
            int type = service.getLightType();
            VLog.d(TAG, "++++++getLightType, currentId=" + type);
            return type;
        } catch (RemoteException e) {
            VLog.e(TAG, "getLightType Dead object in ping", e);
            return -1;
        }
    }

    public void stopLightById(int lightId) {
        VLog.d(TAG, "++++++stopLightById " + lightId);
        if (lightId < 0) {
            VLog.e(TAG, "stopLightById args invalid, id=" + lightId);
            return;
        }
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "stopLightById service null");
            return;
        }
        try {
            service.stopLightById(lightId);
        } catch (RemoteException e) {
            VLog.e(TAG, "stopLightById Dead object in ping", e);
        }
    }

    public void stopLightByLightType(int lightType, String pkg) {
        VLog.d(TAG, "++++++stopLightByLightType " + lightType + " pkg:" + pkg);
        if (lightType <= 0) {
            VLog.e(TAG, "stopLightByLightType args invalid, id=" + lightType + " pkg=" + (pkg == null ? "null" : pkg));
            return;
        }
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "stopLightByLightType service null");
            return;
        }
        try {
            service.stopLightByLightType(lightType, pkg);
        } catch (RemoteException e) {
            VLog.e(TAG, "stopLightByLightType Dead object in ping", e);
        }
    }

    public void stopLightAll() {
        VLog.d(TAG, "++++++stopLightAll");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "stopLightAll service null");
            return;
        }
        try {
            service.stopLightAll();
        } catch (RemoteException e) {
            VLog.e(TAG, "stopLightAll Dead object in ping", e);
        }
    }

    public int startLight(int lightType, String pkg) {
        VLog.d(TAG, "++++++startLight, lightType=" + lightType + " pkg=" + pkg);
        if (pkg == null || lightType <= 0) {
            VLog.e(TAG, "Invalid params, lightType=" + lightType + " pkg=" + (pkg == null ? "null" : pkg));
            return -1;
        }
        if (lightType == 400 && pkg.contains("com.android.incallui:")) {
            VLog.d(TAG, "Ignore for com.android.incallui");
            return -1;
        }
        VivoLightRecord record = new VivoLightRecord(LIGHT_CASE, pkg, lightType, false, false, -1);
        return startLight(record);
    }

    public int startLight(String pkg, String jsonStr) {
        VLog.d(TAG, "++++++startLight, pkg=" + pkg + " jsonStr=" + jsonStr);
        if (jsonStr == null) {
            VLog.e(TAG, "jsonStr null");
            return -1;
        }
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "startLight service null");
            return -1;
        }
        try {
            return service.startLightJson(this.mBinder, pkg, jsonStr);
        } catch (RemoteException e) {
            VLog.e(TAG, "startLight Dead object in ping", e);
            return -1;
        }
    }

    public int startLightByDuration(int lightType, String pkg, int duration) {
        VLog.d(TAG, "++++++startLightByDuration, lightType=" + lightType + " pkg=" + pkg + " duration=" + duration);
        if (duration < 0 || pkg == null || lightType <= 0) {
            VLog.e(TAG, "startLightByDuration Invalid params, lightType=" + lightType + " duration=" + duration + " pkg=" + (pkg == null ? "null" : pkg));
            return -1;
        }
        VivoLightRecord record = new VivoLightRecord(LIGHT_CASE, pkg, lightType, false, false, duration);
        return startLight(record);
    }

    public int startLightByTimes(int lightType, String pkg, int repeat) {
        return startLightByTimes(lightType, pkg, repeat, false);
    }

    public int startLightByTimes(int lightType, String pkg, int repeat, boolean isPreview) {
        VLog.d(TAG, "++++++startLightByTimes, lightType=" + lightType + " pkg=" + pkg + " repeat=" + repeat + " isPreview=" + isPreview);
        if (repeat <= 0 || pkg == null || lightType <= 0) {
            VLog.e(TAG, "startLightByTimes Invalid params, lightType=" + lightType + " cycle=" + repeat + " pkg=" + (pkg == null ? "null" : pkg));
            return -1;
        }
        VivoLightRecord record = new VivoLightRecord(LIGHT_CASE, pkg, lightType, isPreview, true, repeat);
        return startLight(record);
    }

    public int startLightForIncoming(String str, int i, String str2, int i2, boolean z) {
        VLog.d(TAG, "++++++startLightForIncoming, lightType=" + i + " pkg=" + str2 + " duration=" + i2 + " isScreenOn" + z + " phoneNum=" + str);
        if (i2 < 0 || str2 == null || i <= 0) {
            VLog.e(TAG, "startLightForIncoming Invalid params incoming, lightType=" + i + " duration=" + i2 + " pkg=" + (str2 == null ? "null" : str2));
            return -1;
        }
        VivoLightRecord vivoLightRecord = new VivoLightRecord(LIGHT_CASE, str2, i, false, false, i2);
        Bundle bundle = new Bundle();
        bundle.putString("vlight_phone_number", str);
        vivoLightRecord.setExtra(bundle);
        vivoLightRecord.setSpecialScreenOnTrigger(!z ? 1 : 0);
        return startLight(vivoLightRecord);
    }

    public int startLightConstant(String pkg, int strength, int duration) {
        VLog.d(TAG, "++++++startLightConstant, pkg=" + pkg + " strength=" + strength + " duration=" + duration);
        if (duration >= 0 && pkg != null && strength > 0) {
            return -1;
        }
        VLog.e(TAG, "Invalid params, duration=" + duration);
        return -1;
    }

    public int startLight(VivoLightRecord record) {
        IVivoLightManager service;
        if (record == null || (service = getService()) == null) {
            return -1;
        }
        try {
            return service.startLight(this.mBinder, record);
        } catch (RemoteException e) {
            VLog.e(TAG, "startLight Dead object in ping", e);
            return -1;
        }
    }

    public boolean updateBrightnessById(int lightId, int brightness) {
        VLog.d(TAG, "++++++updateBrightnessById, lightId=" + lightId + "-level:" + brightness);
        IVivoLightManager service = getService();
        if (service == null) {
            return false;
        }
        try {
            return service.updateBrightnessById(lightId, brightness);
        } catch (RemoteException e) {
            VLog.e(TAG, "updateBrightnessById Dead object in ping", e);
            return false;
        }
    }

    public String getAnimationInfo(int sceneId) {
        VLog.d(TAG, "++++++getAnimationInfo, sceneId=" + sceneId);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getAnimationInfo service null");
            return null;
        }
        try {
            return service.getAnimationInfo(sceneId);
        } catch (RemoteException e) {
            VLog.e(TAG, "getAnimationInfo Dead object in ping", e);
            return null;
        }
    }

    public String getDefaultLightConfigForAnimation(int sceneId, int type, int subType) {
        VLog.d(TAG, "++++++getDefaultLightConfigForAnimation, sceneId=" + sceneId + " type=" + type + " subType=" + subType);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getDefaultLightConfigForAnimation service null");
            return null;
        }
        try {
            String s = service.getDefaultLightConfigForAnimation(sceneId, type, subType);
            VLog.d(TAG, "++++++getDefaultLightConfigForAnimation, sceneId=" + sceneId + " type=" + type + " subType=" + subType + " s=" + s);
            return s;
        } catch (RemoteException e) {
            VLog.e(TAG, "getDefaultLightConfigForAnimation Dead object in ping", e);
            return null;
        }
    }

    public String getSpecialAnimationInfo(int sceneId, int type, int subtype, int colorIndex) {
        VLog.d(TAG, "++++++getSpecialAnimationInfo, sceneId=" + sceneId + " type=" + type + " subType=" + subtype + " colorIndex=" + colorIndex);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getAnimationInfo service null");
            return null;
        }
        try {
            String s = service.getSpecialAnimationInfo(sceneId, type, subtype, colorIndex);
            VLog.d(TAG, "++++++getSpecialAnimationInfo, sceneId=" + sceneId + " type=" + type + " subType=" + subtype + " colorIndex=" + colorIndex + " s=" + s);
            return s;
        } catch (RemoteException e) {
            VLog.e(TAG, "getAnimationInfo Dead object in ping", e);
            return null;
        }
    }

    public int getBreathingLightOpenMode() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getBreathingLightOpenMode service null");
            return -1;
        }
        try {
            int mode = service.getBreathingLightOpenMode();
            VLog.d(TAG, "++++++getBreathingLightOpenMode, mode=" + mode);
            return mode;
        } catch (RemoteException e) {
            VLog.e(TAG, "getBreathingLightOpenMode Dead object in ping", e);
            return -1;
        }
    }

    public void setBreathingLightOpenMode(int mode) {
        VLog.d(TAG, "++++++setBreathingLightOpenMode, mode=" + mode);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setBreathingLightOpenMode service null");
            return;
        }
        try {
            service.setBreathingLightOpenMode(mode);
        } catch (RemoteException e) {
            VLog.e(TAG, "setBreathingLightOpenMode Dead object in ping", e);
        }
    }

    public void setEffectiveStartTime(int startTimeHour, int startTimeMinute) {
        VLog.d(TAG, "++++++setEffectiveStartTime, startTimeHour=" + startTimeHour + " startTimeMinute=" + startTimeMinute);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setEffectiveStartTime service null");
            return;
        }
        try {
            service.setEffectiveStartTime(startTimeHour, startTimeMinute);
        } catch (RemoteException e) {
            VLog.e(TAG, "setEffectiveStartTime Dead object in ping", e);
        }
    }

    public void setEffectiveEndTime(int endTimeHour, int endTimeMinute) {
        VLog.d(TAG, "++++++setEffectiveEndTime, endTimeHour=" + endTimeHour + " endTimeMinute=" + endTimeMinute);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setEffectiveEndTime service null");
            return;
        }
        try {
            service.setEffectiveEndTime(endTimeHour, endTimeMinute);
        } catch (RemoteException e) {
            VLog.e(TAG, "setEffectiveEndTime Dead object in ping", e);
        }
    }

    public int[] getEffectiveStartTime() {
        VLog.d(TAG, "++++++getEffectiveStartTime");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getEffectiveStartTime service null");
            return null;
        }
        try {
            return service.getEffectiveStartTime();
        } catch (RemoteException e) {
            VLog.e(TAG, "getEffectiveStartTime Dead object in ping", e);
            return null;
        }
    }

    public int[] getEffectiveEndTime() {
        VLog.d(TAG, "++++++getEffectiveEndTime");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getEffectiveEndTime service null");
            return null;
        }
        try {
            return service.getEffectiveEndTime();
        } catch (RemoteException e) {
            VLog.e(TAG, "getEffectiveEndTime Dead object in ping", e);
            return null;
        }
    }

    public void setContactGroups(List<Long> groups) {
        long[] array;
        VLog.d(TAG, "++++++setContactGroups, " + (groups == null ? "null" : groups.toString()));
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setContactGroups service null");
            return;
        }
        try {
            if (groups == null) {
                array = new long[0];
            } else {
                array = new long[groups.size()];
                for (int i = 0; i < groups.size(); i++) {
                    array[i] = groups.get(i).longValue();
                }
            }
            service.setContactGroups(array);
        } catch (RemoteException e) {
            VLog.e(TAG, "setContactGroups Dead object in ping", e);
        }
    }

    public List<Long> getContactGroups() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getContactGroups service null");
            return null;
        }
        try {
            long[] array = service.getContactGroups();
            if (array == null) {
                return null;
            }
            ArrayList<Long> list = new ArrayList<>();
            for (long element : array) {
                list.add(Long.valueOf(element));
            }
            VLog.d(TAG, "++++++getContactGroups, " + list.toString());
            return list;
        } catch (RemoteException e) {
            VLog.e(TAG, "getContactGroups Dead object in ping", e);
            return null;
        }
    }

    public void setNotificationAppList(int flag, List<String> appList) {
        VLog.d(TAG, "++++++setNotificationAppList, flag=" + flag + " list=" + (appList == null ? "null" : appList.toString()));
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setNotificationAppList service null");
            return;
        }
        try {
            service.setNotificationAppList(flag, appList);
        } catch (RemoteException e) {
            VLog.e(TAG, "setNotificationAppList Dead object in ping", e);
        }
    }

    public int getNotificationAppListFlag() {
        VLog.d(TAG, "++++++getNotificationAppListFlag");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getNotificationAppListFlag service null");
            return -1;
        }
        try {
            return service.getNotificationAppListFlag();
        } catch (RemoteException e) {
            VLog.e(TAG, "getNotificationAppListFlag Dead object in ping", e);
            return -1;
        }
    }

    public List<String> getNotificationAppList() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getNotificationAppList service null");
            return null;
        }
        try {
            List<String> list = service.getNotificationAppList();
            VLog.d(TAG, "++++++getNotificationAppList, " + (list == null ? "null" : list.toString()));
            return list;
        } catch (RemoteException e) {
            VLog.e(TAG, "getNotificationAppList Dead object in ping", e);
            return null;
        }
    }

    public void setMediaAppList(int flag, List<String> appList) {
        VLog.d(TAG, "++++++setMediaAppList, flag= " + flag + " list=" + (appList == null ? "null" : appList.toString()));
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setMediaAppList service null");
            return;
        }
        try {
            service.setMediaAppList(flag, appList);
        } catch (RemoteException e) {
            VLog.e(TAG, "setMediaAppList Dead object in ping", e);
        }
    }

    public int getMediaAppListFlag() {
        VLog.d(TAG, "++++++getMediaAppListFlag");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getMediaAppListFlag service null");
            return -1;
        }
        try {
            return service.getMediaAppListFlag();
        } catch (RemoteException e) {
            VLog.e(TAG, "getMediaAppListFlag Dead object in ping", e);
            return -1;
        }
    }

    public List<String> getMediaAppList() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getMediaAppList service null");
            return null;
        }
        try {
            List<String> list = service.getMediaAppList();
            VLog.d(TAG, "++++++getMediaAppList, " + (list == null ? "null" : list.toString()));
            return list;
        } catch (RemoteException e) {
            VLog.e(TAG, "getMediaAppList Dead object in ping", e);
            return null;
        }
    }

    public void setMediaLightStyle(int level) {
        VLog.d(TAG, "++++++setMediaLightStyle, level=" + level);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setMediaLightStyle service null");
            return;
        }
        try {
            service.setMediaLightStyle(level);
        } catch (RemoteException e) {
            VLog.e(TAG, "setMediaLightStyle Dead object in ping", e);
        }
    }

    public int getCurrentMediaLightStyle() {
        VLog.d(TAG, "++++++getCurrentMediaLightStyle");
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getCurrentMediaLightStyle service null");
            return -1;
        }
        try {
            return service.getCurrentMediaLightStyle();
        } catch (RemoteException e) {
            VLog.e(TAG, "getCurrentMediaLightStyle Dead object in ping", e);
            return -1;
        }
    }

    public List<String> getMediaSupportList() {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getMediaAppList service null");
            return null;
        }
        try {
            List<String> list = service.getMediaAllSupportAppList();
            VLog.d(TAG, "++++++getMediaSupportList, " + (list == null ? "null" : list.toString()));
            return list;
        } catch (RemoteException e) {
            VLog.e(TAG, "getMediaAppList Dead object in ping", e);
            return null;
        }
    }

    public List<Integer> getSceneSupportColors(int lightType, int type, int subType) {
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getSceneSupportColors service null");
            return null;
        }
        try {
            int[] array = service.getSceneSupportColors(lightType, type, subType);
            ArrayList<Integer> list = new ArrayList<>();
            for (int element : array) {
                list.add(Integer.valueOf(element));
            }
            VLog.d(TAG, "++++++getSceneSupportColors, lightType=" + lightType + " type=" + type + " subType=" + subType + list.toString());
            return list;
        } catch (RemoteException e) {
            VLog.e(TAG, "getSceneSupportColors Dead object in ping", e);
            return null;
        }
    }

    public int getSceneEffectType(int lightType) {
        VLog.d(TAG, "++++++getSceneEffectType, lightType=" + lightType);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getSceneEffectType service null");
            return -1;
        }
        try {
            int ret = service.getSceneEffectType(lightType);
            VLog.d(TAG, "++++++getSceneEffectType, lightType=" + lightType + " ret=" + ret);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "getSceneEffectType Dead object in ping", e);
            return -1;
        }
    }

    public int getSceneEffectSubType(int lightType, int type) {
        VLog.d(TAG, "++++++getSceneEffectSubType, lightType=" + lightType + " type=" + type);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getSceneEffectSubType service null");
            return -1;
        }
        try {
            int ret = service.getSceneEffectSubType(lightType, type);
            VLog.d(TAG, "++++++getSceneEffectSubType, lightType=" + lightType + " type=" + type + " ret=" + ret);
            return ret;
        } catch (RemoteException e) {
            VLog.e(TAG, "getSceneEffectSubType Dead object in ping", e);
            return -1;
        }
    }

    public int getSceneSelectColor(int lightType, int type, int subType) {
        VLog.d(TAG, "++++++getSceneSelectColor, lightType=" + lightType + " type=" + type + " subType=" + subType);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "getSceneSelectColor service null");
            return -1;
        }
        try {
            return service.getSceneSelectColor(lightType, type, subType);
        } catch (RemoteException e) {
            VLog.e(TAG, "getSceneSelectColor Dead object in ping", e);
            return -1;
        }
    }

    public void setEffectType(int lightType, int type) {
        VLog.d(TAG, "++++++setEffectType, lightType=" + lightType + " type=" + type);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setEffectType service null");
            return;
        }
        try {
            service.setEffectType(lightType, type);
        } catch (RemoteException e) {
            VLog.e(TAG, "setEffectType Dead object in ping", e);
        }
    }

    public void setEffectSubType(int lightType, int type, int subtype) {
        VLog.d(TAG, "++++++setEffectSubType, lightType=" + lightType + " type=" + type + " subtype=" + subtype);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setEffectType service null");
            return;
        }
        try {
            service.setEffectSubType(lightType, type, subtype);
        } catch (RemoteException e) {
            VLog.e(TAG, "setEffectType Dead object in ping", e);
        }
    }

    public void setSceneCollectColor(int lightType, int type, int subType, int colorIndex) {
        VLog.d(TAG, "++++++setSceneCollectColor, lightType=" + lightType + " type=" + type + " subtype=" + subType + " colorIndex=" + colorIndex);
        IVivoLightManager service = getService();
        if (service == null) {
            VLog.e(TAG, "setSceneCollectColor service null");
            return;
        }
        try {
            service.setSceneCollectColor(lightType, type, subType, colorIndex);
        } catch (RemoteException e) {
            VLog.e(TAG, "setSceneCollectColor Dead object in ping", e);
        }
    }

    public boolean registerVivoLightObserver(VivoLightObserver observer) {
        VLog.d(TAG, "++++++registerVivoLightObserver");
        if (observer == null) {
            VLog.e(TAG, "observer is null, do nothing");
            return false;
        }
        synchronized (this.mLock) {
            int index = findVivoLightObserverListenerLocked(observer);
            if (index < 0) {
                VLog.d(TAG, "Begin register observer");
                this.mVivoLightObservers.add(observer);
                registerCallbackIfNeededLocked();
                return true;
            }
            VLog.d(TAG, "Already register observer");
            return false;
        }
    }

    private int findVivoLightObserverListenerLocked(VivoLightObserver observer) {
        int numListeners = this.mVivoLightObservers.size();
        for (int i = 0; i < numListeners; i++) {
            if (this.mVivoLightObservers.get(i) == observer) {
                return i;
            }
        }
        return -1;
    }

    private void registerCallbackIfNeededLocked() {
        if (this.mCallback == null) {
            IVivoLightManager service = getService();
            if (service == null) {
                VLog.e(TAG, "no get callback service");
                return;
            }
            this.mCallback = new LightChangeCallback();
            try {
                VLog.d(TAG, "Register service callback");
                service.registerLightChangeCallback(this.mCallback);
            } catch (RemoteException ex) {
                VLog.e(TAG, "Dead object in ping", ex);
                this.mCallback = null;
            }
        }
    }

    public boolean unregisterVivoLightObserver(VivoLightObserver observer) {
        VLog.d(TAG, "++++++unregisterVivoLightObserver");
        if (observer == null) {
            VLog.d(TAG, "observer is null, do nothing");
            return false;
        }
        VLog.d(TAG, "unRegister observer");
        synchronized (this.mLock) {
            this.mVivoLightObservers.remove(observer);
            if (this.mVivoLightObservers.size() != 0) {
                return false;
            }
            unregisterCallbackIfNeededLocked();
            return true;
        }
    }

    private void unregisterCallbackIfNeededLocked() {
        if (this.mCallback != null) {
            IVivoLightManager service = getService();
            if (service == null) {
                VLog.e(TAG, "cant get IVivoLightManager instance");
                this.mCallback = null;
                return;
            }
            try {
                VLog.d(TAG, "register service callback");
                service.unregisterLightChangeCallback(this.mCallback);
            } catch (RemoteException ex) {
                VLog.e(TAG, "Dead object in ping", ex);
            }
            this.mCallback = null;
        }
    }

    public void unregisterVivoLightObserverSlightly(VivoLightObserver observer) {
        VLog.d(TAG, "unregisterVivoLightObserverSlightly");
        if (observer == null) {
            VLog.d(TAG, "observer is null, do nothing");
            return;
        }
        VLog.d(TAG, "unRegister observer Slightly");
        synchronized (this.mLock) {
            this.mVivoLightObservers.remove(observer);
        }
    }

    private final class LightChangeCallback extends ILightChangeCallback.Stub {
        private LightChangeCallback() {
        }

        public void onLightStateChange(int lightType) {
            VLog.d(VivoLightManager.TAG, "service callback this ");
            Message message = VivoLightManager.this.mLightHandler.obtainMessage();
            message.what = 1;
            message.arg1 = lightType;
            VivoLightManager.this.mLightHandler.removeMessages(1);
            VivoLightManager.this.mLightHandler.sendMessage(message);
        }
    }

    private class LightHandler extends Handler {
        LightHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            int what = msg.what;
            VLog.d(VivoLightManager.TAG, "receive message what=" + what);
            switch (what) {
                case 1:
                    VivoLightManager.this.notifyLightChange(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyLightChange(int lightType) {
        synchronized (this.mLock) {
            Iterator<VivoLightObserver> it = this.mVivoLightObservers.iterator();
            while (it.hasNext()) {
                VivoLightObserver mVivoLightObserver = it.next();
                mVivoLightObserver.onLightStateChange(lightType);
            }
        }
    }
}
