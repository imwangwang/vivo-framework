package android.provider;

import android.app.ActivityManagerNative;
import android.content.ContentResolver;
import android.net.Uri;
import android.os.FileUtils;
import android.os.SystemProperties;
import android.os.UserHandle;
import com.vivo.common.utils.VLog;
import com.vivo.framework.wifiview.VivoWifiViewUtil;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class VivoSettingsImpl implements IVivoSettings {
    public static final String RINGTONE_FBE_CACHE = "ringtone_fbe_cache";
    public static final String RINGTONE_FBE_CACHE_SIM2 = "ringtone_fbe_cache_sim2";
    static final String TAG = "VivoSettingsImlp";
    public static final Uri RINGTONE_FBE_CACHE_URI = Uri.parse("content://settings/system/ringtone_fbe_cache");
    public static final Uri RINGTONE_FBE_CACHE_URI_SIM2 = Uri.parse("content://settings/system/ringtone_fbe_cache_sim2");
    private static List<String> mUseUserOwnerList = null;

    public int getIntForUser(ContentResolver cr, String name, String mode, int def) {
        if (mode == null) {
            return def;
        }
        return getIntForUser(cr, name, mode);
    }

    public int getIntForUser(ContentResolver cr, String name, String mode) throws NumberFormatException {
        int v = Integer.parseInt(mode);
        if ("location_mode".equals(name) && VivoWifiViewUtil.WEIXIN.PKG_WEIXIN.equals(cr.getPackageName())) {
            VLog.d(TAG, "weixin is query location enable status, mode " + mode);
            if (v == 0) {
                return 2;
            }
        }
        return v;
    }

    public void fbeRingtoneCopy(ContentResolver cr, String name, String value) throws IOException {
        InputStream in;
        OutputStream out;
        boolean fbeProject = "file".equals(SystemProperties.get("ro.crypto.type", "block"));
        if (fbeProject && name != null && value != null) {
            if (name.equals("ringtone")) {
                try {
                    in = cr.openInputStream(Uri.parse(value));
                    try {
                        out = cr.openOutputStream(RINGTONE_FBE_CACHE_URI);
                        try {
                            FileUtils.copy(in, out);
                            if (out != null) {
                                out.close();
                            }
                            if (in != null) {
                                in.close();
                                return;
                            }
                            return;
                        } finally {
                            if (out != null) {
                                try {
                                    out.close();
                                } catch (Throwable th) {
                                    th.addSuppressed(th);
                                }
                            }
                        }
                    } finally {
                    }
                } catch (IOException e) {
                    VLog.w(TAG, "fbecopy Failed to cache ringtone: ", e);
                    return;
                }
            }
            if (name.equals("ringtone_sim2")) {
                try {
                    in = cr.openInputStream(Uri.parse(value));
                    try {
                        out = cr.openOutputStream(RINGTONE_FBE_CACHE_URI_SIM2);
                        try {
                            FileUtils.copy(in, out);
                            if (out != null) {
                                out.close();
                            }
                            if (in != null) {
                                in.close();
                            }
                        } finally {
                        }
                    } finally {
                    }
                } catch (IOException e2) {
                    VLog.w(TAG, "fbecopy Failed to cache ringtone_sim2: ", e2);
                }
            }
        }
    }

    public boolean isRedirectSystemUserForSettings(String name) {
        if (name == null || UserHandle.myUserId() != 999) {
            return false;
        }
        if (mUseUserOwnerList == null || mUseUserOwnerList.isEmpty()) {
            try {
                mUseUserOwnerList = ActivityManagerNative.getDefault().getDoubleInstanceConfig(10);
            } catch (Exception e) {
                VSlog.e(TAG, "get mUseUserOwnerList exception:" + e);
            }
        }
        if (mUseUserOwnerList == null || !mUseUserOwnerList.contains(name)) {
            return false;
        }
        VSlog.d(TAG, "isRedirectSystemUserForSettings mUseUserOwnerList contain name :" + name);
        return true;
    }
}
