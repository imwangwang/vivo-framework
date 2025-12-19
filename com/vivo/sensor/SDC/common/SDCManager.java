package com.vivo.sensor.SDC.common;

import android.content.Context;
import android.os.SystemProperties;
import com.vivo.sensor.common.RoBuild;
import com.vivo.sensor.common.SElog;
import com.vivo.sensor.common.VivoSensorOps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes.dex */
public class SDCManager {
    public static final String EventAlive = "F332|10010";
    public static final String EventAllDisturb = "F332|10029";
    public static final String EventAppJump = "F332|10038";
    public static final String EventCameraWorkState = "F332|10004";
    public static final String EventFoldForm = "F332|10036";
    public static final String EventFoldStatus = "F332|10031";
    public static final String EventFoldUseScene = "F332|10032";
    public static final String EventGameGyroSettings = "F332|10042";
    public static final String EventMagScreen = "F332|10008";
    public static final String EventMagUserBehaviour = "F332|10030";
    public static final String EventMotion = "F332|10005";
    public static final String EventPrimeDisturb = "F332|10028";
    public static final String EventRaiseUp = "F332|10021";
    public static final String EventSarCalibration = "F332|10025";
    public static final String EventSarDistance = "F332|10026";
    public static final String EventSarInvalid = "F332|10027";
    public static final String EventStepCounter = "F332|10011";
    public static final String EventWakeLockTime = "F332|10017";
    public static final String MoudleId = "F332";
    private static final String TAG = "SDCManager";
    private static Context mContext;
    private static SDCManager sInstance;
    private static VivoSensorOps mOps = null;
    private static boolean SDC_DEBUG = SystemProperties.get("persist.vivo.sensor.sdc.debug", "0").equals("1");
    public static final String EventLuxBrightUseTime = "F332|10001";
    public static final String EventBrightChange = "F332|10002";
    public static final String EventSensorHubCrash = "F332|10006";
    public static final String EventDropDepth = "F332|10007";
    public static final String EventProx = "F332|10012";
    public static final String EventAccel = "F332|10013";
    public static final String EventLight = "F332|10014";
    public static final String EventMagnetic = "F332|10015";
    public static final String EventIndependentCurve = "F332|10016";
    public static final String EventCallingStatus = "F332|10018";
    public static final String EventSceneBrightnessChange = "F332|10033";
    public static final String EventNormalGyroCali = "F332|10034";
    public static final String EventGameGyroCali = "F332|10035";
    public static final String EventUserCurve = "F332|10037";
    public static final String EventProxCover = "F332|10039";
    public static final String EventSensorhubInfo = "F332|10040";
    public static final String EventProxScene = "F332|10041";
    private static ArrayList<String> EuropeEventIdList = new ArrayList<>(Arrays.asList(EventLuxBrightUseTime, EventBrightChange, EventSensorHubCrash, EventDropDepth, EventProx, EventAccel, EventLight, EventMagnetic, EventIndependentCurve, EventCallingStatus, EventSceneBrightnessChange, EventNormalGyroCali, EventGameGyroCali, EventUserCurve, EventProxCover, EventSensorhubInfo, EventProxScene));

    public static SDCManager getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SDCManager.class) {
                if (sInstance == null) {
                    sInstance = new SDCManager(context);
                }
            }
        }
        return sInstance;
    }

    private SDCManager(Context context) {
        mContext = context;
        mOps = VivoSensorOps.getExternalImpl();
    }

    public boolean isDebug() {
        return SDC_DEBUG;
    }

    public void singleEvent(String eventId, long startTime, long duration, Map params) {
        try {
            try {
                if (mOps != null && params != null && params.size() > 0 && !RoBuild.isDemoMode() && RoBuild.isReportBuiredPoint()) {
                    if ((RoBuild.isIndia() || RoBuild.isEurope()) && !isEuropeEventId(eventId)) {
                        return;
                    }
                    mOps.singleEvent(MoudleId, eventId, startTime, duration, params);
                    if (isDebug()) {
                        SElog.e(TAG, "singleEvent ID = " + eventId + "; param = " + params);
                    }
                } else {
                    SElog.e(TAG, "Don't support");
                }
            } catch (Exception e) {
                e = e;
                SElog.e(TAG, "Exception = " + e);
            }
        } catch (Exception e2) {
            e = e2;
        }
    }

    private boolean isEuropeEventId(String eventId) {
        Iterator<String> it = EuropeEventIdList.iterator();
        while (it.hasNext()) {
            String europe = it.next();
            if (europe.equals(eventId)) {
                return true;
            }
        }
        return false;
    }
}
