package com.vivo.clipboard;

import android.graphics.Bitmap;
import com.vivo.clipboard.IVivoSupClipboardBitmapBinder;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class VivoSupClipboardBitmapBinder extends IVivoSupClipboardBitmapBinder.Stub {
    private static final String TAG;
    private List<Bitmap> mBitmaps = new ArrayList();

    static {
        TAG = VivoSupClipConstans.DEBUG ? VivoSupClipConstans.TAG : "VivoSupUriClipData";
    }

    public VivoSupClipboardBitmapBinder(Bitmap bitmap) {
        if (bitmap != null) {
            this.mBitmaps.add(bitmap);
        }
    }

    public VivoSupClipboardBitmapBinder(List<Bitmap> bitmaps) {
        if (bitmaps != null) {
            this.mBitmaps.addAll(bitmaps);
        }
    }

    @Override // com.vivo.clipboard.IVivoSupClipboardBitmapBinder
    public Bitmap getBitmap() {
        return this.mBitmaps.get(0);
    }

    @Override // com.vivo.clipboard.IVivoSupClipboardBitmapBinder
    public List<Bitmap> getBitmaps() {
        return this.mBitmaps;
    }

    public void addBitmaps(List<Bitmap> bitmaps) {
        this.mBitmaps.addAll(bitmaps);
    }
}
