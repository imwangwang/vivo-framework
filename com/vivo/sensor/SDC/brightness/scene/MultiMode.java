package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo;
import com.vivo.sensor.SDC.brightness.scene.SceneRecordInfo.ScreenBrightnessInfo;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.common.SElog;
import java.util.Map;
import java.util.Objects;

/* loaded from: classes.dex */
public class MultiMode extends BaseSceneRecord {
    private static final int MSG_EXIT_CHILDREN_MODE = 2;
    private static final int MSG_MODE_CHANGED = 1;
    private static final String TAG = "MultiMode";
    private static MultiMode sInstance = null;
    private Context mContext;
    private boolean mReocrdExitChildrenMode = false;
    private MultiModeHandler mHandler = new MultiModeHandler(SDCImpl.getThread().getLooper());

    public static MultiMode getInstance(Context context) {
        if (sInstance == null) {
            synchronized (MultiMode.class) {
                if (sInstance == null) {
                    sInstance = new MultiMode(context);
                }
            }
        }
        return sInstance;
    }

    private MultiMode(Context context) {
        this.mContext = context;
    }

    public void notifyModeChanged(int reason) {
        HighTemperature.getInstance(this.mContext).ignorePemChange();
        AppSwitch.getInstance(this.mContext).ignoreAppChange();
        if (reason == 18 || reason == 19) {
            return;
        }
        if (reason == 40 && BrightnessInfo.getAutoMode() == 1 && CommonInfo.isScreenOn()) {
            return;
        }
        if (SceneChangeReason.getChangeReason() == 40) {
            SceneChangeReason.setChangeReason(-1);
        }
        if (CommonInfo.isBootCompleted()) {
            Message msg = this.mHandler.obtainMessage(1);
            msg.arg1 = reason;
            this.mHandler.sendMessageDelayed(msg, 200L);
        }
    }

    public void notifyBrightnessFloatChanged(Map params) {
        if (params == null || !CommonInfo.isBootCompleted()) {
            return;
        }
        try {
            boolean offBy = "com.vivo.childrenmode".equals(params.get("oBy"));
            boolean open = "1".equals(params.get("Mod"));
            if (!open && BrightnessInfo.getChildrenMode() != 1) {
                if (!open && offBy) {
                    if (!params.get("pMod").equals(params.get("Mod"))) {
                        this.mReocrdExitChildrenMode = false;
                        return;
                    } else if (!this.mReocrdExitChildrenMode) {
                        this.mReocrdExitChildrenMode = true;
                        SceneChangeReason.setChangeReason(-1);
                        Message msg = this.mHandler.obtainMessage(2);
                        msg.arg1 = 19;
                        this.mHandler.sendMessage(msg);
                    }
                }
                return;
            }
            this.mReocrdExitChildrenMode = false;
        } catch (Exception e) {
            SElog.e(TAG, "notify brightness event Exception = " + e);
        }
    }

    private class MultiModeHandler extends Handler {
        public MultiModeHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    MultiMode.this.handleSceneChange(MultiMode.this.mContext, msg.arg1, MultiMode.this.getNitAndLcm());
                    break;
                case 2:
                    MultiMode.this.handleExitChildrenMode(msg.arg1);
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleExitChildrenMode(int reason) {
        SceneRecordInfo record = new SceneRecordInfo();
        Objects.requireNonNull(record);
        SceneRecordInfo.ScreenBrightnessInfo info = record.new ScreenBrightnessInfo();
        String preNit = String.valueOf(BrightnessInfo.getLastNit());
        String nit = String.valueOf(BrightnessInfo.getCurrentNit());
        String preLcm = String.valueOf(BrightnessInfo.getLastLcmBrightness());
        String lcm = String.valueOf(BrightnessInfo.getLcmBrightness());
        info.setNitAndLcm(preNit, nit, preLcm, lcm);
        handleSceneChange(this.mContext, reason, info);
    }
}
