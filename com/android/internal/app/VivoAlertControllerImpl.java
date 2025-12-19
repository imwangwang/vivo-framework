package com.android.internal.app;

import android.graphics.Typeface;
import com.vivo.app.AbvFontWrap;

/* loaded from: classes.dex */
public class VivoAlertControllerImpl implements IVivoAlertController {
    public Typeface getHanYiTypeface(int wght) {
        return AbvFontWrap.getHanYiTypeface(wght);
    }

    public Typeface getHanYiTypeface(int wght, int wdth) {
        return AbvFontWrap.getHanYiTypeface(wght, wdth);
    }

    public Typeface getHanYiTypeface(int wght, int wdth, boolean changeWithSystemFont, boolean changeWithSystemWeight) {
        return AbvFontWrap.getHanYiTypeface(wght, wdth, changeWithSystemFont, changeWithSystemWeight);
    }
}
