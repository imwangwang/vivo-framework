package com.vivo.fingerprint;

import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.util.Locale;

/* loaded from: classes.dex */
public final class FingerprintConstants {
    public static final int ACQUIRED_ALREADY_ENROLLED = 1003;
    public static final int ACQUIRED_ANOMALY_DETECTED = 1018;
    public static final int ACQUIRED_BROKEN_DETECTED = 1020;
    public static final int ACQUIRED_CAPTURE_FAILED = 1012;
    public static final int ACQUIRED_COMBINATION_RECOGNITION = 1024;
    public static final int ACQUIRED_DOUBLEFINGER_IDS = 1034;
    public static final int ACQUIRED_ENROLL_NEED_UP = 1039;
    public static final int ACQUIRED_ENROLL_NOT_SWIPE = 1038;
    public static final int ACQUIRED_FINGER_DOWN = 1001;
    public static final int ACQUIRED_FINGER_UP = 1002;
    public static final int ACQUIRED_INVALID_BASE = 1016;
    public static final int ACQUIRED_NEED_SPECIFIC_TYPE = 1035;
    public static final int ACQUIRED_NOT_LIVE_FINGER = 1013;
    public static final int ACQUIRED_PALM_DETECT = 1025;
    public static final int ACQUIRED_PREPARE_TO_MATCH = 1019;
    public static final int ACQUIRED_PREPROCESS_FAILED = 1015;
    public static final int ACQUIRED_REQUEST_ASF_ICON = 1028;
    public static final int ACQUIRED_REQUEST_DOUBLE_FINGER = 1026;
    public static final int ACQUIRED_REQUEST_ID_ICON = 1029;
    public static final int ACQUIRED_RESIDUAL_FINGER = 1014;
    public static final int ACQUIRED_SLIDE_UP_DOWN = 1037;
    public static final int ACQUIRED_SPI_RAWDATA_CRC_FAILED = 1021;
    public static final int ACQUIRED_SWIPE_TOO_FAST = 1036;
    public static final int ACQUIRED_TIMEOUT = 1009;
    public static final int ACQUIRED_TOO_DRYFINGER = 1006;
    public static final int ACQUIRED_TOO_LOW_BRIGHTNESS = 1008;
    public static final int ACQUIRED_TOO_SIMILAR = 1004;
    public static final int ACQUIRED_TOO_SUNLIGHT = 1007;
    public static final int ACQUIRED_TOO_WET = 1005;
    public static final int ACQUIRED_TOUCH_BY_MISTAKE = 1011;
    public static final int ACQUIRED_UNOFFICIAL_FILM = 1017;
    public static final int ACQUIRED_WAITING_FINGER_DOWN = 1000;
    public static final int ACQUIRED_WAIT_HBM_TIMEOUT = 1010;
    private static final int CMD_BASE = 32512;
    public static final int CMD_CBGE_WORK = 32633;
    public static final int CMD_COMMON_BIND_FINGER_ID = 32702;
    public static final int CMD_DEVICE_STATE_WORK = 32632;
    public static final int CMD_FINGERPRINT_ENUMERATED = 32576;
    public static final int CMD_FINGERPRINT_REMOVED = 32575;
    public static final int CMD_FOLD_ANGLE = 32636;
    public static final int CMD_HARDWARE_STATUS_WORK = 32631;
    public static final int CMD_NOTIFY_DOUBLE_FINGER_MODE = 32573;
    public static final int CMD_NOTIFY_FINGER_STATE = 32534;
    public static final int CMD_ON_ENROLL_PAUSED = 32519;
    public static final int CMD_ON_INTERACTIVE_CHANGED = 32517;
    public static final int CMD_ON_SHOOTER_READY = 32572;
    public static final int CMD_ON_TEST = 32566;
    public static final int CMD_ON_TEST_RESULT = 32571;
    public static final int CMD_ON_TOUCH = 32564;
    public static final int CMD_SET_KEY_MODE = 32515;
    public static final int CMD_SET_LOWPOWER_KEY_MODE = 32535;
    public static final int CMD_SET_NAVIGATION_SWITCH = 32533;
    public static final int CMD_SET_PROCESS_PRIORITY = 32539;
    public static final int CMD_SET_PROXIMITY_POSITIVE = 32527;
    public static final int CMD_SET_RETRY = 32530;
    public static final int CMD_SET_UNLOCK_AUTH = 32531;
    public static final int CMD_SET_UNLOCK_SWITCH = 32523;
    public static final int CMD_SIDE_FIGNERPRINT_UNLOCK_WAY = 32587;
    public static final int CMD_TEST_AGINGTEST_ENABLED = 32551;
    public static final int CMD_TEST_CALIBRATION = 32553;
    public static final int CMD_TEST_CALI_1ST = 32554;
    public static final int CMD_TEST_CALI_2ND = 32555;
    public static final int CMD_TEST_CANCEL_IDENTIFY = 32545;
    public static final int CMD_TEST_CAPTURE_IMAGE = 32542;
    public static final int CMD_TEST_CHECK_POWER_STATE = 32552;
    public static final int CMD_TEST_COPY_IMAGE = 32629;
    public static final int CMD_TEST_COVERAGE = 32547;
    public static final int CMD_TEST_DISTORT = 32558;
    public static final int CMD_TEST_NOT_WRITE_FLASH = 32559;
    public static final int CMD_TEST_ORT_1 = 32625;
    public static final int CMD_TEST_ORT_2 = 32626;
    public static final int CMD_TEST_ORT_3 = 32627;
    public static final int CMD_TEST_PIXEL_DETECTION = 32543;
    public static final int CMD_TEST_READ_ID_CALIBRATE = 32612;
    public static final int CMD_TEST_READ_SN = 32562;
    public static final int CMD_TEST_RF_INTERFERENCE = 32544;
    public static final int CMD_TEST_SELFTEST_SPI = 32549;
    public static final int CMD_TEST_SNR_1ST = 32556;
    public static final int CMD_TEST_SNR_2ND = 32557;
    public static final int CMD_TEST_STEP_1ST = 1000;
    public static final int CMD_TEST_STEP_2ND = 1001;
    public static final int CMD_TEST_STEP_3RD = 1002;
    public static final int CMD_TEST_STEP_4TH = 1003;
    public static final int CMD_TEST_STEP_5TH = 1004;
    public static final int CMD_TEST_ULTRASONIC_VIRTUAL_PRESS = 40000;
    public static final int CMD_TEST_USE_SCREEN_CHART = 32560;
    public static final int CMD_UPDATE_AUX_TEMPLATE = 32538;
    public static final int DISABLE = 0;
    public static final int DOUBLE_FINGERPRINT_MODE = 1;
    public static final int ENABLE = 1;
    public static final int EXTRA_BIND_FP = 0;
    public static final int EXTRA_UNBIND_FP = 1;
    public static final int FINGERPRINT_TYPE_ALL = 16777215;
    public static final int FINGERPRINT_TYPE_CHILDREN = 2;
    public static final int FINGERPRINT_TYPE_COMMON = 1;
    public static final int FINGERPRINT_TYPE_COMMON_DOUBLE = 16777216;
    public static final int FINGERPRINT_TYPE_NO_PROMPT = 33554432;
    public static final int FINGERPRINT_TYPE_XSPACE = 4;
    public static final int FLAG_DOUBLE_FP_ID = Integer.MIN_VALUE;
    public static final int HARDWARE_ALL_DISABLE = 3;
    public static final int HARDWARE_ALL_ENABLE = 0;
    public static final int HARDWARE_PRIMARY_ENABLE = 1;
    public static final int HARDWARE_SECONDARY_ENABLE = 2;
    public static final int HIDE_DIALOG_CANCEL = -5;
    public static final int HIDE_DIALOG_TERMINATE = 0;
    private static final int LAST_ACQUIRED_VALUE = 1039;
    public static final int NODE_AOD_BL = 1;
    public static final int NODE_CLOSE_HBM_AND_UNLOCK_BL = 4;
    public static final int NODE_SEND_AOD_TO_LCM = 2;
    public static final int NODE_UNLOCK_BL = 3;
    public static final int NODE_ZERO_BL = 0;
    public static final int NONE = 0;
    public static final int OWNER_TYPE_AUTHENTICATION = 1;
    public static final int OWNER_TYPE_DOUBLE_AUTHENTICATION = 3;
    public static final int OWNER_TYPE_ENROLL = 2;
    public static final int SINGLE_DOUBLE_FINGERPRINT_MODE = 2;
    public static final int SINGLE_FINGERPRINT_MODE = 0;
    public static final int STATE_DOUBLE_FP_VERIFY_OPEN = 2;
    public static final int STATE_FP_VERIFY_CLOSE = 0;
    public static final int STATE_SINGLE_FP_VERIFY_OPEN = 1;
    private static final String TAG = "FingerprintConstants";
    public static final int VENDOR_CODE_DOUBLEFINGER_IDS = 34;
    public static final int VENDOR_CODE_NEED_SPECIFIC_TYPE = 35;
    public static final String WAKE_DETAIL_BIOMETRIC = "android.policy:BIOMETRIC";
    public static final int WAKE_REASON_BIOMETRIC = 17;

