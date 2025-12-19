package com.vivo.vspa;

import android.os.Bundle;
import android.os.SystemProperties;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class QoSClient {
    private static final String TAG = "QoSClient";
    private boolean isInit = false;

    public static QoSClient getInstance() {
        return QoSClientInstance.INSTANCE;
    }

    public void initialize() {
        this.isInit = true;
    }

    public void setThreadRT(int timeout, int pid, int tid, boolean set) {
        int value = SystemProperties.getInt("persist.vivo.qos.appstart.pid", -1);
        if (value > 0 && value == pid) {
            Bundle bundle = new Bundle();
            bundle.putInt("timeout", timeout);
            bundle.putInt("targetPid", pid);
            bundle.putInt("tid", tid);
            setBundleToSystemServer(3002, set, bundle, null, false);
        }
    }

    public void boostThread(int tid, boolean enable, int type, boolean isSetSvp, int svpFunc, boolean isSetRT, int rtFunc, int timeout) {
        Bundle bundle = new Bundle();
        bundle.putBoolean("SVP_enable", isSetSvp);
        bundle.putBoolean("RT_enable", isSetRT);
        bundle.putInt("timeout", timeout);
        bundle.putInt("tid", tid);
        bundle.putInt("SVP", svpFunc);
        bundle.putInt("RT", rtFunc);
        bundle.putInt("type", type);
        setBundleToSystemServer(3004, enable, bundle, bundle, false);
    }

    private void setBundleToSystemServer(int bridgeId, boolean begin, Bundle bundle, Bundle will, boolean oneway) {
        if (!this.isInit) {
            VSlog.w(TAG, "setBundleToSystemServer failed, not init");
            return;
        }
        try {
            AppBridgeUtils.notifyToSystemService(bridgeId, begin, bundle, will, oneway);
        } catch (Error error) {
            VSlog.e(TAG, "notifyToSystemService failed ", error);
        }
    }

    private static class QoSClientInstance {
        private static final QoSClient INSTANCE = new QoSClient();

        private QoSClientInstance() {
        }
    }
}
