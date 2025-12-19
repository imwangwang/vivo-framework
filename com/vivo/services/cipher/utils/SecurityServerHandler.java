package com.vivo.services.cipher.utils;

import android.os.SystemProperties;
import android.text.TextUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SecurityServerHandler implements Callable<SecurityServerResult> {
    private static final String INTERNET_PERMISSION = "android.permission.INTERNET";
    private static final int SUCCESS_CODE = 200;
    private SecurityKeyConfigure mConfigure;
    private int mKeyType;

    public SecurityServerHandler(SecurityKeyConfigure configure, int keyType) {
        this.mConfigure = null;
        this.mKeyType = 0;
        this.mConfigure = configure;
        this.mKeyType = keyType;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.concurrent.Callable
    public SecurityServerResult call() throws Exception {
        CLog.i(Contants.TAG, Thread.currentThread().getName() + " start UpdateKeyTask!");
        try {
            byte[] data = getSecurityKeysFromServer(this.mKeyType);
            SecurityServerResult result = new SecurityServerResult(true, data, null);
            return result;
        } catch (SecurityKeyException e) {
            CLog.e(Contants.TAG, this.mConfigure, "Get security keys fail:" + e.getMessage());
            SecurityServerResult result2 = new SecurityServerResult(false, null, e);
            return result2;
        } catch (Exception e2) {
            CLog.e(Contants.TAG, this.mConfigure, "Get security keys fail:" + e2.getMessage());
            SecurityServerResult result3 = new SecurityServerResult(false, null, new SecurityKeyException("update key fail", 1000));
            return result3;
        }
    }

    private String getSecurityServerUrl() {
        String countryCode = SystemProperties.get("ro.product.country.region", "unknown");
        if ("unknown".equals(countryCode) || "N".equals(countryCode)) {
            countryCode = SystemProperties.get("ro.product.customize.bbk", "unknown");
        }
        CLog.d(Contants.TAG, this.mConfigure, "countryCode:" + countryCode);
        if ("unknown".equals(countryCode) || "N".equals(countryCode) || countryCode.startsWith("CN")) {
            return "https://vmd.vivo.com.cn/api/tkdist";
        }
        if ("IN".equals(countryCode)) {
            return "https://in-vmd.vivoglobal.com/api/tkdist";
        }
        if ("RU".equals(countryCode)) {
            return "https://ru-vmd.vivoglobal.com/api/tkdist";
        }
        return "https://asia-vmd.vivoglobal.com/api/tkdist";
    }

    public static boolean isChina() {
        String countryCode = SystemProperties.get("ro.product.country.region", "unknown");
        if ("unknown".equals(countryCode) || "N".equals(countryCode)) {
            countryCode = SystemProperties.get("ro.product.customize.bbk", "unknown");
        }
        CLog.d(Contants.TAG, "countryCode:" + countryCode);
        return "N".equals(countryCode) || countryCode.startsWith("CN");
    }

    private boolean checkInternetPermission() {
        if (this.mConfigure.getContext().checkCallingOrSelfPermission(INTERNET_PERMISSION) == 0) {
            return true;
        }
        CLog.e(Contants.TAG, this.mConfigure, "no permission of internet");
        return false;
    }

    private byte[] buildRequestData(int keyType) {
        if (TextUtils.isEmpty(this.mConfigure.getUniqueId()) || TextUtils.isEmpty(this.mConfigure.getToken()) || !checkKeyTypeValid(keyType) || TextUtils.isEmpty(this.mConfigure.getAppSignHash())) {
            CLog.e(Contants.TAG, this.mConfigure, "Request(update key) params: uniqueId=" + this.mConfigure.getUniqueId() + ";packageName=" + this.mConfigure.getToken() + ";keyType=" + keyType + ";appSignHash=" + this.mConfigure.getAppSignHash());
            return null;
        }
        HashMap<String, String> params = new HashMap<>();
        params.put("uid", this.mConfigure.getUniqueId());
        params.put("kt", this.mConfigure.getToken());
        params.put("ktp", String.valueOf(keyType));
        params.put("pkh", this.mConfigure.getAppSignHash());
        StringBuffer stringBuffer = new StringBuffer();
        try {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                stringBuffer.append(entry.getKey()).append(Contants.QSTRING_EQUAL).append(URLEncoder.encode(entry.getValue(), Contants.ENCODE_MODE)).append(Contants.QSTRING_SPLIT);
            }
            stringBuffer.deleteCharAt(stringBuffer.length() - 1);
            return stringBuffer.toString().getBytes();
        } catch (Exception e) {
            CLog.e(Contants.TAG, this.mConfigure, "Build request data error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private boolean checkKeyTypeValid(int type) {
        if (type > 0 && type <= 7) {
            return true;
        }
        return false;
    }

    private byte[] getKeysFromResponse(String response) throws JSONException, SecurityKeyException {
        try {
            JSONObject responseObj = new JSONObject(response);
            if (responseObj.has("status")) {
                int status = responseObj.getInt("status");
                if (status == 200) {
                    if (responseObj.has("data")) {
                        String data = responseObj.getString("data");
                        if (!TextUtils.isEmpty(data)) {
                            return Base64Utils.decode(data);
                        }
                        CLog.e(Contants.TAG, this.mConfigure, "security server return data is empty,response:" + response);
                        throw new SecurityKeyException("update key fail", SecurityKeyException.SK_ERROR_KEY_UPDATE_SERVER_DATA_EMPTY);
                    }
                    CLog.e(Contants.TAG, this.mConfigure, "security server return has no data item,response:" + response);
                    throw new SecurityKeyException("update key fail", SecurityKeyException.SK_ERROR_KEY_UPDATE_SERVER_NO_DATA);
                }
                CLog.e(Contants.TAG, this.mConfigure, "security server error: " + status);
                throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_SERVER_STA_EXP + status, status);
            }
            CLog.e(Contants.TAG, this.mConfigure, "security server response no status info:" + response);
            throw new SecurityKeyException("update key fail", 156);
        } catch (JSONException e) {
            CLog.e(Contants.TAG, this.mConfigure, "security server response not json format:" + response);
            throw new SecurityKeyException("update key fail", 156);
        }
    }

    private String readResponseStream(InputStream inputStream) throws IOException {
        String response = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] data = new byte[1024];
        while (true) {
            try {
                try {
                    try {
                        int len = inputStream.read(data);
                        if (len == -1) {
                            break;
                        }
                        byteArrayOutputStream.write(data, 0, len);
                    } catch (IOException e) {
                        CLog.e(Contants.TAG, this.mConfigure, "Read response steam error:" + e.getMessage());
                        e.printStackTrace();
                        byteArrayOutputStream.close();
                    }
                } catch (Throwable th) {
                    try {
                        byteArrayOutputStream.close();
                    } catch (IOException e2) {
                        e2.printStackTrace();
                    }
                    throw th;
                }
            } catch (IOException e3) {
                e3.printStackTrace();
            }
        }
        response = new String(byteArrayOutputStream.toByteArray());
        byteArrayOutputStream.close();
        return response;
    }

    private String sendRequest(String url, byte[] requestData) throws IOException, SecurityKeyException {
        try {
            try {
                try {
                    try {
                        URL httpUrl = new URL(url);
                        HttpsURLConnection conn = (HttpsURLConnection) httpUrl.openConnection();
                        conn.setConnectTimeout(3000);
                        conn.setReadTimeout(3000);
                        conn.setDoInput(true);
                        conn.setDoOutput(true);
                        conn.setRequestMethod("POST");
                        conn.setUseCaches(false);
                        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
                        OutputStream outputStream = conn.getOutputStream();
                        if (outputStream == null) {
                            CLog.e(Contants.TAG, this.mConfigure, "conn outputStream is null");
                            throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_CONN_OSTREAM_NULL, SecurityKeyException.SK_ERROR_KEY_UPDATE_CONN_OSTREAM_NULL);
                        }
                        outputStream.write(requestData);
                        outputStream.flush();
                        int responseCode = conn.getResponseCode();
                        if (responseCode != 200) {
                            CLog.e(Contants.TAG, this.mConfigure, "HttpURLConnection response code is:" + responseCode);
                            throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_CONN_RESP_CODE + responseCode, SecurityKeyException.SK_ERROR_KEY_UPDATE_CONN_RESP_CODE);
                        }
                        InputStream inputStream = conn.getInputStream();
                        if (inputStream == null) {
                            CLog.e(Contants.TAG, this.mConfigure, "conn inputStream is null");
                            throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_CONN_ISTREAM_NULL, SecurityKeyException.SK_ERROR_KEY_UPDATE_CONN_ISTREAM_NULL);
                        }
                        String response = readResponseStream(inputStream);
                        if (outputStream != null) {
                            try {
                                outputStream.close();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (IOException e2) {
                                e2.printStackTrace();
                            }
                        }
                        if (conn != null) {
                            conn.disconnect();
                        }
                        return response;
                    } catch (ProtocolException e3) {
                        e3.printStackTrace();
                        throw new SecurityKeyException("" + e3.getMessage(), SecurityKeyException.SK_ERROR_KEY_UPDATE_CONN_PROTOCOL_EXP);
                    }
                } catch (MalformedURLException e4) {
                    e4.printStackTrace();
                    throw new SecurityKeyException("" + e4.getMessage(), SecurityKeyException.SK_ERROR_KEY_UPDATE_CONN_MALURL_EXP);
                }
            } catch (IOException e5) {
                e5.printStackTrace();
                throw new SecurityKeyException("" + e5.getMessage(), SecurityKeyException.SK_ERROR_KEY_UPDATE_CONN_IO_EXP);
            }
        } finally {
        }
    }

    public byte[] getSecurityKeysFromServer(int keyType) throws IOException, SecurityKeyException {
        if (!checkInternetPermission()) {
            CLog.e(Contants.TAG, this.mConfigure, "Update key Internet permission deny");
            throw new SecurityKeyException(Contants.ERROR_NET_ACCESS_DENY, 158);
        }
        if (!checkKeyTypeValid(keyType)) {
            CLog.e(Contants.TAG, this.mConfigure, "Update key keytype " + keyType + " unsupported");
            throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_TYPE_UNKNOWN, SecurityKeyException.SK_ERROR_KEY_UPDATE_TYPE_UNKNOWN);
        }
        byte[] requestData = buildRequestData(keyType);
        if (requestData == null) {
            CLog.e(Contants.TAG, this.mConfigure, "Update key build request data fail");
            throw new SecurityKeyException(Contants.ERROR_KEY_UPDATE_DEVICE_FAIL, SecurityKeyException.SK_ERROR_KEY_UPDATE_DEVICE_FAIL);
        }
        String url = getSecurityServerUrl();
        String response = sendRequest(url, requestData);
        if (response != null) {
            return getKeysFromResponse(response);
        }
        CLog.e(Contants.TAG, this.mConfigure, "Update key server has no response");
        throw new SecurityKeyException("update key fail", SecurityKeyException.SK_ERROR_KEY_UPDATE_SERVER_RETURN_NULL);
    }
}
