package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.SDC.common.AppList;
import java.util.Objects;

/* loaded from: classes.dex */
public class ThirdBrightnessChange extends BaseSceneRecord {
    private static final int MSG_BRIGHTNESS_CHANGED = 1;
    private static final String TAG = "ThirdBrightnessChange";
    private static ThirdBrightnessChange sInstance = null;
    private Context mContext;
    private int mPreNit = -1;
    private int mPreLcm = -1;
    private ThirdBrightnessHandler mHandler = new ThirdBrightnessHandler(SDCImpl.getThread().getLooper());

    public static ThirdBrightnessChange getInstance(Context context) {
        if (sInstance == null) {
            synchronized (ThirdBrightnessChange.class) {
                if (sInstance == null) {
                    sInstance = new ThirdBrightnessChange(context);
                }
            }
        }
        return sInstance;
    }

    private ThirdBrightnessChange(Context context) {
        this.mContext = context;
    }

    public void notifyBrightnessChanged(String pkg) {
        if (!AppList.appListContainsPkg(pkg, 5) && BrightnessInfo.isWindowBrightness() != 1) {
            if (!this.mHandler.hasMessages(1)) {
                this.mPreNit = BrightnessInfo.getCurrentNit();
                this.mPreLcm = BrightnessInfo.getLcmBrightness();
            }
            this.mHandler.removeMessages(1);
            Message msg = this.mHandler.obtainMessage(1);
            msg.obj = pkg;
            this.mHandler.sendMessageDelayed(msg, 400L);
        }
    }

    private class ThirdBrightnessHandler extends Handler {
        public ThirdBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    ThirdBrightnessChange.this.handleBrightnessChanged((String) msg.obj);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleBrightnessChanged(String pkg) {
        SceneRecordInfo record = new SceneRecordInfo();
        Objects.requireNonNull(record);
        SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
        info.setNitAndLcm(String.valueOf(this.mPreNit), String.valueOf(BrightnessInfo.getCurrentNit()), String.valueOf(this.mPreLcm), String.valueOf(BrightnessInfo.getLcmBrightness()));
        SceneRecordInfo record2 = getSceneRecordInfo(46, info);
        record2.progressBar.changeby = pkg;
        if ("1".equals(record2.autoMode)) {
            record2.reason = 45;
        }
        BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(record2);
    }
}
