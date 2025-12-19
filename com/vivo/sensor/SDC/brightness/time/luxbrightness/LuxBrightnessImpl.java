package com.vivo.sensor.SDC.brightness.time.luxbrightness;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.BrightnessInfo;
import com.vivo.sensor.brightness.modules.AbsVicoBrightness;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class LuxBrightnessImpl {
    private static final int CACHE_SIZE = 2000;
    private static final int MSG_BRIGHTNESS_CHANGED = 3;
    private static final int MSG_INIT_USED_TIME_MAP = 1;
    private static final int MSG_LIGHT_SENSOR_ENABLE = 4;
    private static final int MSG_LUX_CHANGED = 2;
    private static final int MSG_PUT_BR_TRAVEL_VCODE = 7;
    private static final int MSG_PUT_LUX_TRAVEL_VCODE = 6;
    private static final int MSG_PUT_USED_TIME_VCODE = 5;
    private static final int MSG_RESET_USED_TIME = 8;
    private static final int MSG_SHUTDOWN_REBOOT = 9;
    private static final String TAG = "LuxBrightnessImpl";
    private TimeAndTravel mTimeAndTravel;
    public static int cacheIndex = 0;
    public static Data[] cacheArray = new Data[2000];
    private static LuxBrightnessImpl sInstance = null;
    private ConcurrentHashMap<Long, Integer> mLuxList = new ConcurrentHashMap<>();
    private LuxQueue mLuxQueue = new LuxQueue();
    private long lastTime = 0;
    private int[] mLuxAverage = {-1, -1, -1, -1, -1};
    private Handler mHandler = new LuxBrightnessHandler(SDCImpl.getThread().getLooper());

    public class Data {
        public int mLux;
        public long mTime;

        Data() {
            this.mTime = -1L;
            this.mLux = -1;
        }

        Data(long time, int lux) {
            this.mTime = time;
            this.mLux = lux;
        }
    }

    public class LuxLinkList extends LinkedList<Data> {
        private int mPeriod;
        private int totalLux = 0;
        private int size = 0;
        private int avargeLux = 0;

        public LuxLinkList(int period) {
            this.mPeriod = period;
        }

        public boolean add(Data data, long intervalTime) {
            if (intervalTime > this.mPeriod) {
                super.clear();
                this.totalLux = 0;
                this.size = 0;
            }
            this.totalLux += data.mLux;
            this.size++;
            return super.add(data);
        }

        public void pollPeriodLux() {
            Data tailData = (Data) super.peekLast();
            Object objPeekFirst = super.peekFirst();
            while (true) {
                Data headData = (Data) objPeekFirst;
                if (tailData.mTime - headData.mTime >= this.mPeriod) {
                    this.totalLux -= headData.mLux;
                    super.poll();
                    this.size--;
                    objPeekFirst = super.peekFirst();
                } else {
                    return;
                }
            }
        }

        public int getAvargeLux() {
            if (this.size == 0) {
                return -1;
            }
            return this.totalLux / this.size;
        }
    }

    public class LuxQueue {
        private LuxLinkList m10sLuxqueue;
        private LuxLinkList m1sLuxqueue;
        private LuxLinkList m2sLuxqueue;
        private LuxLinkList m30sLuxqueue;
        private LuxLinkList m60sLuxqueue;

        public LuxQueue() {
            this.m1sLuxqueue = LuxBrightnessImpl.this.new LuxLinkList(1000);
            this.m2sLuxqueue = LuxBrightnessImpl.this.new LuxLinkList(2000);
            this.m10sLuxqueue = LuxBrightnessImpl.this.new LuxLinkList(DragAndDropConstantUtils.MSG_DROP_SERVICE_INIT_LIST_SUCCESS);
            this.m30sLuxqueue = LuxBrightnessImpl.this.new LuxLinkList(30000);
            this.m60sLuxqueue = LuxBrightnessImpl.this.new LuxLinkList(AbsVicoBrightness.DELAY_TIME);
        }

        public void handleLuxData(long currentTime, int lux, long intervalTime) {
            LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex].mTime = currentTime;
            LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex].mLux = lux;
            this.m1sLuxqueue.add(LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex], intervalTime);
            this.m1sLuxqueue.pollPeriodLux();
            this.m2sLuxqueue.add(LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex], intervalTime);
            this.m2sLuxqueue.pollPeriodLux();
            this.m10sLuxqueue.add(LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex], intervalTime);
            this.m10sLuxqueue.pollPeriodLux();
            this.m30sLuxqueue.add(LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex], intervalTime);
            this.m30sLuxqueue.pollPeriodLux();
            this.m60sLuxqueue.add(LuxBrightnessImpl.cacheArray[LuxBrightnessImpl.cacheIndex], intervalTime);
            this.m60sLuxqueue.pollPeriodLux();
            LuxBrightnessImpl.cacheIndex = (LuxBrightnessImpl.cacheIndex + 1) % 2000;
        }

        public void setAverageLux() {
            BrightnessInfo.setAverageLux(this.m1sLuxqueue.getAvargeLux(), 0);
            BrightnessInfo.setAverageLux(this.m2sLuxqueue.getAvargeLux(), 1);
            BrightnessInfo.setAverageLux(this.m10sLuxqueue.getAvargeLux(), 2);
            BrightnessInfo.setAverageLux(this.m30sLuxqueue.getAvargeLux(), 3);
            BrightnessInfo.setAverageLux(this.m60sLuxqueue.getAvargeLux(), 4);
        }
    }

    public static LuxBrightnessImpl getInstance(Context context) {
        if (sInstance == null) {
            synchronized (LuxBrightnessImpl.class) {
                if (sInstance == null) {
                    sInstance = new LuxBrightnessImpl(context);
                }
            }
        }
        return sInstance;
    }

    private LuxBrightnessImpl(Context context) {
        this.mTimeAndTravel = TimeAndTravel.getInstance(context);
        this.mHandler.sendEmptyMessage(1);
        for (int i = 0; i < cacheArray.length; i++) {
            cacheArray[i] = new Data();
        }
    }

    public void notifyBrightnessChanged(int brightness) {
        Message msg = this.mHandler.obtainMessage(3);
        msg.arg1 = brightness;
        this.mHandler.sendMessage(msg);
    }

    public void notifyNewLux(int i, int i2, boolean z, int i3) {
        BrightnessInfo.setNewLux(i, i2);
        if (i3 > 100000) {
            i3 = -1;
        }
        BrightnessInfo.setNewCctLux(i3);
        Message messageObtainMessage = this.mHandler.obtainMessage(2);
        messageObtainMessage.arg1 = i;
        messageObtainMessage.arg2 = z ? 1 : 0;
        this.mHandler.sendMessage(messageObtainMessage);
        handleLuxData(i);
    }

    private void handleLuxData(int lux) {
        long currentTime = SystemClock.elapsedRealtime();
        long intervalTime = currentTime - this.lastTime;
        this.mLuxQueue.handleLuxData(currentTime, lux, intervalTime);
        this.mLuxQueue.setAverageLux();
        this.lastTime = currentTime;
    }

    public void notifyLightSensorEnable(boolean z) {
        if (!z) {
            this.mLuxQueue.setAverageLux();
        }
        Message messageObtainMessage = this.mHandler.obtainMessage(4);
        messageObtainMessage.arg1 = z ? 1 : 0;
        this.mHandler.sendMessage(messageObtainMessage);
    }

    public void notifyRecordUsedTimeVcode() {
        this.mHandler.sendEmptyMessage(5);
    }

    public void notifyRecordLuxTravelVcode() {
        this.mHandler.sendEmptyMessage(6);
    }

    public void notifyRecordBrTravelVcode() {
        this.mHandler.sendEmptyMessage(7);
    }

    public void notifySdcReset() {
        this.mHandler.sendEmptyMessage(8);
    }

    public void notifyShutdownReboot() {
        this.mHandler.sendEmptyMessage(9);
    }

    private class LuxBrightnessHandler extends Handler {
        public LuxBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    LuxBrightnessImpl.this.mTimeAndTravel.initMap();
                    break;
                case 2:
                    LuxBrightnessImpl.this.mTimeAndTravel.handleNewLux(msg.arg1, msg.arg2);
                    break;
                case 3:
                    LuxBrightnessImpl.this.mTimeAndTravel.handleNewBrightness(msg.arg1);
                    break;
                case 4:
                    LuxBrightnessImpl.this.mTimeAndTravel.handleLightSensorEnable(msg.arg1 == 1);
                    break;
                case 5:
                    LuxBrightnessImpl.this.mTimeAndTravel.putUsedTimeVcode();
                    break;
                case 6:
                    LuxBrightnessImpl.this.mTimeAndTravel.putLuxTravelVcode(true);
                    break;
                case 7:
                    LuxBrightnessImpl.this.mTimeAndTravel.putBrTravelVcode(true);
                    break;
                case 8:
                    LuxBrightnessImpl.this.mTimeAndTravel.resetUsedTime();
                    break;
                case 9:
                    LuxBrightnessImpl.this.mTimeAndTravel.notifyShutdownReboot();
                    break;
            }
        }
    }
}
