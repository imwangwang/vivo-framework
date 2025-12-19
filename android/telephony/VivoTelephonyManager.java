package android.telephony;

import android.app.PendingIntent;
import android.content.Context;
import android.os.Binder;
import android.os.Bundle;
import android.os.FtBuild;
import android.os.IBinder;
import android.os.IRemoteCallback;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.telephony.IVivoTelephony;
import com.android.internal.os.BackgroundThread;
import com.android.internal.telephony.IIntegerConsumer;
import com.android.internal.telephony.ITelephony;
import com.android.internal.telephony.VivoTelephonyApiParams;
import com.android.internal.util.FunctionalUtils;
import com.vivo.rms.common.RefreshRateRequester;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import vivo.util.VRlog;

/* loaded from: classes.dex */
public final class VivoTelephonyManager {
    public static final String ACTION_VIVO_SERVICE_PROVIDERS_UPDATED = "android.telephony.action.VIVO_SERVICE_PROVIDERS_UPDATED";
    public static final int DUAL_DATA_ERROR_DATA_NOT_ENOUGH = -10;
    public static final int DUAL_DATA_ERROR_DEVICE_NOT_SUPPORT = -5;
    public static final int DUAL_DATA_ERROR_FORBID_IN_DATAMONITOR = -11;
    public static final int DUAL_DATA_ERROR_GET_SUBSIMSUBID_FAIL = -6;
    public static final int DUAL_DATA_ERROR_HIGH_TEMPERTURE = -13;
    public static final int DUAL_DATA_ERROR_INCALL = -9;
    public static final int DUAL_DATA_ERROR_IN_SMART_CARD = -16;
    public static final int DUAL_DATA_ERROR_LOW_SIGNAL = -14;
    public static final int DUAL_DATA_ERROR_NOT_DSDA = -4;
    public static final int DUAL_DATA_ERROR_NO_IN_ALLOW_LIST = -3;
    public static final int DUAL_DATA_ERROR_OTHER_REASON = -7;
    public static final int DUAL_DATA_ERROR_OVERDUE = -12;
    public static final int DUAL_DATA_ERROR_SAME_CELL = -8;
    public static final int DUAL_DATA_ERROR_TX_SHARING = -15;
    public static final int DUAL_DATA_ERROR_UNSPECIFIED = -1;
    public static final int DUAL_DATA_ERROR_USERSWITCH_DISABLE = -2;
    public static final int ERROR_MOBILE_NETWORK_QUALITY_BAD = -2;
    public static final int ERROR_MOBILE_NETWORK_QUALITY_BAD_OVERDUE = -3;
    public static final int ERROR_MOBILE_NETWORK_QUALITY_BAD_SPEED_LIMIT = -4;
    public static final int ERROR_UNSPECIFIED = -1;
    public static final String EXTRA_VIVO_DATA_SPN = "android.telephony.extra.VIVO_DATA_SPN";
    public static final String EXTRA_VIVO_PLMN = "android.telephony.extra.VIVO_PLMN";
    public static final String EXTRA_VIVO_SHOW_PLMN = "android.telephony.extra.VIVO_SHOW_PLMN";
    public static final String EXTRA_VIVO_SHOW_SPN = "android.telephony.extra.VIVO_SHOW_SPN";
    public static final String EXTRA_VIVO_SPN = "android.telephony.extra.VIVO_SPN";
    public static final boolean IS_NOT_GDPR_MODEL = true;
    public static final int MULTI_NW_SUPPORT_DUAL_MOBILE_DATA = 2;
    public static final int MULTI_NW_SUPPORT_NONE = 0;
    public static final int MULTI_NW_SUPPORT_SINGLE_MOBILE_DATA = 1;
    public static final String PROPERTY_RADIO_DSDA_STATE = "vendor.radio.dsda.state";
    public static final int RESULT_CODE_ERROR_NOT_ALLOWED = -3;
    public static final int RESULT_CODE_ERROR_PARAM_INVALID = -2;
    public static final int RESULT_CODE_ERROR_UNSPECIFIED = -1;
    public static final int RESULT_CODE_SUCCESS = 0;
    public static final int SATELLITE_ERROR_INVALID_ARGUMENTS = -3;
    public static final int SATELLITE_ERROR_MODEM_ERROR = -4;
    public static final int SATELLITE_ERROR_NOT_SUPPORTED = -2;
    public static final int SATELLITE_ERROR_TIMEOUT = -5;
    public static final int SATELLITE_ERROR_UNSPECIFIED = -1;
    public static final int SATELLITE_INDEX_BD = 2;
    public static final int SATELLITE_INDEX_TT = 1;
    public static final int SATELLITE_SUCCESS = 0;
    public static final int SCENARIO_MUSEUM_MINI_PROGRAM_ENTER = 1;
    public static final int SCENARIO_MUSEUM_MINI_PROGRAM_EXIT = 2;
    public static final int SCENEID_DEFAULT = 0;
    public static final int SCENEID_GAME_ACC = 2;
    public static final int SCENEID_VIDEO_CALL = 1;
    public static final int SCENE_ELEVATOR = 8;
    public static final int SCENE_HIGHSPEED = 2;
    public static final int SCENE_NORMAL = 0;
    public static final int SCENE_PLANED = 4;
    public static final int SCENE_SUBWAY = 1;
    public static final int SCENE_TUNNEL = 16;
    public static final int SIM_POWER_STATE_EXECUTING_SIM_OFF = 10;
    public static final int SIM_POWER_STATE_EXECUTING_SIM_ON = 11;
    public static final int SIM_POWER_STATE_SIM_OFF = 10;
    public static final int SIM_POWER_STATE_SIM_ON = 11;
    private static final String TAG = "VivoTelephonyManager";
    public static final int VIVO_DATA_SPEED_INVALID = -1;
    public static final int VIVO_DATA_SPEED_LIMIT = 1;
    public static final int VIVO_DATA_SPEED_LIMIT_WITH_SMS = 2;
    public static final int VIVO_DATA_SPEED_UNLIMIT = 0;
    public static final int VIVO_MSG_AIR_TICKET = 3;
    public static final String VIVO_MSG_AIR_TICKET_EXTRA_DEST_CITY = "dest_city";
    public static final String VIVO_MSG_AIR_TICKET_EXTRA_SMS_ID = "sms_id";
    public static final int VIVO_MSG_RECHARGE = 2;
    public static final int VIVO_MSG_ROAMING_MESSAGE = 5;
    public static final String VIVO_MSG_ROAMING_SMS_TYPE = "roaming_sms_type";
    public static final int VIVO_MSG_SPEED_LIMIT = 1;
    public static final String VIVO_MSG_SPEED_LIMIT_EXTRA_IS_OPERATOR_NUMBER = "is_operator_number";
    public static final String VIVO_MSG_SPEED_LIMIT_EXTRA_SMS_ID = "sms_id";
    public static final String VIVO_TELEPHONY_SERVICE = "vivo_telephony_service";
    public static final int WIFI_USE_MOBILE_ERROR_DEVICE_NOT_SUPPORT = -3;
    public static final int WIFI_USE_MOBILE_ERROR_FORBID_IN_DATAMONITOR = -8;
    public static final int WIFI_USE_MOBILE_ERROR_HIGH_TEMPERTURE = -7;
    public static final int WIFI_USE_MOBILE_ERROR_LOW_SIGNAL = -6;
    public static final int WIFI_USE_MOBILE_ERROR_NOT_IN_WIFI = -2;
    public static final int WIFI_USE_MOBILE_ERROR_OTHER_REASON = -4;
    public static final int WIFI_USE_MOBILE_ERROR_OVERDUE = -5;
    public static final int WIFI_USE_MOBILE_ERROR_UNSPECIFIED = -1;
    private static VivoTelephonyManager mVivoTelephonyManager;
    private Context mContext;
    public static final boolean IS_MTK_PLATFORM = FtBuild.isMTKPlatform();
    public static final boolean IS_QCOM_PLATFORM = FtBuild.isQCOMPlatform();
    public static final boolean IS_SAMSUNG_PLATFORM = FtBuild.isSamsungPlatform();
    public static final boolean IS_UNISOC_PLATFORM = FtBuild.isUnisocPlatform();
    public static final boolean IS_VOS = "vos".equals(FtBuild.getOsName());
    private static IVivoTelephony sIVivoTelephony = null;
    private static ITelephony sITelephony = null;
    private static final Object sCacheLock = new Object();
    private static final DeathRecipient sServiceDeath = new DeathRecipient();

