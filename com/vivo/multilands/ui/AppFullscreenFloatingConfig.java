package com.vivo.multilands.ui;

/* loaded from: classes.dex */
public class AppFullscreenFloatingConfig {
    static final float DEFAULT_POSITION_RATIO = 0.5f;
    public int displayId;
    public float distanceRatio;
    public boolean isPrimaryMax;
    public String key;
    public final String packageName;
    public final int taskId;
    public final int userId;

    public AppFullscreenFloatingConfig(int taskId, String packageName, int userId, int displayId) {
        this.taskId = taskId;
        this.packageName = packageName;
        this.userId = userId;
        this.displayId = displayId;
        this.key = genKey(taskId, packageName, userId, displayId);
    }

    public void updateConfig(boolean isPrimaryMax) {
        this.isPrimaryMax = isPrimaryMax;
        this.distanceRatio = 0.5f;
    }

    public void updateConfig(boolean isPrimaryMax, float distanceRatio) {
        this.isPrimaryMax = isPrimaryMax;
        this.distanceRatio = distanceRatio;
    }

    public String getKey() {
        return this.key;
    }

    public static String genKey(int taskId, String packageName, int userId, int displayId) {
        return taskId + ":" + packageName + ":" + userId + ":" + displayId;
    }

    public String toString() {
        return this.key + "{ isPrimaryMax=" + this.isPrimaryMax + ", distanceRatio=" + this.distanceRatio + "}";
    }
}
