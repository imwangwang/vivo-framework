package com.vivo.sensor.SDC.fold.single;

import android.content.Context;
import com.vivo.sensor.SDC.fold.combination.FormRecord;

/* loaded from: classes.dex */
public class SingleFoldImpl {
    private static SingleFoldImpl sInstance = null;
    private Context mContext;
    private FoldRecord mFoldRecord;
    private FoldStatus mFoldStatus;
    private Holster mHolsterFold;

    public static SingleFoldImpl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (SingleFoldImpl.class) {
                if (sInstance == null) {
                    sInstance = new SingleFoldImpl(context);
                }
            }
        }
        return sInstance;
    }

    private SingleFoldImpl(Context context) {
        this.mContext = context;
        this.mHolsterFold = Holster.getInstance(context);
        this.mFoldStatus = FoldStatus.getInstance(context);
        this.mFoldRecord = FoldRecord.getInstance(context);
    }

    public void notifyFoldState(int state) {
        this.mFoldStatus.notifyFoldState(state);
    }

    public void notifyShutdownReboot() {
        this.mFoldStatus.notifyShutdownReboot();
    }

    public void notifySensorRegisterInfo(String pkg, int type, int enable) {
        this.mFoldStatus.notifySensorRegisterInfo(pkg, type, enable);
    }

    public void notifyHolsterHallState(int state) {
        this.mHolsterFold.notifyHolsterHallState(state);
    }

    public void notifyDateChange() {
        this.mHolsterFold.notifyDateChange();
    }

    public void notifySdcReset() {
        this.mFoldRecord.notifySdcReset();
    }

    public void notifyBootCompleted() {
        this.mFoldRecord.notifyBootCompleted();
    }

    public void notifyScreenState(boolean screenOn) {
        this.mFoldRecord.notifyScreenState(screenOn);
        this.mFoldStatus.notifyScreenState(screenOn);
    }

    public void onForegroundActivitiesChanged(String pkgName) {
        this.mFoldRecord.onForegroundActivitiesChanged(pkgName);
        FormRecord.getInstance(this.mContext).onForegroundActivitiesChanged(pkgName);
    }

    public void notifyRecordVcode() {
        this.mFoldStatus.notifyUpdateFoldStatus();
        this.mFoldRecord.notifyRecordVcode();
    }
}
