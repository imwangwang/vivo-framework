package vivo.app.clipboard;

import android.util.Patterns;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class FuzzyUtils {
    public static final Pattern NUM_REGEX = Pattern.compile("([^0-9]*)([0-9]{2,})([0-9]{3})([^0-9]*)");
    public static final Pattern EMAIL_REGEX = Pattern.compile("([a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{0,253})([a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{3})(\\@)([a-zA-Z0-9][a-zA-Z0-9\\-]{0,64})(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+");
    private static String emailFlag = "$1\\*\\*\\*$3$4$5";
    private static String numFlag = "$1$2\\*\\*\\*$4";

    public static String replaceNum(String s) {
        Matcher matcher = NUM_REGEX.matcher(s);
        String temp = matcher.replaceAll(numFlag);
        return temp;
    }

    public static String replaceEmail(String s) {
        Matcher matcher = EMAIL_REGEX.matcher(s);
        return matcher.replaceAll(emailFlag);
    }

    public static String middleReplaceStar(String original) {
        if (original == null) {
            return null;
        }
        String copy = new String(original);
        try {
            String s1 = replaceEmail(copy);
            String result = replaceNum(s1);
            return result;
        } catch (Exception e) {
            return original;
        }
    }

    public static boolean isEmptySequence(String raw) {
        if (raw == null || raw.length() == 0) {
            return true;
        }
        return false;
    }

    public static boolean isEmail(String string) {
        if (string == null || string.indexOf(64) == -1) {
            return false;
        }
        Matcher m = Patterns.EMAIL_ADDRESS.matcher(string);
        if (!m.matches()) {
            return false;
        }
        return true;
    }
}
