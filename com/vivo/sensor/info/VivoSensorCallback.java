package com.vivo.sensor.info;

/* loaded from: classes.dex */
public class VivoSensorCallback {

    public interface DPCCallback {
        void notifyFingerprintFloat(float f, int i);

        void registerLightCover();

        void updateBrightnessInfo(String str);

        void updateInvisibleBrightness();

        void updateVivoSensorState(int i);
    }

    public interface PMSCallback {
        int countBrightFullLocks();

        void wakeUpSystem(String str);
    }

    public interface SceneCallback {
        boolean registerSceneListener(int i, boolean z);

        void unregisterSceneListener(int i, boolean z);
    }
}
