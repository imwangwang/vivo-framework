package com.vivo.common.widget;

import android.content.Context;
import android.graphics.Outline;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public class VivoRoundLinearLayout extends LinearLayout {
    private final String TAG;
    private Context mContext;
    private int mCornerRadius;
    private int mFillletLevel;
    private ThemeIconManager mThemeIconManager;

    public VivoRoundLinearLayout(Context context) {
        this(context, null);
    }

    public VivoRoundLinearLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoRoundLinearLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public VivoRoundLinearLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        this.TAG = "VivoRoundLinearLayout";
        this.mContext = null;
        this.mFillletLevel = -1;
        this.mCornerRadius = 0;
        this.mContext = context;
        this.mThemeIconManager = ThemeIconManager.getInstance();
        initLayout();
        initOutline();
    }

    private void initLayout() {
        setElevation(getResources().getDimensionPixelSize(51118534));
        setOutlineSpotShadowColor(getResources().getColor(50856186, null));
        setClipToOutline(true);
    }

    private void initCornerRadius() {
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118513);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118514);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118515);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118516);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118533);
                break;
        }
    }

    private void initOutline() {
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.common.widget.VivoRoundLinearLayout.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                int width = view.getWidth();
                outline.setRoundRect(0, 0, width, view.getHeight(), VivoRoundLinearLayout.this.mCornerRadius);
            }
        });
        setClipToOutline(true);
    }

    private static boolean isFosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        return nightmode;
    }
}
