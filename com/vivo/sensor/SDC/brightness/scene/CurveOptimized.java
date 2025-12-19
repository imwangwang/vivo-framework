package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.common.SElog;
import java.util.Objects;

/* loaded from: classes.dex */
public class CurveOptimized extends BaseSceneRecord {
    private static final int MSG_OPTIMIZED_BRIGHTNESS = 1;
    private static final String TAG = "CurveOptimized";
    private static CurveOptimized sInstance = null;
    private Context mContext;
    private CurveOptimizedHandler mHandler = new CurveOptimizedHandler(SDCImpl.getThread().getLooper());

    public static CurveOptimized getInstance(Context context) {
        if (sInstance == null) {
            synchronized (CurveOptimized.class) {
                if (sInstance == null) {
                    sInstance = new CurveOptimized(context);
                }
            }
        }
        return sInstance;
    }

    private CurveOptimized(Context context) {
        this.mContext = context;
    }

    public void notifyOptimizedParam(int lux, int preLcm, int lcm, int preNit, int nit) {
        Message msg = this.mHandler.obtainMessage(1);
        msg.arg1 = lux;
        Bundle bundle = new Bundle();
        bundle.putString("preNit", String.valueOf(preNit));
        bundle.putString("nit", String.valueOf(nit));
        bundle.putString("preLcm", String.valueOf(preLcm));
        bundle.putString("lcm", String.valueOf(lcm));
        msg.setData(bundle);
        this.mHandler.removeMessages(1);
        this.mHandler.sendMessage(msg);
    }

    private class CurveOptimizedHandler extends Handler {
        public CurveOptimizedHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    CurveOptimized.this.handleOptimizedBrightness(msg.arg1, msg.getData());
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleOptimizedBrightness(int lux, Bundle bundle) {
        try {
            SceneRecordInfo record = new SceneRecordInfo();
            Objects.requireNonNull(record);
            SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
            info.setNitAndLcm(bundle.getString("preNit"), bundle.getString("nit"), bundle.getString("preLcm"), bundle.getString("lcm"));
            SceneRecordInfo record2 = getSceneRecordInfo(62, info);
            record2.ambientLight.afterLux = lux;
            BrightDC.getInstance(this.mContext).updateSceneBrightnessRecord(record2);
        } catch (Exception e) {
            SElog.e(TAG, "handleOptimizedBrightness exception " + e);
        }
    }
}
