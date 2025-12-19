package com.vivo.framework.aivirus;

import android.os.Bundle;

/* loaded from: classes.dex */
public class BehaviorEvent {
    private int action;
    private Bundle bundle;
    private String packageName;
    private int uid;

    public BehaviorEvent(int uid, int action) {
        this.uid = uid;
        this.action = action;
    }

    public BehaviorEvent(String packageName, int uid, int action, Bundle bundle) {
        this.packageName = packageName;
        this.uid = uid;
        this.action = action;
        this.bundle = bundle;
    }

    public String getPackageName() {
        return this.packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public int getUid() {
        return this.uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public int getAction() {
        return this.action;
    }

    public void setAction(int action) {
        this.action = action;
    }

    public Bundle getBundle() {
        return this.bundle;
    }

    public void setBundle(Bundle bundle) {
        this.bundle = bundle;
    }

    public String toString() {
        return "BehaviorEvent{uid=" + this.uid + ", action=" + this.action + '}';
    }
}
