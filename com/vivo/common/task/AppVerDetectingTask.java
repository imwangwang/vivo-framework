package com.vivo.common.task;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;
import com.vivo.common.provider.Calendar;
import com.vivo.common.utils.VLog;
import com.vivo.services.cipher.utils.Contants;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public abstract class AppVerDetectingTask extends AsyncTask<Void, Integer, Object> {
    private static final String ACTION_SYSTEM_UPDATE = "com.bbk.action.SYSTEM_UPDATE";
    private static final String CHECK_URL = "";
    private static final String METHOD_ENCODE = "UTF-8";
    private static final String PROP_BRANCH_VERSION = "ro.hardware.bbk";
    private static final String PROP_CUSTOMIZE = "ro.product.customize.bbk";
    private static final String PROP_CUSTOMIZE_NEW = "persist.sys.vivo.product.cust";
    private static final String PROP_MODEL = "ro.product.model.bbk";
    private static final String PROP_NETWORK_STANDARD_TYPE = "ro.vivo.op.entry";
    private static final String PROP_RADIO_TYPE = "persist.vivo.radio.type.abbr";
    private static final String PROP_VERSION = "ro.build.version.bbk";
    private static final String PROTOCAL_VERSION = "1";
    private static final String TAG = "AppVerDetectingTask";
    private static final int TIMEOUT = 60000;
    private String appName;
    private Activity context;
    private ProgressDialog dialog = null;
    private boolean showDialog;
    private int verCode;
    private String verName;

    protected abstract void onCancel();

    protected abstract void onExit();

    protected abstract void onUpdate();

    public AppVerDetectingTask(Activity context, String appName, String verName, int verCode, boolean showDialog) {
        this.context = null;
        this.showDialog = false;
        this.appName = null;
        this.verName = null;
        this.verCode = 0;
        this.context = context;
        this.appName = appName;
        this.verName = verName;
        this.verCode = verCode;
        this.showDialog = showDialog;
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        super.onPreExecute();
        if (isShowDialog()) {
            String str = this.context.getString(51249526);
            this.dialog = ProgressDialog.show(this.context, null, str);
            this.dialog.setCancelable(true);
            this.dialog.setOwnerActivity(this.context);
            this.dialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vivo.common.task.AppVerDetectingTask.1
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    AppVerDetectingTask.this.cancel(true);
                    dialog.dismiss();
                }
            });
        }
    }

    private String getProName() {
        return SystemProperties.get(PROP_MODEL, Build.MODEL);
    }

    private String getNetworkStandardType() {
        return SystemProperties.get(PROP_NETWORK_STANDARD_TYPE, "");
    }

    private String getRadioType() {
        return SystemProperties.get(PROP_RADIO_TYPE, "");
    }

    private String getPublicProName() {
        return Build.MODEL;
    }

    private String getHardwareVersion() {
        return SystemProperties.get(PROP_BRANCH_VERSION, "A");
    }

    private boolean isDigit(char c) {
        if (c >= '0' && c <= '9') {
            return true;
        }
        return false;
    }

    private String format(String version) {
        char[] array = version.trim().toCharArray();
        int len = array.length;
        int index = 0;
        while (index < len && !isDigit(array[index])) {
            index++;
        }
        return version.substring(index);
    }

    private String getSoftVersion() {
        String[] list = SystemProperties.get("ro.build.version.bbk").split("\\_");
        if (list == null) {
            return "";
        }
        if (list.length <= 3) {
            return format(list[list.length - 1]);
        }
        return format(list[2]);
    }

    private String getCustomize() {
        String cust = SystemProperties.get(PROP_CUSTOMIZE_NEW);
        if (cust == null || cust.length() <= 0) {
            return SystemProperties.get(PROP_CUSTOMIZE, "N");
        }
        return cust;
    }

    private String getSysVersion() {
        String sysVersion = (((getProName() + "_") + getCustomize() + "_") + getHardwareVersion() + "_") + getSoftVersion();
        Log.d(TAG, "sysVersion:" + sysVersion);
        return sysVersion;
    }

    private String getImei() {
        TelephonyManager tm = (TelephonyManager) this.context.getSystemService("phone");
        String imei = tm.getImei(0);
        return TextUtils.isEmpty(imei) ? "unknow" : imei;
    }

    private String getLanguage() {
        String lan = Locale.getDefault().getLanguage();
        return lan;
    }

    private String getElapsedRealtime() {
        long elapsedRealtime = SystemClock.elapsedRealtime();
        return String.valueOf(elapsedRealtime);
    }

    private String getCheckUrl() {
        HashMap map = new HashMap();
        map.put("appName", this.appName);
        map.put("verCode", String.valueOf(this.verCode));
        map.put("verName", this.verName);
        map.put("proName", getProName());
        map.put("public_model", getPublicProName());
        map.put("sysVersion", getSysVersion());
        map.put("imei", getImei());
        map.put("mtype", getNetworkStandardType());
        map.put("language", getLanguage());
        map.put("elapsedtime", getElapsedRealtime());
        map.put("pflag", "1");
        map.put("radiotype", getRadioType());
        try {
            String urlStr = appendQueryParameters("", map, METHOD_ENCODE);
            return urlStr;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public Object doInBackground(Void... params) throws IOException {
        InputStream is = null;
        BufferedReader br = null;
        AppUpdateInfo ret = null;
        try {
            URL url = new URL(getCheckUrl());
            try {
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                try {
                    if (connection == null) {
                        publishProgress(1001);
                        return null;
                    }
                    try {
                        connection.setRequestMethod("GET");
                        connection.setUseCaches(false);
                        connection.setConnectTimeout(60000);
                        connection.setReadTimeout(60000);
                        connection.setRequestProperty("http.socket.timeout", "60000");
                        if (connection.getResponseCode() != 200) {
                            VLog.d(TAG, "network can't connect");
                            publishProgress(1001);
                            if (0 != 0) {
                                try {
                                    br.close();
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                            if (0 != 0) {
                                try {
                                    is.close();
                                } catch (IOException e2) {
                                    e2.printStackTrace();
                                }
                            }
                            if (connection != null) {
                                connection.disconnect();
                            }
                            return null;
                        }
                        InputStream is2 = connection.getInputStream();
                        if (is2 == null) {
                            publishProgress(1001);
                            if (0 != 0) {
                                try {
                                    br.close();
                                } catch (IOException e3) {
                                    e3.printStackTrace();
                                }
                            }
                            if (is2 != null) {
                                try {
                                    is2.close();
                                } catch (IOException e4) {
                                    e4.printStackTrace();
                                }
                            }
                            if (connection != null) {
                                connection.disconnect();
                            }
                            return null;
                        }
                        BufferedReader br2 = new BufferedReader(new InputStreamReader(is2));
                        StringBuilder response = new StringBuilder();
                        while (true) {
                            String line = br2.readLine();
                            if (line == null) {
                                break;
                            }
                            response.append(line);
                        }
                        String buffer = response.toString();
                        VLog.d(TAG, "response:" + buffer);
                        if (buffer.equalsIgnoreCase("no_record")) {
                            publishProgress(200);
                        } else {
                            ret = new AppUpdateInfo(buffer);
                        }
                        try {
                            br2.close();
                        } catch (IOException e5) {
                            e5.printStackTrace();
                        }
                        if (is2 != null) {
                            try {
                                is2.close();
                            } catch (IOException e6) {
                                e6.printStackTrace();
                            }
                        }
                        if (connection != null) {
                            connection.disconnect();
                        }
                        return ret;
                    } catch (IOException e7) {
                        e7.printStackTrace();
                        publishProgress(500);
                        if (0 != 0) {
                            try {
                                br.close();
                            } catch (IOException e8) {
                                e8.printStackTrace();
                            }
                        }
                        if (0 != 0) {
                            try {
                                is.close();
                            } catch (IOException e9) {
                                e9.printStackTrace();
                            }
                        }
                        if (connection != null) {
                            connection.disconnect();
                        }
                        return null;
                    }
                } finally {
                }
            } catch (IOException e10) {
                e10.printStackTrace();
                publishProgress(1001);
                return null;
            }
        } catch (MalformedURLException e11) {
            e11.printStackTrace();
            publishProgress(1001);
            return null;
        }
    }

    private String getCodeString(int code) {
        switch (code) {
            case 200:
                String ret = this.context.getString(51249495);
                return ret;
            case 400:
            case 500:
                String ret2 = this.context.getString(51249497);
                return ret2;
            case 1001:
                String ret3 = this.context.getString(51249496);
                return ret3;
            default:
                String ret4 = this.context.getString(51249495);
                return ret4;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onProgressUpdate(Integer... values) {
        super.onProgressUpdate((Object[]) values);
        if (isShowDialog() && values != null && values[0] != null) {
            String msg = getCodeString(values[0].intValue());
            Toast.makeText(this.context, msg, 1).show();
        }
    }

    private boolean isShowDialog() {
        return this.showDialog;
    }

    @Override // android.os.AsyncTask
    protected void onPostExecute(Object result) {
        super.onPostExecute(result);
        if (this.context == null || this.context.isFinishing()) {
            return;
        }
        if (isShowDialog()) {
            if (this.dialog == null || !this.dialog.isShowing()) {
                return;
            }
            try {
                this.dialog.dismiss();
                this.dialog = null;
            } catch (Exception e) {
                Log.d(TAG, "Exception:onPostExecute():mDialog.dismiss()");
            }
        }
        if (result == null || !(result instanceof AppUpdateInfo)) {
            return;
        }
        AppUpdateInfo info = (AppUpdateInfo) result;
        int stateCode = info.getStateCode();
        if (stateCode == 201 || stateCode == 202 || stateCode == 210) {
            showUpdateDialog(info);
        } else {
            onProgressUpdate(Integer.valueOf(stateCode));
        }
    }

    protected void onShow() {
    }

    protected void onDismiss() {
    }

    protected void onUpdate(AppUpdateInfo result) {
    }

    private <T> String appendQueryParameters(String url, Map<String, T> paramMap, String encode) throws Exception {
        StringBuilder localStringBuilder = new StringBuilder();
        if (url == null || paramMap == null || paramMap.size() == 0) {
            return localStringBuilder.toString();
        }
        if (isStringEmpty(encode)) {
            encode = METHOD_ENCODE;
        }
        for (Map.Entry<String, T> localEntry : paramMap.entrySet()) {
            if (localStringBuilder.length() > 0) {
                localStringBuilder.append(Contants.QSTRING_SPLIT);
            }
            String encodeKey = URLEncoder.encode(localEntry.getKey(), encode);
            localStringBuilder.append(encodeKey);
            localStringBuilder.append(Contants.QSTRING_EQUAL);
            String encodeValue = URLEncoder.encode(String.valueOf(localEntry.getValue()), encode);
            localStringBuilder.append(encodeValue);
        }
        if (url.indexOf("?") < 0) {
            localStringBuilder.insert(0, "?");
        } else {
            localStringBuilder.insert(0, Contants.QSTRING_SPLIT);
        }
        localStringBuilder.insert(0, url);
        return localStringBuilder.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isStringEmpty(String paramString) {
        if (paramString != null && paramString.trim().length() != 0) {
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void keepDialog(DialogInterface dialog, boolean isKeep) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        try {
            Field field = dialog.getClass().getSuperclass().getDeclaredField("mShowing");
            boolean z = true;
            field.setAccessible(true);
            if (isKeep) {
                z = false;
            }
            field.set(dialog, Boolean.valueOf(z));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showUpdateDialog(final AppUpdateInfo info) {
        final int stateCode = info.getStateCode();
        final String url = info.getUrl();
        String title = this.context.getString(51249228);
        String msg = info.getInstruction();
        String posBtn = this.context.getString(51249929);
        String negBtn = this.context.getString(51249928);
        if (stateCode == 201) {
            negBtn = this.context.getString(51249386);
        }
        onShow();
        Dialog dialog = new AlertDialog.Builder(this.context).setTitle(title).setMessage(msg).setPositiveButton(posBtn, new DialogInterface.OnClickListener() { // from class: com.vivo.common.task.AppVerDetectingTask.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog2, int which) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
                if (stateCode == 201) {
                    AppVerDetectingTask.this.keepDialog(dialog2, true);
                }
                AppVerDetectingTask.this.onUpdate();
                AppVerDetectingTask.this.onUpdate(info);
                if (AppVerDetectingTask.isStringEmpty(url)) {
                    Intent localIntent = new Intent(AppVerDetectingTask.ACTION_SYSTEM_UPDATE);
                    AppVerDetectingTask.this.context.sendBroadcast(localIntent);
                    Log.d(AppVerDetectingTask.TAG, "sendBroadcast:SNSConstant.ACTION_SYSTEM_UPDATE");
                }
            }
        }).setNegativeButton(negBtn, new DialogInterface.OnClickListener() { // from class: com.vivo.common.task.AppVerDetectingTask.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog2, int which) {
                if (stateCode == 201) {
                    AppVerDetectingTask.this.onExit();
                } else {
                    AppVerDetectingTask.this.onCancel();
                }
            }
        }).create();
        if (stateCode == 201) {
            dialog.setCancelable(false);
        } else {
            dialog.setCancelable(true);
        }
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vivo.common.task.AppVerDetectingTask.4
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialog2) {
                AppVerDetectingTask.this.onDismiss();
            }
        });
        dialog.show();
    }

    public static class AppUpdateInfo {
        private int stateCode = 0;
        private String appName = null;
        private String verName = null;
        private int verCode = 0;
        private String instruction = null;
        private String url = null;

        public AppUpdateInfo(String info) {
            if (AppVerDetectingTask.isStringEmpty(info)) {
                return;
            }
            try {
                JSONObject json = new JSONObject(info);
                setStateCode(getInt("stat", json));
                setAppName(getRawString("appName", json));
                setVerName(getRawString("verName", json));
                setVerCode(getInt("verCode", json));
                setInstruction(getRawString("instruction", json));
                setUrl(getRawString(Calendar.Calendars.URL, json));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        public String getRawString(String name, JSONObject json) {
            try {
                if (json.isNull(name)) {
                    return null;
                }
                return json.getString(name);
            } catch (JSONException e) {
                return null;
            }
        }

        public int getInt(String name, JSONObject json) {
            return getInt(getRawString(name, json));
        }

        public int getInt(String str) {
            if (str == null || "".equals(str) || "null".equals(str)) {
                return 0;
            }
            try {
                return Integer.valueOf(str).intValue();
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        public String getAppName() {
            return this.appName;
        }

        public void setAppName(String appName) {
            this.appName = appName;
        }

        public String getVerName() {
            return this.verName;
        }

        public void setVerName(String verName) {
            this.verName = verName;
        }

        public int getVerCode() {
            return this.verCode;
        }

        public void setVerCode(int verCode) {
            this.verCode = verCode;
        }

        public String getInstruction() {
            return this.instruction;
        }

        public void setInstruction(String instruction) {
            this.instruction = instruction;
        }

        public String getUrl() {
            return this.url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public int getStateCode() {
            return this.stateCode;
        }

        public void setStateCode(int stateCode) {
            this.stateCode = stateCode;
        }
    }

    final class ExceptionCode {
        public static final int FORCE_UPDATE = 201;
        public static final int INTERNAL_SERVER_ERROR = 500;
        public static final int MSG_LATEAST_VERSION = 200;
        public static final int NET_UNCONNECTED = 1001;
        public static final int PARAM_ERROR = 400;
        public static final int SELF_UPDATE = 210;
        public static final int SUGGEST_UPDATE = 202;

        ExceptionCode() {
        }
    }
}
