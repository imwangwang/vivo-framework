package com.vivo.framework.scenerecognize;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.ServiceManager;
import com.vivo.common.utils.VLog;
import com.vivo.framework.scenerecognize.ICallback;
import com.vivo.framework.scenerecognize.ISceneRecognize;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class SceneRecognizeManager {
    private static final int MSG_ACCURACY_CHANGE = 2;
    private static final int MSG_SCENE_STATUS_CHANGE = 1;
    private static final String TAG = "SceneRecognizeManager";
    private static SceneMessageHandler mHandler;
    private static HandlerThread mHandlerThread;
    private static ISceneRecognize sService = null;
    private final Context mContext;
    private final Looper mMainLooper;
    private HashMap<String, HashMap<SceneEventListener, HashSet<String>>> mListeners = new HashMap<>();
    private HashMap<String, HashMap<SceneEventListener, ICallback>> mCallbacks = new HashMap<>();

    public SceneRecognizeManager(Context context, Looper mainLooper) {
        this.mMainLooper = mainLooper;
        this.mContext = context;
        mHandlerThread = new HandlerThread("SceneRecognizeHandler");
        mHandlerThread.start();
        mHandler = new SceneMessageHandler(mHandlerThread.getLooper());
        sService = getService();
        if (sService == null) {
            throw new NullPointerException("vivo_scene_recognize not running");
        }
    }

    private static ISceneRecognize getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService("vivo_scene_recognize");
        if (b == null) {
            VLog.e(TAG, "getService vivo_scene_recognize null");
            return null;
        }
        sService = ISceneRecognize.Stub.asInterface(b);
        return sService;
    }

    public boolean checkSceneExist(int scene, boolean wakeUp) {
        try {
            return sService.checkSceneExist(scene, wakeUp);
        } catch (Exception e) {
            VLog.e(TAG, "checkSceneExist failed " + e);
            return false;
        }
    }

    public int[] getSceneList(boolean wakeUp) {
        try {
            return sService.getSceneList(wakeUp);
        } catch (Exception e) {
            VLog.e(TAG, "getSceneList failed " + e);
            return null;
        }
    }

    public boolean registerSceneListener(SceneEventListener listener, SceneParams paras, boolean wakeUp) {
        if (!checkRegisterParams(listener, paras, wakeUp)) {
            return false;
        }
        synchronized (this.mListeners) {
            HashMap<SceneEventListener, HashSet<String>> local = this.mListeners.get(String.valueOf(wakeUp));
            if (local == null) {
                local = new HashMap<>();
            }
            HashSet<String> set = local.get(listener);
            if (set == null) {
                set = new HashSet<>();
            }
            boolean exist = set.contains(String.valueOf(paras.getSceneType()));
            set.add(String.valueOf(paras.getSceneType()));
            local.put(listener, set);
            this.mListeners.put(String.valueOf(wakeUp), local);
            if (exist) {
                return true;
            }
            boolean result = false;
            try {
                String fullClassName = (listener.getClass().getEnclosingClass() != null ? listener.getClass().getEnclosingClass() : listener.getClass()).getName();
                result = sService.registerSceneListener(getCallback(listener, true, wakeUp), paras, wakeUp, this.mContext.getPackageName(), fullClassName, Process.myPid());
                if (!result) {
                    handleRegisterFailed(listener, paras, wakeUp);
                    VLog.e(TAG, "registerSceneListener failed wakeup = " + wakeUp + " type = " + paras.getSceneType() + " sample = " + paras.getSamplingPeriodUs() + " max = " + paras.getMaxReportLatencyUs() + " by pkg = " + this.mContext.getPackageName() + " class name = " + fullClassName);
                }
            } catch (Exception e) {
                handleRegisterFailed(listener, paras, wakeUp);
                VLog.e(TAG, "registerSceneListener failed " + e);
            }
            return result;
        }
    }

    private boolean checkRegisterParams(SceneEventListener listener, SceneParams paras, boolean wakeUp) {
        try {
            if (listener == null || paras == null) {
                VLog.e(TAG, "listener or paras is null");
                return false;
            }
            String pkg = this.mContext.getPackageName();
            if (this.mContext.getPackageName().equals(VivoThemeZipFile.PKG_ANDROID)) {
                pkg = (listener.getClass().getEnclosingClass() != null ? listener.getClass().getEnclosingClass() : listener.getClass()).getName();
            }
            if (!sService.isPkgInWhiteList(pkg, paras.getSceneType())) {
                return false;
            }
            if (paras.getSceneType() > 0 && paras.getSceneType() < 30) {
                if (paras.getMaxReportLatencyUs() >= 0 && paras.getSamplingPeriodUs() >= 0) {
                    if (!checkSceneExist(paras.getSceneType(), wakeUp)) {
                        VLog.e(TAG, paras.getSceneType() + " type is unsupport");
                        return false;
                    }
                    return true;
                }
                VLog.e(TAG, "maxReportLatencyUs and samplingPeriodUs should be non-negative type = " + paras.getSceneType());
                return false;
            }
            VLog.e(TAG, paras.getSceneType() + " type is invalid");
            return false;
        } catch (Exception e) {
            VLog.e(TAG, " checkRegisterParams exception = " + e);
            return false;
        }
    }

    private void handleRegisterFailed(SceneEventListener listener, SceneParams paras, boolean wakeUp) {
        synchronized (this.mListeners) {
            HashMap<SceneEventListener, HashSet<String>> local = this.mListeners.get(String.valueOf(wakeUp));
            if (local != null) {
                HashSet<String> set = local.get(listener);
                set.remove(String.valueOf(paras.getSceneType()));
                if (set.isEmpty()) {
                    local.remove(listener);
                }
                if (local.isEmpty()) {
                    this.mListeners.remove(String.valueOf(wakeUp));
                } else {
                    this.mListeners.put(String.valueOf(wakeUp), local);
                }
            }
        }
    }

    public void unregisterSceneListener(SceneEventListener listener) {
        unregisterSceneListener(listener, 0, false);
        unregisterSceneListener(listener, 0, true);
    }

    public void unregisterSceneListener(SceneEventListener listener, int sceneType, boolean wakeUp) {
        if (listener == null) {
            VLog.e(TAG, "unregisterSceneListener listener is null type = " + sceneType);
            return;
        }
        if (sceneType < 0 || sceneType >= 30) {
            VLog.e(TAG, sceneType + " type is invalid");
            return;
        }
        synchronized (this.mListeners) {
            HashMap<SceneEventListener, HashSet<String>> local = this.mListeners.get(String.valueOf(wakeUp));
            if (local != null && local.get(listener) != null) {
                handleRemoveListener(listener, sceneType, wakeUp);
                try {
                    String fullClassName = (listener.getClass().getEnclosingClass() != null ? listener.getClass().getEnclosingClass() : listener.getClass()).getName();
                    sService.unregisterSceneListener(getCallback(listener, false, wakeUp), sceneType, wakeUp, this.mContext.getPackageName(), fullClassName, Process.myPid());
                    return;
                } catch (Exception e) {
                    VLog.e(TAG, "unregisterSceneListener failed " + e);
                    return;
                }
            }
            VLog.e(TAG, "listener is null unregister failed type = " + sceneType);
        }
    }

    private void handleRemoveListener(SceneEventListener listener, int sceneType, boolean wakeUp) {
        HashSet<String> set;
        synchronized (this.mListeners) {
            HashMap<SceneEventListener, HashSet<String>> local = this.mListeners.get(String.valueOf(wakeUp));
            if (local != null && (set = local.get(listener)) != null) {
                if (sceneType == 0) {
                    local.remove(listener);
                } else {
                    set.remove(String.valueOf(sceneType));
                    if (set.isEmpty()) {
                        local.remove(listener);
                    } else {
                        local.put(listener, set);
                    }
                }
                if (local.size() == 0) {
                    this.mListeners.remove(String.valueOf(wakeUp));
                } else {
                    this.mListeners.put(String.valueOf(wakeUp), local);
                }
            }
        }
    }

    private ICallback getCallback(SceneEventListener listener, boolean register, final boolean wakeUp) {
        ICallback callback;
        synchronized (this.mCallbacks) {
            HashMap<SceneEventListener, ICallback> local = this.mCallbacks.get(String.valueOf(wakeUp));
            if (local == null) {
                local = new HashMap<>();
            }
            callback = local.get(listener);
            if (callback == null && register) {
                callback = new ICallback.Stub() { // from class: com.vivo.framework.scenerecognize.SceneRecognizeManager.1
                    @Override // com.vivo.framework.scenerecognize.ICallback
                    public void onSceneStatusChanged(int type, SceneEvent event) {
                        SceneRecognizeManager.this.handleSceneStatusChanged(type, event, wakeUp);
                    }

                    @Override // com.vivo.framework.scenerecognize.ICallback
                    public void onAccuracyChanged(int type, int accuracy) {
                        SceneRecognizeManager.this.handleAccuracyChanged(type, accuracy, wakeUp);
                    }
                };
                local.put(listener, callback);
                this.mCallbacks.put(String.valueOf(wakeUp), local);
            }
            if (!register) {
                local.remove(listener);
                if (local.isEmpty()) {
                    this.mCallbacks.remove(String.valueOf(wakeUp));
                }
            }
        }
        return callback;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleSceneStatusChanged(int type, SceneEvent event, boolean wakeUp) {
        synchronized (this.mListeners) {
            HashMap<SceneEventListener, HashSet<String>> local = this.mListeners.get(String.valueOf(wakeUp));
            if (local == null) {
                return;
            }
            for (SceneEventListener listener : local.keySet()) {
                Iterator<String> it = local.get(listener).iterator();
                while (true) {
                    if (it.hasNext()) {
                        String value = it.next();
                        if (String.valueOf(type).equals(value)) {
                            SceneMessageWrapper obj = new SceneMessageWrapper(listener, type, event, 1);
                            Message msg = new Message();
                            msg.what = 1;
                            msg.obj = obj;
                            mHandler.sendMessage(msg);
                            break;
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAccuracyChanged(int type, int accuracy, boolean wakeUp) {
        synchronized (this.mListeners) {
            HashMap<SceneEventListener, HashSet<String>> local = this.mListeners.get(String.valueOf(wakeUp));
            if (local == null) {
                return;
            }
            for (SceneEventListener listener : local.keySet()) {
                Iterator<String> it = local.get(listener).iterator();
                while (true) {
                    if (it.hasNext()) {
                        String value = it.next();
                        if (String.valueOf(type).equals(value)) {
                            SceneMessageWrapper obj = new SceneMessageWrapper(listener, type, accuracy, 2);
                            Message msg = new Message();
                            msg.what = 2;
                            msg.obj = obj;
                            mHandler.sendMessage(msg);
                            break;
                        }
                    }
                }
            }
        }
    }

    private class SceneMessageHandler extends Handler {
        public SceneMessageHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                case 2:
                    if (msg.obj != null) {
                        SceneRecognizeManager.this.performSceneStatusChange((SceneMessageWrapper) msg.obj);
                        break;
                    }
                    break;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performSceneStatusChange(SceneMessageWrapper obj) {
        SceneEventListener listener = obj.listener;
        if (listener == null) {
            return;
        }
        if (obj.messageType == 1) {
            listener.onSceneStatusChanged(obj.type, obj.event);
        } else if (obj.messageType == 2) {
            listener.onAccuracyChanged(obj.type, obj.accuracy);
        }
        VLog.d(TAG, "performSceneStatusChange end msg = " + obj.messageType);
    }

    private class SceneMessageWrapper {
        int accuracy;
        SceneEvent event;
        SceneEventListener listener;
        int messageType;
        int type;

        SceneMessageWrapper(SceneEventListener listener, int type, SceneEvent event, int messageType) {
            this.messageType = -1;
            this.listener = listener;
            this.type = type;
            this.event = event;
            this.messageType = messageType;
        }

        SceneMessageWrapper(SceneEventListener listener, int type, int accuracy, int messageType) {
            this.messageType = -1;
            this.listener = listener;
            this.type = type;
            this.accuracy = accuracy;
            this.messageType = messageType;
        }
    }
}