    public static boolean isEngineerCommand(int cmd) {
        switch (cmd) {
            case CMD_TEST_CAPTURE_IMAGE /* 32542 */:
            case CMD_TEST_PIXEL_DETECTION /* 32543 */:
            case CMD_TEST_CANCEL_IDENTIFY /* 32545 */:
            case CMD_TEST_COVERAGE /* 32547 */:
            case CMD_TEST_SELFTEST_SPI /* 32549 */:
            case CMD_TEST_AGINGTEST_ENABLED /* 32551 */:
            case CMD_TEST_CHECK_POWER_STATE /* 32552 */:
            case CMD_TEST_CALIBRATION /* 32553 */:
            case CMD_TEST_CALI_1ST /* 32554 */:
            case CMD_TEST_CALI_2ND /* 32555 */:
            case CMD_TEST_SNR_1ST /* 32556 */:
            case CMD_TEST_SNR_2ND /* 32557 */:
            case CMD_TEST_DISTORT /* 32558 */:
            case CMD_TEST_NOT_WRITE_FLASH /* 32559 */:
            case CMD_TEST_USE_SCREEN_CHART /* 32560 */:
            case CMD_TEST_READ_SN /* 32562 */:
            case CMD_TEST_READ_ID_CALIBRATE /* 32612 */:
            case CMD_TEST_ORT_1 /* 32625 */:
            case CMD_TEST_ORT_2 /* 32626 */:
            case CMD_TEST_ORT_3 /* 32627 */:
            case CMD_TEST_COPY_IMAGE /* 32629 */:
                return true;
            default:
                return false;
        }
    }

