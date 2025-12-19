package com.mobile.cos.softsim.client.simauth;

import android.content.Context;
import android.os.FtBuild;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class SimauthMangerFactory {
    private static final int CUR_MODEL = 100;
    private static final String TAG = "SimauthMangerFactory";

    public static SimauthManager getSimauthManager(Context context) {
        if (FtBuild.isOverSeas()) {
            VLog.d(TAG, "isOverSeas model!!");
            return null;
        }
        VLog.d(TAG, "getSimauthManager enter");
        return new SimauthServiceManager(context);
    }
}
