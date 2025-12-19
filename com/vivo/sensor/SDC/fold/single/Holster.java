package com.vivo.sensor.SDC.fold.single;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class Holster {
    private static final int HOUR = 3600000;
    private static final int MSG_DATE_CHANEG = 3;
    private static final int MSG_HOLSTER_STATUS_CHANGE = 2;
    private static final int MSG_INIT_HOLSTER_STATUS = 1;
    private static final String WEAR_HOLSTER = "wear_holster";
    private Context mContext;
    private HolsterHandler mHandler;
    private static String TAG = "Holster";
    private static int[] mWearHolsterStatus = {0, 0, 0};
    private static Holster sInstance = null;
    private long mLastSysTime = -1;
    private boolean mIsBoot = false;

    public static Holster getInstance(Context context) {
        if (sInstance == null) {
            synchronized (Holster.class) {
                if (sInstance == null) {
                    sInstance = new Holster(context);
                }
            }
        }
        return sInstance;
    }

    private Holster(Context context) {
        this.mContext = null;
        this.mHandler = null;
        this.mContext = context;
        this.mHandler = new HolsterHandler(SDCImpl.getThread().getLooper());
        this.mHandler.sendEmptyMessage(1);
    }

    public void notifyHolsterHallState(int state) {
        if (CommonInfo.getHolsterHallState() != state && CommonInfo.getHolsterHallState() != -1) {
            this.mHandler.sendEmptyMessage(2);
        }
    }

    public void notifyBootCompleted() {
        this.mLastSysTime = System.currentTimeMillis();
        this.mIsBoot = true;
    }

    public void notifyDateChange() {
        Message msg = this.mHandler.obtainMessage(3);
        msg.obj = Long.valueOf(System.currentTimeMillis());
        this.mHandler.sendMessage(msg);
    }

    private class HolsterHandler extends Handler {
        public HolsterHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    Holster.this.initHolsterStatus();
                    break;
                case 2:
                    Holster.this.handleHolsterStatusChange();
                    break;
                case 3:
                    Holster.this.updateHolsterStatus(((Long) msg.obj).longValue());
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initHolsterStatus() {
        try {
            String wear = Settings.System.getString(this.mContext.getContentResolver(), WEAR_HOLSTER);
            if (wear == null) {
                wear = "0-0";
            }
            String[] recordStr = wear.split("-");
            int len = mWearHolsterStatus.length > recordStr.length ? recordStr.length : mWearHolsterStatus.length;
            for (int index = 0; index < len; index++) {
                mWearHolsterStatus[index] = Integer.parseInt(recordStr[index]);
            }
            for (int index2 = len; index2 < mWearHolsterStatus.length; index2++) {
                mWearHolsterStatus[index2] = 0;
            }
        } catch (Exception e) {
            SElog.e(TAG, "initHolsterStatus error" + e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleHolsterStatusChange() {
        try {
            int[] iArr = mWearHolsterStatus;
            iArr[2] = iArr[2] + 1;
            if (mWearHolsterStatus[2] >= 5) {
                mWearHolsterStatus[1] = 1;
            }
        } catch (Exception e) {
            SElog.e(TAG, "handleHolsterStatusChange error" + e);
        }
        updateDataBaseRecord();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateHolsterStatus(long curTime) {
        long internal = curTime - this.mLastSysTime;
        if (this.mLastSysTime > 0 && ((!this.mIsBoot && internal > 43200000) || (this.mIsBoot && internal > 0))) {
            mWearHolsterStatus[0] = mWearHolsterStatus[1];
            updateWearHolsterStatus(curTime);
        }
        if (internal < 0 || (!this.mIsBoot && internal < 43200000)) {
            mWearHolsterStatus[0] = 0;
            updateWearHolsterStatus(curTime);
        }
        if (this.mLastSysTime < 0) {
            mWearHolsterStatus[0] = mWearHolsterStatus[1];
            updateWearHolsterStatus(curTime);
        }
    }

    private void updateWearHolsterStatus(long curTime) {
        if (this.mIsBoot) {
            this.mIsBoot = false;
        }
        this.mLastSysTime = curTime;
        mWearHolsterStatus[1] = 0;
        mWearHolsterStatus[2] = 0;
        updateDataBaseRecord();
    }

    private void updateDataBaseRecord() {
        try {
            String info = "" + mWearHolsterStatus[0] + "-" + mWearHolsterStatus[1] + "-" + mWearHolsterStatus[2];
            Settings.System.putString(this.mContext.getContentResolver(), WEAR_HOLSTER, info);
        } catch (Exception e) {
            SElog.e(TAG, "updateDataBaseRecord error" + e);
        }
    }

    public static int hasHolster() {
        return (mWearHolsterStatus[0] == 1 || mWearHolsterStatus[1] == 1) ? 1 : 0;
    }
}
