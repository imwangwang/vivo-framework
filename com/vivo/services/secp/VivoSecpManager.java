package com.vivo.services.secp;

import android.content.Context;
import android.media.VivoAudioRecordImpl;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.vivo.framework.configuration.ConfigurationManager;
import com.vivo.services.cipher.utils.Contants;
import com.vivo.vcodetransbase.EventTransfer;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import vendor.vivo.hardware.secp.ISecp;
import vivo.app.configuration.ConfigurationObserver;
import vivo.app.configuration.Switch;

/* loaded from: classes.dex */
public class VivoSecpManager extends SecpManager {
    private static final int ERROR_BAD_PARAMS = 1;
    private static final int ERROR_GET_TOKEN = 5;
    private static final int ERROR_LOCAL_EXP = 4;
    private static final int ERROR_REMOTE_EXP = 3;
    private static final int ERROR_SERVICE_NULL = 2;
    private static final String EVENT_ERR1 = "F823|10001";
    private static final String EVENT_ERR2 = "F823|10002";
    private static final String EVENT_ERR3 = "F823|10003";
    public static final String ISECP_DESCRIPTOR = "vendor.vivo.hardware.secp.ISecp/default";
    public static final int MAX_RESP_SIZE = 5120;
    private static final String MOD_ID = "F823";
    public static final String PURGE_RESULT_FILE = "/logdata/last_secp_result";
    private static final String SWITCH_FILE = "/data/bbkcore/SecpService_config_1.0.xml";
    private static final String SWITCH_NAME = "PurgeConfig";
    private static final String TAG = "SecpManager";
    public static final int TAG_DATA_IN = 270794755;
    public static final int TAG_DATA_OUT = 270794756;
    public static final int TAG_GROUP = 270794754;
    public static final int TAG_TOKEN = 270794753;
    private static int upload_falg = 1;
    private ConfigurationManager mConfigurationManager;
    private Context mContext;
    private ConfigurationObserver mOnConfigChangeListener = new ConfigurationObserver() { // from class: com.vivo.services.secp.VivoSecpManager.1
        public void onConfigChange(String file, String name) {
            try {
                if (VivoSecpManager.this.mConfigurationManager == null) {
                    com.vivo.common.utils.VLog.e(VivoSecpManager.TAG, "mConfigurationManager is null");
                    return;
                }
                Switch secpSwitch = VivoSecpManager.this.mConfigurationManager.getSwitch(VivoSecpManager.SWITCH_FILE, VivoSecpManager.SWITCH_NAME);
                com.vivo.common.utils.VLog.i(VivoSecpManager.TAG, "ConfigurationObserver SecpSwitch:" + secpSwitch.isOn());
                ISecp mSerivce = VivoSecpManager.this.getSecp();
                if (mSerivce == null) {
                    com.vivo.common.utils.VLog.e(VivoSecpManager.TAG, "AIDL: Cannot connect to ISecp Service");
                    return;
                }
                int config = secpSwitch.isOn() ? 1 : 0;
                int ret = mSerivce.secp_purge_config(config);
                String str = "enable";
                if (ret != 0) {
                    StringBuilder sbAppend = new StringBuilder().append("Purge config to ");
                    if (config != 1) {
                        str = "disable";
                    }
                    com.vivo.common.utils.VLog.e(VivoSecpManager.TAG, sbAppend.append(str).append(" with error ").append(ret).toString());
                    return;
                }
                StringBuilder sbAppend2 = new StringBuilder().append("Purge config to ");
                if (config != 1) {
                    str = "disable";
                }
                com.vivo.common.utils.VLog.e(VivoSecpManager.TAG, sbAppend2.append(str).append("success").toString());
            } catch (Exception e) {
                com.vivo.common.utils.VLog.e(VivoSecpManager.TAG, "OnConfigChangeListener error: " + e.toString());
            }
        }
    };

    private void initConfig() {
        this.mConfigurationManager = ConfigurationManager.getInstance();
        Switch secpSwitch = this.mConfigurationManager.getSwitch(SWITCH_FILE, SWITCH_NAME);
        com.vivo.common.utils.VLog.i(TAG, "init SecpSwitch: " + secpSwitch.isOn());
        this.mConfigurationManager.registerObserver(secpSwitch, this.mOnConfigChangeListener);
    }

    public VivoSecpManager(Context context) {
        this.mContext = context;
        initConfig();
    }

