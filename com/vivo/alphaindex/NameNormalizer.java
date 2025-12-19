package com.vivo.alphaindex;

import java.text.CollationKey;
import java.text.Collator;
import java.text.RuleBasedCollator;
import java.util.ArrayList;
import java.util.Locale;

/* loaded from: classes.dex */
public class NameNormalizer {
    private static final String TAG = "NameNormalizer";
    private static RuleBasedCollator sCachedComplexityCollator;
    private static RuleBasedCollator sCachedCompressingCollator;
    private static Locale sCollatorLocale;
    private static final Object sCollatorLock = new Object();

    private static void ensureCollators() {
        Locale locale = Locale.CHINA;
        if (locale.equals(sCollatorLocale)) {
            return;
        }
        sCollatorLocale = locale;
        sCachedCompressingCollator = (RuleBasedCollator) Collator.getInstance(locale);
        sCachedCompressingCollator.setStrength(0);
        sCachedCompressingCollator.setDecomposition(1);
        sCachedComplexityCollator = (RuleBasedCollator) Collator.getInstance(locale);
        sCachedComplexityCollator.setStrength(1);
    }

    static RuleBasedCollator getCompressingCollator() {
        RuleBasedCollator ruleBasedCollator;
        synchronized (sCollatorLock) {
            ensureCollators();
            ruleBasedCollator = sCachedCompressingCollator;
        }
        return ruleBasedCollator;
    }

    static RuleBasedCollator getComplexityCollator() {
        RuleBasedCollator ruleBasedCollator;
        synchronized (sCollatorLock) {
            ensureCollators();
            ruleBasedCollator = sCachedComplexityCollator;
        }
        return ruleBasedCollator;
    }

    public static String normalize(String name) {
        CollationKey key = getCompressingCollator().getCollationKey(lettersAndDigitsOnly(name));
        return Hex.encodeHex(encodeByteMore(key.toByteArray()), true);
    }

    public static int compareComplexity(String name1, String name2) {
        String clean1 = lettersAndDigitsOnly(name1);
        String clean2 = lettersAndDigitsOnly(name2);
        int diff = getComplexityCollator().compare(clean1, clean2);
        if (diff != 0) {
            return diff;
        }
        int diff2 = -clean1.compareTo(clean2);
        if (diff2 != 0) {
            return diff2;
        }
        return name1.length() - name2.length();
    }

    private static String lettersAndDigitsOnly(String name) {
        if (name == null) {
            return "";
        }
        char[] letters = name.toCharArray();
        int length = 0;
        for (char c : letters) {
            if (Character.isLetterOrDigit(c)) {
                letters[length] = c;
                length++;
            }
        }
        int i = letters.length;
        if (length != i) {
            return new String(letters, 0, length);
        }
        return name;
    }

    private static byte[] encodeByteMore(byte[] key) {
        ArrayList<Byte> byteList = new ArrayList<>();
        boolean isLastWith2Byte = false;
        int i = 0;
        while (i < key.length) {
            byte k = key[i];
            if (k != 0) {
                if (isLastWith2Byte) {
                    byteList.add(new Byte(k));
                    isLastWith2Byte = false;
                } else if (k >= 20 && k <= 38) {
                    byteList.add(new Byte((byte) 42));
                    byteList.add(new Byte(k));
                } else if (k < 0) {
                    byteList.add(new Byte((byte) -33));
                    byteList.add(new Byte(k));
                    if (i + 1 < key.length && key[i + 1] != 0) {
                        byteList.add(new Byte(key[i + 1]));
                        i++;
                    }
                } else {
                    byteList.add(new Byte(k));
                    isLastWith2Byte = true;
                }
            }
            i++;
        }
        int i2 = byteList.size();
        byte[] keyByte = new byte[i2];
        for (int j = 0; j < byteList.size(); j++) {
            keyByte[j] = byteList.get(j).byteValue();
        }
        return keyByte;
    }
}
