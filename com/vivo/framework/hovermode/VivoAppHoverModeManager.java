package com.vivo.framework.hovermode;

import android.app.ActivityThread;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.provider.Settings;
import android.util.VivoMwUtils;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import vivo.app.hovermode.AbsVivoAppHoverModeManager;
import vivo.app.hovermode.HoverModeListener;
import vivo.app.hovermode.IVivoAppHoverModeManager;
import vivo.app.hovermode.IVivoHoverModeListener;

/* loaded from: classes.dex */
public class VivoAppHoverModeManager extends AbsVivoAppHoverModeManager {
    private static final int MSG_HOVER_STATE_CHANGED = 1;
    private static final int MSG_HOVER_VISIBLE_CHANGED = 2;
    private static final String TAG = "VivoAppHoverModeManager";
    private static final int VIDEO_FULLSCREEN_TYPE_BLACK = 1;
    private static final int VIDEO_FULLSCREEN_TYPE_DEFAULT = 0;
    private static final int VIDEO_FULLSCREEN_TYPE_TOGGLE_ONCE = 2;
    private static final int VIDEO_FULLSCREEN_TYPE_TOGGLE_REVERSE = 4;
    private static final int VIDEO_FULLSCREEN_TYPE_TOGGLE_TWICE = 3;
    private String mHoverActivity;
    private boolean mInHoverMode;
    private InnerListener mInnerListener;
    private IVivoAppHoverModeManager mService;
    private static VivoAppHoverModeManager sInstance = null;
    private static final String[] VIDEO_FULLSCREEN_TYPE_BLACK_LIST = {"com.ss.android.article.news/.activity.MainActivity", "com.ss.android.article.lite/.activity.SplashActivity"};
    private static final String[] VIDEO_FULLSCREEN_TYPE_TOGGLE_ONCE_LIST = {"tv.danmaku.bili", "com.tencent.qqsports"};
    private static final String[] VIDEO_FULLSCREEN_TYPE_TOGGLE_TWICE_LIST = {"com.cctv.yangshipin.app.androidp/com.tencent.videolite.android.business.videodetail.VideoDetailActivity"};
    private static final String[] VIDEO_FULLSCREEN_TYPE_TOGGLE_REVERSE_LIST = {"com.ss.android.article.lite", "com.ss.android.article.video", VivoWifiViewUtil.JINRITOUTIAO.PKG_JINRITOUTIAO};
    private static final String[] VIDEO_FULLSCREEN_NEED_CONFIG_CHANGE_LIST = {"com.hunantv.imgo.activity"};
    private final ArrayList<HoverModeListener> mListeners = new ArrayList<>();
    private HoverInfo mCurrentHoverInfo = new HoverInfo();
    private Handler mHandler = new Handler(Looper.getMainLooper()) { // from class: com.vivo.framework.hovermode.VivoAppHoverModeManager.1
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            int what = msg.what;
            switch (what) {
                case 1:
                    HoverInfo info = (HoverInfo) msg.obj;
                    if (info != null) {
                        VivoAppHoverModeManager.this.notifyListenersStateChangedLocked(info.hover, info.packageName, info.activityName);
                        break;
                    }
                    break;
                case 2:
                    boolean visible = msg.arg1 == 1;
                    VivoAppHoverModeManager.this.notifyListenersVisibleChangedLocked(visible);
                    break;
            }
        }
    };
    private Map<String, Integer> mLastOrientationInfo = new HashMap();

    private VivoAppHoverModeManager() {
        this.mService = null;
        this.mService = getService();
        VLog.d(TAG, "VivoAppHoverModeManager svc: " + this.mService);
    }

    public static VivoAppHoverModeManager getInstance() {
        if (sInstance == null) {
            synchronized (VivoAppHoverModeManager.class) {
                if (sInstance == null) {
                    sInstance = new VivoAppHoverModeManager();
                }
            }
        }
        return sInstance;
    }

    private IVivoAppHoverModeManager getService() {
        if (this.mService != null) {
            return this.mService;
        }
        IBinder b = ServiceManager.getService("vivo_hovermode_service");
        if (b == null) {
            VLog.e(TAG, "getService failed!");
            return null;
        }
        this.mService = IVivoAppHoverModeManager.Stub.asInterface(b);
        return this.mService;
    }

    public void registerListener(HoverModeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        synchronized (this) {
            int index = findListenerLocked(listener);
            if (index < 0) {
                this.mListeners.add(listener);
                registerListenerIfNeededLocked();
            }
        }
    }

    public void unregisterListener(HoverModeListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        synchronized (this) {
            int index = findListenerLocked(listener);
            if (index >= 0) {
                this.mListeners.remove(index);
            }
        }
    }

    public boolean isVisible() {
        if (this.mService == null) {
            return false;
        }
        try {
            return this.mService.isVisible();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    public boolean exit() {
        if (this.mService == null) {
            return false;
        }
        try {
            return this.mService.exit();
        } catch (RemoteException e) {
            throw e.rethrowFromSystemServer();
        }
    }

    private void registerListenerIfNeededLocked() {
        if (this.mService != null && this.mInnerListener == null) {
            this.mInnerListener = new InnerListener();
            try {
                this.mService.registerListener(this.mInnerListener);
            } catch (RemoteException ex) {
                throw ex.rethrowFromSystemServer();
            }
        }
    }

    private int findListenerLocked(HoverModeListener listener) {
        int numListeners = this.mListeners.size();
        for (int i = 0; i < numListeners; i++) {
            if (this.mListeners.get(i) == listener) {
                return i;
            }
        }
        return -1;
    }

    private final class InnerListener extends IVivoHoverModeListener.Stub {
        private InnerListener() {
        }

        public void onStateChanged(boolean hover, String packageName, String activityName) {
            VivoAppHoverModeManager.this.sendStateChanged(hover, packageName, activityName);
        }

        public void onGlobalVisibleChanged(boolean visible) {
            VivoAppHoverModeManager.this.sendHoverVisibleChanged(visible);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendStateChanged(boolean hover, String pkg, String name) {
        this.mCurrentHoverInfo.hover = hover;
        this.mCurrentHoverInfo.packageName = pkg;
        this.mCurrentHoverInfo.activityName = name;
        this.mHandler.removeMessages(1);
        Message msg = Message.obtain();
        msg.what = 1;
        msg.obj = this.mCurrentHoverInfo;
        this.mHandler.sendMessageDelayed(msg, 50L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendHoverVisibleChanged(boolean z) {
        this.mHandler.removeMessages(2);
        Message messageObtain = Message.obtain();
        messageObtain.what = 2;
        messageObtain.arg1 = z ? 1 : 0;
        this.mHandler.sendMessageDelayed(messageObtain, 50L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyListenersStateChangedLocked(boolean hover, String packageName, String activityName) {
        synchronized (this) {
            int numListeners = this.mListeners.size();
            for (int i = 0; i < numListeners; i++) {
                this.mListeners.get(i).onStateChanged(hover, packageName, activityName);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyListenersVisibleChangedLocked(boolean visible) {
        synchronized (this) {
            int numListeners = this.mListeners.size();
            for (int i = 0; i < numListeners; i++) {
                this.mListeners.get(i).onGlobalVisibleChanged(visible);
            }
        }
    }

    private static class HoverInfo {
        String activityName;
        boolean hover;
        String packageName;

        private HoverInfo() {
        }
    }

    public void onHoverModeStateChanged(String activity, boolean hovermode) {
        if (!VivoMwUtils.HOVERMODE_FEATURE_ENABLED) {
            return;
        }
        if (hovermode) {
            this.mHoverActivity = activity;
        } else {
            this.mHoverActivity = null;
        }
        this.mInHoverMode = hovermode;
        VLog.i(TAG, "onHoverModeStateChanged mHoverActivity " + activity + " hover " + hovermode);
    }

    public void updateOrientationInfo(String activity, Configuration configuration) {
        int windowingMode;
        if (!VivoMwUtils.HOVERMODE_FEATURE_ENABLED || configuration == null || (windowingMode = configuration.windowConfiguration.getWindowingMode()) == 6) {
            return;
        }
        if (windowingMode != 86 && windowingMode != 1) {
            this.mLastOrientationInfo.remove(activity);
            VLog.i(TAG, "updateOrientationInfo remove, " + this.mLastOrientationInfo);
        } else {
            this.mLastOrientationInfo.put(activity, Integer.valueOf(configuration.orientation));
            VLog.i(TAG, "updateOrientationInfo put, " + this.mLastOrientationInfo);
        }
    }

    public int getOrientationModifyType() {
        if (!VivoMwUtils.HOVERMODE_FEATURE_ENABLED || !this.mInHoverMode) {
            return -1;
        }
        ActivityThread thread = ActivityThread.currentActivityThread();
        if (thread != null && Settings.System.getInt(thread.getApplication().getApplicationContext().getContentResolver(), "accelerometer_rotation", 0) == 0) {
            VLog.i(TAG, "getOrientationModifyType is in ACCELEROMETER_ROTATION");
            return -1;
        }
        if (this.mLastOrientationInfo.containsKey(this.mHoverActivity) && this.mLastOrientationInfo.get(this.mHoverActivity).intValue() == 2) {
            VLog.i(TAG, "getOrientationModifyType, video has already in fullscreen");
            return 0;
        }
        int appOrientationType = getAppOrientationType(this.mHoverActivity);
        if (appOrientationType == 0) {
            String packageName = ActivityThread.currentPackageName();
            appOrientationType = getAppOrientationType(packageName);
        }
        VLog.i(TAG, "getOrientationModifyType " + appOrientationType + ", mHoverActivity " + this.mHoverActivity);
        return appOrientationType;
    }

    public static int getAppOrientationType(String packageName) {
        if (packageName == null) {
            return 0;
        }
        if (Arrays.asList(VIDEO_FULLSCREEN_TYPE_BLACK_LIST).contains(packageName)) {
            return 1;
        }
        if (Arrays.asList(VIDEO_FULLSCREEN_TYPE_TOGGLE_ONCE_LIST).contains(packageName)) {
            return 2;
        }
        if (Arrays.asList(VIDEO_FULLSCREEN_TYPE_TOGGLE_TWICE_LIST).contains(packageName)) {
            return 3;
        }
        if (!Arrays.asList(VIDEO_FULLSCREEN_TYPE_TOGGLE_REVERSE_LIST).contains(packageName)) {
            return 0;
        }
        return 4;
    }

    public boolean isNeedReportChangeForHover(String packageName) {
        if (packageName == null) {
            return false;
        }
        return Arrays.asList(VIDEO_FULLSCREEN_NEED_CONFIG_CHANGE_LIST).contains(packageName);
    }
}