    public static VivoTelephonyManager getInstance(Context context) {
        if (mVivoTelephonyManager == null) {
            synchronized (VivoTelephonyManager.class) {
                if (mVivoTelephonyManager == null) {
                    mVivoTelephonyManager = new VivoTelephonyManager(context);
                }
            }
        }
        return mVivoTelephonyManager;
    }

    private VivoTelephonyManager(Context context) {
        this.mContext = context;
    }

    private IVivoTelephony getVivoTelephony() {
        if (sIVivoTelephony == null) {
            IVivoTelephony temp = IVivoTelephony.Stub.asInterface(ServiceManager.getService(VIVO_TELEPHONY_SERVICE));
            synchronized (sCacheLock) {
                if (sIVivoTelephony == null && temp != null) {
                    try {
                        sIVivoTelephony = temp;
                        sIVivoTelephony.asBinder().linkToDeath(sServiceDeath, 0);
                    } catch (Exception e) {
                        sIVivoTelephony = null;
                    }
                }
            }
        }
        return sIVivoTelephony;
    }

    private ITelephony getTelephony() {
        if (sITelephony == null) {
            ITelephony temp = ITelephony.Stub.asInterface(ServiceManager.getService("phone"));
            synchronized (sCacheLock) {
                if (sITelephony == null && temp != null) {
                    try {
                        sITelephony = temp;
                        sITelephony.asBinder().linkToDeath(sServiceDeath, 0);
                    } catch (Exception e) {
                        sITelephony = null;
                    }
                }
            }
        }
        return sITelephony;
    }

