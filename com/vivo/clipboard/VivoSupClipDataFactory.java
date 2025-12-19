package com.vivo.clipboard;

import android.os.Parcel;

/* loaded from: classes.dex */
public class VivoSupClipDataFactory {
    public static VivoSupClipData createVivoSupClipData(int type) {
        switch (type) {
            case 1:
                return new VivoSupTextClipData(type);
            case 2:
                return new VivoSupHtmlClipData(type);
            case 4:
                return new VivoSupImageClipData(type);
            case 8:
                return new VivoSupMulImageClipData(type);
            case 16:
                return new VivoSupUriClipData(type);
            default:
                return null;
        }
    }

    public static VivoSupClipData createVivoSupClipData(Parcel source) {
        switch (source.readInt()) {
            case 1:
                return new VivoSupTextClipData(source);
            case 2:
                return new VivoSupHtmlClipData(source);
            case 4:
                return new VivoSupImageClipData(source);
            case 8:
                return new VivoSupMulImageClipData(source);
            case 16:
                return new VivoSupUriClipData(source);
            default:
                return null;
        }
    }
}
