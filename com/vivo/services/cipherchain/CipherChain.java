package com.vivo.services.cipherchain;

import android.content.Context;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.text.TextUtils;
import com.vivo.common.utils.VLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import vendor.vivo.hardware.sectee.IExportEcdhPubValueCB;
import vendor.vivo.hardware.sectee.IPasswordSafeSecurityCB;
import vendor.vivo.hardware.sectee.ISecTee;
import vendor.vivo.hardware.sectee.V1_0.IExportEcdhPubValueCB;
import vendor.vivo.hardware.sectee.V1_0.IPasswordSafeSecurityCB;

/* loaded from: classes.dex */
public class CipherChain {
    private static final int AIDL_VERSION_START = 14;
    private static final int DECRYPT = 2;
    private static final int ENCRYPT = 1;
    private static final int ERROR_CODE_SUCCESS = 0;
    private static final String ISECTEE_DESCRIPTOR = "vendor.vivo.hardware.sectee.ISecTee/default";
    private static final int SHARE_DECRYPT = 4;
    private static final int SHARE_ENCRYPT = 3;
    private static final String TAG = "CipherChain";
    private static final int VIVO_CIPHER_ERROR_BINDER_ERROR = -202;
    private static final int VIVO_CIPHER_ERROR_GET_SERVICE_FAILED = -888;
    private static final int VIVO_CIPHER_ERROR_INPUT_NULL = -1;
    private static final int VIVO_CIPHER_ERROR_UNKNOWN_ERROR = -1000;
    private static final int VIVO_CIPHER_ERROR_UNKNOWN_OPERATE_TYPE = -22;
    private static volatile Map<String, CipherChain> ciphers = new HashMap();

    private CipherChain(Context context) {
    }

    public static synchronized CipherChain getInstance(Context context) {
        if (context == null) {
            VLog.e(TAG, "getInstance context inputed is null");
            return null;
        }
        String packageName = context.getPackageName();
        if (packageName != null && !TextUtils.isEmpty(packageName)) {
            VLog.d(TAG, "CipherChain getInstance, packageName = " + packageName);
            if (!packageName.equals("com.vivo.cipherchain") && !packageName.equals("com.vivo.browser") && !packageName.equals("com.vivo.minibrowser") && !packageName.equals("com.android.browser")) {
                VLog.e(TAG, "package do not have permission");
                return null;
            }
            if (ciphers.containsKey(packageName)) {
                return ciphers.get(packageName);
            }
            CipherChain cipher = new CipherChain(context);
            ciphers.put(packageName, cipher);
            return cipher;
        }
        VLog.e(TAG, "getInstance package name is null or empty");
        return null;
    }

    public byte[] aesCipher(int type, byte[] inputData) throws CipherChainException {
        if (type != 1 && type != 2 && type != 3 && type != 4) {
            throw new CipherChainException("aesCipher unknow type", -22);
        }
        PasswordSafeResult result = passwordSafeCrypto(type, inputData);
        if (result == null) {
            VLog.e(TAG, "aesCipher result is null");
            throw new CipherChainException("aesCipher result is null", result.resultCode);
        }
        if (result.resultCode != 0) {
            VLog.e(TAG, "aesCipher error: " + result.resultCode);
            throw new CipherChainException("aesCipher error", result.resultCode);
        }
        if (result.outData == null) {
            VLog.e(TAG, "aesCipher outData is null ");
            throw new CipherChainException("aesCipher outData is null", result.resultCode);
        }
        byte[] outData = result.getOutData();
        return outData;
    }

    public byte[] exportPub() throws CipherChainException {
        PasswordSafeResult result = exportEcdhPubValue();
        if (result == null) {
            VLog.e(TAG, "exportPub result is null");
            throw new CipherChainException("exportPub result is null", result.resultCode);
        }
        if (result.resultCode != 0) {
            VLog.e(TAG, "exportPub error: " + result.resultCode);
            throw new CipherChainException("exportPub error", result.resultCode);
        }
        if (result.outData == null) {
            VLog.e(TAG, "exportPub outData is null ");
            throw new CipherChainException("exportPub outData is null", result.resultCode);
        }
        byte[] outData = result.getOutData();
        return outData;
    }