    private byte[] getRealToken(byte[] token, int tokenLen, String packageName) throws NoSuchAlgorithmException {
        try {
            MessageDigest md = MessageDigest.getInstance(VivoAudioRecordImpl.SHA256);
            byte[] packageNameArray = packageName.getBytes();
            byte[] result = new byte[packageNameArray.length + tokenLen];
            System.arraycopy(token, 0, result, 0, tokenLen);
            System.arraycopy(packageNameArray, 0, result, tokenLen, packageNameArray.length);
            byte[] hash = md.digest(result);
            return hash;
        } catch (NoSuchAlgorithmException e) {
            com.vivo.common.utils.VLog.e(TAG, "NoSuchAlgorithmException", e);
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ISecp getSecp() throws InterruptedException {
        com.vivo.common.utils.VLog.d(TAG, "getSecp enter");
        IBinder binder = ServiceManager.getService(ISECP_DESCRIPTOR);
        ISecp mSecpService = null;
        int retryCount = 3;
        while (mSecpService == null) {
            int retryCount2 = retryCount - 1;
            if (retryCount <= 0) {
                break;
            }
            if (binder == null) {
                try {
                    Thread.sleep(50L);
                    binder = ServiceManager.getService(ISECP_DESCRIPTOR);
                } catch (InterruptedException e) {
                    com.vivo.common.utils.VLog.e(TAG, e.toString());
                }
                retryCount = retryCount2;
            } else {
                mSecpService = ISecp.Stub.asInterface(binder);
                retryCount = retryCount2;
            }
        }
        return mSecpService;
    }

    private static String bytesToHex(byte[] data) {
        if (data == null) {
            return null;
        }
        StringBuilder str = new StringBuilder();
        for (byte b : data) {
            String hex = Integer.toHexString(b & 255);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            str.append(hex.toLowerCase());
        }
        return str.toString();
    }

    private static byte[] intToArray(int value) {
        byte[] valueArray = new byte[4];
        ByteBuffer bValue = ByteBuffer.wrap(valueArray);
        bValue.putInt(value);
        return bValue.array();
    }

    private static byte[] getRespData(byte[] resp) {
        if (resp == null) {
            com.vivo.common.utils.VLog.e(TAG, "resp null.");
            return null;
        }
        int tag = ((resp[0] & 255) << 24) | ((resp[1] & 255) << 16) | ((resp[2] & 255) << 8) | (resp[3] & 255);
        int data_len = ((resp[4] & 255) << 24) | ((resp[5] & 255) << 16) | ((resp[6] & 255) << 8) | (resp[7] & 255);
        if (tag != 270794756 || data_len + 8 > resp.length) {
            com.vivo.common.utils.VLog.e(TAG, "resp invalid.");
            return null;
        }
        byte[] data_out = new byte[data_len];
        System.arraycopy(resp, 8, data_out, 0, data_len);
        return data_out;
    }

    private static void uploadPurgeResult() throws IOException, IllegalArgumentException {
        if (upload_falg == 20) {
            Path path = Paths.get(PURGE_RESULT_FILE, new String[0]);
            if (Files.exists(path, new LinkOption[0])) {
                try {
                    List<String> lines = Files.readAllLines(path);
                    if (!lines.isEmpty()) {
                        com.vivo.common.utils.VLog.i(TAG, "File content:" + lines.get(0));
                        HashMap<String, String> map = new HashMap<>();
                        String[] pairs = lines.get(0).split(Contants.QSTRING_SPLIT);
                        for (String pair : pairs) {
                            String[] keyValue = pair.split(":");
                            if (keyValue.length == 2) {
                                map.put(keyValue[0], keyValue[1]);
                            }
                        }
                        EventTransfer.getInstance().singleEvent(MOD_ID, EVENT_ERR3, System.currentTimeMillis(), 0L, map);
                    } else {
                        com.vivo.common.utils.VLog.e(TAG, "Result file empty");
                    }
                    Files.delete(path);
                    return;
                } catch (IOException e) {
                    com.vivo.common.utils.VLog.e(TAG, "Error reading file: " + e.getMessage());
                    return;
                }
            }
            com.vivo.common.utils.VLog.i(TAG, "Result file not exist.");
        }
    }

    private void upload_vcode(String event, String pkgName, int op, int ret) throws IllegalArgumentException {
        HashMap<String, String> params = new HashMap<>();
        params.put("pkg", pkgName);
        params.put("operate", String.valueOf(op));
        params.put("result", Integer.toHexString(ret));
        com.vivo.common.utils.VLog.i(TAG, "upload: pkg:" + pkgName + " op:" + String.valueOf(op) + " ret:" + Integer.toHexString(ret));
        EventTransfer.getInstance().singleEvent(MOD_ID, event, System.currentTimeMillis(), 0L, params);
    }

    @Override // com.vivo.services.secp.SecpManager
    public int getVersion() {
        return 1;
    }

    @Override // com.vivo.services.secp.SecpManager
    public byte[] secpRequest(Context context, int operate, int group, byte[] token, int tokenLen, byte[] data, int dataLen) throws IOException, IllegalArgumentException {
        int ret;
        byte[] bArr = token;
        int i = tokenLen;
        com.vivo.common.utils.VLog.d(TAG, "secpRequest enter, " + upload_falg);
        if (upload_falg == 20) {
            uploadPurgeResult();
        }
        upload_falg++;
        int tryTimes = 0;
        int vret = 0;
        if (context == null || bArr == null || i <= 0 || data == null || dataLen <= 0) {
            com.vivo.common.utils.VLog.e(TAG, "secpRequest invalid paramss.");
            tryTimes = 1000;
            vret = 1;
        }
        while (true) {
            int tryTimes2 = tryTimes + 1;
            if (tryTimes >= 2) {
                upload_vcode(EVENT_ERR1, context.getPackageName(), operate, vret);
                return null;
            }
            try {
                ISecp mSerivce = getSecp();
                if (mSerivce == null) {
                    com.vivo.common.utils.VLog.e(TAG, "AIDL: Cannot connect to ISecp Service");
                    vret = 2;
                    tryTimes = tryTimes2;
                } else {
                    String packageName = context.getPackageName();
                    com.vivo.common.utils.VLog.i(TAG, "packageName: " + packageName);
                    com.vivo.common.utils.VLog.i(TAG, "token : " + bytesToHex(token));
                    byte[] hash = getRealToken(bArr, i, packageName);
                    if (hash == null) {
                        com.vivo.common.utils.VLog.e(TAG, "getRealToken failed.");
                        vret = 5;
                        tryTimes = tryTimes2;
                    } else {
                        int totalLength = hash.length + 8 + 4 + 4 + 4 + 4 + 4 + dataLen;
                        byte[] req = new byte[totalLength];
                        System.arraycopy(intToArray(TAG_TOKEN), 0, req, 0, 4);
                        int index = 0 + 4;
                        System.arraycopy(intToArray(hash.length), 0, req, index, 4);
                        int index2 = index + 4;
                        System.arraycopy(hash, 0, req, index2, hash.length);
                        int index3 = index2 + hash.length;
                        System.arraycopy(intToArray(TAG_GROUP), 0, req, index3, 4);
                        int index4 = index3 + 4;
                        System.arraycopy(intToArray(4), 0, req, index4, 4);
                        int index5 = index4 + 4;
                        System.arraycopy(intToArray(group), 0, req, index5, 4);
                        int index6 = index5 + 4;
                        System.arraycopy(intToArray(TAG_DATA_IN), 0, req, index6, 4);
                        int index7 = index6 + 4;
                        System.arraycopy(intToArray(dataLen), 0, req, index7, 4);
                        System.arraycopy(data, 0, req, index7 + 4, dataLen);
                        byte[] rsp = new byte[MAX_RESP_SIZE];
                        if (operate == 0) {
                            ret = mSerivce.secp_enc(req, rsp);
                        } else {
                            ret = mSerivce.secp_dec(req, rsp);
                        }
                        if (ret == 0) {
                            return getRespData(rsp);
                        }
                        com.vivo.common.utils.VLog.e(TAG, "ret: " + ret);
                        upload_vcode(EVENT_ERR2, packageName, operate, ret);
                        return null;
                    }
                }
            } catch (RemoteException ex) {
                com.vivo.common.utils.VLog.e(TAG, "RemoteException: Cannot connect to ISecp Service", ex);
                vret = 3;
                bArr = token;
                i = tokenLen;
                tryTimes = tryTimes2;
            } catch (Exception ex2) {
                com.vivo.common.utils.VLog.e(TAG, "Exception: ", ex2);
                vret = 4;
                bArr = token;
                i = tokenLen;
                tryTimes = tryTimes2;
            }
        }
    }
}
