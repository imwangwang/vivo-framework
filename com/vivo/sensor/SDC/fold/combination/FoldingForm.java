package com.vivo.sensor.SDC.fold.combination;

import android.content.Context;
import android.os.SystemClock;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.common.CommonInfo;

/* loaded from: classes.dex */
public class FoldingForm {
    public static final int DEVICE_STATE_CAMERA_SELFIE = 101;
    public static final int DEVICE_STATE_DOUBLE_SCREEN = 100;
    public static final int DEVICE_STATE_FOLD = 0;
    public static final int DEVICE_STATE_FOLD_LOCK = 103;
    public static final int DEVICE_STATE_FOLD_LOCK_POWER_SAVE = 104;
    public static final int DEVICE_STATE_QUIT_CAMERA_SELFIE = 102;
    public static final int DEVICE_STATE_STATE_STAND = 105;
    public static final int DEVICE_STATE_STATE_VERTICAL = 106;
    public static final int DEVICE_STATE_UNFOLD = 1;
    public static final int DEVICE_UNKNOWN = -1;
    public static final int FOLDED_HOLSTER_NORMAL_FOLDED = 2;
    public static final int FOLDED_HOLSTER_NORMAL_FOLDED_LESS_FIVE_SECONDS_TO_REVERSE_FOLDED = 18;
    public static final int FOLDED_HOLSTER_NORMAL_FOLDED_LESS_FIVE_SECONDS_TO_UNFOLD = 17;
    public static final int FOLDED_HOLSTER_NORMAL_FOLDED_MORE_FIVE_SECONDS_TO_REVERSE_FOLDED = 30;
    public static final int FOLDED_HOLSTER_NORMAL_FOLDED_MORE_FIVE_SECONDS_TO_UNFOLD = 29;
    public static final int FOLDED_HOLSTER_REVERSE_FOLDED = 1;
    public static final int FOLDED_HOLSTER_REVERSE_FOLDED_LESS_FIVE_SECONDS_TO_NORMAL_FOLDED = 16;
    public static final int FOLDED_HOLSTER_REVERSE_FOLDED_LESS_FIVE_SECONDS_TO_UNFOLD = 15;
    public static final int FOLDED_HOLSTER_REVERSE_FOLDED_MORE_FIVE_SECONDS_TO_NORMAL_FOLDED = 28;
    public static final int FOLDED_HOLSTER_REVERSE_FOLDED_MORE_FIVE_SECONDS_TO_UNFOLD = 27;
    public static final int FOLDED_HOLSTER_UNFOLD = 3;
    public static final int FOLDED_HOLSTER_UNFOLD_LESS_FIVE_SECONDS_TO_NORMAL_FOLDED = 14;
    public static final int FOLDED_HOLSTER_UNFOLD_LESS_FIVE_SECONDS_TO_REVERSE_FOLDED = 13;
    public static final int FOLDED_HOLSTER_UNFOLD_MORE_FIVE_SECONDS_TO_NORMAL_FOLDED = 26;
    public static final int FOLDED_HOLSTER_UNFOLD_MORE_FIVE_SECONDS_TO_REVERSE_FOLDED = 25;
    public static final int FOLDED_NO_HOLSTER = 10;
    public static final int HALF_FOLDED_HOLSTER_NORMAL_FOLDED = 8;
    public static final int HALF_FOLDED_HOLSTER_REVERSE_FOLDED = 7;
    public static final int HALF_FOLDED_HOLSTER_UNFOLD = 9;
    public static final int HALF_FOLDED_NO_HOLSTER = 11;
    public static final int HOLSTER_NORMAL_FOLDED = 0;
    public static final int HOLSTER_REVERSE_FOLDED = 2;
    public static final int HOLSTER_UNFOLD = 1;
    public static final int HOLSTER_UNKNOWN = -1;
    public static final int UNFOLD_HOLSTER_NORMAL_FOLDED = 5;
    public static final int UNFOLD_HOLSTER_NORMAL_FOLDED_LESS_FIVE_SECONDS_TO_REVERSE_FOLDED = 20;
    public static final int UNFOLD_HOLSTER_NORMAL_FOLDED_LESS_FIVE_SECONDS_TO_UNFOLD = 19;
    public static final int UNFOLD_HOLSTER_NORMAL_FOLDED_MORE_FIVE_SECONDS_TO_REVERSE_FOLDED = 32;
    public static final int UNFOLD_HOLSTER_NORMAL_FOLDED_MORE_FIVE_SECONDS_TO_UNFOLD = 31;
    public static final int UNFOLD_HOLSTER_REVERSE_FOLDED = 4;
    public static final int UNFOLD_HOLSTER_REVERSE_FOLDED_LESS_FIVE_SECONDS_TO_NORMAL_FOLDED = 24;
    public static final int UNFOLD_HOLSTER_REVERSE_FOLDED_LESS_FIVE_SECONDS_TO_UNFOLD = 23;
    public static final int UNFOLD_HOLSTER_REVERSE_FOLDED_MORE_FIVE_SECONDS_TO_NORMAL_FOLDED = 36;
    public static final int UNFOLD_HOLSTER_REVERSE_FOLDED_MORE_FIVE_SECONDS_TO_UNFOLD = 35;
    public static final int UNFOLD_HOLSTER_UNFOLD = 6;
    public static final int UNFOLD_HOLSTER_UNFOLD_LESS_FIVE_SECONDS_TO_NORMAL_FOLDED = 21;
    public static final int UNFOLD_HOLSTER_UNFOLD_LESS_FIVE_SECONDS_TO_REVERSE_FOLDED = 22;
    public static final int UNFOLD_HOLSTER_UNFOLD_MORE_FIVE_SECONDS_TO_NORMAL_FOLDED = 33;
    public static final int UNFOLD_HOLSTER_UNFOLD_MORE_FIVE_SECONDS_TO_REVERSE_FOLDED = 34;
    public static final int UNFOLD_NO_HOLSTER = 12;
    public static final int UNFOLD_PHONE = 0;
    private static FoldingForm sInstance = null;
    private Context mContext;
    private int mFoldingForm = 0;
    private int mLastFoldingForm = 0;
    private long mFoldingFormChangeTime = -1;
    private long mLastFoldingFormChangeTime = -1;

