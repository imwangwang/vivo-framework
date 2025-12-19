package com.vivo.clipboard.ui;

import android.content.Context;
import android.graphics.Outline;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public class VivoClipboardRectLayout extends LinearLayout {
    private static final String TAG = "VivoClipboardRectLayout";
    private int mCornerRadius;
    private int mDefaultCorner;
    private int mFillletLevel;
    private ThemeIconManager mThemeIconManager;

    public VivoClipboardRectLayout(Context context) {
        this(context, null);
    }

    public VivoClipboardRectLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoClipboardRectLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public VivoClipboardRectLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.mFillletLevel = -1;
        this.mCornerRadius = getResources().getDimensionPixelSize(51118189);
        initRoundRect();
    }

    public void initRoundRect() {
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.clipboard.ui.VivoClipboardRectLayout.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), VivoClipboardRectLayout.this.mCornerRadius);
            }
        });
        setClipToOutline(true);
    }
}
