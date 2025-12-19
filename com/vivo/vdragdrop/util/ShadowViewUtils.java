package com.vivo.vdragdrop.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.vivo.vdragdrop.DragAndDropConstantUtils;
import com.vivo.vdragdrop.ShadowDrawableUtil;
import com.vivo.vdragdrop.widget.CircleProgressView;
import com.vivo.vdragdrop.widget.ImageShadowView;

/* loaded from: classes.dex */
public class ShadowViewUtils {
    private static final int CONSTANT_SHADOW_VIEW_HEIGHT_DP = 108;
    private static final int CONSTANT_SHADOW_VIEW_PADDING_DP = 10;
    private static final int CONSTANT_SHADOW_VIEW_WIDTH_DP = 108;
    private static final String TAG = "ShadowViewUtils";

    public static View getImageShadowView(Bitmap drawable, View view, Bundle bundle) {
        try {
            ImageShadowView imageShadowView = new ImageShadowView(view.getContext());
            imageShadowView.setImageBitmap(drawable);
            imageShadowView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            boolean isFile = bundle.getBoolean(DragAndDropConstantUtils.DRAG_CLIP_DATA_IS_FILE_KEY);
            Logger.d(TAG, "[getImageShadowView] isFile result is " + isFile);
            ShadowDrawableUtil.setShadowDrawable(imageShadowView, 3, ShadowDrawableUtil.TypeEnum.All, isFile ? "#00000000" : "#12000000", 4, "#12000000", isFile ? 20 : 10);
            imageShadowView.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
            imageShadowView.measure(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
            imageShadowView.layout(0, 0, ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
            imageShadowView.invalidate();
            return imageShadowView;
        } catch (Exception e) {
            Logger.e(TAG, "[getImageShadowView] exception is " + e);
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:26:0x010a  */
    /* JADX WARN: Removed duplicated region for block: B:27:0x0115  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0153  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0186  */
    /* JADX WARN: Type inference failed for: r10v10, types: [boolean] */
    /* JADX WARN: Type inference failed for: r10v11 */
    /* JADX WARN: Type inference failed for: r10v12 */
    /* JADX WARN: Type inference failed for: r10v13 */
    /* JADX WARN: Type inference failed for: r10v14 */
    /* JADX WARN: Type inference failed for: r10v6 */
    /* JADX WARN: Type inference failed for: r10v7, types: [java.lang.String] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static android.view.View getTextShadowView(java.lang.String r23, android.view.View r24, android.os.Bundle r25) {
        /*
            Method dump skipped, instructions count: 736
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.vdragdrop.util.ShadowViewUtils.getTextShadowView(java.lang.String, android.view.View, android.os.Bundle):android.view.View");
    }

    private static boolean isInOneLine(TextView editText) {
        try {
            int startPosition = editText.getSelectionStart();
            int endPosition = editText.getSelectionEnd();
            int startLine = editText.getLayout().getLineForOffset(startPosition);
            int endLine = editText.getLayout().getLineForOffset(endPosition);
            Logger.d(TAG, "isInOneLine startLine is " + startLine + ", endLine is " + endLine);
            return startLine == endLine;
        } catch (Exception e) {
            Logger.e(TAG, "isInOneLine:" + e.getMessage());
            Logger.d(TAG, "isInOneLine:false");
            return false;
        }
    }

    private static String getSelectedLineText(TextView editText) {
        try {
            Layout layout = editText.getLayout();
            int startPosition = editText.getSelectionStart();
            int endPosition = editText.getSelectionEnd();
            int startLine = editText.getLayout().getLineForOffset(startPosition);
            int endLine = editText.getLayout().getLineForOffset(endPosition);
            StringBuilder sb = new StringBuilder();
            for (int i = startLine; i <= endLine; i++) {
                int lineStart = layout.getLineStart(i);
                int lineEnd = layout.getLineEnd(i);
                String lineText = editText.getText().toString().substring(lineStart, lineEnd);
                sb.append(lineText);
            }
            return sb.toString();
        } catch (Exception e) {
            Logger.e(TAG, "isInOneLine:" + e.getMessage());
            return "";
        }
    }

    public static View getLoadingView(Bitmap placeholder, Bitmap progressIcon, Context context) {
        RelativeLayout relativeLayout = new RelativeLayout(context);
        ImageView backgroundImage = new ImageView(context);
        backgroundImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        backgroundImage.setImageBitmap(placeholder);
        RelativeLayout.LayoutParams backgroundParam = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        relativeLayout.addView(backgroundImage, backgroundParam);
        ImageView loadingImageView = new ImageView(context);
        loadingImageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        loadingImageView.setImageBitmap(progressIcon);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(20), ScreenUtils.dipToPx(20));
        layoutParams.setMargins(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
        layoutParams.addRule(18);
        relativeLayout.addView(loadingImageView, layoutParams);
        ImageView originView = new ImageView(context);
        originView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        originView.setImageAlpha(0);
        RelativeLayout.LayoutParams originParam = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        relativeLayout.addView(originView, originParam);
        ShadowDrawableUtil.setShadowDrawable(backgroundImage, 3, ShadowDrawableUtil.TypeEnum.All, "#12000000", 4, "#12000000", 10);
        backgroundImage.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
        ShadowDrawableUtil.setShadowDrawable(originView, 3, ShadowDrawableUtil.TypeEnum.All, "#12000000", 4, "#12000000", 10);
        originView.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
        relativeLayout.measure(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        relativeLayout.layout(0, 0, ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        return relativeLayout;
    }

    public static View getLoadingViewProgress(Bitmap placeholder, View view) {
        try {
            Context context = view.getContext();
            RelativeLayout relativeLayout = new RelativeLayout(context);
            ImageView backgroundImage = new ImageView(context);
            backgroundImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try {
                backgroundImage.setImageBitmap(placeholder);
                RelativeLayout.LayoutParams backgroundParam = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
                relativeLayout.addView(backgroundImage, backgroundParam);
                CircleProgressView loadingImageView = new CircleProgressView(context);
                RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(20), ScreenUtils.dipToPx(20));
                layoutParams.setMargins(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
                layoutParams.addRule(18);
                relativeLayout.addView(loadingImageView, layoutParams);
                ImageView originView = new ImageView(context);
                originView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                originView.setImageAlpha(0);
                RelativeLayout.LayoutParams originParam = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
                relativeLayout.addView(originView, originParam);
                ShadowDrawableUtil.setShadowDrawable(backgroundImage, 3, ShadowDrawableUtil.TypeEnum.All, "#12000000", 4, "#12000000", 10);
                backgroundImage.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
                ShadowDrawableUtil.setShadowDrawable(originView, 3, ShadowDrawableUtil.TypeEnum.All, "#12000000", 4, "#12000000", 10);
                originView.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
                relativeLayout.measure(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
                relativeLayout.layout(0, 0, ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
                return relativeLayout;
            } catch (Exception e) {
                e = e;
                Logger.e(TAG, "[getLoadingViewProgress] exception is " + e);
                return null;
            }
        } catch (Exception e2) {
            e = e2;
        }
    }

    public static View getLoadingViewWithProgress(Bitmap background, Context context) {
        RelativeLayout relativeLayout = new RelativeLayout(context);
        ImageView backgroundImage = new ImageView(context);
        backgroundImage.setBackgroundColor(-65536);
        backgroundImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        backgroundImage.setImageBitmap(background);
        RelativeLayout.LayoutParams backgroundParam = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        relativeLayout.addView(backgroundImage, backgroundParam);
        TextView progressText = new TextView(context);
        progressText.setText("1%");
        progressText.setTextAlignment(4);
        progressText.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(ScreenUtils.dipToPx(48), ScreenUtils.dipToPx(48));
        layoutParams.addRule(18);
        relativeLayout.addView(progressText, layoutParams);
        ShadowDrawableUtil.setShadowDrawable(backgroundImage, 3, ShadowDrawableUtil.TypeEnum.All, "#12000000", 4, "#12000000", 10);
        backgroundImage.setPadding(ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10), ScreenUtils.dipToPx(10));
        relativeLayout.measure(ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        relativeLayout.layout(0, 0, ScreenUtils.dipToPx(108), ScreenUtils.dipToPx(108));
        return relativeLayout;
    }
}
