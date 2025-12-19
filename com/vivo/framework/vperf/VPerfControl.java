package com.vivo.framework.vperf;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.SystemProperties;
import android.provider.Settings;
import com.android.internal.os.PerfThread;
import java.util.ArrayList;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VPerfControl {
    private static final String KEY_POWER_SAVE_TYPE = "power_save_type";
    private static final int PEM_MONSTER_MODE = 5;
    private static final int PEM_PERFORMANCE_MODE = 6;
    private static final String TAG = "VPerfControl";
    public static final int VENDOR_T_API_LEVEL = 32;
    private static boolean isSamsSolution;
    private static boolean isSupport;
    private static boolean isSupportBalance;
    private static Handler mHandler;
    private static ContentResolver mObserver;
    private static PowerTypeObserver mPowerTypeObserver;
    private static final String SOLUTION = SystemProperties.get("ro.vivo.product.solution");
    private static final String PLATFORM = SystemProperties.get("ro.vivo.product.platform");
    private static final ArrayList<String> mSupportSolution = new ArrayList<>();
    private static final ArrayList<String> mBalanceSupportPlatform = new ArrayList<>();
    public static final int board_first_api_lvl = SystemProperties.getInt("ro.board.first_api_level", 0);
    public static final int board_api_lvl = SystemProperties.getInt("ro.board.api_level", 0);
    private static final Uri URI_KEY_POWER_SAVE_TYPE = Settings.System.getUriFor("power_save_type");
    private static final String BENCH_MARK_MODE = "bench_mark_mode";
    private static final Uri URI_BENCH_MARK_MODE = Settings.System.getUriFor(BENCH_MARK_MODE);
    private static int mPowerSaveType = -1;
    private static boolean mBenchMode = false;

    static {
        isSupport = false;
        isSamsSolution = false;
        isSupportBalance = false;
        mSupportSolution.clear();
        mSupportSolution.add("QCOM");
        if (mSupportSolution.contains(SOLUTION)) {
            isSupport = true;
        } else {
            isSupport = false;
        }
        mBalanceSupportPlatform.clear();
        mBalanceSupportPlatform.add("MTK6989");
        mBalanceSupportPlatform.add("SM8650");
        if (mBalanceSupportPlatform.contains(PLATFORM)) {
            isSupportBalance = true;
            String isOverseas = SystemProperties.get("ro.vivo.product.overseas", "no");
            String brand = SystemProperties.get("ro.product.brand", "unknown");
            if ("yes".equals(isOverseas) && !"iQOO".equals(brand)) {
                isSupportBalance = false;
            }
        } else {
            isSupportBalance = false;
        }
        if ("SAMSUNG".contains(SOLUTION)) {
            isSamsSolution = true;
        } else {
            isSamsSolution = false;
        }
    }

    public static void init(Context context) {
        mObserver = context.getContentResolver();
        mHandler = new Handler(PerfThread.getHandler().getLooper());
        mPowerTypeObserver = new PowerTypeObserver(mHandler);
        updatePowerSaveType();
        mBenchMode = Settings.System.getInt(mObserver, BENCH_MARK_MODE, 0) == 1;
        mObserver.registerContentObserver(URI_KEY_POWER_SAVE_TYPE, false, mPowerTypeObserver);
        mObserver.registerContentObserver(URI_BENCH_MARK_MODE, false, mPowerTypeObserver);
    }

    public static boolean isAPISupport() {
        return isSupport;
    }

    public static boolean isSamSungPlatform() {
        return isSamsSolution;
    }

    public static boolean isLessAndoidT() {
        if (board_first_api_lvl < 32 && board_api_lvl < 32) {
            return true;
        }
        return false;
    }

    public static boolean isTypeSupportBenchMark(int hint, int type) {
        if (isSupportBalance && mBenchMode) {
            switch (hint) {
                case VivoPerfManager.VENDOR_HINT_MTP_BOOST /* 4230 */:
                    if (type > 0) {
                        return true;
                    }
                    return false;
                default:
                    return false;
            }
        }
        return false;
    }

    public static boolean isPerfStatus() {
        if (mPowerSaveType == 5 || mPowerSaveType == 6) {
            return true;
        }
        return false;
    }

    public static boolean isTypeSupportBalance(int hint, int type) {
        if (isSupportBalance && !isPerfStatus()) {
            switch (hint) {
                case 4225:
                    if (type == 1 || type == 7 || type == 10) {
                        return true;
                    }
                    return false;
                case VivoPerfManager.VENDOR_HINT_SUBSEQ_LAUNCH_BOOST /* 4226 */:
                case VivoPerfManager.VENDOR_HINT_TOUCH_BOOST /* 4229 */:
                default:
                    return false;
                case VivoPerfManager.VENDOR_HINT_ANIM_BOOST /* 4227 */:
                    if (type == -1 || type == 4 || type == 6) {
                        return true;
                    }
                    return false;
                case VivoPerfManager.VENDOR_HINT_ACTIVITY_BOOST /* 4228 */:
                    if (type == 2) {
                        return true;
                    }
                    break;
                case VivoPerfManager.VENDOR_HINT_MTP_BOOST /* 4230 */:
                    break;
            }
            if (type > 0) {
                return true;
            }
            return false;
        }
        return false;
    }

    private static class PowerTypeObserver extends ContentObserver {
        public PowerTypeObserver(Handler handler) {
            super(handler);
        }

        @Override // android.database.ContentObserver
        public void onChange(boolean selfChange, Uri uri) {
            if (VPerfControl.URI_KEY_POWER_SAVE_TYPE.equals(uri)) {
                VPerfControl.updatePowerSaveType();
            } else if (VPerfControl.URI_BENCH_MARK_MODE.equals(uri)) {
                VPerfControl.mBenchMode = Settings.System.getInt(VPerfControl.mObserver, VPerfControl.BENCH_MARK_MODE, 0) == 1;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void updatePowerSaveType() {
        int power_save_type = Settings.System.getInt(mObserver, "power_save_type", -1);
        VSlog.i(TAG, "updatePowerSaveType " + power_save_type);
        if (power_save_type != mPowerSaveType) {
            mPowerSaveType = power_save_type;
        }
    }
}
