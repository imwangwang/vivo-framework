package com.vivo.services.cipher;

import android.content.Context;
import android.text.TextUtils;
import com.vivo.services.cipher.utils.Base64Utils;
import com.vivo.services.cipher.utils.CLog;
import com.vivo.services.cipher.utils.Contants;
import com.vivo.services.cipher.utils.ProtocolPackage;
import com.vivo.services.cipher.utils.SecurityKeyConfigure;
import com.vivo.services.cipher.utils.SecurityKeyDC;
import com.vivo.services.cipher.utils.SecurityKeyException;
import com.vivo.services.cipher.utils.SecurityServerHandler;
import com.vivo.services.cipher.utils.SecurityServerResult;
import com.vivo.services.cipher.utils.VivoSecurityKeyResult;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class SecurityKeyCipher {
    public static final int AES_DECRYPT_DATA_SIZE_MAX = 204816;
    public static final int AES_ENCRYPT_DATA_SIZE_MAX = 204800;
    public static final int KEY_TYPE_EK = 1;
    public static final int KEY_TYPE_SK = 2;
    public static final int KEY_TYPE_VK = 4;
    public static final boolean NET_CODE_DELETE = false;
    public static final int PKGTYPE_AES_ENCRYPT = 5;
    public static final int PKGTYPE_RSA_ENCRYPT = 6;
    public static final int PKGTYPE_SIGN_SIGNED = 10;
    private static final int RETRY_TIMES = 2;
    public static final int RSA_DECRYPT_DATA_SIZE_MAX = 256;
    public static final int RSA_ENCRYPT_DATA_SIZE_MAX = 245;
    public static final int SECURITY_DATA_SIZE_MAX = 2048;
    public static final int SIGN_DATA_SIZE = 256;
    public static final int SIGN_SIGNED_DATA_SIZE_MAX = 204800;
    public static final int SIGN_VERIFY_DATA_SIZE_MAX = 204800;
    private static final long SK_CIPHER_EXEC_INTERVAL = 20;
    public static final int SK_MODE_AUTO = 1;
    public static final int SK_MODE_SOFT = 3;
    public static final int SK_MODE_TEE = 2;
    private static final long SK_TRY_UPDATE_KEY_INTERVAL = 28800000;
    private static final int SK_UPDATE_KEY_FAIL_CAUSE_NETWORK = 1;
    private static final int SK_UPDATE_KEY_FAIL_CAUSE_TEE = 2;
    private static volatile Map<String, SecurityKeyCipher> ciphers = new HashMap();
    private final SecurityKeyConfigure mConfigure;
    private boolean mDevInitSuc;

    private SecurityKeyCipher(Context context, String serviceName) {
        this(context, serviceName, true);
    }

    private SecurityKeyCipher(Context context, String serviceName, boolean cD) {
        this.mConfigure = new SecurityKeyConfigure();
        this.mDevInitSuc = false;
        this.mConfigure.setContext(context);
        this.mConfigure.setCipherMode(1);
        this.mConfigure.setCDMode(cD);
        if (isServiceContext(context)) {
            if (serviceName != null) {
                this.mConfigure.setPackageName(context.getPackageName() + "." + serviceName);
                this.mConfigure.getSecKeyProxy().vivoSecurityKeyInit(context, serviceName);
                this.mConfigure.setRealCipherMode(2);
            }
        } else {
            this.mConfigure.setPackageName(context.getPackageName());
            this.mConfigure.getSecKeyProxy().vivoSecurityKeyInit(context, null);
        }
        CLog.d(Contants.TAG, this.mConfigure, "Create new securityKeyCipher");
    }

    public static SecurityKeyCipher getInstance(Context context) {
        return getInstance(context, null);
    }

    public static synchronized SecurityKeyCipher getInstance(Context context, String moduleName) {
        return getInstance(context, moduleName, true);
    }

    public static synchronized SecurityKeyCipher getInstance(Context context, String moduleName, boolean cD) {
        String packageName;
        if (context == null) {
            CLog.e(Contants.TAG, "getInstance context inputed is null");
            return null;
        }
        if (isServiceContext(context) && moduleName == null) {
            CLog.e(Contants.TAG, "getInstance moduleName inputed is null");
            return null;
        }
        if (isServiceContext(context)) {
            packageName = moduleName;
        } else {
            packageName = context.getPackageName();
        }
        if (packageName != null && !TextUtils.isEmpty(packageName)) {
            if (ciphers.containsKey(packageName)) {
                return ciphers.get(packageName);
            }
            SecurityKeyCipher cipher = new SecurityKeyCipher(context, moduleName, cD);
            ciphers.put(packageName, cipher);
            try {
                cipher.init();
            } catch (Exception e) {
                CLog.e(Contants.TAG, "SecurityKey cipher init fail");
                e.printStackTrace();
            }
            return cipher;
        }
        CLog.e(Contants.TAG, "getInstance package name is null or empty");
        return null;
    }

    private static boolean isServiceContext(Context context) {
        if (context.getPackageName().equals(VivoThemeZipFile.PKG_ANDROID)) {
            return true;
        }
        return false;
    }

    private boolean init() throws SecurityKeyException {
        boolean result = syncDeviceInfo();
        if (!result) {
            CLog.e(Contants.TAG, this.mConfigure, "synchronize device information fail");
            return false;
        }
        this.mDevInitSuc = true;
        return result;
    }

    private int getUpdateKeyType() {
        int updateKeyType = 0;
        if (this.mConfigure.getKeyVersion(1) == 0) {
            updateKeyType = 0 | 1;
        }
        if (this.mConfigure.getKeyVersion(2) == 0) {
            updateKeyType |= 2;
        }
        if (this.mConfigure.getKeyVersion(4) == 0) {
            return updateKeyType | 4;
        }
        return updateKeyType;
    }

    public synchronized boolean isKeyReady(int keyType) throws SecurityKeyException {
        if (!this.mDevInitSuc && !syncDeviceInfo()) {
            return false;
        }
        if ((this.mConfigure.getRealCipherMode() == 2 || this.mConfigure.getCipherMode() == 3) && this.mConfigure.getKeyVersion(keyType) != 0) {
            return true;
        }
        long curTime = System.currentTimeMillis();
        int updateKeyType = getUpdateKeyType();
        if (this.mConfigure.getRealCipherMode() == 2) {
            CLog.w(Contants.TAG, this.mConfigure, "Try to get key " + keyType + "again");
            this.mConfigure.setLastTryUpdateKeyTime(curTime);
            return updateKey(updateKeyType);
        }
        boolean updateKeySuc = false;
        if (this.mConfigure.getUpdateKeyFailCause() == 1 && this.mConfigure.getCipherMode() == 1 && this.mConfigure.getRealCipherMode() == 3 && curTime - this.mConfigure.getLastTryUpdateKeyTime() > SK_TRY_UPDATE_KEY_INTERVAL) {
            CLog.d(Contants.TAG, this.mConfigure, "Auto try to get key " + keyType + " again");
            try {
                this.mConfigure.setRealCipherMode(2);
                if (init()) {
                    int updateKeyType2 = getUpdateKeyType();
                    updateKeySuc = updateKey(updateKeyType2);
                }
            } catch (SecurityKeyException e) {
                if (!isNetworkUnstable(e.getErrorCode())) {
                    this.mConfigure.setUpdateKeyFailCause(2);
                }
            }
            if (!updateKeySuc) {
                this.mConfigure.setLastTryUpdateKeyTime(curTime);
                this.mConfigure.setRealCipherMode(3);
                init();
            }
        }
        return true;
    }

    public boolean needToRetry(int dataCollectionType, int tryTimes, VivoSecurityKeyResult result) {
        if (result != null) {
            SecurityKeyDC.cD(this.mConfigure, tryTimes, dataCollectionType, result.resultCode);
            if (result.resultCode == 0) {
                return false;
            }
            CLog.e(Contants.TAG, this.mConfigure, "Actiontype " + SecurityKeyDC.getActionKey(this.mConfigure, dataCollectionType) + "error: " + result.resultCode);
            return tryTimes < 2;
        }
        SecurityKeyDC.cD(this.mConfigure, tryTimes, dataCollectionType, 1000);
        CLog.e(Contants.TAG, this.mConfigure, "Actiontype " + SecurityKeyDC.getActionKey(this.mConfigure, dataCollectionType) + "return null");
        return tryTimes < 2;
    }

    public boolean setCipherMode(int mode) throws SecurityKeyException {
        CLog.i(Contants.TAG, this.mConfigure, "switch mode of cipher to " + mode);
        this.mConfigure.setCipherMode(mode);
        if (mode == 1) {
            this.mConfigure.setRealCipherMode(2);
        } else {
            this.mConfigure.setRealCipherMode(mode);
        }
        return init();
    }

    private boolean setInterCipherMode(int mode) {
        CLog.i(Contants.TAG, this.mConfigure, "internal switch mode of cipher to " + mode);
        if (this.mConfigure.getCipherMode() != 1) {
            CLog.e(Contants.TAG, this.mConfigure, "Current mode is not auto");
            return false;
        }
        this.mConfigure.setRealCipherMode(mode);
        try {
            return init();
        } catch (SecurityKeyException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getCurCipherMode() {
        try {
            if (this.mConfigure.getRealCipherMode() == 2 && !isKeyReady(1) && !isKeyReady(2) && !isKeyReady(4)) {
                setInterCipherMode(3);
            }
        } catch (SecurityKeyException e) {
            e.printStackTrace();
            CLog.e(Contants.TAG, this.mConfigure, "isKeyReady Fail");
            setInterCipherMode(3);
        }
        return this.mConfigure.getRealCipherMode();
    }

    public int getKeyVersion(int keyType) {
        try {
            if (this.mConfigure.getRealCipherMode() == 2 && !isKeyReady(keyType)) {
                setInterCipherMode(3);
            }
        } catch (SecurityKeyException e) {
            e.printStackTrace();
            CLog.e(Contants.TAG, this.mConfigure, "isKeyReady Fail");
            setInterCipherMode(3);
        }
        return this.mConfigure.getKeyVersion(keyType);
    }

    public boolean isFatalErrorOfTee(int errorCode) {
        if (this.mConfigure.getRealCipherMode() != 2) {
            return false;
        }
        return errorCode < 0 || isNetworkUnstable(errorCode) || errorCode == 8 || errorCode == 10;
    }

    private boolean syncDeviceInfo() throws SecurityKeyException {
        VivoSecurityKeyResult result;
        String tempId;
        CLog.e(Contants.TAG, this.mConfigure, "sync device information");
        int tryTimes = 0;
        do {
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyGetDeviceInfo(this.mConfigure.getRealCipherMode());
            if (this.mConfigure.getCipherMode() == 1 && result != null && isFatalErrorOfTee(result.resultCode)) {
                this.mConfigure.setRealCipherMode(3);
            }
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_DEVICE_INIT, tryTimes, result));
        if (result == null) {
            CLog.e(Contants.TAG, this.mConfigure, "Get device information return null");
            throw new SecurityKeyException(Contants.ERROR_DEVICE_INIT_FAIL, 1000);
        }
        if (result.resultCode != 0) {
            CLog.e(Contants.TAG, this.mConfigure, "Get device information error: " + result.resultCode);
            throw new SecurityKeyException(Contants.ERROR_DEVICE_INIT_FAIL, result.resultCode);
        }
        if (result.uniqueId.equals(Contants.NO_UNIQUEID)) {
            this.mConfigure.setRealCipherMode(3);
        } else {
            this.mConfigure.setRealCipherMode(2);
        }
        this.mConfigure.setUniqueId(result.uniqueId);
        if (result.uniqueId.equals(Contants.NO_UNIQUEID) && (tempId = this.mConfigure.getSecKeyProxy().vivoKeystoreGetUniqueID()) != null && !TextUtils.isEmpty(tempId)) {
            this.mConfigure.setUniqueId(tempId);
        }
        this.mConfigure.setKeyVersion(result.keyVersion);
        this.mConfigure.setAppSignHash(Base64Utils.encode(result.publicKeyHash));
        if (this.mConfigure.getRealCipherMode() == 2) {
            this.mConfigure.setToken(this.mConfigure.getPackageName());
        } else {
            this.mConfigure.setToken(Contants.SO_ENCRYPT_PRE_PACKAGE + this.mConfigure.getPackageName());
        }
        return true;
    }

    public String getUniqueId() {
        if (!this.mDevInitSuc) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            return "Unknown";
        }
        return this.mConfigure.getUniqueId();
    }

    public boolean updateKey() throws SecurityKeyException {
        CLog.d(Contants.TAG, this.mConfigure, "Update all key");
        boolean result = updateKey(7);
        return result;
    }

    private byte[] getSecurityKeysFromServer(int keyType) throws ExecutionException, InterruptedException, TimeoutException, SecurityKeyException {
        SecurityServerHandler handler = new SecurityServerHandler(this.mConfigure, keyType);
        FutureTask<SecurityServerResult> task = new FutureTask<>(handler);
        new Thread(task).start();
        try {
            SecurityServerResult serverResult = task.get(Contants.UPDATE_KEY_EXPIRE_TIME, TimeUnit.MILLISECONDS);
            if (serverResult == null) {
                CLog.e(Contants.TAG, this.mConfigure, "update key network return null");
                throw new SecurityKeyException("update key fail", 1000);
            }
            if (!serverResult.getResult()) {
                if (serverResult.getException() != null) {
                    CLog.e(Contants.TAG, this.mConfigure, "update key network occur exception");
                    throw serverResult.getException();
                }
                CLog.e(Contants.TAG, this.mConfigure, "update key network occur unkown error");
                throw new SecurityKeyException("update key fail", 1000);
            }
            if (serverResult.getData() != null) {
                byte[] keyData = serverResult.getData();
                return keyData;
            }
            CLog.e(Contants.TAG, this.mConfigure, "update key network keys is null");
            throw new SecurityKeyException("update key fail", 1000);
        } catch (TimeoutException e) {
            CLog.e(Contants.TAG, this.mConfigure, "update key network timeout:" + e.getMessage());
            e.printStackTrace();
            throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_TIMEOUT, SecurityKeyException.SK_ERROR_KEY_UPDATE_SERVER_TIMEOUT);
        } catch (Exception e2) {
            CLog.e(Contants.TAG, this.mConfigure, "update key network error:" + e2.getMessage());
            e2.printStackTrace();
            throw new SecurityKeyException("update key fail", 1000);
        }
    }

    private boolean isNetworkUnstable(int errorCode) {
        if (errorCode == 162 || errorCode == 157 || errorCode == 161 || errorCode == 163 || errorCode == 156 || errorCode == 166 || errorCode == 167 || errorCode == 164 || errorCode == 168 || errorCode == 169 || errorCode == 170 || errorCode == 171 || errorCode == 172 || errorCode == 165) {
            return true;
        }
        return false;
    }

    public synchronized boolean updateKey(int keyType) throws SecurityKeyException {
        VivoSecurityKeyResult keyResult;
        CLog.i(Contants.TAG, this.mConfigure, "Update key " + keyType);
        int i = 0;
        if (!SecurityServerHandler.isChina()) {
            CLog.e(Contants.TAG, this.mConfigure, "Not Allowed to Update key by Framework");
            return false;
        }
        if (this.mConfigure.getRealCipherMode() != 2) {
            CLog.e(Contants.TAG, this.mConfigure, "Update key fail: device is not supported tee");
            return false;
        }
        long startTime = System.currentTimeMillis();
        byte[] keyData = null;
        int tryTimes = 0;
        while (true) {
            int tryTimes2 = tryTimes + 1;
            try {
                try {
                    keyData = getSecurityKeysFromServer(keyType);
                    SecurityKeyDC.cD(this.mConfigure, tryTimes2, SecurityKeyDC.ACTIONTYPE_KEY_UPDATE, i);
                    break;
                } catch (Exception e) {
                    SecurityKeyDC.cD(this.mConfigure, tryTimes2, SecurityKeyDC.ACTIONTYPE_KEY_UPDATE, 1000);
                    CLog.e(Contants.TAG, this.mConfigure, "update key network occur exception:" + e.getMessage());
                    e.printStackTrace();
                    throw new SecurityKeyException("update key fail", SecurityKeyException.SK_ERROR_KEY_UPDATE_TASK_EXP);
                }
            } catch (SecurityKeyException e2) {
                SecurityKeyDC.cD(this.mConfigure, tryTimes2, SecurityKeyDC.ACTIONTYPE_KEY_UPDATE, e2.getErrorCode(), e2.getMessage());
                CLog.e(Contants.TAG, this.mConfigure, "update key network occur exception:" + e2.getErrorCode());
                if (!isNetworkUnstable(e2.getErrorCode()) || tryTimes2 == 2) {
                    break;
                }
                if (tryTimes2 > 2) {
                    break;
                }
                tryTimes = tryTimes2;
                i = 0;
                if (isNetworkUnstable(e2.getErrorCode())) {
                    this.mConfigure.setUpdateKeyFailCause(1);
                }
                throw e2;
            }
        }
        CLog.i(Contants.TAG, this.mConfigure, "Get key from server consume time: " + (System.currentTimeMillis() - startTime));
        if (keyData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "update key network keyData is null");
            throw new SecurityKeyException("update key fail", SecurityKeyException.SK_ERROR_KEY_UPDATE_TASK_NO_DATA_EXP);
        }
        int tryTimes3 = 0;
        long startTime2 = System.currentTimeMillis();
        do {
            keyResult = this.mConfigure.getSecKeyProxy().vivoSecurityKeyUpdate(2, keyType, keyData);
            tryTimes3++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_KEY_UPDATE, tryTimes3, keyResult));
        if (keyResult != null) {
            if (keyResult.resultCode == 0) {
                syncDeviceInfo();
                CLog.i(Contants.TAG, this.mConfigure, "Save Key consume time: " + (System.currentTimeMillis() - startTime2));
                return true;
            }
            CLog.e(Contants.TAG, this.mConfigure, "updateKey error: " + keyResult.resultCode);
            this.mConfigure.setUpdateKeyFailCause(2);
            throw new SecurityKeyException("update key fail", keyResult.resultCode);
        }
        CLog.e(Contants.TAG, this.mConfigure, "updateKey return null");
        throw new SecurityKeyException("update key fail", 1000);
    }

    public byte[] aesEncrypt(byte[] inputData) throws SecurityKeyException {
        try {
            return aesEncryptImpl(inputData);
        } catch (SecurityKeyException e) {
            if (isFatalErrorOfTee(e.getErrorCode()) && setInterCipherMode(3)) {
                CLog.w(Contants.TAG, this.mConfigure, "Aes Encrypt Auto Switch to Soft Mode");
                return aesEncryptImpl(inputData);
            }
            throw e;
        }
    }

    public byte[] aesEncryptImpl(byte[] inputData) throws InterruptedException, SecurityKeyException {
        int cipherMode;
        VivoSecurityKeyResult result;
        CLog.d(Contants.TAG, this.mConfigure, "start aesEncrypt");
        long startTime = System.currentTimeMillis();
        if (!isKeyReady(1)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        if (startTime > this.mConfigure.getLastExecTime() && startTime - this.mConfigure.getLastExecTime() < SK_CIPHER_EXEC_INTERVAL) {
            try {
                Thread.sleep(SK_CIPHER_EXEC_INTERVAL - (startTime - this.mConfigure.getLastExecTime()));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if (inputData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "aesEncrypt input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (inputData.length > 204800) {
            CLog.e(Contants.TAG, this.mConfigure, "aesEncrypt input data length " + inputData.length + " max length:204800");
            throw new SecurityKeyException("input length > 200k", 120);
        }
        int tryTimes = 0;
        do {
            cipherMode = this.mConfigure.getRealCipherMode();
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyEKEncrypt(cipherMode, inputData);
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_AES_ENCRYPT, tryTimes, result));
        if (result != null) {
            if (result.resultCode == 0) {
                if (result.operateData != null) {
                    ProtocolPackage pkg = new ProtocolPackage(getTokenByCipherMode(cipherMode), result.keyVersion, 5, result.operateData);
                    byte[] encryptData = pkg.getbytes();
                    CLog.i(Contants.TAG, this.mConfigure, "aesEncrypt consume time: " + (System.currentTimeMillis() - startTime));
                    this.mConfigure.setLastExecTime(System.currentTimeMillis());
                    return encryptData;
                }
                CLog.e(Contants.TAG, this.mConfigure, "aesEncrypt operateData is null ");
                throw new SecurityKeyException(Contants.ERROR_EK_ENCRYPT, 1000);
            }
            CLog.e(Contants.TAG, this.mConfigure, "aesEncrypt error: " + result.resultCode);
            throw new SecurityKeyException(Contants.ERROR_EK_ENCRYPT, result.resultCode);
        }
        CLog.e(Contants.TAG, this.mConfigure, "aesEncrypt result is null");
        throw new SecurityKeyException(Contants.ERROR_EK_ENCRYPT, 1000);
    }

    public byte[] aesDecrypt(byte[] inputData) throws InterruptedException, SecurityKeyException {
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start aesDecrypt");
        long startTime = System.currentTimeMillis();
        if (inputData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (!isKeyReady(1)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        if (startTime > this.mConfigure.getLastExecTime() && startTime - this.mConfigure.getLastExecTime() < SK_CIPHER_EXEC_INTERVAL) {
            try {
                Thread.sleep(SK_CIPHER_EXEC_INTERVAL - (startTime - this.mConfigure.getLastExecTime()));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        ProtocolPackage pkg = ProtocolPackage.buildProtocolPackage(this.mConfigure, inputData);
        if (pkg.getData().length > 204816) {
            CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt input data length " + pkg.getData().length + " max length:" + AES_DECRYPT_DATA_SIZE_MAX);
            throw new SecurityKeyException(Contants.ERROR_EK_DECRYPT_INPUT_LEN, 121);
        }
        if (this.mConfigure.getRealCipherMode() != 2 && pkg.getCipherMode() == 2) {
            CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt mode is not match , need TEE but current is " + this.mConfigure.getRealCipherMode());
            throw new SecurityKeyException(Contants.ERROR_MODE_NOT_MATCH, 152);
        }
        if (pkg.getCipherMode() == 2 && pkg.getKeyVersion() != this.mConfigure.getKeyVersion(1)) {
            CLog.w(Contants.TAG, this.mConfigure, "aesDecrypt key version is not match current:" + this.mConfigure.getKeyVersion(1) + " target:" + pkg.getKeyVersion());
            if (updateKey(1)) {
                if (pkg.getKeyVersion() != this.mConfigure.getKeyVersion(1)) {
                    CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt key version still not match after sync with server");
                    throw new SecurityKeyException(Contants.ERROR_KEY_NOT_MATCH, 153);
                }
            } else {
                CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt update key fail");
                throw new SecurityKeyException("update key fail", 155);
            }
        }
        int tryTimes = 0;
        if (5 != pkg.getType()) {
            CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt decrypt type " + pkg.getType() + " is not supported");
            throw new SecurityKeyException(Contants.ERROR_TYPE_NOT_SUPPORTED, 154);
        }
        do {
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyEKDecrypt(pkg.getCipherMode(), pkg.getKeyVersion(), pkg.getData());
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_AES_DECRYPT, tryTimes, result));
        if (result != null) {
            if (result.resultCode == 0) {
                if (result.operateData != null) {
                    byte[] decryptData = result.operateData;
                    CLog.i(Contants.TAG, this.mConfigure, "aesDecrypt consume time: " + (System.currentTimeMillis() - startTime));
                    this.mConfigure.setLastExecTime(System.currentTimeMillis());
                    return decryptData;
                }
                CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt operateData is null");
                throw new SecurityKeyException(Contants.ERROR_EK_DECRYPT, 1000);
            }
            CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt error: " + result.resultCode);
            throw new SecurityKeyException(Contants.ERROR_EK_DECRYPT, result.resultCode);
        }
        CLog.e(Contants.TAG, this.mConfigure, "aesDecrypt result is null");
        throw new SecurityKeyException(Contants.ERROR_EK_DECRYPT, 1000);
    }

    public byte[] rsaEncrypt(byte[] inputData) throws SecurityKeyException {
        try {
            return rsaEncryptImpl(inputData);
        } catch (SecurityKeyException e) {
            if (isFatalErrorOfTee(e.getErrorCode()) && setInterCipherMode(3)) {
                CLog.w(Contants.TAG, this.mConfigure, "rsa Encrypt Auto Switch to Soft Mode");
                return rsaEncryptImpl(inputData);
            }
            throw e;
        }
    }

    public byte[] rsaEncryptImpl(byte[] inputData) throws SecurityKeyException {
        int cipherMode;
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start rsaEncrypt");
        long startTime = System.currentTimeMillis();
        if (inputData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "rsaEncrypt input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (inputData.length > 245) {
            CLog.e(Contants.TAG, this.mConfigure, "rsaEncrypt input data length:" + inputData.length + "max length:" + RSA_ENCRYPT_DATA_SIZE_MAX);
            throw new SecurityKeyException(Contants.ERROR_VK_ENCRYPT_INPUT_LEN, 130);
        }
        if (!isKeyReady(4)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        int tryTimes = 0;
        do {
            cipherMode = this.mConfigure.getRealCipherMode();
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyVKEncrypt(cipherMode, inputData);
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_RSA_ENCRYPT, tryTimes, result));
        if (result != null) {
            if (result.resultCode == 0) {
                if (result.operateData != null) {
                    ProtocolPackage pkg = new ProtocolPackage(getTokenByCipherMode(cipherMode), result.keyVersion, 7, result.operateData);
                    byte[] encryptData = pkg.getbytes();
                    CLog.i(Contants.TAG, this.mConfigure, "rsaEncrypt consume time: " + (System.currentTimeMillis() - startTime));
                    return encryptData;
                }
                CLog.e(Contants.TAG, this.mConfigure, "rsaEncrypt operateData is null");
                throw new SecurityKeyException(Contants.ERROR_VK_ENCRYPT, 1000);
            }
            CLog.e(Contants.TAG, this.mConfigure, "rsaEncrypt error:" + result.resultCode);
            throw new SecurityKeyException(Contants.ERROR_VK_ENCRYPT, result.resultCode);
        }
        CLog.e(Contants.TAG, this.mConfigure, "rsaEncrypt result is null");
        throw new SecurityKeyException(Contants.ERROR_VK_ENCRYPT, 1000);
    }

    public byte[] rsaDecrypt(byte[] inputData) throws SecurityKeyException {
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start rsaDecrypt");
        long startTime = System.currentTimeMillis();
        if (inputData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "rsaEncrypt input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (!isKeyReady(2)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        ProtocolPackage pkg = ProtocolPackage.buildProtocolPackage(this.mConfigure, inputData);
        if (pkg.getData().length <= 256) {
            if (this.mConfigure.getRealCipherMode() == 2 || pkg.getCipherMode() != 2) {
                if (pkg.getCipherMode() == 2 && pkg.getKeyVersion() != this.mConfigure.getKeyVersion(2)) {
                    CLog.w(Contants.TAG, this.mConfigure, "rsaDecrypt key version is not match current:" + this.mConfigure.getKeyVersion(2) + " target:" + pkg.getKeyVersion());
                    if (updateKey(2)) {
                        if (pkg.getKeyVersion() != this.mConfigure.getKeyVersion(2)) {
                            CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt key version still not match after sync key with server");
                            throw new SecurityKeyException(Contants.ERROR_KEY_NOT_MATCH, 153);
                        }
                    } else {
                        CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt update key fail");
                        throw new SecurityKeyException("update key fail", 155);
                    }
                }
                if (6 == pkg.getType() || 7 == pkg.getType()) {
                    int tryTimes = 0;
                    do {
                        result = this.mConfigure.getSecKeyProxy().vivoSecurityKeySKDecrypt(pkg.getCipherMode(), pkg.getKeyVersion(), pkg.getData());
                        tryTimes++;
                    } while (needToRetry(SecurityKeyDC.ACTIONTYPE_RSA_DECRYPT, tryTimes, result));
                    if (result != null) {
                        if (result.resultCode == 0) {
                            if (result.operateData != null) {
                                byte[] decryptData = result.operateData;
                                CLog.i(Contants.TAG, this.mConfigure, "rsaDecrypt consume time: " + (System.currentTimeMillis() - startTime));
                                return decryptData;
                            }
                            CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt operateData is null");
                            throw new SecurityKeyException(Contants.ERROR_SK_DECRYPT, 1000);
                        }
                        CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt error: " + result.resultCode);
                        throw new SecurityKeyException(Contants.ERROR_SK_DECRYPT, result.resultCode);
                    }
                    CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt result is null");
                    throw new SecurityKeyException(Contants.ERROR_SK_DECRYPT, 1000);
                }
                CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt decrypt type " + pkg.getType() + " is not supported");
                throw new SecurityKeyException(Contants.ERROR_TYPE_NOT_SUPPORTED, 154);
            }
            CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt mode is not match, need TEE but current is " + this.mConfigure.getRealCipherMode());
            throw new SecurityKeyException(Contants.ERROR_MODE_NOT_MATCH, 152);
        }
        CLog.e(Contants.TAG, this.mConfigure, "rsaDecrypt input data length:" + pkg.getData().length + " max length:256");
        throw new SecurityKeyException(Contants.ERROR_SK_DECRYPT_INPUT_LEN, 131);
    }

    public byte[] sign(byte[] inputData) throws SecurityKeyException {
        try {
            return signImpl(inputData);
        } catch (SecurityKeyException e) {
            if (isFatalErrorOfTee(e.getErrorCode()) && setInterCipherMode(3)) {
                CLog.w(Contants.TAG, this.mConfigure, "Sign Auto Switch to Soft Mode");
                return signImpl(inputData);
            }
            throw e;
        }
    }

    public byte[] signImpl(byte[] inputData) throws SecurityKeyException {
        int cipherMode;
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start sign");
        long startTime = System.currentTimeMillis();
        if (inputData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "sign input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (inputData.length > 204800) {
            CLog.e(Contants.TAG, this.mConfigure, "sign input data length " + inputData.length + " max length:204800");
            throw new SecurityKeyException("input length > 200k", SecurityKeyException.SK_ERROR_SIGN_SIGNED_INPUT_LEN);
        }
        if (!isKeyReady(2)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        int tryTimes = 0;
        do {
            cipherMode = this.mConfigure.getRealCipherMode();
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeySKSign(cipherMode, inputData);
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_SIGN_SIGNED, tryTimes, result));
        if (result != null) {
            if (result.resultCode == 0) {
                if (result.operateData != null) {
                    ProtocolPackage pkg = new ProtocolPackage(getTokenByCipherMode(cipherMode), result.keyVersion, 9, result.operateData);
                    byte[] signature = pkg.getbytes();
                    CLog.i(Contants.TAG, this.mConfigure, "sign consume time: " + (System.currentTimeMillis() - startTime));
                    return signature;
                }
                CLog.e(Contants.TAG, this.mConfigure, "sign operateData is null");
                throw new SecurityKeyException(Contants.ERROR_SIGN, 1000);
            }
            CLog.e(Contants.TAG, this.mConfigure, "sign error: " + result.resultCode);
            throw new SecurityKeyException(Contants.ERROR_SIGN, result.resultCode);
        }
        CLog.e(Contants.TAG, this.mConfigure, "sign result is null");
        throw new SecurityKeyException(Contants.ERROR_SIGN, 1000);
    }

    public boolean signatureVerify(byte[] inputData, byte[] signData) throws SecurityKeyException {
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start signatureVerify");
        long startTime = System.currentTimeMillis();
        if (inputData == null || signData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "signatureVerify input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (inputData.length > 204800) {
            CLog.e(Contants.TAG, this.mConfigure, "signatureVerify input data length " + inputData.length + " max length:204800");
            throw new SecurityKeyException("input length > 200k", SecurityKeyException.SK_ERROR_SIGN_VERIFY_INPUT_LEN);
        }
        if (!isKeyReady(4)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        ProtocolPackage pkg = ProtocolPackage.buildProtocolPackage(this.mConfigure, signData);
        if (pkg.getData().length != 256) {
            CLog.e(Contants.TAG, this.mConfigure, "signatureVerify length: " + pkg.getData().length + " must equals 256");
            throw new SecurityKeyException(Contants.ERROR_SIGN_INPUT_LEN, 142);
        }
        if (this.mConfigure.getRealCipherMode() != 2 && pkg.getCipherMode() == 2) {
            CLog.e(Contants.TAG, this.mConfigure, "signatureVerify mode is not match, need TEE but current is " + this.mConfigure.getRealCipherMode());
            throw new SecurityKeyException(Contants.ERROR_MODE_NOT_MATCH, 152);
        }
        if (pkg.getCipherMode() == 2 && pkg.getKeyVersion() != this.mConfigure.getKeyVersion(4)) {
            CLog.w(Contants.TAG, this.mConfigure, "signatureVerify key version is not match current:" + this.mConfigure.getKeyVersion(4) + " target:" + pkg.getKeyVersion());
            if (updateKey(4)) {
                if (pkg.getKeyVersion() != this.mConfigure.getKeyVersion(4)) {
                    CLog.e(Contants.TAG, this.mConfigure, "signatureVerify key version still not match after sync key with server");
                    throw new SecurityKeyException(Contants.ERROR_KEY_NOT_MATCH, 153);
                }
            } else {
                CLog.e(Contants.TAG, this.mConfigure, "signatureVerify update key fail");
                throw new SecurityKeyException("update key fail", 155);
            }
        }
        if (10 == pkg.getType() || 9 == pkg.getType()) {
            byte[] verifyData = new byte[inputData.length + pkg.getData().length];
            System.arraycopy(inputData, 0, verifyData, 0, inputData.length);
            System.arraycopy(pkg.getData(), 0, verifyData, inputData.length, pkg.getData().length);
            int tryTimes = 0;
            do {
                result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyVKVerify(pkg.getCipherMode(), pkg.getKeyVersion(), verifyData);
                tryTimes++;
            } while (needToRetry(SecurityKeyDC.ACTIONTYPE_SIGN_VERIFY, tryTimes, result));
            if (result != null) {
                if (result.resultCode != 0) {
                    CLog.e(Contants.TAG, this.mConfigure, "signatureVerify error: " + result.resultCode);
                    throw new SecurityKeyException(Contants.ERROR_SIGN_VERIFY, result.resultCode);
                }
                CLog.i(Contants.TAG, this.mConfigure, "signatureVerify consume time: " + (System.currentTimeMillis() - startTime));
                return true;
            }
            CLog.e(Contants.TAG, this.mConfigure, "signatureVerify result is null");
            throw new SecurityKeyException(Contants.ERROR_UNKNOWN, 1000);
        }
        CLog.e(Contants.TAG, this.mConfigure, "signatureVerify decrypt type " + pkg.getType() + "is not supported");
        throw new SecurityKeyException(Contants.ERROR_TYPE_NOT_SUPPORTED, 154);
    }

    public boolean saveData(byte[] inputData) throws SecurityKeyException {
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start saveData");
        long startTime = System.currentTimeMillis();
        if (inputData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "saveData input data is null");
            throw new SecurityKeyException(Contants.ERROR_INVALID_PARAMS, 102);
        }
        if (inputData.length > 2048) {
            CLog.e(Contants.TAG, this.mConfigure, "saveData input data length " + inputData.length + " max length:2048");
            throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_INPUT_LEN, 110);
        }
        if (!isKeyReady(1)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        int tryTimes = 0;
        do {
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyWriteData(this.mConfigure.getRealCipherMode(), inputData);
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_DATA_SAVE, tryTimes, result));
        if (result != null) {
            if (result.resultCode != 0) {
                CLog.e(Contants.TAG, this.mConfigure, "saveData error: " + result.resultCode);
                throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_SAVE, result.resultCode);
            }
            CLog.d(Contants.TAG, this.mConfigure, "saveData consume time: " + (System.currentTimeMillis() - startTime));
            return true;
        }
        CLog.e(Contants.TAG, this.mConfigure, "saveData result is null");
        throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_SAVE, 1000);
    }

    public byte[] readData() throws SecurityKeyException {
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "start readData");
        long startTime = System.currentTimeMillis();
        if (!isKeyReady(1)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        byte[] readData = null;
        int tryTimes = 0;
        do {
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyReadData(this.mConfigure.getRealCipherMode());
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_DATA_READ, tryTimes, result));
        if (result != null) {
            if (result.resultCode == 0) {
                if (result.operateData != null) {
                    readData = result.operateData;
                } else {
                    CLog.e(Contants.TAG, this.mConfigure, "readData operateData is null");
                    throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_READ, 1000);
                }
            } else {
                CLog.e(Contants.TAG, this.mConfigure, "readData error: " + result.resultCode);
                if (result.resultCode == -16 || result.resultCode == -26) {
                    throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_READ, result.resultCode);
                }
            }
            CLog.d(Contants.TAG, this.mConfigure, "readData consume time: " + (System.currentTimeMillis() - startTime));
            return readData;
        }
        CLog.e(Contants.TAG, this.mConfigure, "readData result is null");
        throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_READ, 1000);
    }

    public byte[] exportKey(int keyType) throws SecurityKeyException {
        VivoSecurityKeyResult result;
        CLog.i(Contants.TAG, this.mConfigure, "export aes key");
        long startTime = System.currentTimeMillis();
        if (!isKeyReady(1)) {
            CLog.e(Contants.TAG, this.mConfigure, "security key cipher is not available");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        if (this.mConfigure.getRealCipherMode() != 2) {
            CLog.e(Contants.TAG, this.mConfigure, "Not support key exported");
            throw new SecurityKeyException(Contants.ERROR_NOT_AVAILABLE, 101);
        }
        int tryTimes = 0;
        do {
            result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyExportKey(this.mConfigure.getRealCipherMode(), keyType);
            tryTimes++;
        } while (needToRetry(SecurityKeyDC.ACTIONTYPE_DATA_READ, tryTimes, result));
        byte[] keyData = null;
        if (result != null) {
            if (result.resultCode == 0) {
                if (result.operateData != null) {
                    keyData = result.operateData;
                } else {
                    CLog.e(Contants.TAG, this.mConfigure, "exportKey operateData is null");
                    throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_READ, 1000);
                }
            } else {
                CLog.e(Contants.TAG, this.mConfigure, "exportKey error: " + result.resultCode);
                if (result.resultCode != -16 && result.resultCode != -26) {
                    throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_READ, result.resultCode);
                }
            }
            CLog.d(Contants.TAG, this.mConfigure, "exportKey consume time: " + (System.currentTimeMillis() - startTime));
            return keyData;
        }
        CLog.e(Contants.TAG, this.mConfigure, "exportKey result is null");
        throw new SecurityKeyException(Contants.ERROR_SECURITY_STORAGE_READ, 1000);
    }

    public byte[] getProtocolHeader(int packageType) throws SecurityKeyException {
        int keyType = 0;
        switch (packageType) {
            case 5:
                keyType = 1;
                break;
            case 6:
                keyType = 2;
                break;
            case 10:
                keyType = 2;
                break;
        }
        int keyVersion = getKeyVersion(keyType);
        ProtocolPackage pkg = new ProtocolPackage(this.mConfigure.getToken(), keyVersion, packageType, null);
        return pkg.getHeaderbytes();
    }

    public String vivoBase64Encode(byte[] data) {
        return Base64Utils.encode(data);
    }

    public byte[] vivoBase64Decode(String data) {
        return Base64Utils.decode(data);
    }

    private String getTokenByCipherMode(int realCipherMode) {
        if (realCipherMode == 2) {
            String token = this.mConfigure.getPackageName();
            return token;
        }
        String token2 = Contants.SO_ENCRYPT_PRE_PACKAGE + this.mConfigure.getPackageName();
        return token2;
    }

    private Boolean hasRootKeyInternal() {
        VivoSecurityKeyResult result = this.mConfigure.getSecKeyProxy().vivoSecurityKeyGetDeviceInfo(2);
        return Boolean.valueOf(result != null && result.resultCode == 0);
    }

    public static Boolean hasRootKey(Context context) {
        boolean result = false;
        try {
            SecurityKeyCipher cipher = getInstance(context, "rootK");
            result = cipher.hasRootKeyInternal().booleanValue();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Boolean.valueOf(result);
    }
}
