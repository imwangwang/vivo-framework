package com.vivo.common.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.FtBuild;
import android.os.SystemProperties;
import android.text.TextUtils;

/* loaded from: classes.dex */
public class BlacklistUtils {
    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_NUMBER = "number";
    public static final String EXTRA_TYPE = "type";
    public static final String INTENT_ACTION_ADD_BLACKLIST = "bbk.intent.action.ADD_BLACKLIST";
    public static final String INTENT_ACTION_DEL_BLACKLIST = "bbk.intent.action.DEL_BLACKLIST";
    private static final int MINI_MATCH;
    private static final int SDK_VERSION;
    private static final String TAG = "BlackListUtils";

    static {
        MINI_MATCH = FtBuild.isOverSeas() ? 7 : 11;
        SDK_VERSION = SystemProperties.getInt("ro.build.version.sdk", 23);
    }

    public static boolean isInBlacklist(ContentResolver cr, String number) throws Throwable {
        Uri uri;
        String numberColumn;
        if (TextUtils.isEmpty(number)) {
            return false;
        }
        if (SDK_VERSION > 23) {
            uri = Uri.parse("content://com.android.blockednumber/blocked");
            numberColumn = "original_number";
        } else {
            uri = Uri.parse("content://black_list/blacklist");
            numberColumn = "number";
        }
        boolean ans = false;
        Cursor cursor = null;
        String numberquery = number;
        int numberLenth = numberquery.length();
        try {
            try {
                String numberquery2 = numberquery.contains("'") ? numberquery.replace("'", "''") : numberquery;
                try {
                    if (numberLenth >= MINI_MATCH) {
                        cursor = cr.query(uri, null, " PHONE_NUMBERS_EQUAL(" + numberColumn + ", '" + numberquery2 + "') ", null, null);
                    } else {
                        cursor = cr.query(uri, null, numberColumn + "='" + numberquery2 + "'", null, null);
                    }
                    if (cursor != null) {
                        if (cursor.getCount() > 0) {
                            ans = true;
                        }
                    }
                    if (cursor != null) {
                        cursor.close();
                    }
                } catch (Exception e) {
                    e = e;
                    numberquery = numberquery2;
                    e.printStackTrace();
                    if (cursor != null) {
                        cursor.close();
                    }
                    VLog.d(TAG, "isInBlackList number:" + convertOutputNumber(number) + ",ans=" + ans);
                    return ans;
                } catch (Throwable th) {
                    th = th;
                    if (cursor != null) {
                        cursor.close();
                    }
                    throw th;
                }
            } catch (Exception e2) {
                e = e2;
            }
            VLog.d(TAG, "isInBlackList number:" + convertOutputNumber(number) + ",ans=" + ans);
            return ans;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public static void addToBlackList(Context context, String name, String number) {
        Intent intent = new Intent("bbk.intent.action.ADD_BLACKLIST");
        intent.putExtra("number", new String[]{number});
        intent.putExtra("name", name);
        intent.putExtra("type", "add");
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            VLog.e(TAG, "activity not founded");
        }
    }

    public static void delFromBlackList(Context context, String name, String number) {
        Intent intent = new Intent("bbk.intent.action.DEL_BLACKLIST");
        intent.putExtra("number", new String[]{number});
        intent.putExtra("name", name);
        try {
            context.startActivity(intent);
        } catch (Exception e) {
            VLog.e(TAG, "activity not founded");
        }
    }

    private static String convertOutputNumber(String number) {
        int len;
        if (TextUtils.isEmpty(number) || (len = number.length()) <= 8) {
            return number;
        }
        StringBuilder ret = new StringBuilder(len);
        if (len <= 12) {
            for (int i = 0; i < len; i++) {
                char c = number.charAt(i);
                if (i < 4 || i >= len - 4 || c == ' ') {
                    ret.append(c);
                } else {
                    ret.append('x');
                }
            }
        } else {
            for (int i2 = 0; i2 < len; i2++) {
                char c2 = number.charAt(i2);
                if (i2 < len - 8 || i2 >= len - 4 || c2 == ' ') {
                    ret.append(c2);
                } else {
                    ret.append('x');
                }
            }
        }
        return ret.toString();
    }
}
