package android.telephony;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class VivoPhoneNumberUtils {
    static final String LOG_TAG = "VivoPhoneNumberUtils";
    public static final char PAUSE = ',';
    private static final char PLUS_SIGN_CHAR = '+';
    private static final String PLUS_SIGN_STRING = "+";
    public static final int TOA_International = 145;
    public static final int TOA_Unknown = 129;
    private static final boolean VDBG = false;
    public static final char WAIT = ';';
    public static final char WILD = 'N';

    public static String extractCLIRPortion(String phoneNumber) {
        String strDialNumber;
        if (phoneNumber == null) {
            return null;
        }
        Pattern p = Pattern.compile("^([*][#]|[*]{1,2}|[#]{1,2})([0-9]{2,3})([*])([+]?[0-9]+)(.*)(#)$");
        Matcher m = p.matcher(phoneNumber);
        if (m.matches()) {
            return m.group(4);
        }
        if (phoneNumber.startsWith("*31#") || phoneNumber.startsWith("#31#")) {
            return phoneNumber.substring(4);
        }
        if (phoneNumber.indexOf(PLUS_SIGN_STRING) != -1 && phoneNumber.indexOf(PLUS_SIGN_STRING) == phoneNumber.lastIndexOf(PLUS_SIGN_STRING)) {
            Pattern p2 = Pattern.compile("(^[#*])(.*)([#*])(.*)(#)$");
            Matcher m2 = p2.matcher(phoneNumber);
            if (m2.matches()) {
                if ("".equals(m2.group(2))) {
                    return "";
                }
                String strDialNumber2 = m2.group(4);
                if (strDialNumber2 != null && strDialNumber2.length() > 1 && strDialNumber2.charAt(0) == '+') {
                    return strDialNumber2;
                }
            } else {
                Pattern p3 = Pattern.compile("(^[#*])(.*)([#*])(.*)");
                Matcher m3 = p3.matcher(phoneNumber);
                if (m3.matches() && (strDialNumber = m3.group(4)) != null && strDialNumber.length() > 1 && strDialNumber.charAt(0) == '+') {
                    return strDialNumber;
                }
            }
        }
        return phoneNumber;
    }

    public static String prependPlusToNumber(String number) {
        StringBuilder ret;
        String retString = number.toString();
        Pattern p = Pattern.compile("^([*][#]|[*]{1,2}|[#]{1,2})([0-9]{2,3})([*])([0-9]+)(.*)(#)$");
        Matcher m = p.matcher(retString);
        if (m.matches()) {
            ret = new StringBuilder();
            ret.append(m.group(1));
            ret.append(m.group(2));
            ret.append(m.group(3));
            ret.append(PLUS_SIGN_STRING);
            ret.append(m.group(4));
            ret.append(m.group(5));
            ret.append(m.group(6));
        } else {
            Pattern p2 = Pattern.compile("(^[#*])(.*)([#*])(.*)(#)$");
            Matcher m2 = p2.matcher(retString);
            if (m2.matches()) {
                if ("".equals(m2.group(2))) {
                    ret = new StringBuilder();
                    ret.append(m2.group(1));
                    ret.append(m2.group(3));
                    ret.append(m2.group(4));
                    ret.append(m2.group(5));
                    ret.append(PLUS_SIGN_STRING);
                } else {
                    ret = new StringBuilder();
                    ret.append(m2.group(1));
                    ret.append(m2.group(2));
                    ret.append(m2.group(3));
                    ret.append(PLUS_SIGN_STRING);
                    ret.append(m2.group(4));
                    ret.append(m2.group(5));
                }
            } else {
                Pattern p3 = Pattern.compile("(^[#*])(.*)([#*])(.*)");
                Matcher m3 = p3.matcher(retString);
                if (m3.matches()) {
                    ret = new StringBuilder();
                    ret.append(m3.group(1));
                    ret.append(m3.group(2));
                    ret.append(m3.group(3));
                    ret.append(PLUS_SIGN_STRING);
                    ret.append(m3.group(4));
                } else {
                    ret = new StringBuilder();
                    ret.append(PLUS_SIGN_CHAR);
                    ret.append(retString);
                }
            }
        }
        return ret.toString();
    }

    private static void log(String msg) {
        Rlog.i(LOG_TAG, msg);
    }

    private static void dlog(String msg) {
        Rlog.d(LOG_TAG, msg);
    }
}
