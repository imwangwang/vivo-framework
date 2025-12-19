package com.vivo.sensor.SDC.fold.single;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterConnectionList;
import com.vivo.sensor.SDC.common.RegisterSensor;

/* loaded from: classes.dex */
public class FoldStatus {
    private static final int MSG_CHECK_FOLD_EXCEPTION = 5;
    private static final int MSG_HANDLE_REGISTER_INFO = 3;
    private static final int MSG_REMOVE_TIMEOUT = 4;
    private static final int MSG_SHUTDOWN_REBOOT = 6;
    private static final int MSG_UPDATE_FOLD_STATUS = 1;
    private static final int MSG_UPDATE_FOLD_TIME = 2;
    private Context mContext;
    private FoldRecord mFoldRecord;
    private FoldStatusHandler mHandler;
    private RegisterConnectionList mRegisterAngleList;
    private static String TAG = "FoldStatus";
    public static int FOLD_STATUS_UNKNOWN = -1;
    public static int FOLD_STATUS_FOLDED = 1;
    public static int FOLD_STATUS_UNFOLD = 2;
    public static int FOLD_STATUS_HOVER = 3;
    public static int MAIN_SCREEN_EXCEPTION = 1;
    public static int SECOND_SCREEN_EXCEPTION = 2;
    private static int FOLDDEVICECHANGED = 1;
    private static int FOLDANGLECHANGED = 2;
    private static int SCREENOFF = 3;
    private static int HOVER_UNKNOWN = -1;
    private static int NOT_HOVER = 0;
    private static int HOVER = 1;
    private static int mLastFoldState = -1;
    private static int mLastFoldAngleHover = -1;
    private static int mLastFoldStatus = FOLD_STATUS_UNKNOWN;
    private static FoldStatus sInstance = null;
    private int mLastReportFoldAngleHover = -1;
    private long mLastFoldStatusTime = FOLD_STATUS_UNKNOWN;
    private boolean mCheckException = false;

    public static FoldStatus getInstance(Context context) {
        if (sInstance == null) {
            synchronized (FoldStatus.class) {
                if (sInstance == null) {
                    sInstance = new FoldStatus(context);
                }
            }
        }
        return sInstance;
    }

    private FoldStatus(Context context) {
        this.mContext = null;
        this.mHandler = null;
        this.mRegisterAngleList = null;
        this.mFoldRecord = null;
        this.mContext = context;
        this.mRegisterAngleList = new RegisterConnectionList(this.mContext);
        this.mHandler = new FoldStatusHandler(SDCImpl.getThread().getLooper());
        this.mFoldRecord = FoldRecord.getInstance(context);
    }

    public void notifyFoldState(int state) {
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = FOLDDEVICECHANGED;
        msg.arg2 = state;
        this.mHandler.sendMessage(msg);
    }

    public void notifyFoldAngleChanged(int angle) {
        if (this.mCheckException) {
            this.mHandler.removeMessages(5);
            this.mHandler.sendEmptyMessageDelayed(5, 300L);
        }
        int hover = angle > 160 ? 0 : 1;
        if (this.mLastReportFoldAngleHover == hover) {
            return;
        }
        this.mLastReportFoldAngleHover = hover;
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = FOLDANGLECHANGED;
        msg.arg2 = hover;
        this.mHandler.sendMessage(msg);
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        if (type == 36 || type == 66582) {
            Message msg = this.mHandler.obtainMessage(3);
            msg.arg1 = type;
            msg.arg2 = enable;
            msg.obj = pkg;
            this.mHandler.sendMessage(msg);
        }
    }

    public void notifyShutdownReboot() {
        this.mHandler.sendEmptyMessage(6);
    }

    public void notifyUpdateFoldStatus() {
        this.mHandler.sendEmptyMessage(2);
    }

