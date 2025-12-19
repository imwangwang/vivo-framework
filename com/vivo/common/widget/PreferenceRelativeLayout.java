package com.vivo.common.widget;

import android.content.Context;
import android.os.FtBuild;
import android.util.AttributeSet;
import android.widget.IVigourTierConfig;
import android.widget.RelativeLayout;
import java.io.File;

/* loaded from: classes.dex */
public class PreferenceRelativeLayout extends RelativeLayout {
    private static final boolean IS_OVERSEAS = FtBuild.isOverSeas();
    private final boolean DEBUG;
    private final String TAG;
    private final float TITLE_MAX_LENGTH_PRECENT;
    private boolean isPadOs3;
    private int multiLinePadding;
    private int singleLineHeight;
    private int singleLineHeightInPad;
    private int singleLinePadding;
    private int singleWidthIconHeight;
    private int twoLineHeightInPad;

    public PreferenceRelativeLayout(Context context) {
        this(context, null);
    }

    public PreferenceRelativeLayout(Context context, AttributeSet attr) {
        this(context, attr, 0);
    }

    public PreferenceRelativeLayout(Context context, AttributeSet attr, int defStyle) {
        super(context, attr, defStyle);
        this.TAG = "PreferenceRelativeLayout";
        this.DEBUG = false;
        this.TITLE_MAX_LENGTH_PRECENT = 0.35f;
        this.isPadOs3 = IVigourTierConfig.PAD_OS_3_0;
        this.singleLineHeight = context.getResources().getDimensionPixelSize(51118111);
        this.singleWidthIconHeight = context.getResources().getDimensionPixelSize(51118114);
        this.singleLinePadding = context.getResources().getDimensionPixelSize(51118113);
        this.multiLinePadding = context.getResources().getDimensionPixelSize(51118110);
        this.singleLineHeightInPad = context.getResources().getDimensionPixelSize(51118112);
        this.twoLineHeightInPad = context.getResources().getDimensionPixelSize(51118119);
    }

    private boolean isGlobalTheme(String strFile) {
        try {
            File file = new File(strFile);
            if (!file.exists()) {
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:82:0x01fd  */
    /* JADX WARN: Type inference failed for: r18v0 */
    /* JADX WARN: Type inference failed for: r18v1 */
    /* JADX WARN: Type inference failed for: r18v2 */
    @Override // android.widget.RelativeLayout, android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void onMeasure(int r28, int r29) {
        /*
            Method dump skipped, instructions count: 777
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vivo.common.widget.PreferenceRelativeLayout.onMeasure(int, int):void");
    }
}
