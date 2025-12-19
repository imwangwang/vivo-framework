package com.vivo.services.cipher.utils;

import android.content.Context;
import android.os.SystemProperties;
import com.vivo.services.cipher.SecurityKeyCipher;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.content.res.VivoThemeZipFile;

/* loaded from: classes.dex */
public class SecurityPhoneLockFieldUtil {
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
    public static final String FIELD_NAME_SIMPASSA = "simpassA";
    private static final String PHONELOCK_ENABLED = "1";
    private static final String TAG = "PLockFieldUtil";
    private static SecurityPhoneLockFieldUtil sCache = null;
    private final boolean isPLEnabled = isPhoneLockEnabled();
    private Context mContext;

    private SecurityPhoneLockFieldUtil(Context context) {
        this.mContext = null;
        this.mContext = context;
    }

    /* JADX WARN: Removed duplicated region for block: B:8:0x000e A[Catch: all -> 0x001e, TryCatch #0 {, blocks: (B:5:0x0005, B:6:0x000a, B:8:0x000e, B:10:0x001a, B:9:0x0016), top: B:16:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0016 A[Catch: all -> 0x001e, TryCatch #0 {, blocks: (B:5:0x0005, B:6:0x000a, B:8:0x000e, B:10:0x001a, B:9:0x0016), top: B:16:0x0005 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static synchronized com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil getInstance(android.content.Context r2) {
        /*
            java.lang.Class<com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil> r0 = com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil.class
            monitor-enter(r0)
            if (r2 == 0) goto La
            android.content.Context r1 = r2.getApplicationContext()     // Catch: java.lang.Throwable -> L1e
            r2 = r1
        La:
            com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil r1 = com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil.sCache     // Catch: java.lang.Throwable -> L1e
            if (r1 != 0) goto L16
            com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil r1 = new com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil     // Catch: java.lang.Throwable -> L1e
            r1.<init>(r2)     // Catch: java.lang.Throwable -> L1e
            com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil.sCache = r1     // Catch: java.lang.Throwable -> L1e
            goto L1a
        L16:
            com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil r1 = com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil.sCache     // Catch: java.lang.Throwable -> L1e
            r1.mContext = r2     // Catch: java.lang.Throwable -> L1e
        L1a:
            com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil r1 = com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil.sCache     // Catch: java.lang.Throwable -> L1e
            monitor-exit(r0)
            return r1
        L1e:
            r2 = move-exception
            monitor-exit(r0)
            throw r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil.getInstance(android.content.Context):com.vivo.services.cipher.utils.SecurityPhoneLockFieldUtil");
    }

    public static synchronized void clear() {
        sCache = null;
    }

    public int getPhoneLockFlag() throws Exception {
        if (this.isPLEnabled) {
            return hasSet("phoneLockPasswd") ? 1 : 0;
        }
        return 0;
    }

    public static boolean isPhoneLockEnabled() {
        String isPhoneLockEnabled = SystemProperties.get("ro.vivo.phonelock.enabled", "0");
        return "1".equals(isPhoneLockEnabled);
    }

    public boolean hasSet(String fieldName) throws Exception {
        FieldOperateResult res = fieldOperate(0, fieldName, null);
        return 1 == res.ret;
    }

    public String readField(String fieldName) throws Exception {
        checkContext(this.mContext);
        FieldOperateResult result = fieldOperate(5, fieldName, null);
        return result.getValue();
    }

    public byte[] getField(String fieldName) throws Exception {
        checkContext(this.mContext);
        FieldOperateResult result = fieldOperate(5, fieldName, null);
        return result.operateData;
    }

    public int setField(String fieldName, String value) throws Exception {
        checkContext(this.mContext);
        FieldOperateResult result = fieldOperate(3, fieldName, value);
        return result.err;
    }

    public int setField(String fieldName, String token, byte[] value) throws Exception {
        checkContext(this.mContext);
        FieldOperateResult result = fieldOperate(4, fieldName, token, value);
        return result.err;
    }

    public byte[] getFieldFromData(String fieldName, byte[] inputData) throws Exception {
        checkContext(this.mContext);
        FieldOperateResult result = fieldOperate(7, fieldName, null, inputData);
        return result.operateData;
    }

    public int setFieldWithCipher(String fieldName, byte[] inputData) throws Exception {
        SecurityKeyCipher cipher = SecurityKeyCipher.getInstance(this.mContext);
        cipher.setCipherMode(3);
        byte[] plainText = cipher.aesDecrypt(inputData);
        String value = new String(plainText);
        return setField(fieldName, value);
    }

    public int setFieldWithCipher(String fieldName, String token, byte[] inputData) throws Exception {
        SecurityKeyCipher cipher = SecurityKeyCipher.getInstance(this.mContext, "phonelock");
        cipher.setCipherMode(3);
        byte[] plainText = cipher.aesDecrypt(inputData);
        FieldOperateResult result = fieldOperate(4, fieldName, token, plainText);
        return result.err;
    }

    public String getTokenForAuth(String fieldName) throws Exception {
        FieldOperateResult result = fieldOperate(1, fieldName, null);
        if (result.isSuccess()) {
            return result.getToken();
        }
        throw new Exception("Error: " + result.err);
    }

    public String getInfo(String fieldName) throws Exception {
        FieldOperateResult result = fieldOperate(6, fieldName, null);
        if (result.isSuccess()) {
            return result.getToken();
        }
        throw new Exception("Error: " + result.err);
    }

    public int authorize(String fieldName, String token) throws Exception {
        FieldOperateResult result = fieldOperate(2, fieldName, token);
        return result.err;
    }

    private static boolean checkContext(Context context) throws Exception {
        if (context == null) {
            throw new Exception("input context is null");
        }
        String packageName = context.getPackageName();
        CLog.e(TAG, "checkContext PackageName " + packageName);
        if ("com.vivo.daemonService".equals(packageName) || "com.vivo.demo.cryptordemo".equals(packageName) || "com.vivo.wallet".equals(packageName) || "com.iqoo.engineermode".equals(packageName) || "com.android.systemui".equals(packageName) || "com.android.phone".equals(packageName) || "com.vivo.customtool".equals(packageName) || VivoThemeZipFile.PKG_ANDROID.equals(packageName) || "com.android.server.telecom".equals(packageName) || "com.android.incallui".equals(packageName) || "com.android.settings".equals(packageName)) {
            return true;
        }
        CLog.e(TAG, "Invalied PackageName " + packageName);
        throw new Exception("Invalied Context " + packageName);
    }

    public String fieldOperateCallByApp(int cmd, String fieldName, String value, byte[] inputData) throws Exception {
        FieldOperateResult result = fieldOperate(cmd, fieldName, value, inputData);
        return FieldOperateResult.toJson(result);
    }

    private FieldOperateResult fieldOperate(int cmd, String fieldName, String value) throws Exception {
        return fieldOperate(cmd, fieldName, value, null);
    }

    private FieldOperateResult fieldOperate(int cmd, String fieldName, String value, byte[] inputData) throws Exception {
        CLog.i(TAG, "fieldOperate enter cmd=" + cmd + ", fieldName=" + fieldName);
        if (cmd < 0 || cmd >= 8) {
            throw new Exception("Invalied cmd " + cmd);
        }
        String packageName = this.mContext.getPackageName();
        int valueLen = value == null ? 0 : value.length();
        SecurityKeyProxy proxy = new SecurityKeyProxy();
        VivoSecurityKeyResult result = proxy.vivoSecurityKeyOperate(101, 1, cmd, 0, packageName, valueLen, fieldName, value, inputData);
        return FieldOperateResult.createFromSeckeyResult(result);
    }

    private static class FieldOperateResult {
        static final String NAME_ERR = "err";
        static final String NAME_RET = "ret";
        static final String NAME_TOKEN = "token";
        static final String NULL_STR = "";
        public final int err;
        public final byte[] operateData;
        public final int ret;
        private final String token = null;
        private final String value = null;

        public FieldOperateResult(int err, int ret, byte[] data) {
            this.err = err;
            this.ret = ret;
            this.operateData = data;
            if (!isSuccess()) {
                CLog.e(SecurityPhoneLockFieldUtil.TAG, "[ctor] " + toString());
            }
        }

        public boolean isSuccess() {
            return this.err == 0;
        }

        public String getToken() {
            if (this.operateData == null) {
                return null;
            }
            return getStrFromByte(this.operateData);
        }

        public String getValue() {
            return getToken();
        }

        public String toJson() throws JSONException {
            JSONObject object = new JSONObject();
            try {
                object.put(NAME_ERR, this.err);
                object.put(NAME_RET, this.ret);
                if (this.token != null) {
                    object.put(NAME_TOKEN, this.token);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            return object.toString();
        }

        public static String toJson(FieldOperateResult result) {
            if (result == null) {
                return null;
            }
            return result.toJson();
        }

        public String toString() {
            return toJson();
        }

        static FieldOperateResult createFromSeckeyResult(VivoSecurityKeyResult result) {
            if (result == null) {
                return new FieldOperateResult(-1000, 0, null);
            }
            int err = result.resultCode;
            int ret = result.keyVersion;
            return new FieldOperateResult(err, ret, result.operateData);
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
