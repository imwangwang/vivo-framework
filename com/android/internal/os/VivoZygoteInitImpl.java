package com.android.internal.os;

/* loaded from: classes.dex */
public class VivoZygoteInitImpl implements IVivoZygoteInit {
    static final String TAG = "VivoSettingsImpl";

    public boolean isPreloadComplete() {
        return ZygoteInit.isPreloadComplete();
    }
}
