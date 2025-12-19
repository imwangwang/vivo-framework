package com.vivo.services.cipher.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.SystemProperties;
import com.vivo.common.utils.VLog;

/* loaded from: classes.dex */
public class SecurityKeyUtils {
    private static final int ERROR_UNKNOWN = -1000;
    private static final String TAG = "SecurityKeyUtils";
    private static SecurityKeyUtils sInstance = null;
    private final Context mContext;
    private final SecurityKeyProxy mProxy = new SecurityKeyProxy();

    private SecurityKeyUtils(Context context) {
        this.mContext = context.getApplicationContext();
        this.mProxy.vivoSecurityKeyInit(this.mContext, null);
    }

    public static synchronized SecurityKeyUtils getInstance(Context context) {
        if (context == null) {
            VLog.e(TAG, "input context is null");
            return null;
        }
        if (sInstance == null) {
            sInstance = new SecurityKeyUtils(context);
        }
        return sInstance;
    }

    public byte[] invokeCmd(byte[] cmdDataForTA) {
        return invokeCmd(-1, cmdDataForTA);
    }

    public byte[] invokeCmd(int cmdIDForNative, byte[] cmdDataForTA) throws PackageManager.NameNotFoundException {
        VivoSecurityKeyResult result = this.mProxy.invokeTEECmd(cmdIDForNative, cmdDataForTA);
        if (result == null) {
            result = new VivoSecurityKeyResult(-1000);
        }
        return result.toByteArray();
    }

    public static int getVendorVersion() {
        try {
            String vendorVer = SystemProperties.get("ro.vendor.build.version.release");
            VLog.d(TAG, "vendor version is " + vendorVer);
            if (vendorVer != null) {
                return Integer.parseInt(vendorVer);
            }
            return 0;
        } catch (Exception e) {
            VLog.e(TAG, "Get vendor version error: " + e.getMessage());
            return 0;
        }
    }
}