    public static FoldingForm getInstance(Context context) {
        if (sInstance == null) {
            synchronized (FoldingForm.class) {
                if (sInstance == null) {
                    sInstance = new FoldingForm(context);
                }
            }
        }
        return sInstance;
    }

    private FoldingForm(Context context) {
        this.mContext = context;
    }

    public int getFoldingForm() {
        if (CommonInfo.getDeviceState() != 100) {
            return this.mFoldingForm;
        }
        return -1;
    }

    public void updateFoldingForm() {
        int type = 0;
        if (CommonInfo.getFoldState() == 0) {
            type = getFoldedForm(CommonInfo.getHolsterHallState());
        } else if (CommonInfo.getFoldState() == 1) {
            type = getUnfoldForm(CommonInfo.getHolsterHallState(), CommonInfo.getFoldAngle());
        }
        if (this.mFoldingForm == type) {
            return;
        }
        if (this.mFoldingForm != 0) {
            FormRecord.getInstance(this.mContext).notifyFoldingFormChanged(this.mFoldingForm, type);
        }
        this.mLastFoldingForm = this.mFoldingForm;
        this.mLastFoldingFormChangeTime = this.mFoldingFormChangeTime;
        this.mFoldingForm = type;
        this.mFoldingFormChangeTime = SystemClock.elapsedRealtime();
    }

    private int getFoldedForm(int holsterHall) {
        if (holsterHall == 0) {
            return 2;
        }
        if (holsterHall == 1) {
            return 3;
        }
        if (holsterHall == 2) {
            return 1;
        }
        if (holsterHall != -1) {
            return 0;
        }
        return 10;
    }

    private int getUnfoldForm(int holsterHall, int angle) {
        if (angle < 160) {
            if (holsterHall == 0) {
                return 8;
            }
            if (holsterHall == 1) {
                return 9;
            }
            if (holsterHall == 2) {
                return 7;
            }
            if (holsterHall != -1) {
                return 0;
            }
            return 11;
        }
        if (holsterHall == 0) {
            return 5;
        }
        if (holsterHall == 1) {
            return 6;
        }
        if (holsterHall == 2) {
            return 4;
        }
        if (holsterHall != -1) {
            return 0;
        }
        return 12;
    }

