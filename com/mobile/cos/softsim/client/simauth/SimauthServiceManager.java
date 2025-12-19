package com.mobile.cos.softsim.client.simauth;

import android.content.Context;
import com.vivo.common.utils.VLog;
import com.vivo.daemonService.vivoSoter.SimauthProcessResult;
import com.vivo.daemonService.vivoSoter.SimauthSdkWrapper;

/* loaded from: classes.dex */
public class SimauthServiceManager extends SimauthManager {
    private static final String TAG = "SimauthServiceManager";
    private Context mContext;
    SimauthSdkWrapper mWrapper;

    public SimauthServiceManager(Context context) {
        VLog.i(TAG, "SimauthServiceManager enter");
        this.mContext = context;
        this.mWrapper = new SimauthSdkWrapper(context);
    }

    @Override // com.mobile.cos.softsim.client.simauth.SimauthManager
    public SimauthResult simauthProcessCmd(int code, int dataLen, byte[] data) throws InterruptedException {
        SimauthProcessResult result = this.mWrapper.simauthProcessCmd(code, dataLen, data);
        if (result == null) {
            VLog.i(TAG, "isSuppportSimauth failed");
            SimauthResult returnResult = new SimauthResult();
            return returnResult;
        }
        SimauthResult returnResult2 = new SimauthResult(result.resultCode, result.resultByte, result.resultLen);
        return returnResult2;
    }
}