    private static boolean isCommand(int val) {
        return (65280 & val) == CMD_BASE;
    }

    private static boolean isState(int val) {
        return val >= 1000 && val <= 1039;
    }

    public static String toStringCommand(int command) {
        String str = null;
        switch (command) {
            case CMD_SET_KEY_MODE /* 32515 */:
                str = "CMD_SET_KEY_MODE";
                break;
            case CMD_ON_ENROLL_PAUSED /* 32519 */:
                str = "CMD_ON_ENROLL_PAUSED";
                break;
            case CMD_SET_UNLOCK_SWITCH /* 32523 */:
                str = "CMD_SET_UNLOCK_SWITCH";
                break;
            case CMD_SET_PROXIMITY_POSITIVE /* 32527 */:
                str = "CMD_SET_PROXIMITY_POSITIVE";
                break;
            case CMD_SET_RETRY /* 32530 */:
                str = "CMD_SET_RETRY";
                break;
            case CMD_SET_UNLOCK_AUTH /* 32531 */:
                str = "CMD_SET_UNLOCK_AUTH";
                break;
            case CMD_SET_NAVIGATION_SWITCH /* 32533 */:
                str = "CMD_SET_NAVIGATION_SWITCH";
                break;
            case CMD_SET_LOWPOWER_KEY_MODE /* 32535 */:
                str = "CMD_SET_LOWPOWER_KEY_MODE";
                break;
            case CMD_TEST_CAPTURE_IMAGE /* 32542 */:
                str = "CMD_TEST_CAPTURE_IMAGE";
                break;
            case CMD_TEST_PIXEL_DETECTION /* 32543 */:
                str = "CMD_TEST_PIXEL_DETECTION";
                break;
            case CMD_TEST_CANCEL_IDENTIFY /* 32545 */:
                str = "CMD_TEST_CANCEL_IDENTIFY";
                break;
            case CMD_TEST_COVERAGE /* 32547 */:
                str = "CMD_TEST_COVERAGE";
                break;
            case CMD_TEST_SELFTEST_SPI /* 32549 */:
                str = "CMD_TEST_SELFTEST_SPI";
                break;
            case CMD_TEST_AGINGTEST_ENABLED /* 32551 */:
                str = "CMD_TEST_AGINGTEST_ENABLED";
                break;
            case CMD_TEST_CHECK_POWER_STATE /* 32552 */:
                str = "CMD_TEST_CHECK_POWER_STATE";
                break;
            case CMD_TEST_NOT_WRITE_FLASH /* 32559 */:
                str = "CMD_TEST_NOT_WRITE_FLASH";
                break;
            case CMD_TEST_USE_SCREEN_CHART /* 32560 */:
                str = "CMD_TEST_USE_SCREEN_CHART";
                break;
        }
        if (TextUtils.isEmpty(str)) {
            String str2 = Integer.toString(command);
            return str2;
        }
        return str;
    }

