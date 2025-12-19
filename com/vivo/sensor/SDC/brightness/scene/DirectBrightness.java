package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;
import java.util.Objects;

/* loaded from: classes.dex */
public class DirectBrightness extends BaseSceneRecord {
    private static final int MSG_DIRECT_BRIGHTNESS = 1;
    private static final int MSG_UNREGISTER_ACC = 2;
    private static final String TAG = "DirectBrightness";
    private static DirectBrightness sInstance = null;
    private Context mContext;
    private DirectBrightnessHandler mHandler = new DirectBrightnessHandler(SDCImpl.getThread().getLooper());

    public static DirectBrightness getInstance(Context context) {
        if (sInstance == null) {
            synchronized (DirectBrightness.class) {
                if (sInstance == null) {
                    sInstance = new DirectBrightness(context);
                }
            }
        }
        return sInstance;
    }

    private DirectBrightness(Context context) {
        this.mContext = context;
    }

    public void notifyDirectBrightness(int lastLcm, int lcm, int lastNit, int nit, int reason) {
        if (CommonInfo.isBootCompleted() && reason != 1) {
            CommonInfo.resetCurAccData();
            RegisterSensor.getInstance(this.mContext).registerAcc();
            this.mHandler.sendEmptyMessageDelayed(2, 1000L);
            Message msg = this.mHandler.obtainMessage(1);
            msg.arg1 = reason;
            Bundle bundle = new Bundle();
            bundle.putString("preNit", String.valueOf(lastNit));
            bundle.putString("nit", String.valueOf(nit));
            bundle.putString("preLcm", String.valueOf(lastLcm));
            bundle.putString("lcm", String.valueOf(lcm));
            msg.setData(bundle);
            this.mHandler.sendMessageDelayed(msg, 200L);
        }
    }

    private class DirectBrightnessHandler extends Handler {
        public DirectBrightnessHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    DirectBrightness.this.handleDirectBrightness(msg.arg1, msg.getData());
                    break;
                case 2:
                    RegisterSensor.getInstance(DirectBrightness.this.mContext).unregisterAcc();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleDirectBrightness(int reason, Bundle bundle) {
        SceneRecordInfo record = new SceneRecordInfo();
        Objects.requireNonNull(record);
        SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
        info.setNitAndLcm(bundle.getString("preNit"), bundle.getString("nit"), bundle.getString("preLcm"), bundle.getString("lcm"));
        SceneRecordInfo record2 = getSceneRecordInfo(46, info);
        record2.reason = reason;
        if (reason < 64 || reason > 66) {
            record2.reason = 67;
        }
        BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(record2);
    }
}
