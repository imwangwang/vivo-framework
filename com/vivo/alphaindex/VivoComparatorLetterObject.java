package com.vivo.alphaindex;

import java.util.Comparator;

/* loaded from: classes.dex */
public class VivoComparatorLetterObject implements Comparator {
    @Override // java.util.Comparator
    public int compare(Object arg0, Object arg1) {
        VivoLetterObject letterObject0 = (VivoLetterObject) arg0;
        VivoLetterObject letterObject1 = (VivoLetterObject) arg1;
        int count0 = Integer.valueOf(letterObject0.getCount()).intValue();
        int count1 = Integer.valueOf(letterObject1.getCount()).intValue();
        int flag = count0 - count1;
        if (flag == 0) {
            return flag;
        }
        return -flag;
    }
}
