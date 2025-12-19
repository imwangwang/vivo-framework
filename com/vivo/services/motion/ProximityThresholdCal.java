package com.vivo.services.motion;

import com.vivo.common.utils.VLog;
import com.vivo.sensor.sensoroperate.DeviceParaProvideService;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

/* loaded from: classes.dex */
public class ProximityThresholdCal {
    private static DeviceParaProvideService mDeviceParaProvideService = null;
    private static ProximityPara mProximityPara1 = null;
    private static ProximityPara mProximityPara2 = null;
    private static ProximityPara mProximityPara3 = null;
    private static int mProximityParaBase = -1;
    private static int mProximityCloseThreshold = -1;
    private static String PS_BASE_VALUE_PATH = "sys/devices/platform/als_ps/driver/ps_base_value";
    private static String TAG = "ProximityThresholdCal";

    private class ProximityPara {
        private int mAway;
        private int mCalDown;
        private int mCalUp;
        private int mClose;

        private ProximityPara() {
        }
    }

    private boolean readPsBaseValueFromFile() throws IOException {
        String str;
        StringBuilder sb;
        File file = new File(PS_BASE_VALUE_PATH);
        BufferedReader reader = null;
        try {
            try {
                BufferedReader reader2 = new BufferedReader(new FileReader(file));
                try {
                    String tempString = reader2.readLine();
                    reader2.close();
                    mProximityParaBase = Integer.valueOf(tempString).intValue();
                    VLog.d(TAG, "readPsBaseValueFromFile:" + mProximityParaBase);
                    try {
                        reader2.close();
                        return true;
                    } catch (IOException e1) {
                        VLog.d(TAG, "the readFile is:" + e1.getMessage());
                        return true;
                    }
                } catch (Exception e) {
                    VLog.d(TAG, "reader.readLine():" + e.getMessage());
                    try {
                        reader2.close();
                        return false;
                    } catch (IOException e2) {
                        e1 = e2;
                        str = TAG;
                        sb = new StringBuilder();
                        VLog.d(str, sb.append("the readFile is:").append(e1.getMessage()).toString());
                        return false;
                    }
                }
            } catch (FileNotFoundException e3) {
                VLog.d(TAG, "the readFile is:" + e3.getMessage());
                if (0 == 0) {
                    return false;
                }
                try {
                    reader.close();
                    return false;
                } catch (IOException e4) {
                    e1 = e4;
                    str = TAG;
                    sb = new StringBuilder();
                    VLog.d(str, sb.append("the readFile is:").append(e1.getMessage()).toString());
                    return false;
                }
            }
        } catch (Throwable th) {
            if (0 != 0) {
                try {
                    reader.close();
                } catch (IOException e12) {
                    VLog.d(TAG, "the readFile is:" + e12.getMessage());
                }
            }
            throw th;
        }
    }

    public ProximityThresholdCal() {
        if (mDeviceParaProvideService == null) {
            mDeviceParaProvideService = new DeviceParaProvideService();
        }
        if (mProximityPara1 == null) {
            mProximityPara1 = new ProximityPara();
            mProximityPara1.mCalDown = mDeviceParaProvideService.getPsOneStepMinValue();
            mProximityPara1.mCalUp = mDeviceParaProvideService.getPsOneStepMaxValue();
            mProximityPara1.mClose = mDeviceParaProvideService.getPsOneStepCloseValue();
            mProximityPara1.mAway = mDeviceParaProvideService.getPsOneStepAwayValue();
        }
        if (mProximityPara2 == null) {
            mProximityPara2 = new ProximityPara();
            mProximityPara2.mCalDown = mDeviceParaProvideService.getPsSecStepMinValue();
            mProximityPara2.mCalUp = mDeviceParaProvideService.getPsSecStepMaxValue();
            mProximityPara2.mClose = mDeviceParaProvideService.getPsSecStepCloseValue();
            mProximityPara2.mAway = mDeviceParaProvideService.getPsSecStepAwayValue();
        }
        if (mProximityPara3 == null) {
            mProximityPara3 = new ProximityPara();
            mProximityPara3.mCalDown = mDeviceParaProvideService.getPsThrStepMinValue();
            mProximityPara3.mCalUp = mDeviceParaProvideService.getPsThrStepMaxValue();
            mProximityPara3.mClose = mDeviceParaProvideService.getPsThrStepCloseValue();
            mProximityPara3.mAway = mDeviceParaProvideService.getPsThrStepAwayValue();
        }
        if (mProximityParaBase < 0 && !readPsBaseValueFromFile()) {
            mProximityParaBase = mDeviceParaProvideService.getPsBaseValue();
        }
    }

    public int GetProximityCloseThreshold() {
        float temCloseValue = -1.0f;
        float temAwayValue = -1.0f;
        if (mProximityCloseThreshold < 0) {
            if (mProximityParaBase > mProximityPara1.mCalDown && mProximityParaBase <= mProximityPara1.mCalUp) {
                temCloseValue = (mProximityPara1.mClose / 100.0f) * mProximityParaBase;
                temAwayValue = (mProximityPara1.mAway / 100.0f) * mProximityParaBase;
            } else if (mProximityParaBase > mProximityPara2.mCalDown && mProximityParaBase <= mProximityPara2.mCalUp) {
                temCloseValue = (mProximityPara2.mClose / 100.0f) * mProximityParaBase;
                temAwayValue = (mProximityPara2.mAway / 100.0f) * mProximityParaBase;
            } else if (mProximityParaBase > mProximityPara3.mCalDown && mProximityParaBase <= mProximityPara3.mCalUp) {
                temCloseValue = (mProximityPara3.mClose / 100.0f) * mProximityParaBase;
                temAwayValue = (mProximityPara3.mAway / 100.0f) * mProximityParaBase;
            }
            if (temCloseValue >= 0.0f && temAwayValue >= 0.0f) {
                mProximityCloseThreshold = (int) (((temCloseValue - temAwayValue) / 10.0f) + temAwayValue);
            }
        }
        return mProximityCloseThreshold;
    }
}
