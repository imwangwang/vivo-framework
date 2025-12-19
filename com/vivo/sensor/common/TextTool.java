package com.vivo.sensor.common;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public final class TextTool {
    public static String makeTag(String className) {
        return "Auto" + className;
    }

    public static boolean isEmpty(CharSequence s) {
        return s == null || s.length() == 0;
    }

    public static boolean isBlank(CharSequence s) {
        if (s == null) {
            return true;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isWhitespace(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNull(String s) {
        return s == null || s.trim().equals("") || s.trim().equals("null");
    }

    public static String splitDigit(String content) {
        if (content == null) {
            return "";
        }
        Pattern p = Pattern.compile("[^0-9]");
        Matcher m = p.matcher(content);
        return m.replaceAll("").trim();
    }
}
