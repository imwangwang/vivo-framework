package com.vivo.services.secp;

import android.content.Context;

/* loaded from: classes.dex */
public class SecpManagerFactory {
    private static final String TAG = "SecpManagerFactory";

    public static SecpManager getSecpManager(Context context) {
        com.vivo.common.utils.VLog.d(TAG, "get VivoSecpManager instance");
        return new VivoSecpManager(context);
    }
}
