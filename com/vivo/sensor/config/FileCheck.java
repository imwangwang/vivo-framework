package com.vivo.sensor.config;

import java.io.File;
import org.json.JSONException;
import org.json.JSONObject;
import vivo.util.VSlog;

/* loaded from: classes.dex */
public class FileCheck {
    public static final String LOCAL_NETWORK_CONFIG_PATH = "system/etc/SensorConfig/NetworkConfig.json";
    public static final String PERSIST_LOCAL_VERSION = "ro.build.version.bbk";
    private static final String TAG = "Network_FileCheck";
    public static final String localNetworkVersion = getLocalNetworkVersion();

    public static boolean isFileValid(String path) throws JSONException {
        try {
            File jsonFile = new File(path);
            if (jsonFile.exists() && path != null) {
                JSONObject jsonObj = parseJsonObj(path);
                String networkVersion = jsonObj.getString("networkVersion");
                VSlog.e(TAG, "networkVersion:" + networkVersion + "  localNetworkVersion:" + localNetworkVersion);
                if (networkVersion.equals(localNetworkVersion)) {
                    return true;
                }
            }
        } catch (Exception e) {
            VSlog.e(TAG, "isFileValid error! Exception e " + e);
        }
        VSlog.e(TAG, path + " is not valid");
        return false;
    }

    public static String getLocalNetworkVersion() throws JSONException {
        try {
            File jsonFile = new File(LOCAL_NETWORK_CONFIG_PATH);
            if (jsonFile.exists()) {
                JSONObject jsonObj = parseJsonObj(LOCAL_NETWORK_CONFIG_PATH);
                String version = jsonObj.getString("localNetworkVersion");
                VSlog.e(TAG, "localNetworkVersion:" + version);
                return version;
            }
            return "V1";
        } catch (Exception e) {
            VSlog.e(TAG, "getLocalVersion error! Exception e " + e);
            return "V1";
        }
    }

    public static JSONObject parseJsonObj(String path) {
        try {
            String jsonData = readJson(path);
            if (jsonData == null) {
                VSlog.i(TAG, path + " is null! return!");
                return null;
            }
            return new JSONObject(jsonData);
        } catch (Exception e) {
            VSlog.i(TAG, "parseJsonObj fail. path = " + path + "; exception = " + e);
            return null;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:28:0x0099 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:29:0x009a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String readJson(java.lang.String r10) throws java.io.IOException {
        /*
            java.lang.String r0 = "Close conf file got exception: "
            java.io.File r1 = new java.io.File
            r1.<init>(r10)
            boolean r2 = r1.exists()
            r3 = 0
            java.lang.String r4 = "Network_FileCheck"
            if (r2 != 0) goto L27
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r2 = "Can't find file:"
            java.lang.StringBuilder r0 = r0.append(r2)
            java.lang.StringBuilder r0 = r0.append(r10)
            java.lang.String r0 = r0.toString()
            vivo.util.VSlog.e(r4, r0)
            return r3
        L27:
            long r5 = r1.length()
            int r2 = (int) r5
            r5 = 1
            if (r2 >= r5) goto L46
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r5 = "Empty file:"
            java.lang.StringBuilder r0 = r0.append(r5)
            java.lang.StringBuilder r0 = r0.append(r10)
            java.lang.String r0 = r0.toString()
            vivo.util.VSlog.e(r4, r0)
            return r3
        L46:
            r5 = 0
            r6 = 0
            java.io.FileInputStream r7 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L6f java.lang.Exception -> L71
            r7.<init>(r1)     // Catch: java.lang.Throwable -> L6f java.lang.Exception -> L71
            r5 = r7
            byte[] r7 = new byte[r2]     // Catch: java.lang.Throwable -> L6f java.lang.Exception -> L71
            r6 = r7
            r5.read(r6)     // Catch: java.lang.Throwable -> L6f java.lang.Exception -> L71
            r5.close()     // Catch: java.lang.Exception -> L59
        L58:
            goto L97
        L59:
            r7 = move-exception
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
        L5f:
            java.lang.StringBuilder r0 = r8.append(r0)
            java.lang.StringBuilder r0 = r0.append(r7)
            java.lang.String r0 = r0.toString()
            vivo.util.VSlog.e(r4, r0)
            goto L58
        L6f:
            r3 = move-exception
            goto La1
        L71:
            r7 = move-exception
            r6 = 0
            java.lang.StringBuilder r8 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L6f
            r8.<init>()     // Catch: java.lang.Throwable -> L6f
            java.lang.String r9 = "New/Read conf file got exception:"
            java.lang.StringBuilder r8 = r8.append(r9)     // Catch: java.lang.Throwable -> L6f
            java.lang.StringBuilder r8 = r8.append(r7)     // Catch: java.lang.Throwable -> L6f
            java.lang.String r8 = r8.toString()     // Catch: java.lang.Throwable -> L6f
            vivo.util.VSlog.e(r4, r8)     // Catch: java.lang.Throwable -> L6f
            if (r5 == 0) goto L97
            r5.close()     // Catch: java.lang.Exception -> L90
            goto L58
        L90:
            r7 = move-exception
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
            goto L5f
        L97:
            if (r6 != 0) goto L9a
            return r3
        L9a:
            java.lang.String r0 = new java.lang.String
            r0.<init>(r6)
            r3 = 0
            return r0
        La1:
            if (r5 == 0) goto Lbc
            r5.close()     // Catch: java.lang.Exception -> La7
            goto Lbc
        La7:
            r7 = move-exception
            java.lang.StringBuilder r8 = new java.lang.StringBuilder
            r8.<init>()
            java.lang.StringBuilder r0 = r8.append(r0)
            java.lang.StringBuilder r0 = r0.append(r7)
            java.lang.String r0 = r0.toString()
            vivo.util.VSlog.e(r4, r0)
        Lbc:
            throw r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.config.FileCheck.readJson(java.lang.String):java.lang.String");
    }
}
