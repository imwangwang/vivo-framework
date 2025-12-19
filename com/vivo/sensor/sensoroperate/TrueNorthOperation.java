package com.vivo.sensor.sensoroperate;

import android.content.ContentResolver;
import android.content.Context;
import android.os.SystemClock;
import android.provider.Settings;
import com.vivo.sensor.common.SElog;

/* loaded from: classes.dex */
public class TrueNorthOperation {
    private static final String TAG = "TrueNorthOperation";
    public static final int TRUE_NORTH_DATA_CMD = 6401;
    public static final int TRUE_NORTH_T1_CMD = 6402;
    public static final int TRUE_NORTH_T2_CMD = 6403;
    public static TrueNorthOperation mInstance = null;
    private ContentResolver mContentResolver;
    private Context mContext;
    private FactoryOperationImpl mFactoryOperationImpl;
    private SensorTestResult resultA = new SensorTestResult();
    private SensorTestResult resultB = new SensorTestResult();
    private SensorTestResult resultC = new SensorTestResult();
    public SensorTestResultCallback mSensorTestResultCallback = new SensorTestResultCallback() { // from class: com.vivo.sensor.sensoroperate.TrueNorthOperation.1
        @Override // com.vivo.sensor.sensoroperate.SensorTestResultCallback
        public void operateResult(SensorTestResult result) {
            int trueNorthCali = (int) result.mTestVal[0];
            long trueNorthTime = SystemClock.elapsedRealtime();
            Settings.Global.putInt(TrueNorthOperation.this.mContentResolver, "true_north_cali", trueNorthCali);
            Settings.Global.putLong(TrueNorthOperation.this.mContentResolver, "true_north_cali_time", trueNorthTime);
        }
    };

    public static synchronized TrueNorthOperation getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new TrueNorthOperation(context);
        }
        return mInstance;
    }

    private TrueNorthOperation(Context context) {
        this.mFactoryOperationImpl = null;
        this.mContext = context;
        this.mFactoryOperationImpl = FactoryOperationImpl.getInstance(context);
        this.mContentResolver = this.mContext.getContentResolver();
    }

    public void sendTrueNorthMessagesToDriver(String message, String ts1, String ts2) throws NumberFormatException {
        long mTrueNorthTs1 = Long.parseLong(ts1);
        long mTrueNorthTs2 = Long.parseLong(ts2);
        String[] msgSplit = message.split(",");
        float[] param = new float[4];
        int[] newParamAsIntBits = new int[4];
        for (int i = 0; i < msgSplit.length; i++) {
            param[i] = Float.parseFloat(msgSplit[i]);
            newParamAsIntBits[i] = Float.floatToIntBits(param[i]);
        }
        SElog.i(TAG, "newParamAsIntBits0 = " + newParamAsIntBits[0] + "; newParamAsIntBits1 = " + newParamAsIntBits[1] + "; newParamAsIntBits2 = " + newParamAsIntBits[2] + "; newParamAsIntBits3 = " + newParamAsIntBits[3] + "; t1HighLong = " + getHighLong(mTrueNorthTs1) + "; t1LowLong = " + getLowLong(mTrueNorthTs1) + "; t1ReValue = " + (((getHighLong(mTrueNorthTs1) << 32) & (-4294967296L)) | (getLowLong(mTrueNorthTs1) & 4294967295L)) + "; t2HighLong = " + getHighLong(mTrueNorthTs2) + "; t2LowLong = " + getLowLong(mTrueNorthTs2) + "; t2ReValue = " + ((getLowLong(mTrueNorthTs2) & 4294967295L) | ((getHighLong(mTrueNorthTs2) << 32) & (-4294967296L))));
        int[] cmdA = {newParamAsIntBits[0], newParamAsIntBits[1], newParamAsIntBits[2]};
        this.mFactoryOperationImpl.vivoSensorTest(TRUE_NORTH_DATA_CMD, this.resultA, cmdA, 0L);
        int[] cmdB = {newParamAsIntBits[3], getHighLong(mTrueNorthTs1), getLowLong(mTrueNorthTs1)};
        this.mFactoryOperationImpl.vivoSensorTest(TRUE_NORTH_T1_CMD, this.resultB, cmdB, 0L);
        int[] cmdC = {getHighLong(mTrueNorthTs2), getLowLong(mTrueNorthTs2), 0};
        this.mFactoryOperationImpl.vivoSensorTest(TRUE_NORTH_T2_CMD, this.resultC, cmdC, 0L, this.mSensorTestResultCallback);
    }

    private static int getHighLong(long val) {
        return (int) (((-4294967296L) & val) >> 32);
    }

    private static int getLowLong(long val) {
        return (int) (4294967295L & val);
    }
}
