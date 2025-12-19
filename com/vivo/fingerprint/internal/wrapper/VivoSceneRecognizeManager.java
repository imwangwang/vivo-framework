package com.vivo.fingerprint.internal.wrapper;

import android.content.Context;
import com.vivo.common.utils.VLog;
import com.vivo.framework.scenerecognize.SceneEvent;
import com.vivo.framework.scenerecognize.SceneEventListener;
import com.vivo.framework.scenerecognize.SceneParams;
import com.vivo.framework.scenerecognize.SceneRecognizeManager;

/* loaded from: classes.dex */
public class VivoSceneRecognizeManager {
    public static final int SCENE_TYPE_POCKET = 6;
    public static final int SCENE_TYPE_RAISE_UP = 7;
    private static final String TAG = "F/SensorMonitor";
    private boolean mIsPocketSceneRegistered;
    private boolean mIsRaiseUpSceneRegistered;
    private SceneEventListener mSceneEventListener = new SceneEventListener() { // from class: com.vivo.fingerprint.internal.wrapper.VivoSceneRecognizeManager.1
        @Override // com.vivo.framework.scenerecognize.SceneEventListener
        public void onSceneStatusChanged(int sceneType, SceneEvent event) {
            if (VivoSceneRecognizeManager.this.mVivoSceneEventListener != null) {
                VivoSceneRecognizeManager.this.mVivoSceneEventListener.onSceneStatusChanged(sceneType, (int) event.values[0]);
            }
        }

        @Override // com.vivo.framework.scenerecognize.SceneEventListener
        public void onAccuracyChanged(int sceneType, int accuracy) {
            if (VivoSceneRecognizeManager.this.mVivoSceneEventListener != null) {
                VivoSceneRecognizeManager.this.mVivoSceneEventListener.onAccuracyChanged(sceneType, accuracy);
            }
        }
    };
    private SceneRecognizeManager mSceneRecognizeManager;
    private VivoSceneEventListener mVivoSceneEventListener;

    public interface VivoSceneEventListener {
        void onAccuracyChanged(int i, int i2);

        void onSceneStatusChanged(int i, int i2);
    }

    public VivoSceneRecognizeManager(Context context) {
        this.mSceneRecognizeManager = (SceneRecognizeManager) context.getSystemService("vivo_scene_recognize");
        if (this.mSceneRecognizeManager == null) {
            VLog.d(TAG, " SceneRecognizeManager is null");
        } else {
            VLog.d(TAG, " SceneRecognizeManager is not null");
        }
    }

    public void registerPocketListener() {
        if (this.mSceneRecognizeManager != null && !this.mIsPocketSceneRegistered) {
            boolean isSupport = this.mSceneRecognizeManager.checkSceneExist(6, true);
            VLog.d(TAG, "supportPocket:" + isSupport);
            if (isSupport) {
                SceneParams params = new SceneParams(6, 2, 0);
                this.mIsPocketSceneRegistered = this.mSceneRecognizeManager.registerSceneListener(this.mSceneEventListener, params, true);
                VLog.d(TAG, "Pocket registered: " + this.mIsPocketSceneRegistered);
                return;
            }
            return;
        }
        VLog.d(TAG, "Pocket already registered or Scene Manager is null");
    }

    public void unregisterPocketListener() {
        if (this.mSceneRecognizeManager != null && this.mIsPocketSceneRegistered) {
            boolean isSupport = this.mSceneRecognizeManager.checkSceneExist(6, true);
            if (isSupport) {
                VLog.d(TAG, "pocket unregistered");
                this.mSceneRecognizeManager.unregisterSceneListener(this.mSceneEventListener);
                this.mIsPocketSceneRegistered = false;
            }
        }
    }

    public void registerRaiseUpListener() {
        if (this.mSceneRecognizeManager != null && !this.mIsRaiseUpSceneRegistered) {
            boolean isSupport = this.mSceneRecognizeManager.checkSceneExist(7, true);
            VLog.d(TAG, "supportRaiseUp: " + isSupport);
            if (isSupport) {
                SceneParams params = new SceneParams(7, 2, 0);
                this.mIsRaiseUpSceneRegistered = this.mSceneRecognizeManager.registerSceneListener(this.mSceneEventListener, params, true);
                VLog.d(TAG, "RaiseUp registered:" + this.mIsRaiseUpSceneRegistered);
                return;
            }
            return;
        }
        VLog.d(TAG, "RaiseUp already registered or Scene Manager is null");
    }

    public void unregisterRaiseUpListener() {
        if (this.mSceneRecognizeManager != null && this.mIsRaiseUpSceneRegistered) {
            boolean isSupport = this.mSceneRecognizeManager.checkSceneExist(7, true);
            if (isSupport) {
                VLog.d(TAG, "RaiseUp unregistered");
                this.mSceneRecognizeManager.unregisterSceneListener(this.mSceneEventListener);
                this.mIsRaiseUpSceneRegistered = false;
            }
        }
    }

    public void setSceneEventListener(VivoSceneEventListener vivoSceneEventListener) {
        this.mVivoSceneEventListener = vivoSceneEventListener;
    }
}
