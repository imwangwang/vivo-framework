package com.vivo.sensor.common;

/* loaded from: classes.dex */
public class StringFunction {
    private static final String TAG = "StringFunction";

    public StringFunction() {
        SElog.i(TAG, "Init CommonFunction");
    }

    public String intArrayToStr(int[] arr) {
        String str = "";
        for (int i = 0; i < arr.length; i++) {
            if (i == 0) {
                str = arr[i] + "";
            } else {
                str = str + "-" + arr[i];
            }
        }
        return str;
    }
}
