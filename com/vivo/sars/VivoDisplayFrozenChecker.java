package com.vivo.sars;

import android.os.SystemClock;
import android.os.SystemProperties;
import android.view.IWindow;
import android.view.InputEvent;
import android.view.KeyEvent;
import android.view.MotionEvent;
import com.vivo.common.utils.VLog;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import java.io.PrintWriter;
import java.util.LinkedList;
import vivo.app.VivoFrameworkFactory;
import vivo.app.autorecover.AbsSystemAutoRecoverManager;

/* loaded from: classes.dex */
public class VivoDisplayFrozenChecker {
    public static final String TAG = "VivoDisplayFrozenChecker";
    private AbsSystemAutoRecoverManager mService;
    private static final boolean DEBUG = SystemProperties.getBoolean("persist.vivo.sars.debug", false);
    private static final int MAX_INPUT_HISTORY_COUNT = SystemProperties.getInt("persist.vivo.sars.touchhistory", 10);
    public static final int MAX_BACK_KEY_HISTORY_COUNT = SystemProperties.getInt("persist.vivo.sars.backhistory", 3);
    public static final int BACK_KEY_WAIT_FOR_DRAW_TIME_THRESHOLD = SystemProperties.getInt("persist.vivo.sars.backkeytime", 2000);
    public static final int BACK_KEY_FINISH_TIMEOUT = SystemProperties.getInt("persist.vivo.sars.backfinishtimeout", 1000);
    private static final int TOUCH_WAIT_FOR_DRAW_TIME_THRESHOLD = SystemProperties.getInt("persist.vivo.sars.touchtime", 5000);
    private static final int REQUEST_CHECK_INTERVAL_THRESHOLD = SystemProperties.getInt("persist.vivo.sars.requestcheckinterval", AbsVicoBrightness.DELAY_TIME);
    private static VivoDisplayFrozenChecker sInstance = null;
    private final InteractHistory mTouchHistory = new InteractHistory(MAX_INPUT_HISTORY_COUNT, TOUCH_WAIT_FOR_DRAW_TIME_THRESHOLD);
    private final InteractHistory mAppConsumedBackKeyHistory = new InteractHistory(MAX_BACK_KEY_HISTORY_COUNT, BACK_KEY_WAIT_FOR_DRAW_TIME_THRESHOLD);
    private final InteractHistory mImeConsumedBackKeyHistory = new InteractHistory(MAX_BACK_KEY_HISTORY_COUNT, BACK_KEY_WAIT_FOR_DRAW_TIME_THRESHOLD);
    private final InteractHistory mBackKeyCanceledHistory = new InteractHistory(MAX_BACK_KEY_HISTORY_COUNT, BACK_KEY_WAIT_FOR_DRAW_TIME_THRESHOLD);
    private final InteractHistory mImeBackKeyTimeoutHistory = new InteractHistory(MAX_BACK_KEY_HISTORY_COUNT, TOUCH_WAIT_FOR_DRAW_TIME_THRESHOLD * 2);
    private final LinkedList<Long> mLastCheckHistory = new LinkedList<>();
    private long mLastFrameTimestampCheckFromInput = SystemClock.elapsedRealtime() * 1000000;

    public static class ViewRootInfoLite {
        public boolean mIsWindowOpaque;
        public String mPackageName;
        public IWindow mWindow;
    }

    public static native long nativeGetLastFrameTimestamp();

    private VivoDisplayFrozenChecker() {
        VivoFrameworkFactory frameworkFactory = VivoFrameworkFactory.getFrameworkFactoryImpl();
        if (frameworkFactory != null) {
            this.mService = frameworkFactory.getSystemAutoRecoverManager();
        }
    }

    public static VivoDisplayFrozenChecker getInstance() {
        VivoDisplayFrozenChecker vivoDisplayFrozenChecker;
        synchronized (VivoDisplayFrozenChecker.class) {
            if (sInstance == null) {
                sInstance = new VivoDisplayFrozenChecker();
            }
            vivoDisplayFrozenChecker = sInstance;
        }
        return vivoDisplayFrozenChecker;
    }

    public void onInputEvent(InputEvent inputEvent, ViewRootInfoLite viewRootInfoLite) {
        DisplayFrozenStatus status = checkDisplayFrozen(inputEvent);
        if (status.mStatus != 0) {
            requestCheckException(status, viewRootInfoLite);
        }
    }

