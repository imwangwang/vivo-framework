package com.vivo.services.cipher.utils;

import android.app.ActivityThread;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Base64;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import vendor.vivo.hardware.sectee.IOperateStringCB;
import vendor.vivo.hardware.sectee.ISecTee;
import vendor.vivo.hardware.sectee.V1_0.IOperateStringCB;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class SecurityStringOperateUtil {
    private static final int ERROR_BINDER = -1;
    private static final int ERROR_OK = 0;
    private static final int ERROR_UNKNOWN = -1000;
    private static final String TAG = "StringOperateUtil";
    private static final int VIVO_STRING_OPERATE_TYPE_READ = 2;
    private static final int VIVO_STRING_OPERATE_TYPE_REMOVE = 3;
    private static final int VIVO_STRING_OPERATE_TYPE_WRITE = 1;
    private Context mContext;

    public SecurityStringOperateUtil() {
        this.mContext = null;
        this.mContext = getApplicationContext();
    }

    public static Context getApplicationContext() {
        Application application = ActivityThread.currentApplication();
        if (application == null) {
            throw new IllegalStateException("Failed to obtain application Context from ActivityThread");
        }
        return application;
    }

    public static SecurityStringOperateUtil getInstance() {
        return new SecurityStringOperateUtil();
    }

    private String vivoGetAppSignaturePublicKey() throws PackageManager.NameNotFoundException {
        if (this.mContext == null) {
            return null;
        }
        String pkgname = this.mContext.getPackageName();
        PackageManager manager = this.mContext.getPackageManager();
        if (pkgname != null && manager != null) {
            try {
                PackageInfo packageInfo = manager.getPackageInfo(pkgname, 64);
                if (packageInfo != null && packageInfo.signatures.length > 0) {
                    Signature signatures = packageInfo.signatures[0];
                    PublicKey publicKey = signatures.getPublicKey();
                    if (publicKey != null) {
                        return new String(Base64.encode(publicKey.getEncoded(), 0));
                    }
                }
            } catch (PackageManager.NameNotFoundException e) {
                CLog.e(TAG, "NameNotFoundException", e);
            } catch (CertificateException e2) {
                CLog.e(TAG, "CertificateException", e2);
            }
        }
        return null;
    }

    private String vivoGetAppPackageName() {
        if (this.mContext == null) {
            return null;
        }
        return this.mContext.getPackageName();
    }

    public boolean writeString(String string) throws PackageManager.NameNotFoundException {
        int uid = Process.myUid();
        if (string == null || string.length() == 0 || string.length() > 100) {
            CLog.d(TAG, "string error");
            return false;
        }
        String signature = vivoGetAppSignaturePublicKey();
        if (signature == null) {
            CLog.d(TAG, "signature is null");
            return false;
        }
        String packageName = vivoGetAppPackageName();
        if (packageName == null) {
            CLog.d(TAG, "signature is null");
            return false;
        }
        VivoStringOperateResult result = vivoStringOperate(uid, 1, packageName, signature, string);
        if (result.resultCode == 0) {
            return true;
        }
        CLog.d(TAG, "write fail");
        return false;
    }

    public String getString() throws PackageManager.NameNotFoundException {
        int uid = Process.myUid();
        String signature = vivoGetAppSignaturePublicKey();
        if (signature == null) {
            CLog.d(TAG, "signature is null");
            return null;
        }
        String packageName = vivoGetAppPackageName();
        if (packageName == null) {
            CLog.d(TAG, "signature is null");
            return null;
        }
        VivoStringOperateResult result = vivoStringOperate(uid, 2, packageName, signature, null);
        return result.str;
    }

    public boolean removeString() throws PackageManager.NameNotFoundException {
        int uid = Process.myUid();
        String signature = vivoGetAppSignaturePublicKey();
        if (signature == null) {
            CLog.d(TAG, "signature is null");
            return false;
        }
        String packageName = vivoGetAppPackageName();
        if (packageName == null) {
            CLog.d(TAG, "signature is null");
            return false;
        }
        VivoStringOperateResult result = vivoStringOperate(uid, 3, packageName, signature, null);
        if (result.resultCode == 0) {
            return true;
        }
        CLog.d(TAG, "remove fail");
        return false;
    }

    private VivoStringOperateResult vivoStringOperate(int i, int i2, String str, String str2, String str3) {
        CLog.i(TAG, "vivoOperateString enter. operateType= " + i2);
        VivoStringOperateResult vivoStringOperateResult = null;
        byte b = 0;
        try {
            if (SecurityKeyUtils.getVendorVersion() >= 14) {
                ISecTee iSecTeeAsInterface = ISecTee.Stub.asInterface(ServiceManager.waitForDeclaredService(Contants.ISECTEE_DESCRIPTOR));
                if (iSecTeeAsInterface != null) {
                    AidlStringOpCB aidlStringOpCB = new AidlStringOpCB();
                    int iVivoOperateString = iSecTeeAsInterface.vivoOperateString(i, i2, VivoThemeZipFile.PKG_ANDROID, str2, str3 == null ? "" : str3, aidlStringOpCB);
                    vivoStringOperateResult = aidlStringOpCB.getResult();
                    CLog.i(TAG, "Cipher secService.vivoOperateString() return " + iVivoOperateString);
                }
            } else {
                vendor.vivo.hardware.sectee.V1_0.ISecTee service = vendor.vivo.hardware.sectee.V1_0.ISecTee.getService();
                if (service != null) {
                    HidlStringOpCB hidlStringOpCB = new HidlStringOpCB();
                    int iVivoOperateString2 = service.vivoOperateString(i, i2, VivoThemeZipFile.PKG_ANDROID, str2, str3 == null ? "" : str3, hidlStringOpCB);
                    vivoStringOperateResult = hidlStringOpCB.getResult();
                    CLog.i(TAG, "Cipher secService.vivoOperateString() return " + iVivoOperateString2);
                }
            }
        } catch (RemoteException e) {
            CLog.e(TAG, "Cannot connect to ISecTee Service", e);
            vivoStringOperateResult = new VivoStringOperateResult(-1, null);
        } catch (Exception e2) {
            e2.printStackTrace();
            vivoStringOperateResult = new VivoStringOperateResult(-1000, null);
        }
        if (vivoStringOperateResult == null) {
            CLog.e(TAG, "ISecTee Service not call back.");
            return new VivoStringOperateResult(-1000, null);
        }
        return vivoStringOperateResult;
    }

    private static class VivoStringOperateResult {
        final int resultCode;
        final String str;

        VivoStringOperateResult(int res, String str) {
            this.resultCode = res;
            this.str = str;
        }
    }

    private static class AidlStringOpCB extends IOperateStringCB.Stub {
        private VivoStringOperateResult result;

        private AidlStringOpCB() {
            this.result = null;
        }

        public void onValues(int resultCode, String str) throws RemoteException {
            this.result = new VivoStringOperateResult(resultCode, str);
        }

        public VivoStringOperateResult getResult() {
            return this.result;
        }

        public int getInterfaceVersion() throws RemoteException {
            return 1;
        }

        public String getInterfaceHash() throws RemoteException {
            return "e674d38d403535d18b22b9242d9afc8cc25b0a0b";
        }
    }

    private static class HidlStringOpCB extends IOperateStringCB.Stub {
        private VivoStringOperateResult result;

        private HidlStringOpCB() {
            this.result = null;
        }

        public void onValues(int resultCode, String str) {
            this.result = new VivoStringOperateResult(resultCode, str);
        }

        public VivoStringOperateResult getResult() {
            return this.result;
        }
    }
}