    public int importEcdhPubValue(byte[] inputData) throws CipherChainException {
        int resultCode = -1000;
        if (inputData == null || inputData.length == 0) {
            VLog.e(TAG, "importEcdhPubValue, inputData error");
            throw new CipherChainException("importEcdhPubValue inputData is null", -1);
        }
        try {
            int vendorVer = getVendorVersion();
            if (vendorVer >= 14) {
                ISecTee secService = ISecTee.Stub.asInterface(ServiceManager.waitForDeclaredService("vendor.vivo.hardware.sectee.ISecTee/default"));
                if (secService != null) {
                    VLog.d(TAG, "CipherChain importEcdhPubValue");
                    resultCode = secService.importEcdhPubValue(inputData, inputData.length);
                    if (resultCode != 0) {
                        throw new CipherChainException("importPub  error", resultCode);
                    }
                }
            } else {
                vendor.vivo.hardware.sectee.V1_0.ISecTee secService2 = vendor.vivo.hardware.sectee.V1_0.ISecTee.getService();
                if (secService2 != null) {
                    VLog.d(TAG, "CipherChain importEcdhPubValue");
                    ArrayList<Byte> inputDataList = new ArrayList<>(inputData.length);
                    for (byte b : inputData) {
                        inputDataList.add(Byte.valueOf(b));
                    }
                    int i = inputData.length;
                    resultCode = secService2.importEcdhPubValue(inputDataList, i);
                    if (resultCode != 0) {
                        throw new CipherChainException("importPub  error", resultCode);
                    }
                }
            }
        } catch (RemoteException e) {
            VLog.e(TAG, "Cannot connect to ISecTee Service", e);
            throw new CipherChainException("Cannot connect to ISecTee Service", -202);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return resultCode;
    }

    public PasswordSafeResult passwordSafeCrypto(int type, byte[] inputData) {
        PasswordSafeResult result = null;
        int resultCode = -1000;
        if (inputData == null || inputData.length == 0) {
            VLog.e(TAG, "CipherChain passwordSafeCrypto inputData error");
            return new PasswordSafeResult(-1);
        }
        try {
            int vendorVer = getVendorVersion();
            if (vendorVer >= 14) {
                ISecTee secService = ISecTee.Stub.asInterface(ServiceManager.waitForDeclaredService("vendor.vivo.hardware.sectee.ISecTee/default"));
                if (secService != null) {
                    VLog.d(TAG, "CipherChain passwordSafeCrypto");
                    AidlPasswordSafeCB passwordSafeCB = new AidlPasswordSafeCB();
                    resultCode = secService.vivoPasswordSafeCrypto(type, inputData, inputData.length, passwordSafeCB);
                    result = passwordSafeCB.getResult();
                    VLog.d(TAG, "CipherChain passwordSafeCrypto return " + resultCode);
                }
            } else {
                vendor.vivo.hardware.sectee.V1_0.ISecTee secService2 = vendor.vivo.hardware.sectee.V1_0.ISecTee.getService();
                if (secService2 != null) {
                    VLog.d(TAG, "CipherChain passwordSafeCrypto");
                    ArrayList<Byte> inputDataList = new ArrayList<>(inputData.length);
                    for (byte b : inputData) {
                        inputDataList.add(Byte.valueOf(b));
                    }
                    HidlPasswordSafeCB passwordSafeCB2 = new HidlPasswordSafeCB();
                    resultCode = secService2.vivoPasswordSafeCrypto(type, inputDataList, inputData.length, passwordSafeCB2);
                    result = passwordSafeCB2.getResult();
                    VLog.d(TAG, "CipherChain passwordSafeCrypto return " + resultCode);
                }
            }
        } catch (RemoteException e) {
            VLog.e(TAG, "Cannot connect to ISecTee Service", e);
            result = new PasswordSafeResult(-202);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        if (result == null) {
            VLog.e(TAG, "ISecTee Service not call back.");
            return new PasswordSafeResult(resultCode);
        }
        return result;
    }

    public int clearCipher() {
        int result = -1000;
        try {
            int vendorVer = getVendorVersion();
            if (vendorVer < 14) {
                VLog.i(TAG, "CipherChain clear api not support!");
                return 0;
            }
            ISecTee secService = ISecTee.Stub.asInterface(ServiceManager.waitForDeclaredService("vendor.vivo.hardware.sectee.ISecTee/default"));
            if (secService != null) {
                VLog.d(TAG, "CipherChain passwordSafeCryptoClear");
                result = secService.vivoPasswordSafeCryptoClear();
                VLog.d(TAG, "CipherChain passwordSafeCryptoClear return " + result);
            }
            return result;
        } catch (RemoteException e) {
            VLog.e(TAG, "Cannot connect to ISecTee Service", e);
            return VIVO_CIPHER_ERROR_GET_SERVICE_FAILED;
        } catch (Exception e2) {
            e2.printStackTrace();
            return -1000;
        }
    }

    public PasswordSafeResult exportEcdhPubValue() {
        PasswordSafeResult result = null;
        int resultCode = -1000;
        try {
            int vendorVer = getVendorVersion();
            if (vendorVer >= 14) {
                ISecTee secService = ISecTee.Stub.asInterface(ServiceManager.waitForDeclaredService("vendor.vivo.hardware.sectee.ISecTee/default"));
                if (secService != null) {
                    VLog.d(TAG, "CipherChain exportEcdhPubValue");
                    AidlEcdhPubValueCB ecdhPubValueCB = new AidlEcdhPubValueCB();
                    resultCode = secService.exportEcdhPubValue(ecdhPubValueCB);
                    result = ecdhPubValueCB.getResult();
                    VLog.d(TAG, "CipherChain exportEcdhPubValue return " + resultCode);
                }
            } else {
                vendor.vivo.hardware.sectee.V1_0.ISecTee secService2 = vendor.vivo.hardware.sectee.V1_0.ISecTee.getService();
                if (secService2 != null) {
                    VLog.d(TAG, "CipherChain exportEcdhPubValue");
                    HidlEcdhPubValueCB ecdhPubValueCB2 = new HidlEcdhPubValueCB();
                    resultCode = secService2.exportEcdhPubValue(ecdhPubValueCB2);
                    result = ecdhPubValueCB2.getResult();
                    VLog.d(TAG, "CipherChain exportEcdhPubValue return " + resultCode);
                }
            }
        } catch (RemoteException e) {
            VLog.e(TAG, "Cannot connect to ISecTee Service", e);
            result = new PasswordSafeResult(-202);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        if (result == null) {
            VLog.e(TAG, "ISecTee Service not call back.");
            return new PasswordSafeResult(resultCode);
        }
        return result;
    }

    static class AidlPasswordSafeCB extends IPasswordSafeSecurityCB.Stub {
        private PasswordSafeResult result = null;

        AidlPasswordSafeCB() {
        }

        public void onValues(int resultCode, byte[] outData, int outDataLen) {
            VLog.d(CipherChain.TAG, "[onValues] resultCode= " + resultCode + ", outData.length= " + outData.length + ", outDataLen= " + outDataLen);
            this.result = new PasswordSafeResult(resultCode, outData);
        }

        public int getInterfaceVersion() {
            return 1;
        }

        public String getInterfaceHash() {
            return "e674d38d403535d18b22b9242d9afc8cc25b0a0b";
        }

        public PasswordSafeResult getResult() {
            return this.result;
        }
    }

    static class HidlPasswordSafeCB extends IPasswordSafeSecurityCB.Stub {
        private PasswordSafeResult result = null;

        HidlPasswordSafeCB() {
        }

        public void onValues(int resultCode, ArrayList<Byte> outData, int outDataLen) {
            VLog.d(CipherChain.TAG, "[onValues] resultCode= " + resultCode + ", outData.length= " + outData.size() + ", outDataLen= " + outDataLen);
            byte[] data = new byte[outDataLen];
            for (int i = 0; i < outDataLen; i++) {
                data[i] = outData.get(i).byteValue();
            }
            this.result = new PasswordSafeResult(resultCode, data);
        }

        public PasswordSafeResult getResult() {
            return this.result;
        }
    }

    static class AidlEcdhPubValueCB extends IExportEcdhPubValueCB.Stub {
        private PasswordSafeResult result = null;

        AidlEcdhPubValueCB() {
        }

        public void onValues(int resultCode, byte[] outData, int outDataLen) {
            VLog.d(CipherChain.TAG, "[onValues] resultCode= " + resultCode + ", outData.length= " + outData.length + ", outDataLen= " + outDataLen);
            this.result = new PasswordSafeResult(resultCode, outData);
        }

        public int getInterfaceVersion() {
            return 1;
        }

        public String getInterfaceHash() {
            return "e674d38d403535d18b22b9242d9afc8cc25b0a0b";
        }

        public PasswordSafeResult getResult() {
            return this.result;
        }
    }

    static class HidlEcdhPubValueCB extends IExportEcdhPubValueCB.Stub {
        private PasswordSafeResult result = null;

        HidlEcdhPubValueCB() {
        }

        public void onValues(int resultCode, ArrayList<Byte> outData, int outDataLen) {
            VLog.d(CipherChain.TAG, "[onValues] resultCode= " + resultCode + ", outData.length= " + outData.size() + ", outDataLen= " + outDataLen);
            byte[] data = new byte[outDataLen];
            for (int i = 0; i < outDataLen; i++) {
                data[i] = outData.get(i).byteValue();
            }
            this.result = new PasswordSafeResult(resultCode, data);
        }

        public PasswordSafeResult getResult() {
            return this.result;
        }
    }

    public static class PasswordSafeResult {
        public final byte[] outData;
        public final int resultCode;

        public PasswordSafeResult(int errorCode) {
            this.resultCode = errorCode;
            this.outData = null;
        }

        public PasswordSafeResult(int resultCode, byte[] outData) {
            this.resultCode = resultCode;
            this.outData = outData;
        }

        public byte[] getOutData() {
            return this.outData;
        }

        public int resultCode() {
            return this.resultCode;
        }
    }

    private int getVendorVersion() {
        try {
            String vendorVer = SystemProperties.get("ro.vendor.build.version.release");
            if (vendorVer == null) {
                return 0;
            }
            return Integer.parseInt(vendorVer);
        } catch (Exception e) {
            VLog.e(TAG, "Get vendor version error: " + e.getMessage());
            return 0;
        }
    }
}