    private void requestCheckException(DisplayFrozenStatus status, ViewRootInfoLite viewRootInfoLite) {
        long now = SystemClock.elapsedRealtime();
        if (this.mService != null) {
            try {
                if (isInTimeInterval(now)) {
                    try {
                        switch (status.mStatus) {
                            case 1:
                                this.mService.requestCheckForInputException(viewRootInfoLite.mWindow, viewRootInfoLite.mIsWindowOpaque);
                                insertCheckHistory(now);
                                break;
                            case 2:
                            case 5:
                                this.mService.reportBackKeyException(viewRootInfoLite.mWindow, status.mStatus);
                                insertCheckHistory(now);
                                break;
                            case 3:
                                this.mService.reportImeBackKeyException((String) null, status.mStatus, viewRootInfoLite.mPackageName);
                                insertCheckHistory(now);
                                break;
                        }
                    } catch (Exception e) {
                        VLog.e(TAG, "requestCheckException cause exception: " + e);
                    }
                }
            } finally {
                reset();
            }
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public DisplayFrozenStatus checkDisplayFrozen(InputEvent event) {
        DisplayFrozenStatus status = new DisplayFrozenStatus();
        long now = SystemClock.elapsedRealtime();
        if (event instanceof MotionEvent) {
            MotionEvent motionEvent = (MotionEvent) event;
            int action = motionEvent.getActionMasked();
            int pointerCount = motionEvent.getPointerCount();
            if (pointerCount > 2) {
                this.mTouchHistory.clear();
                if (DEBUG) {
                    VLog.d(TAG, "There are " + pointerCount + " pointers, may be mistouch");
                }
                return status;
            }
            if (motionEvent.isFromSource(4098)) {
                switch (action) {
                    case 0:
                        updateFrameTimestamp();
                        this.mTouchHistory.addHistory(now);
                        break;
                    case 1:
                        updateFrameTimestamp();
                        if (this.mTouchHistory.isPanic() && isDisplayFrozenTimeout(now, TOUCH_WAIT_FOR_DRAW_TIME_THRESHOLD)) {
                            status.mStatus = 1;
                            break;
                        }
                        break;
                }
            }
        } else if (event instanceof KeyEvent) {
            KeyEvent keyEvent = (KeyEvent) event;
            if (500 == keyEvent.getKeyCode()) {
                this.mTouchHistory.clear();
                if (DEBUG) {
                    VLog.d(TAG, "KEYCODE_TS_LARGE_SUPPRESSION occurred, may be mistouch");
                }
                return status;
            }
            if (4 == keyEvent.getKeyCode()) {
                updateFrameTimestamp();
                if (1 == keyEvent.getAction()) {
                    if (keyEvent.isCanceled()) {
                        this.mBackKeyCanceledHistory.addHistory(now);
                    }
                    if (this.mImeConsumedBackKeyHistory.isPanic()) {
                        status.mStatus = 3;
                    } else if (this.mBackKeyCanceledHistory.isPanic()) {
                        status.mStatus = 5;
                    } else if (isInterceptBySelf(now)) {
                        status.mStatus = 2;
                    }
                    VLog.d(TAG, "Check display frozen result: " + status);
                }
            }
        }
        return status;
    }

    private boolean isInterceptBySelf(long now) {
        return this.mAppConsumedBackKeyHistory.isPanic() && isDisplayFrozenTimeout(now, (int) (((float) BACK_KEY_WAIT_FOR_DRAW_TIME_THRESHOLD) * 1.5f));
    }

    public void reset() {
        clearInputHistory();
        this.mLastFrameTimestampCheckFromInput = SystemClock.elapsedRealtime() * 1000000;
    }

    public void reportBackKeyFinished(long now, boolean consumedByIme) {
        if (consumedByIme) {
            this.mImeConsumedBackKeyHistory.addHistory(now);
        } else {
            this.mAppConsumedBackKeyHistory.addHistory(now);
        }
    }

    public void reportImeBackKeyTimeOut(long now, String inputMethodId, String packageName) {
        this.mImeBackKeyTimeoutHistory.addHistory(now);
        if (this.mImeBackKeyTimeoutHistory.isPanic()) {
            DisplayFrozenStatus status = new DisplayFrozenStatus();
            status.mStatus = 4;
            VLog.d(TAG, "Check display frozen result: " + status);
            if (this.mService != null && isInTimeInterval(now)) {
                try {
                    this.mService.reportImeBackKeyException(inputMethodId, status.mStatus, packageName);
                    insertCheckHistory(now);
                } catch (Exception e) {
                    VLog.e(TAG, "reportBackKeyException cause exception: " + e);
                }
            }
        }
    }

    private void updateFrameTimestamp() {
        long tempLastFrameTimestampCheckFromInput = nativeGetLastFrameTimestamp();
        if (tempLastFrameTimestampCheckFromInput != this.mLastFrameTimestampCheckFromInput) {
            clearInputHistory();
            this.mLastFrameTimestampCheckFromInput = tempLastFrameTimestampCheckFromInput;
        }
    }

    private void clearInputHistory() {
        this.mTouchHistory.clear();
        this.mAppConsumedBackKeyHistory.clear();
        this.mImeConsumedBackKeyHistory.clear();
        this.mBackKeyCanceledHistory.clear();
    }

    private boolean isDisplayFrozenTimeout(long now, int threshold) {
        return now - (this.mLastFrameTimestampCheckFromInput / 1000000) > ((long) threshold);
    }

    public void insertCheckHistory(long now) {
        if (this.mLastCheckHistory.size() >= 2) {
            this.mLastCheckHistory.remove(0);
        }
        this.mLastCheckHistory.add(Long.valueOf(now));
    }

    public boolean isInTimeInterval(long now) {
        if (this.mLastCheckHistory.size() == 0) {
            return true;
        }
        if (this.mLastCheckHistory.size() == 1) {
            return now - this.mLastCheckHistory.get(0).longValue() >= ((long) REQUEST_CHECK_INTERVAL_THRESHOLD) || now - this.mLastCheckHistory.get(0).longValue() <= ((long) TOUCH_WAIT_FOR_DRAW_TIME_THRESHOLD);
        }
        if (this.mLastCheckHistory.size() == 2) {
            return (now - this.mLastCheckHistory.get(1).longValue() <= ((long) TOUCH_WAIT_FOR_DRAW_TIME_THRESHOLD) && this.mLastCheckHistory.get(1).longValue() - this.mLastCheckHistory.get(0).longValue() >= ((long) REQUEST_CHECK_INTERVAL_THRESHOLD)) || now - this.mLastCheckHistory.get(1).longValue() >= ((long) REQUEST_CHECK_INTERVAL_THRESHOLD);
        }
        VLog.d(TAG, "mLastCheckHistory size = " + this.mLastCheckHistory.size() + "is invalid");
        return false;
    }

    public static class DisplayFrozenStatus {
        public static final int STATUS_BACK_KEY_FROZEN_BY_CANCELED = 5;
        public static final int STATUS_BACK_KEY_FROZEN_BY_IME_CONSUMED = 3;
        public static final int STATUS_BACK_KEY_FROZEN_BY_IME_TIMEOUT = 4;
        public static final int STATUS_BACK_KEY_FROZEN_BY_SELF = 2;
        public static final int STATUS_NORMAL = 0;
        public static final int STATUS_TOUCH_FROZEN = 1;
        public int mStatus = 0;

        public static String statusToString(int status) {
            switch (status) {
                case 0:
                    return "NORMAL";
                case 1:
                    return "TOUCH_FROZEN";
                case 2:
                    return "BACK_KEY_FROZEN_BY_SELF";
                case 3:
                    return "BACK_KEY_FROZEN_BY_IME_CONSUMED";
                case 4:
                    return "BACK_KEY_FROZEN_BY_IME_TIMEOUT";
                case 5:
                    return "BACK_KEY_FROZEN_BY_CANCELED";
                default:
                    return "UNKNOWN";
            }
        }

        public String toString() {
            return "DisplayFrozenStatus{mStatus=" + statusToString(this.mStatus) + '}';
        }
    }

    public void dump(String prefix, PrintWriter pw) {
        if (DEBUG) {
            pw.println(prefix + "VivoDisplayFrozenChecker info:");
            String newPrefix = prefix + "  ";
            pw.println(newPrefix + "mLastFrameTimestampCheckFromInput = " + (this.mLastFrameTimestampCheckFromInput / 1000000));
            this.mTouchHistory.dump("TouchHistory:", newPrefix, pw);
            this.mAppConsumedBackKeyHistory.dump("AppConsumedBackKeyHistory:", newPrefix, pw);
            this.mImeConsumedBackKeyHistory.dump("ImeConsumeBackKeyHistory:", newPrefix, pw);
            this.mImeBackKeyTimeoutHistory.dump("ImeBackKeyTimeoutHistory:", newPrefix, pw);
            this.mBackKeyCanceledHistory.dump("BackKeyCanceledHistory", newPrefix, pw);
            pw.println(newPrefix + "CheckHistory:");
            for (int i = 0; i < this.mLastCheckHistory.size(); i++) {
                pw.println(prefix + newPrefix + this.mLastCheckHistory.get(i));
            }
        }
    }
}