    public void notifyScreenState(boolean screenOn) {
        this.mHandler.sendEmptyMessage(4);
        if (screenOn) {
            this.mLastFoldStatusTime = SystemClock.elapsedRealtime() / 1000;
            this.mHandler.sendEmptyMessage(5);
        } else {
            Message msg = this.mHandler.obtainMessage(1);
            msg.arg1 = SCREENOFF;
            msg.arg2 = 0;
            this.mHandler.sendMessage(msg);
        }
    }

    private class FoldStatusHandler extends Handler {
        public FoldStatusHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    FoldStatus.this.handleFoldStatusChanged(msg.arg1, msg.arg2);
                    break;
                case 2:
                    FoldStatus.this.updateFoldStatus();
                    break;
                case 3:
                    FoldStatus.this.handleRegisterInfo((String) msg.obj, msg.arg1, msg.arg2);
                    break;
                case 4:
                    FoldStatus.this.mRegisterAngleList.removeTimeOut(true, 2);
                    break;
                case 5:
                    FoldStatus.this.checkFoldException();
                    break;
                case 6:
                    FoldStatus.this.handleShutdownReboot();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFoldStatusChanged(int changeType, int state) {
        this.mFoldRecord.handleAppUseInfo();
        long curRealTime = SystemClock.elapsedRealtime() / 1000;
        if (changeType == FOLDDEVICECHANGED) {
            handleFoldState(curRealTime, true);
            mLastFoldState = state;
        } else if (changeType == FOLDANGLECHANGED) {
            handleFoldAngleState(curRealTime);
            mLastFoldAngleHover = state;
        } else if (changeType == SCREENOFF) {
            handleScreenOff(curRealTime);
        }
        this.mLastFoldStatusTime = curRealTime;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleShutdownReboot() {
        updateFoldStatus();
        this.mFoldRecord.updateAppUseTimeList(getCurrentFoldStatus());
    }

    public void updateFoldStatus() {
        long curRealTime = SystemClock.elapsedRealtime() / 1000;
        handleFoldState(curRealTime, false);
        this.mLastFoldStatusTime = curRealTime;
    }

    private void handleFoldState(long curRealTime, boolean change) {
        if (RegisterSensor.getInstance(this.mContext).isFoldAngleRegistered()) {
            if (mLastFoldState == 0 && mLastFoldAngleHover != HOVER) {
                return;
            }
            if (mLastFoldState == 1 && mLastFoldStatus == FOLD_STATUS_HOVER) {
                return;
            }
        }
        int foldStatus = FOLD_STATUS_UNKNOWN;
        if (mLastFoldState == 0) {
            foldStatus = FOLD_STATUS_FOLDED;
        } else if (mLastFoldState == 1 && mLastFoldAngleHover != HOVER) {
            foldStatus = FOLD_STATUS_UNFOLD;
        } else if (mLastFoldState == 1) {
            foldStatus = FOLD_STATUS_HOVER;
        }
        long internal = curRealTime - this.mLastFoldStatusTime;
        if (!CommonInfo.isScreenOn()) {
            internal = 0;
        }
        if (change && foldStatus != FOLD_STATUS_UNKNOWN && mLastFoldStatus != foldStatus) {
            mLastFoldStatus = foldStatus;
            this.mFoldRecord.updateFoldStatusStatistics(foldStatus, internal, change);
            this.mFoldRecord.updateAppUseInfo(CommonInfo.getCurrentPkg());
            this.mFoldRecord.putAppUseInfoVcode(foldStatus);
        }
    }

    private void handleFoldAngleState(long curRealTime) {
        if (mLastFoldAngleHover != NOT_HOVER || mLastFoldStatus == FOLD_STATUS_HOVER || mLastFoldStatus == FOLD_STATUS_UNKNOWN) {
            if (mLastFoldAngleHover == HOVER && mLastFoldStatus == FOLD_STATUS_HOVER) {
                return;
            }
            int foldStatus = FOLD_STATUS_UNKNOWN;
            if (mLastFoldAngleHover == NOT_HOVER && mLastFoldState == 0) {
                foldStatus = FOLD_STATUS_FOLDED;
            } else if (mLastFoldAngleHover == NOT_HOVER && mLastFoldState == 1) {
                foldStatus = FOLD_STATUS_UNFOLD;
            } else if (mLastFoldAngleHover == HOVER && mLastFoldState == 1) {
                foldStatus = FOLD_STATUS_HOVER;
            }
            long internal = curRealTime - this.mLastFoldStatusTime;
            if (!CommonInfo.isScreenOn()) {
                internal = 0;
            }
            if (foldStatus != FOLD_STATUS_UNKNOWN && mLastFoldStatus != foldStatus) {
                mLastFoldStatus = foldStatus;
                this.mFoldRecord.updateFoldStatusStatistics(foldStatus, internal, true);
                this.mFoldRecord.updateAppUseInfo(CommonInfo.getCurrentPkg());
                this.mFoldRecord.putAppUseInfoVcode(foldStatus);
            }
        }
    }

    private void handleScreenOff(long curRealTime) {
        int foldStatus = FOLD_STATUS_UNKNOWN;
        if (mLastFoldState == 0) {
            foldStatus = FOLD_STATUS_FOLDED;
        } else if (mLastFoldState == 1 && mLastFoldAngleHover != HOVER) {
            foldStatus = FOLD_STATUS_UNFOLD;
        } else if (mLastFoldState == 1) {
            foldStatus = FOLD_STATUS_HOVER;
        }
        long internal = curRealTime - this.mLastFoldStatusTime;
        if (foldStatus != FOLD_STATUS_UNKNOWN) {
            this.mFoldRecord.updateFoldStatusStatistics(foldStatus, internal, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleRegisterInfo(String pkg, int type, int enable) {
        if (CommonInfo.isScreenOn()) {
            String key = pkg + VivoRemoteClipConstans.UNIX_SEPARATOR + type;
            boolean result = this.mRegisterAngleList.containsKey(key);
            if (1 == enable) {
                this.mRegisterAngleList.enable(pkg, type);
                if (!result) {
                    RegisterSensor.getInstance(this.mContext).registerFoldAngle();
                    return;
                }
                return;
            }
            if (enable == 0) {
                this.mRegisterAngleList.disable(pkg, type);
                if (result && !this.mRegisterAngleList.containsKey(key) && this.mRegisterAngleList.size() <= 1) {
                    RegisterSensor.getInstance(this.mContext).unregisterFoldAngle(true);
                }
            }
        }
    }

    public void resetFoldAngle() {
        mLastFoldAngleHover = HOVER_UNKNOWN;
        this.mLastReportFoldAngleHover = HOVER_UNKNOWN;
        this.mHandler.removeMessages(3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkFoldException() {
        if (RegisterSensor.getInstance(this.mContext).isFoldAngleRegistered()) {
            int angle = CommonInfo.getFoldAngle();
            int fold = CommonInfo.getFoldState();
            if (this.mCheckException) {
                this.mCheckException = false;
                RegisterSensor.getInstance(this.mContext).unregisterFoldAngle(true);
            }
            if (fold == 0 && angle > 20) {
                this.mFoldRecord.updateFoldExceptionStatistics(SECOND_SCREEN_EXCEPTION);
                return;
            } else {
                if (fold == 1 && angle < 10) {
                    this.mFoldRecord.updateFoldExceptionStatistics(MAIN_SCREEN_EXCEPTION);
                    return;
                }
                return;
            }
        }
        RegisterSensor.getInstance(this.mContext).registerFoldAngle();
        this.mCheckException = true;
    }

    public static int getCurrentFoldStatus() {
        int foldStatus = FOLD_STATUS_UNKNOWN;
        if (mLastFoldState == 0) {
            int foldStatus2 = FOLD_STATUS_FOLDED;
            return foldStatus2;
        }
        if (mLastFoldState == 1 && mLastFoldAngleHover != HOVER) {
            int foldStatus3 = FOLD_STATUS_UNFOLD;
            return foldStatus3;
        }
        if (mLastFoldState == 1) {
            int foldStatus4 = FOLD_STATUS_HOVER;
            return foldStatus4;
        }
        return foldStatus;
    }
}
