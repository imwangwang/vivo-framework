package com.vivo.clipboard.ui;

import android.content.Context;
import android.graphics.Outline;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.IVigourTierConfig;
import com.vivo.common.utils.VLog;
import com.vivo.framework.themeicon.ThemeIconManager;

/* loaded from: classes.dex */
public class VivoClipboardItemLayout extends FrameLayout {
    private static final String TAG = "VivoClipboardItemLayout";
    private boolean S_FOS;
    private boolean S_VOS;
    private int mCornerRadius;
    private int mFillletLevel;
    private ThemeIconManager mThemeIconManager;

    public VivoClipboardItemLayout(Context context) {
        this(context, null);
    }

    public VivoClipboardItemLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VivoClipboardItemLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.mCornerRadius = 0;
        this.mFillletLevel = -1;
        this.S_FOS = IVigourTierConfig.S_FOS;
        this.S_VOS = IVigourTierConfig.VOS;
        if (this.S_FOS) {
            this.mThemeIconManager = ThemeIconManager.getInstance();
            initFosCornerRadius();
        } else {
            this.mCornerRadius = getResources().getDimensionPixelSize(51118189);
        }
        applyRoundRect();
    }

    public void applyRoundRect() {
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.vivo.clipboard.ui.VivoClipboardItemLayout.1
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), VivoClipboardItemLayout.this.mCornerRadius);
            }
        });
        setClipToOutline(true);
    }

    private void initFosCornerRadius() {
        if (this.mThemeIconManager != null) {
            this.mFillletLevel = this.mThemeIconManager.getSystemFilletLevel();
        }
        switch (this.mFillletLevel) {
            case 0:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118525);
                break;
            case 1:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118526);
                break;
            case 2:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118527);
                break;
            case 3:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118528);
                break;
            default:
                this.mCornerRadius = getResources().getDimensionPixelSize(51118522);
                break;
        }
        VLog.d(TAG, "init fos fillletLevel: " + this.mFillletLevel + " cornerRadius:" + this.mCornerRadius);
    }

    private static boolean isVosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vos_nightmode_state", 0) == 1;
        return nightmode;
    }

    private static boolean isFosNightMode(Context context) {
        boolean nightmode = Settings.System.getInt(context.getContentResolver(), "vivo_nightmode_used", 0) == 1;
        return nightmode;
    }
}