    public String getEidInternal(int slotIndex) {
        ITelephony telephony = getTelephony();
        if (telephony == null) {
            VRlog.e(TAG, "getEidInternal vivo telephony is null");
            return null;
        }
        try {
            VivoTelephonyApiParams param = new VivoTelephonyApiParams("API_TAG_getEidInternal");
            param.put("slotId", Integer.valueOf(slotIndex));
            VivoTelephonyApiParams ret = telephony.vivoTelephonyApi(param);
            return ret.getAsString("result");
        } catch (Exception e) {
            VRlog.e(TAG, "getEidInternal err: " + e.getMessage());
            return null;
        }
    }

    public void registerGetDeviceIdDoneCallback(int slotId, IGetDeviceIdDoneCallback callback) {
        IVivoTelephony telephony = getVivoTelephony();
        if (telephony == null) {
            Rlog.e(TAG, "registerGetDeviceIdDoneCallback IVivoTelephony is null");
            return;
        }
        try {
            telephony.registerGetDeviceIdDoneCallback(slotId, callback);
        } catch (Exception e) {
            Rlog.e(TAG, "registerGetDeviceIdDoneCallback err: " + e.getMessage());
        }
    }

    public void unregisterGetDeviceIdDoneCallback(int slotId, IGetDeviceIdDoneCallback callback) {
        IVivoTelephony telephony = getVivoTelephony();
        if (telephony == null) {
            Rlog.e(TAG, "unregisterGetDeviceIdDoneCallback IVivoTelephony is null");
            return;
        }
        try {
            telephony.unregisterGetDeviceIdDoneCallback(slotId, callback);
        } catch (Exception e) {
            Rlog.e(TAG, "unregisterGetDeviceIdDoneCallback err: " + e.getMessage());
        }
    }

    private static class DeathRecipient implements IBinder.DeathRecipient {
        private DeathRecipient() {
        }