    private static String toStringState(int state) {
        switch (state) {
            case 1000:
                return "STATE_WAITING_FINGER_DOWN";
            case 1001:
                return "STATE_FINGER_DOWN";
            case 1002:
                return "STATE_FINGER_UP";
            case 1003:
                return "STATE_FINGER_EXISTED";
            case 1004:
                return "STATE_FINGER_OVERLAY";
            case 1005:
                return "ACQUIRED_TOO_WET";
            case 1006:
                return "ACQUIRED_TOO_DRYFINGER";
            case 1007:
                return "ACQUIRED_TOO_SUNLIGHT";
            case 1008:
                return "ACQUIRED_TOO_LOW_BRIGHTNESS";
            default:
                return null;
        }
    }

    public static String toStringRequire(int requiredInfo) {
        String str = null;
        switch (requiredInfo) {
            case 0:
                str = "GOOD";
                break;
            case 1:
                str = "PARTIAL";
                break;
            case 2:
                str = "INSUFFICIENT";
                break;
            case 3:
                str = "IMAGER_DIRTY";
                break;
            case 4:
                str = "TOO_SLOW";
                break;
            case 5:
                str = "TOO_FAST";
                break;
            case 1000:
                str = "WAITING_FINGER_DOWN";
                break;
            case 1001:
                str = "FINGER_DOWN";
                break;
            case 1002:
                str = "FINGER_UP";
                break;
            case 1003:
                str = "ALREADY_ENROLLED";
                break;
            case 1004:
                str = "TOO_SIMILAR";
                break;
            case 1005:
                str = "ACQUIRED_TOO_WET";
                break;
            case 1006:
                str = "ACQUIRED_TOO_DRYFINGER";
                break;
            case 1007:
                str = "ACQUIRED_TOO_SUNLIGHT";
                break;
            case 1008:
                str = "ACQUIRED_TOO_LOW_BRIGHTNESS";
                break;
        }
        if (TextUtils.isEmpty(str)) {
            String str2 = Integer.toString(requiredInfo);
            return str2;
        }
        return str;
    }

    public static String toStringError(int error) {
        String str = null;
        switch (error) {
            case 1:
                str = "HW_UNAVAILABLE";
                break;
            case 2:
                str = "UNABLE_TO_PROCESS";
                break;
            case 3:
                str = "TIMEOUT";
                break;
            case 4:
                str = "NO_SPACE";
                break;
            case 5:
                str = "CANCELED";
                break;
            case 6:
                str = "UNABLE_TO_REMOVE";
                break;
            case 7:
                str = "LOCKOUT";
                break;
        }
        if (TextUtils.isEmpty(str)) {
            String str2 = Integer.toString(error);
            return str2;
        }
        return str;
    }

    public static String toString(int val) {
        String str = "";
        if (isCommand(val)) {
            str = toStringCommand(val);
        } else if (isState(val)) {
            str = toStringState(val);
        }
        if (TextUtils.isEmpty(str)) {
            VLog.w(TAG, String.format(Locale.ENGLISH, "%d is neither a command nor a state.", Integer.valueOf(val)));
            String str2 = Integer.toString(val);
            return str2;
        }
        return str;
    }

    public static String toString(int cmd, int state) {
        String cmdStr = toStringCommand(cmd);
        if (TextUtils.isEmpty(cmdStr)) {
            cmdStr = Integer.toString(cmd);
        }
        String stateStr = toStringState(state);
        if (TextUtils.isEmpty(stateStr)) {
            stateStr = Integer.toString(state);
        }
        return String.format("%s:%s", cmdStr, stateStr);
    }
}
