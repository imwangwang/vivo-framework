package com.vivo.services.cipher.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.RemoteException;
import android.util.Base64;
import com.vivo.services.cipher.ISecurityKey;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import vendor.vivo.hardware.sectee.ISecurityKeyCB;
import vendor.vivo.hardware.sectee.V1_0.ISecurityKeyCB;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class SecurityKeyProxy implements ISecurityKey {
    private static final String TAG = "SecurityKeyProxy";
    private static final int VIVO_SECURITY_ENCRYPT_TYPE_AES = 1000;
    private static final int VIVO_SECURITY_ENCRYPT_TYPE_RSA = 1001;
    private static final int VIVO_SECURITY_MAX_LEN = 204800;
    private static final int VIVO_SECURITY_RSA_CIPHER_MAX_LEN = 256;
    private static final int VIVO_SECURITY_RSA_PLAIN_MAX_LEN = 245;
    private static final int VIVO_SECURITY_STORAGE_MAX_LEN = 2048;
    private static final int VIVO_SECURYTY_ERROR_BINDER_ERROR = -202;
    private static final int VIVO_SECURYTY_ERROR_INPUT_PARAMETER_LEN = -201;
    private Context mSecurityKeyContext = null;
    private String mSecurityKeyToken = null;

    public enum EncryptType {
        NONE,
        AES,
        RSA,
        END
    }

    public enum OperateType {
        NONE,
        ENCRYPT,
        DECRYPT,
        SIGN,
        VERIFY,
        UPDATE,
        UPDATE_WITH_NAME,
        GET_UNIQUE_ID,
        WRITE_SFS,
        READ_SFS,
        EXPORT_KEY,
        INVOKE_CMD,
        END
    }

    public enum KeyType {
        NONE(0),
        EK(1),
        SK(2),
        VK(4),
        END(5);

        private int id;

        KeyType(int id) {
            this.id = id;
        }

        int getId() {
            return this.id;
        }
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public String vivoKeystoreGetUniqueID() {
        return Contants.NO_UNIQUEID;
    }

    private String getAppPackageName() {
        return this.mSecurityKeyToken;
    }

    private String getAppSignaturePublicKey() throws PackageManager.NameNotFoundException {
        if (this.mSecurityKeyContext == null) {
            CLog.e(TAG, "SecurityKeyContext is null");
            return null;
        }
        String pkgname = this.mSecurityKeyContext.getPackageName();
        PackageManager manager = this.mSecurityKeyContext.getPackageManager();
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

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyEKEncrypt(int mode, byte[] plainData) {
        return vivoSecurityKeyEncrypt(mode, EncryptType.AES.ordinal(), KeyType.EK.getId(), null, plainData);
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyVKEncrypt(int mode, byte[] plainData) {
        return vivoSecurityKeyEncrypt(mode, EncryptType.RSA.ordinal(), KeyType.VK.getId(), null, plainData);
    }

    private VivoSecurityKeyResult vivoSecurityKeyEncrypt(int mode, int encryptType, int keyType, String keyName, byte[] plainData) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        if (plainData == null || plainData.length == 0 || ((encryptType == EncryptType.AES.ordinal() && plainData.length > 204800) || (encryptType == EncryptType.RSA.ordinal() && plainData.length > 245))) {
            CLog.e(TAG, "input data error");
            return new VivoSecurityKeyResult(-201);
        }
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.ENCRYPT.ordinal(), encryptType, keyType, packageName, 0, keyName, publicKey, plainData);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyEKDecrypt(int mode, int keyVersion, byte[] cipherData) {
        return vivoSecurityKeyDecrypt(mode, EncryptType.AES.ordinal(), KeyType.EK.getId(), keyVersion, null, cipherData);
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeySKDecrypt(int mode, int keyVersion, byte[] cipherData) {
        return vivoSecurityKeyDecrypt(mode, EncryptType.RSA.ordinal(), KeyType.SK.getId(), keyVersion, null, cipherData);
    }

    private VivoSecurityKeyResult vivoSecurityKeyDecrypt(int mode, int encryptType, int keyType, int keyVersion, String keyName, byte[] cipherData) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        if (cipherData == null || cipherData.length == 0 || ((encryptType == EncryptType.AES.ordinal() && cipherData.length > 204816) || (encryptType == EncryptType.RSA.ordinal() && cipherData.length > 256))) {
            CLog.e(TAG, "input data error");
            return new VivoSecurityKeyResult(-201);
        }
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.DECRYPT.ordinal(), encryptType, keyType, packageName, keyVersion, keyName, publicKey, cipherData);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeySKSign(int mode, byte[] signatureData) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        if (signatureData == null || signatureData.length == 0 || signatureData.length > 204800) {
            CLog.e(TAG, "input data error");
            return new VivoSecurityKeyResult(-201);
        }
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.SIGN.ordinal(), 0, KeyType.SK.ordinal(), packageName, 0, null, publicKey, signatureData);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyVKVerify(int mode, int keyVersion, byte[] signedData) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        if (signedData == null || signedData.length == 0 || signedData.length > 205056) {
            CLog.e(TAG, "input data error");
            return new VivoSecurityKeyResult(-201);
        }
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.VERIFY.ordinal(), 0, KeyType.VK.ordinal(), packageName, keyVersion, null, publicKey, signedData);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyUpdate(int mode, int keyType, byte[] keyData) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        if (keyData == null) {
            CLog.e(TAG, "input data error");
            return new VivoSecurityKeyResult(-201);
        }
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.UPDATE.ordinal(), 0, keyType, packageName, 0, null, publicKey, keyData);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyGetDeviceInfo(int mode) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.GET_UNIQUE_ID.ordinal(), 0, 0, packageName, 0, null, publicKey, null);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyWriteData(int mode, byte[] data) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        if (data == null || data.length == 0 || data.length > 2048) {
            CLog.e(TAG, "input data error");
            return new VivoSecurityKeyResult(-201);
        }
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.WRITE_SFS.ordinal(), 0, 0, packageName, 0, null, publicKey, data);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyReadData(int mode) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.READ_SFS.ordinal(), 0, 0, packageName, 0, null, publicKey, null);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public VivoSecurityKeyResult vivoSecurityKeyExportKey(int mode, int keyType) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(mode, OperateType.EXPORT_KEY.ordinal(), 0, keyType, packageName, 0, null, publicKey, null);
        return result;
    }

    @Override // com.vivo.services.cipher.ISecurityKey
    public boolean vivoSecurityKeyInit(Context context, String serviceName) {
        if (context == null) {
            return false;
        }
        this.mSecurityKeyContext = context;
        this.mSecurityKeyToken = context.getPackageName();
        if (this.mSecurityKeyToken.equals(VivoThemeZipFile.PKG_ANDROID)) {
            if (serviceName == null) {
                return false;
            }
            this.mSecurityKeyToken += "." + serviceName;
            return true;
        }
        return true;
    }

    public VivoSecurityKeyResult invokeTEECmd(int cmd, byte[] data) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(2, OperateType.INVOKE_CMD.ordinal(), cmd, 0, packageName, 0, null, publicKey, data);
        return result;
    }

    public VivoSecurityKeyResult invokeOtherCmd(int operateType, int encryptType, int keyType, int keyVersion, String keyName, byte[] inputData) throws PackageManager.NameNotFoundException {
        String publicKey = getAppSignaturePublicKey();
        String packageName = getAppPackageName();
        VivoSecurityKeyResult result = vivoSecurityKeyOperate(101, operateType, encryptType, keyType, packageName, keyVersion, keyName, publicKey, inputData);
        return result;
    }

    /* JADX WARN: Removed duplicated region for block: B:105:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:84:0x01aa  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public com.vivo.services.cipher.utils.VivoSecurityKeyResult vivoSecurityKeyOperate(int r26, int r27, int r28, int r29, java.lang.String r30, int r31, java.lang.String r32, java.lang.String r33, byte[] r34) {
        /*
            Method dump skipped, instructions count: 439
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.cipher.utils.SecurityKeyProxy.vivoSecurityKeyOperate(int, int, int, int, java.lang.String, int, java.lang.String, java.lang.String, byte[]):com.vivo.services.cipher.utils.VivoSecurityKeyResult");
    }

    static class AidlSecKeyOpCB extends ISecurityKeyCB.Stub {
        private VivoSecurityKeyResult result = null;

        AidlSecKeyOpCB() {
        }

        public void onValues(int resultCode, byte[] outData, int outDataLen, int keyVersion, String uniqueId, byte[] publicKeyHash, int needUpdateKey) throws RemoteException {
            CLog.d(SecurityKeyProxy.TAG, "[onValues] resultCode= " + resultCode + ", outData.length= " + outData.length + ", outDataLen= " + outDataLen + ", keyVersion= " + keyVersion);
            byte[] data = new byte[outDataLen];
            System.arraycopy(outData, 0, data, 0, outDataLen);
            byte[] pkh = new byte[32];
            System.arraycopy(publicKeyHash, 0, pkh, 0, 32);
            this.result = new VivoSecurityKeyResult(resultCode, data, keyVersion, uniqueId, pkh, needUpdateKey);
        }

        public VivoSecurityKeyResult getResult() {
            return this.result;
        }

        public int getInterfaceVersion() throws RemoteException {
            return 1;
        }

        public String getInterfaceHash() throws RemoteException {
            return "e674d38d403535d18b22b9242d9afc8cc25b0a0b";
        }
    }

    static class HidlSecKeyOpCB extends ISecurityKeyCB.Stub {
        private VivoSecurityKeyResult result = null;

        HidlSecKeyOpCB() {
        }

        public void onValues(int resultCode, ArrayList<Byte> outData, int outDataLen, int keyVersion, String uniqueId, byte[] publicKeyHash, int needUpdateKey) {
            CLog.d(SecurityKeyProxy.TAG, "[onValues] resultCode= " + resultCode + ", outData.length= " + outData.size() + ", outDataLen= " + outDataLen + ", keyVersion= " + keyVersion);
            byte[] data = new byte[outDataLen];
            for (int i = 0; i < outDataLen; i++) {
                data[i] = outData.get(i).byteValue();
            }
            byte[] pkh = new byte[32];
            System.arraycopy(publicKeyHash, 0, pkh, 0, 32);
            this.result = new VivoSecurityKeyResult(resultCode, data, keyVersion, uniqueId, pkh, needUpdateKey);
        }

        public VivoSecurityKeyResult getResult() {
            return this.result;
        }
    }
}
