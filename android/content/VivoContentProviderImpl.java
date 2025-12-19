package android.content;

import android.net.Uri;
import android.text.TextUtils;
import com.vivo.services.security.client.VivoPermissionManager;
import java.util.HashSet;

/* loaded from: classes.dex */
public class VivoContentProviderImpl implements IVivoContentProvider {
    static final String TAG = "VivoContentProviderImpl";
    private static HashSet<String> sInternalPkgs = new HashSet<>();
    private ClipboardManager mClipboardManager;

    public int checkVivoReadPermission(int result, Uri uri, String componentPerm) {
        String uriStr;
        if (result == 0) {
            return result;
        }
        if (componentPerm == null) {
            return 1;
        }
        if (!TextUtils.equals(componentPerm, "android.permission.READ_SMS")) {
            return !VivoPermissionManager.checkCallingVivoPermission(componentPerm) ? 1 : 0;
        }
        String authority = uri.getAuthority();
        if ("sms".equals(authority)) {
            if (!VivoPermissionManager.checkCallingVivoPermission("android.permission.READ_SMS")) {
                return 1;
            }
        } else if ("mms".equals(authority)) {
            if (!VivoPermissionManager.checkCallingVivoPermission("android.permission.READ_SMS")) {
                return 1;
            }
        } else if ("mms-sms".equals(authority) && (((uriStr = uri.toString()) == null || !uriStr.contains("content://mms-sms/threadID")) && !VivoPermissionManager.checkCallingVivoPermission("android.permission.READ_SMS"))) {
            return 1;
        }
        return 0;
    }

    public int checkVivoWritePermission(String callingPkg, int result, Uri uri, String componentPerm, int writeOp) {
        String uriStr;
        if (writeOp == 15) {
        }
        if (callingPkg != null) {
            if (writeOp == 15) {
                String authority = uri.getAuthority();
                if ("sms".equals(authority)) {
                    if (!VivoPermissionManager.checkCallingVivoPermission("android.permission.WRITE_SMS")) {
                        return 1;
                    }
                } else if ("mms".equals(authority)) {
                    if (!VivoPermissionManager.checkCallingVivoPermission("android.permission.WRITE_SMS")) {
                        return 1;
                    }
                } else if ("mms-sms".equals(authority) && (((uriStr = uri.toString()) == null || !uriStr.contains("content://mms-sms/threadID")) && !VivoPermissionManager.checkCallingVivoPermission("android.permission.WRITE_SMS"))) {
                    return 1;
                }
            }
            return 0;
        }
        return 1;
    }

    public void checkVivoPermission(String componentPerm) {
        if (componentPerm == null) {
            return;
        }
        VivoPermissionManager.checkCallingVivoPermission(componentPerm);
    }

    static {
        sInternalPkgs.add("com.android.contacts");
        sInternalPkgs.add("com.iqoo.secure");
        sInternalPkgs.add("com.bbk.PCTools");
        sInternalPkgs.add("com.vivo.PCTools");
        sInternalPkgs.add("com.bbk.cloud");
        sInternalPkgs.add("com.mediatek.backuprestore");
        sInternalPkgs.add("com.cutemms.cuteimageanim");
        sInternalPkgs.add("com.vivo.daemonService");
        sInternalPkgs.add("com.vivo.ewarranty");
        sInternalPkgs.add("com.vivo.floatingwindow");
        sInternalPkgs.add("com.vivo.lan");
        sInternalPkgs.add("com.vivo.easyshare");
        sInternalPkgs.add("com.vivo.backuprestore");
        sInternalPkgs.add("android.process.acore");
        sInternalPkgs.add("com.android.providers.blockednumber");
        sInternalPkgs.add("com.android.providers.userdictionary");
        sInternalPkgs.add("com.android.providers.contacts");
        sInternalPkgs.add("com.suntek.mway.rcs.app.service");
    }

    public int checkVivoCanWriteSms(Context context, int writeOp, String callingPkg) {
        if (writeOp == 15 && isVivoInternalPackage(context, callingPkg)) {
            return 0;
        }
        return 1;
    }

    @Deprecated
    private static boolean isVivoInternalPackage(String pkg) {
        return sInternalPkgs.contains(pkg);
    }

    private static boolean isVivoInternalPackage(Context context, String pkg) {
        return context != null && sInternalPkgs.contains(pkg) && VivoPermissionManager.isVivoApp(context, pkg);
    }

    public boolean checkSupClipboardUri(Context context, int callingUid, String cpiAuth) {
        if (this.mClipboardManager != null) {
            return this.mClipboardManager.checkSupClipboardUri(callingUid, cpiAuth);
        }
        if (context == null) {
            return false;
        }
        this.mClipboardManager = (ClipboardManager) context.getSystemService(ClipboardManager.class);
        if (this.mClipboardManager == null) {
            return false;
        }
        return this.mClipboardManager.checkSupClipboardUri(callingUid, cpiAuth);
    }
}