        @Override // android.os.IBinder.DeathRecipient
        public void binderDied() {
            VivoTelephonyManager.resetServiceCache();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void resetServiceCache() {
        synchronized (sCacheLock) {
            if (sIVivoTelephony != null) {
                sIVivoTelephony.asBinder().unlinkToDeath(sServiceDeath, 0);
                sIVivoTelephony = null;
            }
            if (sITelephony != null) {
                sITelephony.asBinder().unlinkToDeath(sServiceDeath, 0);
                sITelephony = null;
            }
        }
    }

    public static String encryptString(String message) throws UnsupportedEncodingException {
        if (message == null) {
            return "null";
        }
        byte[] textByte = null;
        try {
            textByte = message.getBytes("UTF-8");
        } catch (Exception e) {
            Rlog.d(TAG, "encryptString: e=" + e);
        }
        if (textByte == null) {
            return "";
        }
        return Base64.getEncoder().encodeToString(textByte);
    }

    public ServiceState getVivoServiceState() {
        return getVivoServiceState(getLocationData());
    }

    public ServiceState getVivoServiceState(int includeLocationData) {
        return getVivoServiceStateForSubscriber(getSubId(), includeLocationData != 2, includeLocationData == 0);
    }

    public ServiceState getVivoServiceStateForSubscriber(int subId) {
        return getVivoServiceStateForSubscriber(subId, false, false);
    }

    public ServiceState getVivoServiceStateForSubscriber(int subId, boolean renounceFineLocationAccess, boolean renounceCoarseLocationAccess) {
        try {
            IVivoTelephony vivoService = getVivoTelephony();
            if (vivoService != null) {
                return vivoService.getVivoServiceStateForSubscriber(subId, renounceFineLocationAccess, renounceCoarseLocationAccess, getOpPackageName(), getAttributionTag());
            }
            return null;
        } catch (Exception e) {
            Rlog.e(TAG, "Error calling IVivoTelephony#getVivoServiceStateForSubscriber", e);
            return null;
        }
    }

    private int getSubId() {
        return SubscriptionManager.getDefaultSubscriptionId();
    }

    private String getOpPackageName() {
        if (this.mContext != null) {
            return this.mContext.getOpPackageName();
        }
        IVivoTelephony vivoTelephony = getVivoTelephony();
        if (vivoTelephony == null) {
            return null;
        }
        try {
            return vivoTelephony.getCurrentPackageName();
        } catch (RemoteException e) {
            return null;
        } catch (NullPointerException e2) {
            return null;
        }
    }

    private String getAttributionTag() {
        if (this.mContext != null) {
            return this.mContext.getAttributionTag();
        }
        return null;
    }

    private int getLocationData() {
        boolean renounceCoarseLocation = getRenouncedPermissions().contains("android.permission.ACCESS_COARSE_LOCATION");
        boolean renounceFineLocation = getRenouncedPermissions().contains("android.permission.ACCESS_FINE_LOCATION");
        if (renounceCoarseLocation) {
            return 0;
        }
        if (renounceFineLocation) {
            return 1;
        }
        return 2;
    }

    private Set<String> getRenouncedPermissions() {
        if (this.mContext != null) {
            return this.mContext.getAttributionSource().getRenouncedPermissions();
        }
        return Collections.emptySet();
    }

    public int invokeOemRilRequestRaw(byte[] oemReq, byte[] oemResp) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony != null) {
                return telephony.invokeOemRilRequestRaw(oemReq, oemResp);
            }
            return -1;
        } catch (RemoteException e) {
            return -1;
        } catch (NullPointerException e2) {
            return -1;
        }
    }

    public int invokeOemRilRequestRawBySlot(int slotId, byte[] oemReq, byte[] oemResp) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony != null) {
                return telephony.invokeOemRilRequestRawBySlot(slotId, oemReq, oemResp);
            }
            return -1;
        } catch (RemoteException e) {
            return -1;
        } catch (NullPointerException e2) {
            return -1;
        }
    }

    public String getCustomOperatorNameForEsim(int slotId, String operatorNumeric) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony != null) {
                return telephony.getCustomOperatorNameForEsim(slotId, operatorNumeric);
            }
            return "";
        } catch (Exception e) {
            VRlog.e(TAG, "getCustomOperatorNameForEsim err: " + e.getMessage());
            return "";
        }
    }

    public void notifySpeedLimitMessage(int subid, long arriveTime, boolean isOperatorNumber, String inComingNumber, String messageContext) {
        Rlog.d(TAG, "incoming speed limit msg");
        try {
            getVivoTelephony().notifySpeedLimitMessage(subid, arriveTime, isOperatorNumber, inComingNumber, messageContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getSpeedLimitStatus(int subid) {
        Rlog.d(TAG, "getSpeedLimitStatus");
        try {
            return getVivoTelephony().getSpeedLimitStatus(subid);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean notifySpecialMessage(int type, int subid, long arriveTime, String inComingNumber, Bundle extraInfo) {
        Rlog.d(TAG, "incoming special msg");
        try {
            getVivoTelephony().notifySpecialMessage(type, subid, arriveTime, inComingNumber, extraInfo);
            return true;
        } catch (Exception e) {
            VRlog.e(TAG, "notifySpecialMessage exception: " + e.getMessage());
            return false;
        }
    }

    public int getMutilNetworkCapability() {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "getMutilNetworkCapability telephony null");
                return 0;
            }
            return telephony.getMutilNetworkCapability();
        } catch (Exception e) {
            VRlog.e(TAG, "getMutilNetworkCapability err: " + e.getMessage());
            return 0;
        }
    }

    public int getCurProcDefDataUsableInWifi() {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "getCurProcDefDataUsableInWifi telephony null");
                return -1;
            }
            return telephony.getDefDataUsableInWifi(getOpPackageName());
        } catch (Exception e) {
            VRlog.e(TAG, "getCurProcDefDataUsableInWifi err: " + e.getMessage());
            return -1;
        }
    }

    public int getCurProcDualDataUsable() {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "getCurProcDualDataUsable telephony null");
                return -1;
            }
            return telephony.getDsdaDualDataUsable(getOpPackageName());
        } catch (Exception e) {
            VRlog.e(TAG, "getCurProcDualDataUsable err: " + e.getMessage());
            return -1;
        }
    }

    public void setIsUserSubSIMSwitchOn(boolean switchState) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.setIsUserSubSIMSwitchOn(switchState);
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
        }
    }

    public void addPackageNameToSubSIMAllowList(String packageName) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.addPackageNameToSubSIMAllowList(packageName);
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
        }
    }

    public void addPackageNamesToSubSIMAllowList(String[] packageNames) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.addPackageNamesToSubSIMAllowList(packageNames);
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
        }
    }

    public void removePackageNameFromSubSIMAllowList(String packageName) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.removePackageNameFromSubSIMAllowList(packageName);
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
        }
    }

    public void removePackageNamesFromSubSIMAllowList(String[] packageNames) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.removePackageNamesFromSubSIMAllowList(packageNames);
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
        }
    }

    public boolean getIsUserSubSIMSwitchOn() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getIsUserSubSIMSwitchOn();
            }
            return false;
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
            return false;
        }
    }

    public List<String> getSubSIMAllowList() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getSubSIMAllowList();
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getDsdaDualDataUsable: " + e.toString());
        }
        return new ArrayList();
    }

    public void resetAllSubSIMSettings() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.resetAllSubSIMSettings();
            }
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in resetAllSubSIMSettings: " + e.toString());
        }
    }

    public int startUsingMobile(int sceneId) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "startUsingMobile telephony null");
                return -1;
            }
            return telephony.startUsingMobile(sceneId);
        } catch (Exception e) {
            VRlog.e(TAG, "startUsingMobile err: " + e.getMessage());
            return -1;
        }
    }

    public void stopUsingMobile() {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "stopUsingMobile telephony null");
            } else {
                telephony.stopUsingMobile();
            }
        } catch (Exception e) {
            VRlog.e(TAG, "stopUsingMobile err: " + e.getMessage());
        }
    }

    public int notifyAppInfoToSystem(Bundle bundle) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "notifyAppInfoToSystem telephony null");
                return -1;
            }
            return telephony.notifyAppInfoToSystem(getOpPackageName(), bundle);
        } catch (Exception e) {
            VRlog.e(TAG, "notifyAppInfoToSystem err: " + e.getMessage());
            return -1;
        }
    }

    public void sendDataStoreInfo(String dataInfo) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.sendDataStoreInfo(dataInfo);
            }
        } catch (Exception e) {
            Rlog.d(TAG, "sendDataStoreInfo err: " + e.toString());
        }
    }

    public int switchSatelliteState(int satelliteIndex, boolean on, boolean needSwitch) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "switchSatelliteState telephony null");
                return -1;
            }
            return telephony.switchSatelliteState(satelliteIndex, on, needSwitch);
        } catch (Exception e) {
            VRlog.e(TAG, "switchSatelliteState err: " + e.getMessage());
            return -1;
        }
    }

    public int setSatelliteSarDsi(boolean on, int dsi) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "setSatelliteSarDsi telephony null");
                return -1;
            }
            return telephony.setSatelliteSarDsi(on, dsi);
        } catch (Exception e) {
            VRlog.e(TAG, "setSatelliteSarDsi err: " + e.getMessage());
            return -1;
        }
    }

    public String sendSatelliteAtCommand(String[] atComand) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "sendSatelliteAtCommand telephony null");
                return "";
            }
            return telephony.sendSatelliteAtCommand(atComand);
        } catch (Exception e) {
            VRlog.e(TAG, "sendSatelliteAtCommand err: " + e.getMessage());
            return "";
        }
    }

    public Bundle querySatelliteSystemInfo(int type, Bundle bundle) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "querySatelliteSystemInfo telephony null");
                return null;
            }
            return telephony.querySatelliteSystemInfo(type, bundle);
        } catch (Exception e) {
            VRlog.e(TAG, "querySatelliteSystemInfo err: " + e.getMessage());
            return null;
        }
    }

    public void sendBeiDouCommonTextMessage(int subId, String[] receiveMobileList, String inputMsgByUser, PendingIntent sentIntent) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "sendBeiDouCommonTextMessage telephony null");
            } else {
                telephony.sendBDCommonTextMessage(getOpPackageName(), subId, receiveMobileList, inputMsgByUser, sentIntent);
            }
        } catch (Exception e) {
            VRlog.e(TAG, "sendBeiDouCommonTextMessage err: " + e.getMessage());
        }
    }

    public void sendBeiDouPositionTextMessage(int subId, String[] receiveMobileList, String inputMsgByUser, double longitude, double latitude, PendingIntent sentIntent) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "sendBeiDouPositionTextMessage telephony null");
            } else {
                telephony.sendBDPositionTextMessage(getOpPackageName(), subId, receiveMobileList, inputMsgByUser, longitude, latitude, sentIntent);
            }
        } catch (Exception e) {
            VRlog.e(TAG, "sendBeiDouPositionTextMessage err: " + e.getMessage());
        }
    }

    public void receiveBeiDouTextMessage(int subId, PendingIntent receiveIntent) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "receiveBeiDouTextMessage telephony null");
            } else {
                telephony.receiveBDTextMessage(getOpPackageName(), subId, receiveIntent);
            }
        } catch (Exception e) {
            VRlog.e(TAG, "receiveBeiDouTextMessage err: " + e.getMessage());
        }
    }

    public void changedSatelliteSate(int type, Bundle bundle) {
        try {
            IVivoTelephony telephony = getVivoTelephony();
            if (telephony == null) {
                VRlog.e(TAG, "changedSatelliteSate telephony null");
            } else {
                telephony.changedSatelliteSate(type, bundle);
            }
        } catch (Exception e) {
            VRlog.e(TAG, "changedSatelliteSate err: " + e.getMessage());
        }
    }

    public String sendMipcReqToDmf(int phoneId, int commandId) {
        return sendMipcReqToDmf(phoneId, commandId, RefreshRateRequester.FP_ARG2_FLAGS_MASK, "");
    }

    public String sendMipcReqToDmf(int phoneId, int commandId, int reservedInt) {
        return sendMipcReqToDmf(phoneId, commandId, reservedInt, "");
    }

    public String sendMipcReqToDmf(int phoneId, int commandId, int reservedInt, String reservedStr) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.sendMipcReqToDmf(phoneId, commandId, reservedInt, reservedStr);
            }
            return "";
        } catch (Exception e) {
            Rlog.d(TAG, "sendDataStoreInfo err: " + e.toString());
            return "";
        }
    }

    public String getSensorInfoWithLocation() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getSensorInfoWithLocation(getOpPackageName());
            }
            return "";
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getSensorInfoWithLocation: " + e.toString());
            return "";
        }
    }

    public int[] getNetworkSettings(int phoneid) {
        Rlog.d(TAG, "getNetworkSettings");
        try {
            return getVivoTelephony().getNetworkSettings(phoneid);
        } catch (Exception e) {
            VRlog.e(TAG, "getNetworkSettings exception: " + e.getMessage());
            int[] error = new int[13];
            Arrays.fill(error, -1);
            return error;
        }
    }

    public String getKernelNetInfo() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getKernelNetInfo(getOpPackageName());
            }
            return null;
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getKernelNetInfo: " + e.toString());
            return null;
        }
    }

    public int getCurrentAieScene() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getCurrentAieScene();
            }
            return 0;
        } catch (Exception e) {
            Rlog.d(TAG, "getCurrentAieScene err: " + e.toString());
            return 0;
        }
    }

    public long[] getSleepModeTime() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getSleepModeTime(getOpPackageName());
            }
            return null;
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getSleepModeTime: " + e.toString());
            return null;
        }
    }

    public String getModemQoeResult() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                return vivoTelephony.getModemQoeResult(getOpPackageName());
            }
            return "";
        } catch (RemoteException e) {
            Rlog.d(TAG, "Error in getModemQoeResult: " + e.toString());
            return "";
        }
    }

    public void setSimPowerStateForSlot(int slotIndex, int state, final Executor executor, final Consumer<Integer> callback) {
        try {
            if (state != 0 && state != 1) {
                runOnBackgroundThread(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        executor.execute(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda7
                            @Override // java.lang.Runnable
                            public final void run() {
                                consumer.accept(4);
                            }
                        });
                    }
                });
                VRlog.e(TAG, "setSimPowerStateForSlot Error state" + state);
                return;
            }
            if (executor != null && callback != null) {
                IVivoTelephony telephony = getVivoTelephony();
                if (telephony != null) {
                    telephony.setSimPowerStateForSlotWithCallback(slotIndex, state, new AnonymousClass1(executor, callback));
                } else {
                    runOnBackgroundThread(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda3
                        @Override // java.lang.Runnable
                        public final void run() {
                            executor.execute(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda6
                                @Override // java.lang.Runnable
                                public final void run() {
                                    consumer.accept(4);
                                }
                            });
                        }
                    });
                    VRlog.e(TAG, "setSimPowerStateForSlot telephony is null");
                }
                return;
            }
            runOnBackgroundThread(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    executor.execute(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            consumer.accept(4);
                        }
                    });
                }
            });
            VRlog.e(TAG, "setSimPowerStateForSlot executor or callback is null");
        } catch (Exception e) {
            runOnBackgroundThread(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    executor.execute(new Runnable() { // from class: android.telephony.VivoTelephonyManager$$ExternalSyntheticLambda5
                        @Override // java.lang.Runnable
                        public final void run() {
                            consumer.accept(4);
                        }
                    });
                }
            });
            VRlog.e(TAG, "Error calling IVivoTelephony#setSimPowerStateForSlot" + e.getMessage());
        }
    }

    /* renamed from: android.telephony.VivoTelephonyManager$1, reason: invalid class name */
    class AnonymousClass1 extends IIntegerConsumer.Stub {
        final /* synthetic */ Consumer val$callback;
        final /* synthetic */ Executor val$executor;

        AnonymousClass1(Executor executor, Consumer consumer) {
            this.val$executor = executor;
            this.val$callback = consumer;
        }

        public void accept(final int result) {
            Executor executor = this.val$executor;
            final Consumer consumer = this.val$callback;
            executor.execute(new Runnable() { // from class: android.telephony.VivoTelephonyManager$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    Binder.withCleanCallingIdentity(new FunctionalUtils.ThrowingRunnable() { // from class: android.telephony.VivoTelephonyManager$1$$ExternalSyntheticLambda1
                        public final void runOrThrow() {
                            consumer.accept(Integer.valueOf(i));
                        }
                    });
                }
            });
        }
    }

    private static void runOnBackgroundThread(Runnable r) {
        try {
            BackgroundThread.getExecutor().execute(r);
        } catch (Exception e) {
            VRlog.e(TAG, "Failed to post a callback from the caller's thread context" + e.getMessage());
        }
    }

    public List<CellInfo> getCellInfoList(int slotId) {
        IVivoTelephony telephony = getVivoTelephony();
        if (telephony == null) {
            Rlog.e(TAG, "getCellInfoList IVivoTelephony is null");
            return null;
        }
        try {
            return telephony.getCellInfoList(slotId);
        } catch (Exception e) {
            Rlog.e(TAG, "getCellInfoList err: " + e.getMessage());
            return null;
        }
    }

    public boolean isNetworkSelectionAuto(int phoneId) {
        Rlog.d(TAG, "isNetworkSelectionAuto : " + phoneId);
        try {
            return getVivoTelephony().isNetworkSelectionAuto(phoneId);
        } catch (Exception e) {
            VRlog.e(TAG, "getNetworkSettings exception: " + e.getMessage());
            return true;
        }
    }

    public void selectNetworkAutomatic(int phoneId) {
        Rlog.d(TAG, "selectNetworkAutomatic : " + phoneId);
        try {
            getVivoTelephony().selectNetworkAutomatic(phoneId);
        } catch (Exception e) {
            VRlog.e(TAG, "selectNetworkAutomatic exception: " + e.getMessage());
        }
    }

    public boolean isNrRestrictBy27(int phoneId) {
        Rlog.d(TAG, "isNrRestrictBy27 : " + phoneId);
        try {
            return getVivoTelephony().isNrRestrictBy27(phoneId);
        } catch (Exception e) {
            VRlog.e(TAG, "isNrRestrictBy27 exception: " + e.getMessage());
            return false;
        }
    }

    public boolean isSIMAuthFail(int phoneId) {
        Rlog.d(TAG, "isSIMAuthFail : " + phoneId);
        try {
            return getVivoTelephony().isSIMAuthFail(phoneId);
        } catch (Exception e) {
            VRlog.e(TAG, "isSIMAuthFail exception: " + e.getMessage());
            return false;
        }
    }

    public boolean isAnySTCredentialDisable() {
        Rlog.d(TAG, "isAnySTCredentialDisable");
        try {
            return getVivoTelephony().isAnySTCredentialDisable();
        } catch (Exception e) {
            VRlog.e(TAG, "isAnySTCredentialDisable exception: " + e.getMessage());
            return false;
        }
    }

    public String[] getOverseaFailedApps() {
        Rlog.d(TAG, "getOverseaFailedApps");
        try {
            return getVivoTelephony().getOverseaFailedApps();
        } catch (Exception e) {
            VRlog.e(TAG, "isSIMAuthFail exception: " + e.getMessage());
            return new String[0];
        }
    }

    public int getNotAuthStateFromPreference(int subId) {
        Rlog.d(TAG, "getNotAuthStateFromPreference subid:" + subId);
        try {
            return getVivoTelephony().getNotAuthStateFromPreference(subId);
        } catch (Exception e) {
            VRlog.e(TAG, "getNotAuthStateFromPreference exception: " + e.getMessage());
            return 0;
        }
    }

    public boolean getRegStateFromPreference(int subId, int rat) {
        Rlog.d(TAG, "getRegStateFromPreference subid:" + subId + ", rat: " + rat);
        try {
            return getVivoTelephony().getRegStateFromPreference(subId, rat);
        } catch (Exception e) {
            VRlog.e(TAG, "getRegStateFromPreference exception: " + e.getMessage());
            return true;
        }
    }

    public boolean registerAvCallSceneCallback(IRemoteCallback callback) {
        Rlog.d(TAG, "registerAvCallSceneCallback callback:" + callback);
        try {
            return getVivoTelephony().registerAvCallSceneCallback(callback);
        } catch (Exception e) {
            Rlog.e(TAG, "registerAvCallSceneCallback e:" + e);
            return false;
        }
    }

    public void unregisterAvCallSceneCallback(IRemoteCallback callback) {
        Rlog.d(TAG, "unregisterAvCallSceneCallback callback:" + callback);
        try {
            getVivoTelephony().unregisterAvCallSceneCallback(callback);
        } catch (Exception e) {
            Rlog.e(TAG, "unregisterAvCallSceneCallback e:" + e);
        }
    }

    public boolean registerAvCallStuckCallback(IRemoteCallback callback) {
        Rlog.d(TAG, "registerAvCallStuckCallback callback:" + callback);
        try {
            return getVivoTelephony().registerAvCallStuckCallback(callback);
        } catch (Exception e) {
            Rlog.e(TAG, "registerAvCallStuckCallback e:" + e);
            return false;
        }
    }

    public void unregisterAvCallStuckCallback(IRemoteCallback callback) {
        Rlog.d(TAG, "unregisterAvCallStuckCallback callback:" + callback);
        try {
            getVivoTelephony().unregisterAvCallStuckCallback(callback);
        } catch (Exception e) {
            Rlog.e(TAG, "unregisterAvCallStuckCallback e:" + e);
        }
    }

    public void registerVivoVideoStallCallback(IVivoVideoStallCallback callback) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.registerVivoVideoStallCallback(callback);
            }
        } catch (RemoteException e) {
            Rlog.e(TAG, "Error in registerVivoVideoStallCallback: " + e.toString());
        }
    }

    public void unregisterVivoVideoStallCallback(IVivoVideoStallCallback callback) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.unregisterVivoVideoStallCallback(callback);
            }
        } catch (RemoteException e) {
            Rlog.e(TAG, "Error in unregisterVivoVideoStallCallback: " + e.toString());
        }
    }

    public String getVideoStallInfo() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                String res = vivoTelephony.getVideoStallInfo();
                return res;
            }
            return null;
        } catch (RemoteException e) {
            Rlog.e(TAG, "Error in getVideoStallInfo: " + e.toString());
            return null;
        }
    }

    public String getVideoRecoveryInfo() {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                String res = vivoTelephony.getVideoStallInfo();
                return res;
            }
            return null;
        } catch (RemoteException e) {
            Rlog.e(TAG, "Error in getVideoRecoveryInfo: " + e.toString());
            return null;
        }
    }

    public void setNewGameState(int state, String packageName) {
        try {
            getVivoTelephony().setNewGameState(state, packageName);
        } catch (Exception e) {
            VRlog.e(TAG, "setNewGameState e: " + e);
        }
    }

    public void registerVivoWechatScenarioCallback(IVivoWechatScenarioCallback callback) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.registerVivoWechatScenarioCallback(callback);
            }
        } catch (RemoteException e) {
            Rlog.e(TAG, "Error in registerVivoWechatScenarioCallback: " + e.toString());
        }
    }

    public void unregisterVivoWechatScenarioCallback(IVivoWechatScenarioCallback callback) {
        try {
            IVivoTelephony vivoTelephony = getVivoTelephony();
            if (vivoTelephony != null) {
                vivoTelephony.unregisterVivoWechatScenarioCallback(callback);
            }
        } catch (RemoteException e) {
            Rlog.e(TAG, "Error in unregisterVivoWechatScenarioCallback: " + e.toString());
        }
    }
}
