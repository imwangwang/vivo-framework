package com.vivo.sensor.SDC.mems.drop;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import com.vivo.sensor.SDC.common.SDCManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Queue;

/* loaded from: classes.dex */
public class DropDepth {
    private static final int ANGLE_SIZE = 30;
    private static final int DROPCOUNT_SIZE = 25;
    private static final int DROPSTATE_SIZE = 9;
    private static final int MSG_DROP_DEPTH_DATA = 2;
    private static final int MSG_REGISTER_DEPTH = 1;
    private static final String TAG = "DropDepth";
    private Context mContext;
    private long mDropDepthStartTime = -1;
    private DropDepthHandler mHandler;
    private SDCManager mVCD;
    private static float[] mDropStateInfo = new float[9];
    private static int[] mDropCount = new int[25];
    private static int[] mFoldedDropCount = new int[25];
    private static int[] mUnfoldDropCount = new int[25];
    private static ArrayList<String> mDropinfo = new ArrayList<>();
    private static Queue<Integer> mAngleData = new LinkedList();
    private static Queue<Long> mAngleTime = new LinkedList();
    private static DropDepth sInstance = null;

    public static DropDepth getInstance(Context context) {
        if (sInstance == null) {
            synchronized (DropDepth.class) {
                if (sInstance == null) {
                    sInstance = new DropDepth(context);
                }
            }
        }
        return sInstance;
    }

    public void notifyAngleChanged(int value) {
        mAngleData.offer(Integer.valueOf(value));
        if (mAngleData.size() > 30) {
            mAngleData.poll();
        }
        long tempTime = System.currentTimeMillis();
        mAngleTime.offer(Long.valueOf(tempTime));
        if (mAngleTime.size() > 30) {
            mAngleTime.poll();
        }
    }

    private DropDepth(Context context) {
        this.mContext = context;
        this.mVCD = SDCManager.getInstance(this.mContext);
        resetDropCount();
        this.mHandler = new DropDepthHandler(SDCImpl.getThread().getLooper());
        this.mHandler.sendEmptyMessage(1);
    }

    public void setDropDepthStartTime() {
        this.mDropDepthStartTime = SystemClock.elapsedRealtime();
    }

    public void notifyDropDepthChanged(float[] eventValues) {
        Message msg = this.mHandler.obtainMessage(2);
        Bundle bundle = new Bundle();
        bundle.putFloatArray("dropStateInfo", eventValues);
        msg.setData(bundle);
        this.mHandler.sendMessage(msg);
    }

    private class DropDepthHandler extends Handler {
        public DropDepthHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    RegisterSensor.getInstance(DropDepth.this.mContext).registerDepth();
                    break;
                case 2:
                    Bundle receivedBundle = msg.getData();
                    DropDepth.mDropStateInfo = receivedBundle.getFloatArray("dropStateInfo");
                    DropDepth.this.handleDropDepthData(DropDepth.mDropStateInfo[0]);
                    DropDepth.this.handlerDropDepthAngle(DropDepth.mDropStateInfo);
                    break;
            }
        }
    }

    public void handleDropDepthData(float dropDepth) {
        if (dropDepth < 0.3f) {
            dropDepth = 0.2f;
        } else if (dropDepth > 2.5f) {
            dropDepth = 2.6f;
        }
        int tempvalue = Math.round((dropDepth - 0.3f) * 10.0f) + 1;
        if (tempvalue >= 0 && tempvalue <= 24) {
            int[] iArr = mDropCount;
            iArr[tempvalue] = iArr[tempvalue] + 1;
            int type = CommonInfo.getFoldState();
            if (type == 0) {
                int[] iArr2 = mFoldedDropCount;
                iArr2[tempvalue] = iArr2[tempvalue] + 1;
            }
            if (type == 1) {
                int[] iArr3 = mUnfoldDropCount;
                iArr3[tempvalue] = iArr3[tempvalue] + 1;
            }
        }
        if (setJsonOnTime(this.mDropDepthStartTime)) {
            this.mDropDepthStartTime = SystemClock.elapsedRealtime();
            notifyDropHandler();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handlerDropDepthAngle(float[] DropState) {
        long curTime = System.currentTimeMillis() - 1000;
        long lastAngleTime = -1;
        float lastAngleValue = -1.0f;
        long angleTime = -1;
        float angleValue = -1.0f;
        float dropAngle = -1.0f;
        int dropIndex = -1;
        float f = DropState[0];
        if (mAngleData.size() == 0) {
            addData(curTime, -1.0f, -1, DropState);
            return;
        }
        int index = 0;
        while (true) {
            if (index >= 30) {
                break;
            }
            if (mAngleTime.size() >= 1 && mAngleData.size() >= 1) {
                long angleTime2 = mAngleTime.poll().longValue();
                angleTime = angleTime2;
                angleValue = mAngleData.poll().intValue();
            }
            if (curTime >= lastAngleTime && curTime <= angleTime) {
                if (index == 0) {
                    dropAngle = angleValue;
                    dropIndex = index;
                } else {
                    dropAngle = lastAngleValue;
                    dropIndex = index;
                }
            } else {
                if (curTime > lastAngleTime) {
                    lastAngleTime = angleTime;
                    lastAngleValue = angleValue;
                }
                if (mAngleData.size() == 0) {
                    float dropAngle2 = angleValue;
                    dropAngle = dropAngle2;
                    dropIndex = index;
                }
                index++;
            }
        }
        addData(curTime, dropAngle, dropIndex, DropState);
    }

    private boolean setJsonOnTime(long time) {
        long current = SystemClock.elapsedRealtime();
        if (current - time > 86400000 / 2) {
            return true;
        }
        return false;
    }

    private void notifyDropHandler() {
        HashMap<String, String> params = new HashMap<>();
        params.put("drop_count", CommonInfo.intArrayToStr(mDropCount));
        params.put("folded_count", CommonInfo.intArrayToStr(mFoldedDropCount));
        params.put("unfold_count", CommonInfo.intArrayToStr(mUnfoldDropCount));
        params.put("drop_info", dataToStr(mDropinfo));
        this.mVCD.singleEvent(SDCManager.EventDropDepth, System.currentTimeMillis(), 0L, params);
        resetDropCount();
    }

    private void resetDropCount() {
        for (int i = 0; i < 25; i++) {
            mDropCount[i] = 0;
            mFoldedDropCount[i] = 0;
            mUnfoldDropCount[i] = 0;
        }
        mDropinfo.clear();
    }

    private void addData(long time, float angle, int index, float[] DropState) {
        String str = String.format("%s-%f-%f-%d-%f-%f-%f-%f-%f-%f", CommonInfo.getCurrentSystemTime(time), Float.valueOf(DropState[0]), Float.valueOf(angle), Integer.valueOf(index), Float.valueOf(DropState[3]), Float.valueOf(DropState[4]), Float.valueOf(DropState[5]), Float.valueOf(DropState[6]), Float.valueOf(DropState[7]), Float.valueOf(DropState[8]));
        mDropinfo.add(str);
    }

    public static String dataToStr(ArrayList<String> value) {
        String result = "[";
        int index = 1;
        Iterator<String> iter = value.iterator();
        while (iter.hasNext()) {
            int index2 = index + 1;
            if (index == 1) {
                result = result + "{" + iter.next() + "}";
                index = index2;
            } else {
                result = result + ",{" + iter.next() + "}";
                index = index2;
            }
        }
        return result + "]";
    }
}
