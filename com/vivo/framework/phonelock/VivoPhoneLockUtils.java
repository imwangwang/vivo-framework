package com.vivo.framework.phonelock;

import android.content.Context;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.util.Log;
import com.vivo.services.cipher.SecurityKeyCipher;
import java.util.ArrayList;
import org.json.JSONException;
import org.json.JSONObject;
import vendor.vivo.hardware.vcustom.ICustom;
import vendor.vivo.hardware.vcustom.ICustomCB;
import vendor.vivo.hardware.vcustom.V1_0.ICustomCB;
import vendor.vivo.hardware.vcustom.V2_0.ICustomCB;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class VivoPhoneLockUtils {
    private static final int CMD_AUTHORIZE = 2;
    private static final int CMD_CHECK = 0;
    private static final int CMD_END = 8;
    private static final int CMD_GET_FIELD_FROM_DATA = 7;
    private static final int CMD_GET_INFO = 6;
    private static final int CMD_GET_TOKEN = 1;
    private static final int CMD_READ = 5;
    private static final int CMD_SET = 3;
    private static final int CMD_SET_WITH_AUTH = 4;
    private static final int CMD_START = 0;
    public static final String FIELD_NAME_PL_PASSWD = "phoneLockPasswd";
    private static final String TAG = "VivoPhoneLockUtils";
    private Context mContext;
    public static final boolean IS_EM_FACTORY_MODE = "1".equals(SystemProperties.get("ro.factory.authorized", "0"));
    private static VivoPhoneLockUtils sCache = null;
    private ICustom mAidlService = null;
    private vendor.vivo.hardware.vcustom.V1_0.ICustom mHidlService_V1_0 = null;
    private vendor.vivo.hardware.vcustom.V2_0.ICustom mHidlService_V2_0 = null;
    private String mFieldOperateError = null;
    private final Object mFieldOperateCacheLock = new Object();

    private void initRemoteService() {
        try {
            this.mAidlService = ICustom.Stub.asInterface(ServiceManager.getService(ICustom.DESCRIPTOR + "/default"));
        } catch (Exception e) {
        }
        try {
            this.mHidlService_V1_0 = vendor.vivo.hardware.vcustom.V1_0.ICustom.getService();
        } catch (Exception e2) {
        }
        try {
            this.mHidlService_V2_0 = vendor.vivo.hardware.vcustom.V2_0.ICustom.getService();
        } catch (Exception e3) {
        }
    }

    private VivoPhoneLockUtils(Context context) {
        this.mContext = null;
        this.mContext = context;
        initRemoteService();
    }

    /* JADX WARN: Removed duplicated region for block: B:8:0x000e A[Catch: all -> 0x001e, TryCatch #0 {, blocks: (B:5:0x0005, B:6:0x000a, B:8:0x000e, B:10:0x001a, B:9:0x0016), top: B:16:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0016 A[Catch: all -> 0x001e, TryCatch #0 {, blocks: (B:5:0x0005, B:6:0x000a, B:8:0x000e, B:10:0x001a, B:9:0x0016), top: B:16:0x0005 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static synchronized com.vivo.framework.phonelock.VivoPhoneLockUtils getInstance(android.content.Context r2) {
        /*
            java.lang.Class<com.vivo.framework.phonelock.VivoPhoneLockUtils> r0 = com.vivo.framework.phonelock.VivoPhoneLockUtils.class
            monitor-enter(r0)
            if (r2 == 0) goto La
            android.content.Context r1 = r2.getApplicationContext()     // Catch: java.lang.Throwable -> L1e
            r2 = r1
        La:
            com.vivo.framework.phonelock.VivoPhoneLockUtils r1 = com.vivo.framework.phonelock.VivoPhoneLockUtils.sCache     // Catch: java.lang.Throwable -> L1e
            if (r1 != 0) goto L16
            com.vivo.framework.phonelock.VivoPhoneLockUtils r1 = new com.vivo.framework.phonelock.VivoPhoneLockUtils     // Catch: java.lang.Throwable -> L1e
            r1.<init>(r2)     // Catch: java.lang.Throwable -> L1e
            com.vivo.framework.phonelock.VivoPhoneLockUtils.sCache = r1     // Catch: java.lang.Throwable -> L1e
            goto L1a
        L16:
            com.vivo.framework.phonelock.VivoPhoneLockUtils r1 = com.vivo.framework.phonelock.VivoPhoneLockUtils.sCache     // Catch: java.lang.Throwable -> L1e
            r1.mContext = r2     // Catch: java.lang.Throwable -> L1e
        L1a:
            com.vivo.framework.phonelock.VivoPhoneLockUtils r1 = com.vivo.framework.phonelock.VivoPhoneLockUtils.sCache     // Catch: java.lang.Throwable -> L1e
            monitor-exit(r0)
            return r1
        L1e:
            r2 = move-exception
            monitor-exit(r0)
            throw r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.framework.phonelock.VivoPhoneLockUtils.getInstance(android.content.Context):com.vivo.framework.phonelock.VivoPhoneLockUtils");
    }

    public static synchronized void clear() {
        sCache = null;
    }

    public int getPhoneLockFlag() throws Exception {
        return hasSet("phoneLockPasswd") ? 1 : 0;
    }

    public boolean hasSet(String fieldName) throws Exception {
        CustomResult res = fieldOperate(0, fieldName, null);
        return 1 == res.mOutData;
    }

    public String readField(String fieldName) throws Exception {
        checkContext(this.mContext);
        CustomResult result = fieldOperate(5, fieldName, null);
        return result.getValue();
    }

    public byte[] getField(String fieldName) throws Exception {
        checkContext(this.mContext);
        CustomResult result = fieldOperate(5, fieldName, null);
        return result.mValue;
    }

    public int setField(String fieldName, String value) throws Exception {
        checkContext(this.mContext);
        CustomResult result = fieldOperate(3, fieldName, value);
        return result.mResult;
    }

    public int setField(String fieldName, String token, byte[] value) throws Exception {
        checkContext(this.mContext);
        CustomResult result = fieldOperate(4, fieldName, token, value);
        return result.mResult;
    }

    public byte[] getFieldFromData(String fieldName, byte[] inputData) throws Exception {
        checkContext(this.mContext);
        CustomResult result = fieldOperate(7, fieldName, null, inputData);
        return result.mValue;
    }

    public int setFieldWithCipher(String fieldName, byte[] inputData) throws Exception {
        SecurityKeyCipher cipher = SecurityKeyCipher.getInstance(this.mContext);
        if (cipher == null) {
            return -1;
        }
        cipher.setCipherMode(3);
        byte[] plainText = cipher.aesDecrypt(inputData);
        String value = new String(plainText);
        return setField(fieldName, value);
    }

    public int setFieldWithCipher(String fieldName, String token, byte[] inputData) throws Exception {
        SecurityKeyCipher cipher = SecurityKeyCipher.getInstance(this.mContext, "phonelock");
        if (cipher == null) {
            return -1;
        }
        cipher.setCipherMode(3);
        byte[] plainText = cipher.aesDecrypt(inputData);
        CustomResult result = fieldOperate(4, fieldName, token, plainText);
        return result.mResult;
    }

    public String getTokenForAuth(String fieldName) throws Exception {
        CustomResult result = fieldOperate(1, fieldName, null);
        if (result.isSuccess()) {
            return result.getValue();
        }
        throw new Exception("Error: " + result.mResult);
    }

    public String getInfo(String fieldName) throws Exception {
        CustomResult result = fieldOperate(6, fieldName, null);
        if (result.isSuccess()) {
            return result.getValue();
        }
        throw new Exception("Error: " + result.mResult);
    }

    private void updateFieldOperateCache(CustomResult result) {
        synchronized (this.mFieldOperateCacheLock) {
            if (result != null) {
                Log.d(TAG, "updateFieldOperateCache ： errorMsg = " + result.getErrorMsg());
                this.mFieldOperateError = result.getErrorMsg();
            }
        }
    }

    public String getFieldOperateError() {
        String str;
        synchronized (this.mFieldOperateCacheLock) {
            Log.d(TAG, "getFieldOperateError ： errorMsg = " + this.mFieldOperateError);
            str = this.mFieldOperateError == null ? "" : this.mFieldOperateError;
        }
        return str;
    }

    public int authorize(String fieldName, String token) throws Exception {
        CustomResult result = fieldOperate(2, fieldName, token);
        return result.mResult;
    }

    private static boolean checkContext(Context context) throws Exception {
        if (context == null) {
            throw new Exception("input context is null");
        }
        String packageName = context.getPackageName();
        Log.e(TAG, "checkContext PackageName " + packageName);
        if ("com.vivo.daemonService".equals(packageName) || "com.vivo.demo.cryptordemo".equals(packageName) || "com.vivo.wallet".equals(packageName) || "com.iqoo.engineermode".equals(packageName) || "com.android.systemui".equals(packageName) || "com.android.phone".equals(packageName) || "com.vivo.customtool".equals(packageName) || VivoThemeZipFile.PKG_ANDROID.equals(packageName) || "com.android.server.telecom".equals(packageName) || "com.android.incallui".equals(packageName) || "com.android.settings".equals(packageName) || "com.mediatek.ims".equals(packageName)) {
            return true;
        }
        Log.e(TAG, "Invalied PackageName " + packageName);
        throw new Exception("Invalied Context " + packageName);
    }

    public String fieldOperateCallByApp(int cmd, String fieldName, String value, byte[] inputData) throws Exception {
        CustomResult result = fieldOperate(cmd, fieldName, value, inputData);
        return CustomResult.toJson(result);
    }

    private CustomResult fieldOperate(int cmd, String fieldName, String value) throws Exception {
        return fieldOperate(cmd, fieldName, value, null);
    }

    private CustomResult fieldOperate(int cmd, String fieldName, String value, byte[] inputData) throws Exception {
        String fieldName2;
        String value2;
        byte[] inputData2;
        CustomResult result;
        Log.i(TAG, "fieldOperate enter cmd=" + cmd + ", fieldName=" + fieldName);
        if (cmd < 0 || cmd >= 8) {
            throw new Exception("Invalied cmd " + cmd);
        }
        if (fieldName != null) {
            fieldName2 = fieldName;
        } else {
            fieldName2 = "";
        }
        if (value != null) {
            value2 = value;
        } else {
            value2 = "";
        }
        if (inputData != null) {
            inputData2 = inputData;
        } else {
            inputData2 = new byte[0];
        }
        if (IS_EM_FACTORY_MODE) {
            Log.e(TAG, "fieldOperate in Factory Mode");
            return new CustomResult(-1000, null, 0, "fieldOperate in Factory Mode");
        }
        try {
            ArrayList<Byte> inputDataList = new ArrayList<>(inputData2.length);
            for (byte b : inputData2) {
                inputDataList.add(Byte.valueOf(b));
            }
            Log.d(TAG, "fieldOperate: aidl_service = " + this.mAidlService);
            if (this.mAidlService == null) {
                Log.d(TAG, "fieldOperate: hidl_service v1 = " + this.mHidlService_V1_0 + ", v2 = " + this.mHidlService_V2_0);
                if (this.mHidlService_V1_0 == null) {
                    if (this.mHidlService_V2_0 != null) {
                        HidlCustomCB_V2_0 customCB_v2_0 = new HidlCustomCB_V2_0();
                        this.mHidlService_V2_0.fieldOperator(cmd, fieldName2, value2, inputDataList, customCB_v2_0);
                        result = customCB_v2_0.getResult();
                    } else {
                        result = new CustomResult(-1000, null, 0, "hidl version mismatch");
                    }
                } else {
                    HidlCustomCB_V1_0 customCB_v1_0 = new HidlCustomCB_V1_0();
                    this.mHidlService_V1_0.fieldOperator(cmd, fieldName2, value2, inputDataList, customCB_v1_0);
                    result = customCB_v1_0.getResult();
                }
            } else {
                AidlCustomCB customCB = new AidlCustomCB();
                this.mAidlService.fieldOperator(cmd, fieldName2, value2, inputData2, customCB);
                result = customCB.getResult();
            }
        } catch (RemoteException e) {
            Log.e(TAG, "Cannot connect to ICustom Service", e);
            result = new CustomResult(-1000, null, 0, "cannot connect to ICustom Service");
        } catch (Exception e2) {
            result = new CustomResult(-1000, null, 0, "catch exceptions");
            e2.printStackTrace();
        }
        updateFieldOperateCache(result);
        return result;
    }

    static class HidlCustomCB_V1_0 extends ICustomCB.Stub {
        private CustomResult mResult = null;

        HidlCustomCB_V1_0() {
        }

        public void onNotify(int result, ArrayList<Byte> outValue, int outValueLen, int outData) {
            Log.d(VivoPhoneLockUtils.TAG, "[onNotify] result= " + result + ", outValue size= " + outValue.size() + ", outValueLen= " + outValueLen + ", outData= " + outData);
            byte[] value = new byte[outValueLen];
            for (int i = 0; i < outValueLen; i++) {
                value[i] = outValue.get(i).byteValue();
            }
            this.mResult = new CustomResult(result, value, outData, "");
        }

        public CustomResult getResult() {
            return this.mResult;
        }
    }

    static class HidlCustomCB_V2_0 extends ICustomCB.Stub {
        private CustomResult mResult = null;

        HidlCustomCB_V2_0() {
        }

        public void onNotify(int result, ArrayList<Byte> outValue, int outValueLen, int outData, String errorMsg) {
            Log.d(VivoPhoneLockUtils.TAG, "[onNotify] result= " + result + ", outValue size= " + outValue.size() + ", outValueLen= " + outValueLen + ", outData= " + outData + ", errorMsg= " + errorMsg);
            byte[] value = new byte[outValueLen];
            for (int i = 0; i < outValueLen; i++) {
                value[i] = outValue.get(i).byteValue();
            }
            this.mResult = new CustomResult(result, value, outData, errorMsg);
        }

        public CustomResult getResult() {
            return this.mResult;
        }
    }

    static class AidlCustomCB extends ICustomCB.Stub {
        private CustomResult mResult = null;

        AidlCustomCB() {
        }

        public void onNotify(int result, byte[] outValue, int outValueLen, int outData) {
            Log.d(VivoPhoneLockUtils.TAG, "[onNotify] result= " + result + ", outValue size= " + outValue.length + ", outValueLen= " + outValueLen + ", outData= " + outData);
            this.mResult = new CustomResult(result, outValue, outData, "");
        }

        public void onNotify_2_0(int result, byte[] outValue, int outValueLen, int outData, String errorMsg) {
            Log.d(VivoPhoneLockUtils.TAG, "[onNotify_2_0] result= " + result + ", outValue size= " + outValue.length + ", outValueLen= " + outValueLen + ", outData= " + outData + ", errorMsg= " + errorMsg);
            this.mResult = new CustomResult(result, outValue, outData, errorMsg);
        }

        public CustomResult getResult() {
            return this.mResult;
        }

        public final int getInterfaceVersion() {
            return 2;
        }

        public final String getInterfaceHash() {
            return "6a902920bfe9b8f930100cb1bac484d76dd3e237";
        }
    }

    private static class CustomResult {
        static final String NAME_OUTDATA = "outdata";
        static final String NAME_RESULT = "result";
        public final String mErrorMsg;
        public final int mOutData;
        public final int mResult;
        public final byte[] mValue;

        public CustomResult(int result, byte[] value, int outData, String errorMsg) {
            this.mResult = result;
            this.mOutData = outData;
            this.mValue = value;
            this.mErrorMsg = errorMsg;
            if (!isSuccess()) {
                Log.e(VivoPhoneLockUtils.TAG, "[ctor] " + toString());
            }
        }

        public boolean isSuccess() {
            return this.mResult == 0;
        }

        public String getValue() {
            if (this.mValue == null) {
                return null;
            }
            return getStrFromByte(this.mValue);
        }

        public String getErrorMsg() {
            return this.mErrorMsg;
        }

        public String toJson() throws JSONException {
            JSONObject object = new JSONObject();
            try {
                object.put(NAME_RESULT, this.mResult);
                object.put(NAME_OUTDATA, this.mOutData);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return object.toString();
        }

        public static String toJson(CustomResult result) {
            if (result == null) {
                return null;
            }
            return result.toJson();
        }

        private String getStrFromByte(byte[] buffer) {
            if (buffer == null) {
                return null;
            }
            int length = 0;
            int i = 0;
            while (true) {
                try {
                    if (i >= buffer.length) {
                        break;
                    }
                    if (buffer[i] != 0) {
                        i++;
                    } else {
                        length = i;
                        break;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }
            return new String(buffer, 0, length, "UTF-8");
        }
    }
}
