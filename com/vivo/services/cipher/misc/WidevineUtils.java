package com.vivo.services.cipher.misc;

import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaDrm;
import android.media.UnsupportedSchemeException;
import com.vivo.common.utils.VLog;
import com.vivo.services.cipher.SecurityKeyCipher;
import com.vivo.services.cipher.utils.SecurityKeyProxy;
import com.vivo.services.cipher.utils.VivoSecurityKeyResult;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

/* loaded from: classes.dex */
public class WidevineUtils {
    static final String TAG = "WidevineUtils";
    private Context mContext;
    private SecurityKeyProxy mProxy = new SecurityKeyProxy();

    private WidevineUtils(Context context) {
        this.mContext = null;
        this.mContext = context.getApplicationContext();
    }

    public static WidevineUtils getInstance(Context context) {
        if (context == null) {
            VLog.e(TAG, "input context is null");
            return null;
        }
        return new WidevineUtils(context);
    }

    public String sign(String strData) throws PackageManager.NameNotFoundException {
        VivoSecurityKeyResult result = this.mProxy.invokeOtherCmd(2, 1, 0, 0, null, strData.getBytes());
        return new String(result.operateData);
    }

    public Boolean hasRootKey() {
        return SecurityKeyCipher.hasRootKey(this.mContext);
    }

    public byte[] invokeCmd(byte[] cmdDataForTA) {
        return invokeCmd(-1, cmdDataForTA);
    }

    public byte[] invokeCmd(int cmdIDForNative, byte[] cmdDataForTA) throws PackageManager.NameNotFoundException {
        VivoSecurityKeyResult result = this.mProxy.invokeTEECmd(cmdIDForNative, cmdDataForTA);
        return result.toByteArray();
    }

    public static String getWidevineSecurityLevel() {
        UUID WIDEVINE_UUID = new UUID(-1301668207276963122L, -6645017420763422227L);
        String securityLevel = null;
        try {
            try {
                MediaDrm drm = new MediaDrm(WIDEVINE_UUID);
                try {
                    Class drmClass = drm.getClass();
                    Method m = drmClass.getMethod("getPropertyString", String.class);
                    securityLevel = (String) m.invoke(drm, "securityLevel");
                    drm.close();
                } catch (Throwable th) {
                    try {
                        drm.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (UnsupportedSchemeException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e2) {
                e2.printStackTrace();
            }
        } catch (IllegalAccessException | NoSuchMethodException e3) {
            e3.printStackTrace();
        }
        return securityLevel;
    }
}
