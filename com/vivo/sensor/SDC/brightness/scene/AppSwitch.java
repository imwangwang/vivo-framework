package com.vivo.sensor.SDC.brightness.scene;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.vivo.clipboard.remote.VivoRemoteClipConstans;
import com.vivo.sensor.SDC.SDCImpl;
import com.vivo.sensor.SDC.common.AppList;
import com.vivo.sensor.SDC.common.CommonInfo;
import com.vivo.sensor.SDC.common.RegisterSensor;

/* loaded from: classes.dex */
public class AppSwitch extends BaseSceneRecord {
    private static final int MSG_APP_CHANGED = 2;
    private static final int MSG_IGNORE_APP_CHANGED = 1;
    private static final int MSG_UNREGISTER_ACC = 3;
    private static final String TAG = "AppSwitch";
    private static AppSwitch sInstance = null;
    private Context mContext;
    private boolean mIgnoreAppChange = false;
    private AppSwitchHandler mHandler = new AppSwitchHandler(SDCImpl.getThread().getLooper());

    public static AppSwitch getInstance(Context context) {
        if (sInstance == null) {
            synchronized (AppSwitch.class) {
                if (sInstance == null) {
                    sInstance = new AppSwitch(context);
                }
            }
        }
        return sInstance;
    }

    private AppSwitch(Context context) {
        this.mContext = context;
    }

    public void ignoreAppChange() {
        this.mHandler.removeMessages(2);
        this.mIgnoreAppChange = true;
        this.mHandler.removeMessages(1);
        this.mHandler.sendEmptyMessageDelayed(1, 2000L);
    }

    public void onForegroundActivitiesChanged() {
        if (CommonInfo.isBootCompleted() && !this.mIgnoreAppChange) {
            HighTemperature.getInstance(this.mContext).ignorePemChange();
            if (!this.mHandler.hasMessages(2)) {
                CommonInfo.resetCurAccData();
                RegisterSensor.getInstance(this.mContext).registerAcc();
                this.mHandler.sendEmptyMessageDelayed(3, 1000L);
            }
            this.mHandler.removeMessages(2);
            this.mHandler.sendEmptyMessageDelayed(2, VivoRemoteClipConstans.CONNECTION_COWORK_COST_TIMEOUT_MILLIS);
        }
    }

    private class AppSwitchHandler extends Handler {
        public AppSwitchHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    AppSwitch.this.mIgnoreAppChange = false;
                    break;
                case 2:
                    AppSwitch.this.handleAppChanged();
                    break;
                case 3:
                    RegisterSensor.getInstance(AppSwitch.this.mContext).unregisterAcc();
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAppChanged() {
        if (CommonInfo.isScreenOn() && AppList.appListContainsPkg(CommonInfo.getCurrentPkg(), 1)) {
            handleSceneChange(this.mContext, 36, getNitAndLcm());
        }
    }
}
