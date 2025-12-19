package com.vivo.sensor.SDC.snslogger.step;

import android.content.Context;
import android.hardware.SensorEvent;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.SDCManager;
import com.vivo.sensor.common.SElog;
import java.util.HashMap;

/* loaded from: classes.dex */
public class StepDiagnose {
    private static final String TAG = "StepDiagnose";
    private static StepDiagnose sInstance = null;
    HashMap<String, String> mStepPrams = new HashMap<>();
    private SDCManager mVCD;

    public static StepDiagnose getInstance(Context context) {
        if (sInstance == null) {
            synchronized (StepDiagnose.class) {
                if (sInstance == null) {
                    sInstance = new StepDiagnose(context);
                }
            }
        }
        return sInstance;
    }

    private StepDiagnose(Context context) {
        this.mVCD = SDCManager.getInstance(context);
        this.mStepPrams.clear();
    }

    public void handleStepInfo(SensorEvent event) {
        int type = (int) event.values[1];
        if (type >= 16 && type <= 18) {
            handleStepFrequency(event, type - 16);
            return;
        }
        if (type >= 19 && type <= 27) {
            handleStepCount(event, type - 19);
            return;
        }
        if (type == 28) {
            handleStepDelta(event);
        } else if (type >= 29 && type <= 33) {
            handleStepWarn(event, type - 29);
        }
    }

    private void handleStepFrequency(SensorEvent event, int type) {
        try {
            if (!this.mStepPrams.containsKey("frequency")) {
                this.mStepPrams.put("frequency", "0-0-0-0-0-0-0-0-0");
            }
            String[] freq = this.mStepPrams.get("frequency").split("-");
            freq[type * 3] = String.valueOf((int) event.values[2]);
            freq[(type * 3) + 1] = String.valueOf((int) event.values[3]);
            freq[(type * 3) + 2] = String.valueOf((int) event.values[4]);
            this.mStepPrams.put("frequency", CommonInfo.stringArrayToStr(freq));
        } catch (Exception e) {
            SElog.e(TAG, "handleStepFrequency error" + e);
        }
    }

    private void handleStepCount(SensorEvent event, int type) {
        try {
            if (!this.mStepPrams.containsKey("count")) {
                this.mStepPrams.put("count", "0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0-0");
            }
            String[] count = this.mStepPrams.get("count").split("-");
            if (type != 8) {
                count[type * 3] = String.valueOf((int) event.values[2]);
                count[(type * 3) + 1] = String.valueOf((int) event.values[3]);
                count[(type * 3) + 2] = String.valueOf((int) event.values[4]);
            } else {
                int value = (int) event.values[3];
                count[type * 3] = String.valueOf(((int) event.values[2]) + (value << 16));
                this.mStepPrams.put("times", String.valueOf((int) event.values[4]));
            }
            this.mStepPrams.put("count", CommonInfo.stringArrayToStr(count));
        } catch (Exception e) {
            SElog.e(TAG, "handleStepCount error" + e);
        }
    }

    private void handleStepDelta(SensorEvent event) {
        try {
            int value = (int) event.values[3];
            this.mStepPrams.put("delta", String.valueOf(((int) event.values[2]) + (value << 16)));
        } catch (Exception e) {
            SElog.e(TAG, "handleStepDelta error" + e);
        }
    }

    private void handleStepWarn(SensorEvent event, int type) {
        try {
            if (!this.mStepPrams.containsKey("warn")) {
                this.mStepPrams.put("warn", "0-0-0-0-0-0-0-0-0-0-0-0-0-0-0");
            }
            String[] warn = this.mStepPrams.get("warn").split("-");
            warn[type * 3] = String.valueOf((int) event.values[2]);
            warn[(type * 3) + 1] = String.valueOf((int) event.values[3]);
            warn[(type * 3) + 2] = String.valueOf((int) event.values[4]);
            this.mStepPrams.put("warn", CommonInfo.stringArrayToStr(warn));
        } catch (Exception e) {
            SElog.e(TAG, "handleStepWarn error" + e);
        }
    }

    public void putRecordVcode() {
        this.mVCD.singleEvent(SDCManager.EventStepCounter, System.currentTimeMillis(), 0L, this.mStepPrams);
        this.mStepPrams.clear();
    }
}
