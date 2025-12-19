package com.vivo.sensor.proximity;

import com.vivo.framework.wifiview.VivoWifiViewUtil;
import com.vivo.sensor.brightness.info.AutoList;
import com.vivo.sensor.common.SElog;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* loaded from: classes.dex */
public class ProxStateController {
    private static final int SCENE_FREEFORM_PHONEAPP = 2;
    private static final int SCENE_FULLSCREEN_PHONEAPP = 1;
    private static final int SCENE_OTHER = 3;
    private static final String TAG = "ProxStateController";
    private static String[] mLandscpProxLockAppList = {"com.systec.umeeting", VivoWifiViewUtil.TXMEET.PKG_TENGXUNFUIYI};
    private static ProxStateController mInstance = null;
    private int mCallState = 0;
    private int mAudioState = -1;
    private boolean mGameMode = false;
    private int mAppScene = 0;
    private String mTopPkg = "unknown";
    private ConcurrentHashMap<Integer, String> mProxLockPkgMap = new ConcurrentHashMap<>();

    public static synchronized ProxStateController getInstance() {
        if (mInstance == null) {
            mInstance = new ProxStateController();
        }
        return mInstance;
    }

    public void callingStateChanged(int state) {
        this.mCallState = state;
    }

    public void handleGameModeChange(int mode) {
        if (mode == 0) {
            this.mGameMode = false;
        } else {
            this.mGameMode = true;
        }
    }

    public void audioStateChange(int state) {
        this.mAudioState = state;
    }

    public void handleProxLockChange(Map<Integer, String> map) {
        this.mProxLockPkgMap.putAll(map);
    }

    public boolean appUseProxLock() {
        for (String app : mLandscpProxLockAppList) {
            if (this.mTopPkg.contains(app)) {
                return true;
            }
        }
        return !this.mProxLockPkgMap.isEmpty();
    }

    public boolean shouldForceProxFar() {
        if (isVivoCallingScene()) {
            SElog.i(TAG, "in calling don't shouldForceProxFar callstate = " + this.mCallState);
            return false;
        }
        if (isNoAudioScene()) {
            SElog.i(TAG, "no audio used scene shouldForceProxFar");
            return true;
        }
        if (isNeedForceFarGameScene()) {
            SElog.i(TAG, "gamescene shouldForceProxFar");
            return true;
        }
        SElog.i(TAG, "screen state may be off, mProxLockPkgList = " + this.mProxLockPkgMap.values());
        return false;
    }

    private boolean isVivoCallingScene() {
        return this.mCallState != 0 && this.mProxLockPkgMap.containsValue("com.android.incallui");
    }

    private boolean isNoAudioScene() {
        return this.mAudioState == 0 && this.mProxLockPkgMap.containsValue(VivoWifiViewUtil.WEIXIN.PKG_WEIXIN) && this.mProxLockPkgMap.size() == 1;
    }

    private boolean isNeedForceFarGameScene() {
        return this.mGameMode && this.mAppScene != 1;
    }

    public void notifyAppChange(String topName, int topWindowMode) {
        int appType = AutoList.getInstance().getPhoneAppState(topName);
        this.mAppScene = getAppScene(appType, topWindowMode);
        this.mTopPkg = topName;
        SElog.i(TAG, "notifyAppChange topName = " + topName + " topWindowMode = " + topWindowMode + " appType = " + appType + " mAppScene = " + this.mAppScene);
    }

    private int getAppScene(int appType, int topWindowMode) {
        if (topWindowMode == 1 && appType == 2) {
            return 1;
        }
        if (topWindowMode == 5 && appType == 2) {
            return 2;
        }
        return 3;
    }
}
