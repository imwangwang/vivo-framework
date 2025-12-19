package com.vivo.sensor.SDC.brightness.scene;

/* loaded from: classes.dex */
public class SceneChangeReason {
    public static final int ALLOW_REPORT = 86;
    public static final int APP_SWITCH = 36;
    public static final int AUTO_ADJUST_HIGH = 5;
    public static final int AUTO_ADJUST_LOW = 6;
    public static final int AUTO_DRAG_BRIGHTNESS_BAR = 1;
    public static final int AUTO_MODE_CLOSE_FOR_EASYSHARE = 58;
    public static final int AUTO_MODE_CLOSE_FOR_MANNUAL = 59;
    public static final int AUTO_THIRD_SET_BRIGHTNESS = 45;
    public static final int CLOSE_LOCK_BRIGHTNESS = 40;
    public static final int CLOSE_SCREEN_BRIGHTNESS_MODE = 4;
    public static final int DIRECT_ON_LESS_ONE_SECOND = 64;
    public static final int DIRECT_ON_POCKET = 65;
    public static final int DIRECT_ON_UNKNOWN = 67;
    public static final int DRAG_WINDOW_BRIGHTNESS = 28;
    public static final int EASYSHARE_CLOSE_AUTO_MODE = 55;
    public static final int EASYSHARE_NO_CHANGE_AUTO_MODE = 56;
    public static final int EASYSHARE_OPEN_AUTO_MODE = 54;
    public static final int ENTER_AUTO_EYE_CCT_MODE = 24;
    public static final int ENTER_CAMERA = 10;
    public static final int ENTER_CARKIT_MODE = 72;
    public static final int ENTER_CAR_CAST_SCREEN_MODE = 74;
    public static final int ENTER_CHILDREN_MODE = 18;
    public static final int ENTER_DRIVER_MODE = 22;
    public static final int ENTER_GAME_MODE = 37;
    public static final int ENTER_HBM = 60;
    public static final int ENTER_HDR = 50;
    public static final int ENTER_HOME = 78;
    public static final int ENTER_IN_VEHICLE = 76;
    public static final int ENTER_LOW_POWER = 12;
    public static final int ENTER_NIGHT_DEEP_MODE = 16;
    public static final int ENTER_OFFICE = 90;
    public static final int ENTER_ON_FOOT = 70;
    public static final int ENTER_PIP = 41;
    public static final int ENTER_PROTECTED_EYE_MODE = 14;
    public static final int ENTER_RIDER_MODE = 82;
    public static final int ENTER_SAVE_POWER_MODE = 20;
    public static final int ENTER_SLEEP_MODE = 68;
    public static final int ENTER_SMALL_WINDOW = 43;
    public static final int ENTER_SPLIT_SCREEN = 34;
    public static final int ENTER_SUN_INCREASE = 88;
    public static final int ENTER_WIFI_CONNECTED = 80;
    public static final int ENTER_WINDOW_BRIGHTNESS = 26;
    public static final int ENTER_XDR = 52;
    public static final int EXIT_AUTO_EYE_CCT_MODE = 25;
    public static final int EXIT_CAMERA = 11;
    public static final int EXIT_CARKIT_MODE = 73;
    public static final int EXIT_CAR_CAST_SCREEN_MODE = 75;
    public static final int EXIT_CHILDREN_MODE = 19;
    public static final int EXIT_DRIVER_MODE = 23;
    public static final int EXIT_GAME_MODE = 38;
    public static final int EXIT_HBM = 61;
    public static final int EXIT_HDR = 51;
    public static final int EXIT_HOME = 79;
    public static final int EXIT_IN_VEHICLE = 77;
    public static final int EXIT_LOW_POWER = 13;
    public static final int EXIT_NIGHT_DEEP_MODE = 17;
    public static final int EXIT_OFFICE = 91;
    public static final int EXIT_ON_FOOT = 71;
    public static final int EXIT_PIP = 42;
    public static final int EXIT_PROTECTED_EYE_MODE = 15;
    public static final int EXIT_RIDER_MODE = 83;
    public static final int EXIT_SAVE_POWER_MODE = 21;
    public static final int EXIT_SLEEP_MODE = 69;
    public static final int EXIT_SMALL_WINDOW = 44;
    public static final int EXIT_SPLIT_SCREEN = 35;
    public static final int EXIT_SUN_INCREASE = 89;
    public static final int EXIT_WIFI_CONNECTED = 81;
    public static final int EXIT_WINDOW_BRIGHTNESS = 27;
    public static final int EXIT_XDR = 53;
    public static final int FACE_UNLOCK = 66;
    public static final int FORBID_REPORT = 87;
    public static final int HIGH_TEMPRATURE = 9;
    public static final int INVALID = -1;
    public static final int LUX_CHANGE = 49;
    public static final int MAIN_SCREEN_ON = 29;
    public static final int MAIN_TO_SECEND_SCREEN_ON = 31;
    public static final int MANNUAL_CLOSE_AUTO_MODE = 57;
    public static final int MANUAL_DRAG_BRIGHTNESS_BAR = 2;
    public static final int MANUAL_THIRD_SET_BRIGHTNESS = 46;
    public static final int MOTION_MOVE = 85;
    public static final int MOTION_STILL = 84;
    public static final int OPEN_LOCK_BRIGHTNESS = 39;
    public static final int OPEN_SCREEN_BRIGHTNESS_MODE = 3;
    public static final int OPTIMIZED = 62;
    public static final int SECEND_TO_MAIN_SCREEN_ON = 32;
    public static final int SECOND_SCREEN_ON = 30;
    public static final int SWITCH_ADJUST_HIGH = 7;
    public static final int SWITCH_ADJUST_LOW = 8;
    public static final int THIRD_CLOSE_SCREEN_BRIGHTNESS_MODE = 48;
    public static final int THIRD_OPEN_SCREEN_BRIGHTNESS_MODE = 47;
    public static final int UNFOLD_SCREEN_ON = 33;
    public static final int USER_SWITCHED = 63;
    private static int mChangeReason = -1;

    public static void setChangeReason(int reason) {
        mChangeReason = reason;
    }

    public static int getChangeReason() {
        return mChangeReason;
    }
}
