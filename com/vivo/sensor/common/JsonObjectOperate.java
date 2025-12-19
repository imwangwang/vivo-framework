package com.vivo.sensor.common;

import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class JsonObjectOperate {
    private static final String TAG = "JsonObjectOperate";
    private static ArrayList<ArrayList<Double>> secValueNull = new ArrayList<>(0);
    private static ArrayList<Double> sec1ValueNull = new ArrayList<>(0);
    private static ArrayList<ArrayList<Float>> secValueFloatNull = new ArrayList<>(0);

    public JsonObjectOperate() {
        SElog.i(TAG, "Init CommonFunction");
    }

    public static ArrayList<Double> OneDimensionalArray(JSONArray origParam) {
        ArrayList<Double> sec1Value = new ArrayList<>(0);
        for (int j = 0; j < origParam.length(); j++) {
            try {
                sec1Value.add(Double.valueOf(Double.parseDouble(origParam.getString(j))));
            } catch (Exception e) {
                SElog.e(TAG, "Failed to parse conf file,got exception:" + e);
                return sec1ValueNull;
            }
        }
        return sec1Value;
    }

    public static ArrayList<ArrayList<Double>> TwoDimensionalArray(JSONObject obj, String mArrayName) throws JSONException {
        try {
            JSONArray origParam = obj.getJSONArray(mArrayName);
            if (origParam != null && origParam.length() >= 1) {
                ArrayList<ArrayList<Double>> secValue = new ArrayList<>(0);
                for (int j = 0; j < origParam.length(); j++) {
                    ArrayList<Double> secValueRow = new ArrayList<>(0);
                    JSONArray origParamRow = origParam.getJSONArray(j);
                    for (int k = 0; k < origParamRow.length(); k++) {
                        secValueRow.add(Double.valueOf(Double.parseDouble(origParamRow.getString(k))));
                    }
                    secValue.add(secValueRow);
                }
                return secValue;
            }
            SElog.e(TAG, "parse origParam failed");
            return secValueNull;
        } catch (Exception e) {
            SElog.e(TAG, "Failed to parse conf file,got exception:" + e);
            return secValueNull;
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
            java.lang.String r4 = "JsonObjectOperate"
            if (r2 != 0) goto L27
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.lang.String r2 = "Can't find file:"
            java.lang.StringBuilder r0 = r0.append(r2)
            java.lang.StringBuilder r0 = r0.append(r10)
            java.lang.String r0 = r0.toString()
            com.vivo.sensor.common.SElog.e(r4, r0)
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
            com.vivo.sensor.common.SElog.e(r4, r0)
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
            com.vivo.sensor.common.SElog.e(r4, r0)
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
            com.vivo.sensor.common.SElog.e(r4, r8)     // Catch: java.lang.Throwable -> L6f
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
            com.vivo.sensor.common.SElog.e(r4, r0)
        Lbc:
            throw r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.sensor.common.JsonObjectOperate.readJson(java.lang.String):java.lang.String");
    }

    public static ArrayList<Float> oneDimensionalFloatArray(JSONObject obj, String mArrayName) throws JSONException {
        ArrayList<Float> sec1Value = new ArrayList<>(0);
        try {
            JSONArray origParam = obj.getJSONArray(mArrayName);
            if (origParam != null && origParam.length() >= 1) {
                for (int j = 0; j < origParam.length(); j++) {
                    sec1Value.add(Float.valueOf(Float.parseFloat(origParam.getString(j))));
                }
                return sec1Value;
            }
            SElog.e(TAG, "parse origParam failed");
            return sec1Value;
        } catch (Exception e) {
            SElog.e(TAG, "Failed to parse conf file,got exception:" + e);
            sec1Value.clear();
            return sec1Value;
        }
    }

    public static ArrayList<ArrayList<Float>> TwoDimensionalFloatArray(JSONObject obj, String mArrayName) throws JSONException {
        try {
            JSONArray origParam = obj.getJSONArray(mArrayName);
            if (origParam != null && origParam.length() >= 1) {
                ArrayList<ArrayList<Float>> secValue = new ArrayList<>(0);
                for (int j = 0; j < origParam.length(); j++) {
                    ArrayList<Float> secValueRow = new ArrayList<>(0);
                    JSONArray origParamRow = origParam.getJSONArray(j);
                    for (int k = 0; k < origParamRow.length(); k++) {
                        secValueRow.add(Float.valueOf(Float.parseFloat(origParamRow.getString(k))));
                    }
                    secValue.add(secValueRow);
                }
                return secValue;
            }
            SElog.e(TAG, "parse origParam failed");
            return secValueFloatNull;
        } catch (Exception e) {
            SElog.e(TAG, "Failed to parse conf file,got exception:" + e);
            return secValueFloatNull;
        }
    }
}
