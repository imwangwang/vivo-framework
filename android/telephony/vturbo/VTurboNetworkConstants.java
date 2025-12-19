package android.telephony.vturbo;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/* loaded from: classes.dex */
public interface VTurboNetworkConstants {
    public static final int APPTOSYS_EVENT_ID_MUTIL_NET_CONCURRENCY = 10;
    public static final int APPTOSYS_EVENT_ID_PRELOAD_CACHE_USED = 3;
    public static final int APPTOSYS_EVENT_ID_PRELOAD_FEEDBACK = 2;
    public static final String APPTOSYS_KEY_EVENT_ID = "appToSysEventId";
    public static final String APPTOSYS_KEY_NET_CONCURRENCY_NETWORK_TYPE = "networkType";
    public static final String APPTOSYS_KEY_NET_CONCURRENCY_RESULT = "networkResult";
    public static final String APPTOSYS_KEY_PRELOAD_FEEDBACK_IS_USED = "isUsed";
    public static final String APPTOSYS_KEY_PRELOAD_FEEDBACK_RESULT = "isSuccess";
    public static final String APPTOSYS_KEY_TRACE_ID = "traceId";
    public static final int APPTOSYS_PRELOAD_FEEDBACK_RECEIVED = 3;
    public static final int APPTOSYS_PRELOAD_FEEDBACK_RECEIVED_NOT_EXECUTE = 4;
    public static final int APPTOSYS_PRELOAD_FEEDBACK_RESULT_FAIL = 0;
    public static final int APPTOSYS_PRELOAD_FEEDBACK_RESULT_SUCCESS = 1;
    public static final int APPTOSYS_PRELOAD_FEEDBACK_USED = 1;
    public static final int APPTOSYS_VALUE_NET_CONCURRENCY_RESULT_ERROR = -1;
    public static final int APPTOSYS_VALUE_NET_CONCURRENCY_RESULT_OK = 0;
    public static final int APPTOSYS_VALUE_NET_CONCURRENCY_TYPE_USE_VICE = 1;
    public static final int APPTOSYS_VALUE_NET_CONCURRENCY_TYPE_WIFI_USE_DEFAULT = 0;
    public static final String CARRIER_INFO_OVERDUE_KEY_ID = "carrierInfoOverdue";
    public static final String CARRIER_INFO_SPEED_LIMIT_KEY_AMBR_DL = "ambr_dl";
    public static final String CARRIER_INFO_SPEED_LIMIT_KEY_AMBR_UP = "ambr_up";
    public static final String CARRIER_INFO_SPEED_LIMIT_KEY_ID = "carrierInfoSpeedLimit";
    public static final String CARRIER_INFO_SUBID_KEY_ID = "carrierInfoSubId";
    public static final int DEFAULT_PER_PID_REGISTRATION_LIMIT = 6;
    public static final int DUAL_DATA_ERROR_DEVICE_NOT_SUPPORT = -5;
    public static final int DUAL_DATA_ERROR_GET_SUBSIMSUBID_FAIL = -6;
    public static final int DUAL_DATA_ERROR_NOT_DSDA = -4;
    public static final int DUAL_DATA_ERROR_NO_IN_ALLOW_LIST = -3;
    public static final int DUAL_DATA_ERROR_OTHER_REASON = -7;
    public static final int DUAL_DATA_ERROR_UNSPECIFIED = -1;
    public static final int DUAL_DATA_ERROR_USERSWITCH_DISABLE = -2;
    public static final int EVENT_ALL = 7;
    public static final int EVENT_VTURBO_NETWORK_CARRIER_INFO = 4;
    public static final int EVENT_VTURBO_NETWORK_NONE = 0;
    public static final int EVENT_VTURBO_NETWORK_PRELOAD = 2;
    public static final int EVENT_VTURBO_NETWORK_QOE_INFO = 1;
    public static final String KEY_SCENETYPE = "sceneType";
    public static final String KEY_STALLLEVEL = "stallLevel";
    public static final String KEY_STALLPROMPT = "stallPrompt";
    public static final String KEY_STALLREASON = "stallReason";
    public static final String KEY_STALLSTATE = "stallState";
    public static final int LICENSE_ALL = 15;
    public static final int LICENSE_VTURBO_NETWORK_ACCELERATE = 8;
    public static final int LICENSE_VTURBO_NETWORK_AWARE = 1;
    public static final int LICENSE_VTURBO_NETWORK_CONCURRENCY = 2;
    public static final int LICENSE_VTURBO_NETWORK_SATELLITE = 4;
    public static final int MESSAGE_ID_CARRIER_INFO_NOTIFY = 103;
    public static final int MESSAGE_ID_PRELOAD_NOTIFY = 102;
    public static final int MESSAGE_ID_QOE_INFO_NOTIFY = 101;
    public static final int MESSAGE_ID_SERVICE_RESET = 100;
    public static final String PRELOAD_KEY_SCENE = "preloadScene";
    public static final int PRELOAD_SCENE_AIRPORT = 6;
    public static final int PRELOAD_SCENE_COMMUTE = 2;
    public static final int PRELOAD_SCENE_ELEVATOR = 4;
    public static final int PRELOAD_SCENE_HIGH_SPEED_RAIL = 5;
    public static final int PRELOAD_SCENE_SUBWAY = 1;
    public static final int PRELOAD_SCENE_TUNNEL = 3;
    public static final String PRELOAD_TRACE_KEY_ID = "preloadTraceId";
    public static final String QOE_KEY_LEVEL = "qoeLevel";
    public static final String QOE_KEY_SUBID = "qoeSubId";
    public static final int QOE_LEVEL_BAD = 1;
    public static final int QOE_LEVEL_GOOD = 2;
    public static final int QOE_LEVEL_UNKNOWN = -1;
    public static final int RESULT_CODE_ERROR_AUTH_ERROR = -106;
    public static final int RESULT_CODE_ERROR_LACK_PERMISSION = -105;
    public static final int RESULT_CODE_ERROR_LISTEN_REACH_LIMITED = -109;
    public static final int RESULT_CODE_ERROR_NOT_AUTH = -107;
    public static final int RESULT_CODE_ERROR_NOT_FOREGROUND = -108;
    public static final int RESULT_CODE_ERROR_PARAM_INVALID = -103;
    public static final int RESULT_CODE_ERROR_REMOTE_EXCEPTION = -102;
    public static final int RESULT_CODE_ERROR_SERVICE_NOT_FOUND = -101;
    public static final int RESULT_CODE_ERROR_SYSTEM_EXCEPTION = -104;
    public static final int RESULT_CODE_ERROR_UNSPECIFIED = -100;
    public static final int RESULT_CODE_SUCCESS = 0;
    public static final int SUBID_INVALID = -1;
    public static final String SYSTEM_INFO_SUPPORT_DUAL_DATA = "support_dual_data";
    public static final String VALUE_SCENE_CHAT = "15";
    public static final String VALUE_SCENE_DOWNLOAD = "4";
    public static final String VALUE_SCENE_GAME = "9";
    public static final String VALUE_SCENE_LIVE_PLAY = "2";
    public static final String VALUE_SCENE_LIVE_UPLOAD = "12";
    public static final String VALUE_SCENE_LONG_VIDEO_PLAY = "11";
    public static final String VALUE_SCENE_MEETING = "16";
    public static final String VALUE_SCENE_MUSIC = "13";
    public static final String VALUE_SCENE_REALTIME_GAME = "10";
    public static final String VALUE_SCENE_REALTIME_VIDEO = "8";
    public static final String VALUE_SCENE_REALTIME_VOICE = "7";
    public static final String VALUE_SCENE_SCANING = "14";
    public static final String VALUE_SCENE_SEARCH = "5";
    public static final String VALUE_SCENE_SHORT_VIDEO_PLAY = "1";
    public static final String VALUE_SCENE_SURF_WEBSITE = "6";
    public static final String VALUE_SCENE_UNKNOWN = "0";
    public static final String VALUE_SCENE_UPLOAD = "3";
    public static final String VALUE_STALLLEVEL_LIGHT = "1";
    public static final String VALUE_STALLLEVEL_MID = "2";
    public static final String VALUE_STALLLEVEL_SERIOUS = "3";
    public static final String VALUE_STALLLEVEL_UNKNOWN = "0";
    public static final String VALUE_STALLPROMPT = "1";
    public static final String VALUE_STALLPROMPT_NONE = "0";
    public static final String VALUE_STALLREASON_DECODE = "1";
    public static final String VALUE_STALLREASON_HIGH_JETTER = "5";
    public static final String VALUE_STALLREASON_HIGH_LATENCY = "6";
    public static final String VALUE_STALLREASON_HIGH_LOST_RATE = "3";
    public static final String VALUE_STALLREASON_HIGH_OFO = "4";
    public static final String VALUE_STALLREASON_SERVER = "2";
    public static final String VALUE_STALLREASON_UNKNOWN = "0";
    public static final String VALUE_STALLSTATE_SMOOTH = "1";
    public static final String VALUE_STALLSTATE_STALL = "2";

    @Retention(RetentionPolicy.SOURCE)
    public @interface EventVTurboNetwork {
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface LicenseVTurboNetwork {
    }
}
