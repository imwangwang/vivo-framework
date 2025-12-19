package com.vivo.burnin;

import android.graphics.Bitmap;
import android.graphics.ColorFilter;
import android.graphics.drawable.BitmapDrawable;
import android.view.View;
import android.widget.ImageView;

/* loaded from: classes.dex */
public class FilterOptimizer implements IOptimizer {
    private static final int FILTER_COLOR = -3355444;
    private static final String TARGET_PIXEL_COLOR = "ffffffff";
    private static final String TIKTOK_PHOTO_IMAGE_CONTENT = "拍摄，按钮";

    @Override // com.vivo.burnin.IOptimizer
    public boolean shouldOptimize(View view, int minHeight, int maxHeight, boolean oversea, String pkgName) {
        int height = view.getHeight();
        boolean parentMatch = view.getParent() != view.getRootView();
        boolean heightMatch = height > minHeight && height < maxHeight;
        boolean contentMatch = TIKTOK_PHOTO_IMAGE_CONTENT.equals(view.getContentDescription());
        boolean typeMatch = view instanceof ImageView;
        boolean filterMatch = typeMatch && ((ImageView) view).getColorFilter() == null;
        boolean drawableMatch = typeMatch && (((ImageView) view).getDrawable() instanceof BitmapDrawable);
        return !oversea && parentMatch && heightMatch && contentMatch && typeMatch && filterMatch && drawableMatch;
    }

    @Override // com.vivo.burnin.IOptimizer
    public void optimize(View view) {
        if (view instanceof ImageView) {
            ImageView imageView = (ImageView) view;
            if (imageView.getDrawable() instanceof BitmapDrawable) {
                BitmapDrawable bitmapDrawable = (BitmapDrawable) imageView.getDrawable();
                Bitmap bitmap = bitmapDrawable.getBitmap();
                if (bitmap == null) {
                    return;
                }
                int color = bitmap.getPixel(bitmap.getWidth() / 2, bitmap.getHeight() / 2);
                if (TARGET_PIXEL_COLOR.equals(Integer.toHexString(color))) {
                    if (imageView.getColorFilter() == null) {
                        imageView.setColorFilter(FILTER_COLOR);
                    }
                } else if (imageView.getColorFilter() != null) {
                    imageView.setColorFilter((ColorFilter) null);
                }
            }
        }
    }
}