    public int getFoldingFormStatusChange() {
        int type = 0;
        if (this.mLastFoldingForm == 3) {
            type = handleFoldedHolsterUnfold();
        } else if (this.mLastFoldingForm == 1) {
            type = handleFoldedHolsterReverseFolded();
        } else if (this.mLastFoldingForm == 2) {
            type = handleFoldedHolsterNormalFolded();
        } else if (this.mLastFoldingForm == 5) {
            type = handleUnfoldHolsterNormalFolded();
        } else if (this.mLastFoldingForm == 6) {
            type = handleUnfoldHolsterUnfold();
        } else if (this.mLastFoldingForm == 4) {
            type = handleUnfoldHolsterReverseFolded();
        }
        if (CommonInfo.getDeviceState() != 100) {
            return type;
        }
        return -1;
    }

    private int handleFoldedHolsterUnfold() {
        int type;
        if (this.mFoldingForm == 1) {
            type = isLessFiveSeconds() ? 13 : 0;
            if (isMoreFiveSeconds()) {
                return 25;
            }
            return type;
        }
        if (this.mFoldingForm != 2) {
            return 0;
        }
        type = isLessFiveSeconds() ? 14 : 0;
        if (isMoreFiveSeconds()) {
            return 26;
        }
        return type;
    }

    private int handleFoldedHolsterReverseFolded() {
        int type;
        if (this.mFoldingForm == 2) {
            type = isLessFiveSeconds() ? 16 : 0;
            if (isMoreFiveSeconds()) {
                return 28;
            }
            return type;
        }
        if (this.mFoldingForm != 3) {
            return 0;
        }
        type = isLessFiveSeconds() ? 15 : 0;
        if (isMoreFiveSeconds()) {
            return 27;
        }
        return type;
    }

    private int handleFoldedHolsterNormalFolded() {
        int type;
        if (this.mFoldingForm == 1) {
            type = isLessFiveSeconds() ? 18 : 0;
            if (isMoreFiveSeconds()) {
                return 30;
            }
            return type;
        }
        if (this.mFoldingForm != 3) {
            return 0;
        }
        type = isLessFiveSeconds() ? 17 : 0;
        if (isMoreFiveSeconds()) {
            return 29;
        }
        return type;
    }

    private int handleUnfoldHolsterNormalFolded() {
        int type;
        if (this.mFoldingForm == 4) {
            type = isLessFiveSeconds() ? 20 : 0;
            if (isMoreFiveSeconds()) {
                return 32;
            }
            return type;
        }
        if (this.mFoldingForm != 6) {
            return 0;
        }
        type = isLessFiveSeconds() ? 19 : 0;
        if (isMoreFiveSeconds()) {
            return 31;
        }
        return type;
    }

    private int handleUnfoldHolsterUnfold() {
        int type;
        if (this.mFoldingForm == 4) {
            type = isLessFiveSeconds() ? 22 : 0;
            if (isMoreFiveSeconds()) {
                return 34;
            }
            return type;
        }
        if (this.mFoldingForm != 5) {
            return 0;
        }
        type = isLessFiveSeconds() ? 21 : 0;
        if (isMoreFiveSeconds()) {
            return 33;
        }
        return type;
    }

    private int handleUnfoldHolsterReverseFolded() {
        int type;
        if (this.mFoldingForm == 6) {
            type = isLessFiveSeconds() ? 23 : 0;
            if (isMoreFiveSeconds()) {
                return 35;
            }
            return type;
        }
        if (this.mFoldingForm != 5) {
            return 0;
        }
        type = isLessFiveSeconds() ? 24 : 0;
        if (isMoreFiveSeconds()) {
            return 36;
        }
        return type;
    }

    private boolean isLessFiveSeconds() {
        long internal = SystemClock.elapsedRealtime() - this.mLastFoldingFormChangeTime;
        return this.mLastFoldingFormChangeTime > 0 && internal < VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS;
    }

    private boolean isMoreFiveSeconds() {
        long internal = SystemClock.elapsedRealtime() - this.mLastFoldingFormChangeTime;
        if (this.mLastFoldingFormChangeTime > 0 && internal >= VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS) {
            return true;
        }
        long internal2 = SystemClock.elapsedRealtime() - this.mFoldingFormChangeTime;
        long internal3 = this.mLastFoldingFormChangeTime;
        return internal3 < 0 && this.mFoldingFormChangeTime > 0 && internal2 >= VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS;
    }
}
